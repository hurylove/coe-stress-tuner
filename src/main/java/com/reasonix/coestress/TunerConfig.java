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
        PERCENT_75(0.75f, false),
        PERCENT_50(0.50f, false),
        PERCENT_25(0.25f, false),
        NO_EMPTY_CHUNKS(1.0f, true);

        private final float placementScale;
        private final boolean noEmptyChunks;

        Density(float placementScale, boolean noEmptyChunks) {
            this.placementScale = placementScale;
            this.noEmptyChunks = noEmptyChunks;
        }

        public float placementScale() {
            return placementScale;
        }

        public boolean noEmptyChunks() {
            return noEmptyChunks;
        }
    }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<Reduction> REDUCTION;
    public static final ModConfigSpec.EnumValue<Density> DENSITY;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        REDUCTION = builder
                .comment("Percentage of the original Create Ore Excavation stress requirement.",
                        "Allowed values: PERCENT_75, PERCENT_50, PERCENT_25")
                .defineEnum("stressReduction", Reduction.PERCENT_75);
        DENSITY = builder
                .comment("Vein placement scale. Smaller values make veins denser.",
                        "NO_EMPTY_CHUNKS assigns the nearest available vein to chunks without a generated vein.")
                .defineEnum("veinDensity", Density.PERCENT_75);
        SPEC = builder.build();
    }

    private TunerConfig() {
    }
}
