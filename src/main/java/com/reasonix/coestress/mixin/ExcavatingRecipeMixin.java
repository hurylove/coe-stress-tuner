package com.reasonix.coestress.mixin;

import com.reasonix.coestress.TunerConfig;
import com.tom.createores.recipe.ExcavatingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExcavatingRecipe.class)
public abstract class ExcavatingRecipeMixin {
    @Inject(method = "getStress", at = @At("RETURN"), cancellable = true)
    private void coeStressTuner$scaleStress(CallbackInfoReturnable<Integer> cir) {
        int original = cir.getReturnValue();
        int percent = TunerConfig.REDUCTION.get().percent();
        cir.setReturnValue(Math.max(1, Math.round(original * percent / 100.0f)));
    }
}
