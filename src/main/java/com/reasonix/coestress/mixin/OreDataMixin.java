package com.reasonix.coestress.mixin;

import com.reasonix.coestress.TunerConfig;
import com.tom.createores.OreData;
import com.tom.createores.OreVeinGenerator;
import com.tom.createores.recipe.VeinRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.List;

/**
 * Applies vein-density scaling ONLY to COE ore-vein placements.
 * <p>
 * This mixin modifies VeinRecipe.placement (which belongs to COE recipes only)
 * and restores the original values after use.  No other structures (vanilla or
 * modded) are affected.
 */
@Mixin(OreData.class)
public abstract class OreDataMixin {

    /**
     * VarHandle for accessing the private 'spacing' field in RandomSpreadStructurePlacement.
     * This avoids the Java 17+ restriction on reflection-based field modification.
     */
    @Unique
    private static final VarHandle SPACING_HANDLE;
    @Unique
    private static final VarHandle SEPARATION_HANDLE;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(
                    RandomSpreadStructurePlacement.class, MethodHandles.lookup());
            SPACING_HANDLE = lookup.findVarHandle(RandomSpreadStructurePlacement.class, "spacing", int.class);
            SEPARATION_HANDLE = lookup.findVarHandle(RandomSpreadStructurePlacement.class, "separation", int.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize VarHandle for RandomSpreadStructurePlacement", e);
        }
    }

    @Inject(method = "populate", at = @At("HEAD"), cancellable = false)
    private void coeStressTuner(LevelChunk chunk, CallbackInfo ci) {
        if (!TunerConfig.density().useFallback()) {
            return;
        }

        OreData data = (OreData) (Object) this;
        // Skip if this chunk already has a recipe assigned
        if (data.getRecipeId() != null) {
            return;
        }

        ServerLevel level = (ServerLevel) chunk.getLevel();
        List<RecipeHolder<VeinRecipe>> candidates = level.getRecipeManager()
                .getAllRecipesFor(com.tom.createores.CreateOreExcavation.VEIN_RECIPES.getRecipeType()).stream()
                .filter(recipe -> recipe.value().canGenerate(level, level.getBiome(chunk.getPos().getMiddleBlockPosition(0))))
                .toList();
        if (candidates.isEmpty()) {
            return;
        }

        // Save original placement values for COE recipes only
        List<int[]> originalValues = new ArrayList<>();
        TunerConfig.Density density = TunerConfig.density();

        // Scale placement for each COE recipe candidate
        for (RecipeHolder<VeinRecipe> candidate : candidates) {
            VeinRecipe recipe = candidate.value();
            int origSpacing = recipe.placement.spacing();
            int origSeparation = recipe.placement.separation();
            originalValues.add(new int[]{origSpacing, origSeparation});

            int newSpacing = origSpacing;
            int newSeparation = origSeparation;

            if (density == TunerConfig.Density.GUARANTEED_3X3) {
                newSpacing = Math.min(origSpacing, 3);
                newSeparation = Math.min(origSeparation, newSpacing - 1);
            } else if (density == TunerConfig.Density.NO_EMPTY_CHUNKS) {
                newSpacing = Math.min(origSpacing, 2);
                newSeparation = Math.min(origSeparation, newSpacing - 1);
            } else {
                float densityValue = density.density();
                if (densityValue < 1.0f) {
                    double missRatio = (double) (origSpacing - origSeparation) / origSpacing;
                    double k = Math.pow(missRatio, 1.0 / densityValue);
                    newSpacing = Math.max(origSeparation + 2, (int) Math.round(origSeparation / (1.0 - k)));
                    newSeparation = Math.min(newSpacing - 1, origSeparation);
                }
            }

            coeStressTuner(recipe.placement, newSpacing, newSeparation);
        }

        // Assign a vein using the scaled placement
        double[] weights = new double[candidates.size()];
        double totalWeight = 0;
        for (int i = 0; i < candidates.size(); i++) {
            int spacing = candidates.get(i).value().placement.spacing();
            weights[i] = 1.0 / ((double) spacing * spacing);
            totalWeight += weights[i];
        }

        RandomSource rng = OreVeinGenerator.rngFromChunk(chunk);
        double roll = rng.nextDouble() * totalWeight;
        double cumulative = 0;
        for (int i = 0; i < candidates.size(); i++) {
            cumulative += weights[i];
            if (roll < cumulative) {
                data.setRecipe(candidates.get(i).id());
                data.setRandomMul(rng.nextFloat());
                // Restore original values
                coeStressTuner(candidates, originalValues);
                return;
            }
        }

        RecipeHolder<VeinRecipe> last = candidates.get(candidates.size() - 1);
        data.setRecipe(last.id());
        data.setRandomMul(rng.nextFloat());
        // Restore original values
        coeStressTuner(candidates, originalValues);
    }

    /**
     * Sets the spacing and separation values for a RandomSpreadStructurePlacement
     * using VarHandle for Java 17+ compatibility.
     */
    @Unique
    private static void coeStressTuner(
            RandomSpreadStructurePlacement placement,
            int spacing, int separation) {
        try {
            SPACING_HANDLE.set(placement, spacing);
            SEPARATION_HANDLE.set(placement, separation);
        } catch (Exception e) {
            // Silently fail if VarHandle doesn't work
        }
    }

    /**
     * Restores the original placement values for all candidates.
     */
    @Unique
    private static void coeStressTuner(
            List<RecipeHolder<VeinRecipe>> candidates,
            List<int[]> originalValues) {
        for (int i = 0; i < candidates.size(); i++) {
            VeinRecipe recipe = candidates.get(i).value();
            int[] orig = originalValues.get(i);
            coeStressTuner(recipe.placement, orig[0], orig[1]);
        }
    }
}
