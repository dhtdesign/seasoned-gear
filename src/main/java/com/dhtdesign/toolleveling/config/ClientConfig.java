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

    public static final ModConfigSpec.BooleanValue FLETCHING_TO_QUIVER = BUILDER
            .comment("Fletching Table, Craft tab: what you take from the result slot goes straight into your quiver.",
                    "The Send to quiver switch in that window changes it. Without a quiver, or when it is full, nothing is different.")
            .define("fletchingToQuiver", true);

    public static final ModConfigSpec.BooleanValue DUMMY_NUMBERS = BUILDER
            .comment("Show the damage of your hits above a Training Dummy.",
                    "This and the next four settings are also in the dummy's window, on the Settings tab.")
            .define("trainingDummyNumbers", true);

    public static final ModConfigSpec.BooleanValue DUMMY_NORMAL_NUMBERS = BUILDER
            .comment("White numbers: normal hits, and damage from fire and poison.")
            .define("trainingDummyNormalNumbers", true);

    public static final ModConfigSpec.BooleanValue DUMMY_CRITICAL_NUMBERS = BUILDER
            .comment("Gold numbers: critical hits.")
            .define("trainingDummyCriticalNumbers", true);

    public static final ModConfigSpec.BooleanValue DUMMY_PERK_NUMBERS = BUILDER
            .comment("Purple numbers: the damage that special perks added.")
            .define("trainingDummyPerkNumbers", true);

    public static final ModConfigSpec.BooleanValue DUMMY_DPS = BUILDER
            .comment("Show your damage per second above a Training Dummy.")
            .define("trainingDummyDps", true);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
