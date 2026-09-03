package com.reasonix.coestress.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.neoforged.neoforge.fluids.FluidStack;

import com.reasonix.coestress.fluid.ModFluids;

/**
 * Create 的锅炉流体处理器硬编码只接受水：
 * {@code BoilerData$BoilerFluidHandler.isFluidValid} 内部调用
 * {@code FluidHelper.isWater() == (convertToStill(fluid) == Fluids.WATER)}，
 * 没有任何 tag 或 API 可以插入自定义流体。
 * <p>
 * 本 mixin 只放行「冥泉」这一种流体，其余仍走原判定——这样新流体在下界
 * 也能灌进锅炉并正常产生 steam（{@code BoilerData.tick} 的液面取样对任何
 * 被接受的流体一视同仁），而水与其他流体的行为完全不变。
 */
@Mixin(targets = "com.simibubi.create.content.fluids.tank.BoilerData$BoilerFluidHandler", remap = false)
public abstract class BoilerFluidHandlerMixin {

	@Inject(method = "isFluidValid(ILnet/neoforged/neoforge/fluids/FluidStack;)Z",
			at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void coeStressTuner$acceptSteamCondensate(int tank, FluidStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (stack.getFluid().isSame(ModFluids.STEAM_FLUID.get())) {
			cir.setReturnValue(Boolean.TRUE);
		}
	}
}