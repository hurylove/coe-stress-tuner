package com.reasonix.coestress;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.reasonix.coestress.fluid.ModFluids;

@Mod(COEStressTuner.MOD_ID)
public final class COEStressTuner {
    public static final String MOD_ID = "coestresstuner";

    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB =
            CREATIVE_TABS.register("coestresstuner_tab", () -> CreativeModeTab.builder()
                    .title(net.minecraft.network.chat.Component.translatable("itemGroup.coestresstuner"))
                    .icon(() -> new ItemStack(ModFluids.STEAM_FLUID_BUCKET.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModFluids.STEAM_FLUID_BUCKET.get());
                    })
                    .build());

    public COEStressTuner(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, TunerConfig.SPEC);

        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        ModFluids.BLOCKS.register(modEventBus);
        ModFluids.ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(COEStressTuner::registerItemColors);
        }
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.getItemColors().register((stack, tint) -> tint == 0 ? 0xFFFFFFFF : 0x00FFFFFF, ModFluids.STEAM_FLUID_BUCKET.get());
    }
}
