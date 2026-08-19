package com.reasonix.coestress.mixin;

import com.reasonix.coestress.TunerConfig;
import com.tom.createores.OreData;
import com.tom.createores.recipe.VeinRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.List;

@Mixin(OreData.class)
public abstract class OreDataMixin {
    @Inject(method = "populate", at = @At("RETURN"))
    private void coeStressTuner$fillEmptyChunk(LevelChunk chunk, CallbackInfo ci) {
        if (!TunerConfig.DENSITY.get().noEmptyChunks()) {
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
                .sorted(Comparator.comparing(RecipeHolder::id))
                .toList();
        if (candidates.isEmpty()) {
            return;
        }

        long index = Math.floorMod(chunk.getPos().toLong(), candidates.size());
        RecipeHolder<VeinRecipe> selected = candidates.get((int) index);
        data.setRecipe(selected.id());
        data.setRandomMul(com.tom.createores.OreVeinGenerator.rngFromChunk(chunk).nextFloat());
    }
}
