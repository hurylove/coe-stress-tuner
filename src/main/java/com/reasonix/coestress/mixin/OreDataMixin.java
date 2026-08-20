package com.reasonix.coestress.mixin;

import com.reasonix.coestress.TunerConfig;
import com.tom.createores.OreData;
import com.tom.createores.OreVeinGenerator;
import com.tom.createores.recipe.VeinRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(OreData.class)
public abstract class OreDataMixin {
    @Inject(method = "populate", at = @At("RETURN"))
    private void coeStressTuner$fillEmptyChunk(LevelChunk chunk, CallbackInfo ci) {
        if (!TunerConfig.DENSITY.get().useFallback()) {
            return;
        }

        OreData data = (OreData) (Object) this;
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

        double[] weights = new double[candidates.size()];
        double totalWeight = 0;
        for (int i = 0; i < candidates.size(); i++) {
            int spacing = candidates.get(i).value().getPlacement().spacing();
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
                return;
            }
        }

        RecipeHolder<VeinRecipe> last = candidates.get(candidates.size() - 1);
        data.setRecipe(last.id());
        data.setRandomMul(rng.nextFloat());
    }
}
