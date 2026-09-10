package com.reasonix.coestress;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TunerConfig {
    public enum Reduction {
        PERCENT_75(75),
        PERCENT_50(50),
        PERCENT_25(25);

        private final int percent;

        Reduction(int percent) {
            this.percent = percent;
        }

        public int percent() {
            return percent;
        }
    }

    public enum Density {
        PERCENT_75(0.75f, false, false),
        PERCENT_50(0.50f, false, false),
        PERCENT_25(0.25f, false, false),
        GUARANTEED_3X3(0.0f, true, false),
        NO_EMPTY_CHUNKS(0.0f, true, true);

        private final float densityValue;
        private final boolean useFallback;
        private final boolean everyChunk;

        Density(float densityValue, boolean useFallback, boolean everyChunk) {
            this.densityValue = densityValue;
            this.useFallback = useFallback;
            this.everyChunk = everyChunk;
        }

        public float density() {
            return densityValue;
        }

        public boolean useFallback() {
            return useFallback;
        }

        public boolean everyChunk() {
            return everyChunk;
        }
    }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<Reduction> REDUCTION;
    public static final ModConfigSpec.EnumValue<Density> DENSITY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        REDUCTION = builder
                .comment("矿石开掘模组 (Create Ore Excavation) 钻井应力占模组默认值的百分比。",
                        "可选值: PERCENT_75 (75%), PERCENT_50 (50%), PERCENT_25 (25%)")
                .defineEnum("stressReduction", Reduction.PERCENT_75);
        DENSITY = builder
                .comment("矿脉密度调节。数值越小，空区块占比越低，矿脉越密集。",
                        "PERCENT_75 = 空区块占矿石开掘模组默认值的 75%",
                        "PERCENT_50 = 空区块占矿石开掘模组默认值的 50%",
                        "PERCENT_25 = 空区块占矿石开掘模组默认值的 25%",
                        "GUARANTEED_3X3 = 每 3x3 区块内必定有至少一个矿脉（随机分配，概率与矿石开掘模组默认值一致）",
                        "NO_EMPTY_CHUNKS = 每个区块都有矿脉（随机分配，概率与矿石开掘模组默认值一致）")
                .defineEnum("veinDensity", Density.PERCENT_75);
        SPEC = builder.build();
    }

    /**
     * Returns the configured vein density, or the built-in default if the config
     * file has not been loaded yet (e.g. during early mod class initialization).
     */
    public static Density density() {
        return SPEC.isLoaded() ? DENSITY.get() : DENSITY.getDefault();
    }

    /**
     * Returns the configured stress reduction, or the built-in default if the
     * config file has not been loaded yet.
     */
    public static Reduction reduction() {
        return SPEC.isLoaded() ? REDUCTION.get() : REDUCTION.getDefault();
    }

    private TunerConfig() {
    }
}
