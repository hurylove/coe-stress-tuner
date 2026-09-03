package com.reasonix.coestress.fluid;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * 「冥泉」（coestresstuner:steam_fluid）流体本体。
 * <p>
 * 基于 NeoForge 的 {@link BaseFlowingFluid}：流动、跌落、吸桶、渲染等样板全部
 * 由基类处理，这里照原版 WaterFluid 的结构拆出静/动两个具体子类（避免构造期
 * 虚派发陷阱）。它是独立流体、不挂钩任何 {@code minecraft:water} 判定（下界
 * ultraWarm 的蒸发检查只针对水本身），因此在下界照常存在；Create 锅炉对它的
 * 接受由 {@code BoilerFluidHandlerMixin} 提供。流体与 FluidType 的关联由
 * NeoForge 按同名注册 ID 完成。
 */
public abstract class SteamCondensateFluid extends BaseFlowingFluid {

	protected SteamCondensateFluid(Properties properties) {
		super(properties);
	}

	@Override
	protected boolean canConvertToSource(Level level) {
		// 沿用原版「无限水源」gamerule 的水池成源规则
		return level.getGameRules().getBoolean(GameRules.RULE_WATER_SOURCE_CONVERSION);
	}

	public static class Flowing extends SteamCondensateFluid {

		public Flowing(Properties properties) {
			super(properties);
		}

		@Override
		protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}

		@Override
		public int getAmount(FluidState state) {
			return state.getValue(LEVEL);
		}

		@Override
		public boolean isSource(FluidState state) {
			return false;
		}
	}

	public static class Source extends SteamCondensateFluid {

		public Source(Properties properties) {
			super(properties);
		}

		@Override
		public int getAmount(FluidState state) {
			return 8;
		}

		@Override
		public boolean isSource(FluidState state) {
			return true;
		}
	}
}