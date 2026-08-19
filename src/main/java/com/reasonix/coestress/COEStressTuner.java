package com.reasonix.coestress;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(COEStressTuner.MOD_ID)
public final class COEStressTuner {
    public static final String MOD_ID = "coestresstuner";

    public COEStressTuner(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, TunerConfig.SPEC);
    }
}
