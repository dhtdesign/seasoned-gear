package com.dhtdesign.toolleveling.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Things the mod remembers on your own computer, for every world and server: config/toolleveling-client.toml.
 * The rules of the mod are in ToolConfig, which belongs to the world.
 */
public class ClientConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue SNIPER_LAST_ZOOM = BUILDER
            .comment("The zoom you last used with the Sniper card. Scrolling while zoomed in changes it.",
                    "It never goes over sniperZoom in the world's own config.")
            .defineInRange("sniperLastZoom", 10.0, 1.5, 10.0);

    public static final ModConfigSpec.BooleanValue LUNCH_BOX_PANEL_OPEN = BUILDER
            .comment("Whether the side panel of the Lunch Bag and Picnic Basket window is open.",
                    "The button in the top right corner of that window changes it.")
            .define("lunchBoxPanelOpen", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
