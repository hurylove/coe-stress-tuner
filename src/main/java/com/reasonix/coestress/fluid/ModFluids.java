package com.reasonix.coestress.fluid;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.reasonix.coestress.COEStressTuner;

/**
 * 「冥泉」（coestresstuner:steam_fluid）的全部注册：FluidType、静/动流体、方块与桶。
 * <p>
 * FluidType 与 Fluid 通过同名注册 ID（{@code steam_fluid}）由 NeoForge 关联。
 */
@SuppressWarnings("deprecation")
public final class ModFluids {

	public static final DeferredRegister<FluidType> FLUID_TYPES =
		DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, COEStressTuner.MOD_ID);
	public static final DeferredRegister<Fluid> FLUIDS =
		DeferredRegister.create(Registries.FLUID, COEStressTuner.MOD_ID);
	public static final DeferredRegister<Block> BLOCKS =
		DeferredRegister.create(Registries.BLOCK, COEStressTuner.MOD_ID);
	public static final DeferredRegister<Item> ITEMS =
		DeferredRegister.create(Registries.ITEM, COEStressTuner.MOD_ID);

	public static final Supplier<SteamCondensateFluidType> STEAM_FLUID_TYPE =
		FLUID_TYPES.register("steam_fluid", SteamCondensateFluidType::new);

	public static final Supplier<Fluid> STEAM_FLUID =
		FLUIDS.register("steam_fluid", () -> new SteamCondensateFluid.Source(fluidProperties()));
	public static final Supplier<Fluid> STEAM_FLUID_FLOWING =
		FLUIDS.register("flowing_steam_fluid", () -> new SteamCondensateFluid.Flowing(fluidProperties()));

	public static final Supplier<LiquidBlock> STEAM_FLUID_BLOCK =
		BLOCKS.register("steam_fluid", () -> new LiquidBlock((FlowingFluid) STEAM_FLUID.get(), BlockBehaviour.Properties.of()
			.mapColor(MapColor.WATER)
			.replaceable()
			.noCollission()
			.strength(100.0F)
			.noLootTable()
			.liquid()
			.pushReaction(PushReaction.DESTROY)));

	public static final Supplier<BucketItem> STEAM_FLUID_BUCKET =
		ITEMS.register("steam_fluid_bucket", () -> new BucketItem(STEAM_FLUID.get(), new Item.Properties()
			.stacksTo(1)
			.craftRemainder(Items.BUCKET)));

	private static BaseFlowingFluid.Properties fluidProperties() {
		return new BaseFlowingFluid.Properties(
			() -> STEAM_FLUID_TYPE.get(),
			() -> STEAM_FLUID.get(),
			() -> STEAM_FLUID_FLOWING.get())
			.bucket(() -> STEAM_FLUID_BUCKET.get())
			.block(() -> STEAM_FLUID_BLOCK.get())
			.slopeFindDistance(4)
			.levelDecreasePerBlock(1)
			.explosionResistance(100.0F)
			.tickRate(5);
	}

	private ModFluids() {
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(COEStressTuner.MOD_ID, path);
	}
}