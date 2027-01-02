package com.dhtdesign.toolleveling.toolkit;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The workstations a Utility Toolkit can hold, in the order of the selection window.
 * The item is also what unlocks it in the smithing table (see UpgradeCards).
 * What each one opens is in ToolkitMenus. The Trash Can is the only one that is not a Minecraft block.
 */
public enum Workstation implements StringRepresentable {
    CRAFTING_TABLE("crafting_table", () -> Items.CRAFTING_TABLE, "container.crafting", Stats.INTERACT_WITH_CRAFTING_TABLE, null),
    STONECUTTER("stonecutter", () -> Items.STONECUTTER, "container.stonecutter", Stats.INTERACT_WITH_STONECUTTER,
            ToolConfig.TOOLKIT_STONECUTTER_ENABLED),
    LOOM("loom", () -> Items.LOOM, "container.loom", Stats.INTERACT_WITH_LOOM, ToolConfig.TOOLKIT_LOOM_ENABLED),
    CARTOGRAPHY_TABLE("cartography_table", () -> Items.CARTOGRAPHY_TABLE, "container.cartography_table",
            Stats.INTERACT_WITH_CARTOGRAPHY_TABLE, ToolConfig.TOOLKIT_CARTOGRAPHY_ENABLED),
    SMITHING_TABLE("smithing_table", () -> Items.SMITHING_TABLE, "container.upgrade", Stats.INTERACT_WITH_SMITHING_TABLE,
            ToolConfig.TOOLKIT_SMITHING_ENABLED),
    GRINDSTONE("grindstone", () -> Items.GRINDSTONE, "container.grindstone_title", Stats.INTERACT_WITH_GRINDSTONE,
            ToolConfig.TOOLKIT_GRINDSTONE_ENABLED),
    ANVIL("anvil", () -> Items.ANVIL, "container.repair", Stats.INTERACT_WITH_ANVIL, ToolConfig.TOOLKIT_ANVIL_ENABLED),
    ENDER_CHEST("ender_chest", () -> Items.ENDER_CHEST, "container.enderchest", Stats.OPEN_ENDERCHEST,
            ToolConfig.TOOLKIT_ENDER_CHEST_ENABLED),
    TRASH_CAN("trash_can", () -> ModItems.VOID_FILTER_CARD.get(), "toolleveling.utility_toolkit.trash_can", null,
            ToolConfig.TOOLKIT_TRASH_CAN_ENABLED),
    FLETCHING_TABLE("fletching_table", () -> Items.FLETCHING_TABLE, "block.minecraft.fletching_table", null, ToolConfig.ENABLE_FLETCHING_TABLE);

    public static final Codec<Workstation> CODEC = StringRepresentable.fromEnum(Workstation::values);
    public static final StreamCodec<ByteBuf, Workstation> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(Workstation::byIndex, Workstation::ordinal);

    private final String name;
    private final Supplier<Item> item;
    private final String title;
    /** Minecraft's own statistic for using this block. Null for the Trash Can: that isn't a block. */
    public final Identifier stat;
    /** Its switch in the config. The Crafting Table has none: a Toolkit always has at least that. */
    private final ModConfigSpec.BooleanValue enabled;

    Workstation(String name, Supplier<Item> item, String title, Identifier stat, ModConfigSpec.BooleanValue enabled) {
        this.name = name;
        this.item = item;
        this.title = title;
        this.stat = stat;
        this.enabled = enabled;
    }

    /** Numbers can come from another player's game, so an unknown one must not crash. */
    public static Workstation byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : CRAFTING_TABLE;
    }

    /** False if this workstation, or the whole Toolkit, is turned off in the config. */
    public boolean isEnabled() {
        if (!ToolConfig.isLoaded()) return true;
        return ToolConfig.UTILITY_TOOLKIT_ENABLED.get() && (enabled == null || enabled.get());
    }

    public Item item() {
        return item.get();
    }

    /** The workstation's name in the player's language, like "Loom". */
    public Component displayName() {
        return this == TRASH_CAN ? windowTitle() : unlockItemName();
    }

    /** The name of the item that unlocks it: the block itself, or the Void Filter Card for the Trash Can. */
    public Component unlockItemName() {
        return Component.translatable(item().getDescriptionId());
    }

    /** The title of its window, the same as the block's. */
    public Component windowTitle() {
        return Component.translatable(title);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
