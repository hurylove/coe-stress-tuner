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
        if (density.noEmptyChunks()) {
            return;
        }

        spacing = Math.max(1, Math.round(spacing * density.placementScale()));
        separation = Math.min(spacing - 1,
                Math.max(0, Math.round(separation * density.placementScale())));
    }
}
