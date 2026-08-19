package com.reasonix.coestress.mixin;

import com.reasonix.coestress.TunerConfig;
import com.tom.createores.recipe.VeinRecipe;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VeinRecipe.class)
public abstract class VeinRecipeMixin {
    @Inject(method = "getPlacement", at = @At("RETURN"), cancellable = true)
    private void coeStressTuner$scalePlacement(CallbackInfoReturnable<RandomSpreadStructurePlacement> cir) {
        TunerConfig.Density density = TunerConfig.DENSITY.get();
        if (density.noEmptyChunks()) {
            return;
        }

        RandomSpreadStructurePlacement placement = cir.getReturnValue();
        int spacing = Math.max(1, Math.round(placement.spacing() * density.placementScale()));
        int separation = Math.min(spacing - 1,
                Math.max(0, Math.round(placement.separation() * density.placementScale())));
        cir.setReturnValue(new RandomSpreadStructurePlacement(
                placement.locateOffset(), placement.frequencyReductionMethod(), placement.frequency(),
                placement.salt(), placement.exclusionSet(), spacing, separation, placement.spreadType()));
    }
}
