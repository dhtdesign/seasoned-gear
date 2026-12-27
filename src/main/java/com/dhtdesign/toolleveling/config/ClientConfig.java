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

    public static final ModConfigSpec.BooleanValue TOOL_BELT_PANEL_OPEN = BUILDER
            .comment("Whether the side panel of the Tool Belt window is open.",
                    "The button in the top right corner of that window changes it.")
            .define("toolBeltPanelOpen", false);

    public static final ModConfigSpec.BooleanValue TOOL_BELT_SHOW_FOOD = BUILDER
            .comment("Show the next food of the Picnic Basket in your Tool Belt, left of the hotbar.",
                    "Lunch Bags and baskets outside the belt are not affected.")
            .define("toolBeltShowFood", true);

    public static final ModConfigSpec.BooleanValue TOOL_BELT_SHOW_TOTEM = BUILDER
            .comment("Show the totem icon right of the hotbar while there is a Totem of Undying in your Tool Belt.")
            .define("toolBeltShowTotem", true);

    public static final ModConfigSpec.BooleanValue TOOL_BELT_SHOW_ARROWS = BUILDER
            .comment("Show the quiver's arrow count left of the hotbar.",
                    "Only works while you carry a Tool Belt. Without one the count always shows.")
            .define("toolBeltShowArrows", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
