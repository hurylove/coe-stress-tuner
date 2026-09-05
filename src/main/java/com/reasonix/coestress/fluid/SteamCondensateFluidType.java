package com.reasonix.coestress.fluid;

import java.util.function.Consumer;

import org.jetbrains.annotations.NotNull;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * 「冥泉」——一种在锅炉中可以像水一样被加热成蒸汽的独立流体。
 * <p>
 * 与 {@code minecraft:water} 完全无关：它有自己的流体类型、颜色和放置行为，
 * 在下界（ultraWarm 维度）照常存在、不会蒸发。Create 的锅炉是否接受它由
 * {@code BoilerFluidHandlerMixin} 决定。
 */
public class SteamCondensateFluidType extends FluidType {

	/** 冥泉的琥珀金色（RGB 0xD4A017），统一用于流体和桶物品。 */
	public static final int TINT_COLOR = 0xFFD4A017;

	public SteamCondensateFluidType() {
		super(Properties.create()
			.descriptionId("block.coestresstuner.steam_fluid")
			.fallDistanceModifier(0F)
			.canExtinguish(true)
			.canConvertToSource(false)
			.canSwim(true)
			.canDrown(false)
			.sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
			.sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
			.sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)
			.density(1000)
			.viscosity(1000)
			.temperature(1000)
			.lightLevel(0));
	}

	@Override
	public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
		consumer.accept(new IClientFluidTypeExtensions() {
			private static final ResourceLocation STILL = ResourceLocation.fromNamespaceAndPath("coestresstuner", "block/stygian_spring_still");
			private static final ResourceLocation FLOW = ResourceLocation.fromNamespaceAndPath("coestresstuner", "block/stygian_spring_flow");

			@Override
			public @NotNull ResourceLocation getStillTexture() {
				return STILL;
			}

			@Override
			public @NotNull ResourceLocation getFlowingTexture() {
				return FLOW;
			}

			@Override
			public int getTintColor() {
				return TINT_COLOR;
			}
		});
	}
}