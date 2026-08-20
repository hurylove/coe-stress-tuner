package com.reasonix.coestress.mixin;

import com.reasonix.coestress.TunerConfig;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomSpreadStructurePlacement.class)
public abstract class RandomSpreadStructurePlacementMixin {
    @Shadow @Mutable private int spacing;
    @Shadow @Mutable private int separation;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void coeStressTuner$scalePlacement(CallbackInfo ci) {
        TunerConfig.Density density = TunerConfig.DENSITY.get();

        if (density == TunerConfig.Density.GUARANTEED_3X3) {
            spacing = Math.min(spacing, 3);
            separation = Math.min(separation, spacing - 1);
            return;
        }

        if (density == TunerConfig.Density.NO_EMPTY_CHUNKS) {
            spacing = Math.min(spacing, 2);
            separation = Math.min(separation, spacing - 1);
            return;
        }

        float densityValue = density.density();
        if (densityValue >= 1.0f) {
            return;
        }

        double missRatio = (double) (spacing - separation) / spacing;
        double k = Math.pow(missRatio, 1.0 / densityValue);
        int newSpacing = Math.max(separation + 2, (int) Math.round(separation / (1.0 - k)));
        spacing = newSpacing;
        separation = Math.min(spacing - 1, separation);
    }
}
