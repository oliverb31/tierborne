package com.ollie.tierborne.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientVisualConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue LOW_HEALTH_GLOW_ENABLED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        LOW_HEALTH_GLOW_ENABLED = builder
                .comment("Show Tierborne's red edge glow while at low health.")
                .define("lowHealthGlowEnabled", true);
        SPEC = builder.build();
    }

    private ClientVisualConfig() {
    }
}
