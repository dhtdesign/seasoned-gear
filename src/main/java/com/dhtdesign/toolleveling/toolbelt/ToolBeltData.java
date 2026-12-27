package com.dhtdesign.toolleveling.toolbelt;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * What a Tool Belt remembers, saved on the item as toolleveling:tool_belt: the tool in each slot, and the accessories
 * (REPAIR_KIT, PICNIC_BASKET and TOTEM each have their own slot). Belts from before a slot was added simply have it empty.
 * It never changes by itself: every with... method returns a changed copy that must be put back on the item.
 */
public record ToolBeltData(ItemContainerContents tools, ItemContainerContents accessories) {

    /** The most tool slots a belt can have: one row in its window. */
    public static final int MAX_SLOTS = 9;

    /** The accessory slots. These numbers are saved with the belt, so don't change them. */
    public static final int REPAIR_KIT = 0;
    public static final int PICNIC_BASKET = 1;
    public static final int TOTEM = 2;
    public static final int ACCESSORY_SLOTS = 3;

    public static final ToolBeltData EMPTY = new ToolBeltData(ItemContainerContents.EMPTY, ItemContainerContents.EMPTY);

    public static final Codec<ToolBeltData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemContainerContents.CODEC.optionalFieldOf("tools", ItemContainerContents.EMPTY).forGetter(ToolBeltData::tools),
            ItemContainerContents.CODEC.optionalFieldOf("accessories", ItemContainerContents.EMPTY).forGetter(ToolBeltData::accessories)
    ).apply(instance, ToolBeltData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToolBeltData> STREAM_CODEC = StreamCodec.composite(
            ItemContainerContents.STREAM_CODEC, ToolBeltData::tools,
            ItemContainerContents.STREAM_CODEC, ToolBeltData::accessories,
            ToolBeltData::new);

    /** How many tool slots are in use, counted up to the last one with a tool in it. */
    public int usedSlots() {
        return tools.getSlots();
    }

    /** A copy of the tool in this slot. Changing it does not change the belt. */
    public ItemStack get(int slot) {
        return copyOf(tools, slot);
    }

    /** A copy of the accessory in this slot (REPAIR_KIT, PICNIC_BASKET or TOTEM). Changing it does not change the belt. */
    public ItemStack accessory(int slot) {
        return copyOf(accessories, slot);
    }

    private static ItemStack copyOf(ItemContainerContents items, int slot) {
        if (slot < 0 || slot >= items.getSlots()) return ItemStack.EMPTY;
        return items.getTemplateInSlot(slot).map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    /** How many tools are in the belt. Accessories don't count. */
    public int count() {
        int count = 0;
        for (int slot = 0; slot < usedSlots(); slot++) {
            if (!get(slot).isEmpty()) count++;
        }
        return count;
    }

    /** True if there are no tools and no accessories in the belt. */
    public boolean isEmpty() {
        return allItems().isEmpty();
    }

    /** Copies of everything in the belt: the tools, then the accessories. */
    public List<ItemStack> allItems() {
        List<ItemStack> items = new ArrayList<>(tools.nonEmptyItemCopyStream().toList());
        items.addAll(accessories.nonEmptyItemCopyStream().toList());
        return items;
    }

    public ToolBeltData withTool(int slot, ItemStack tool) {
        return new ToolBeltData(with(tools, slot, tool), accessories);
    }

    public ToolBeltData withAccessory(int slot, ItemStack accessory) {
        return new ToolBeltData(tools, with(accessories, slot, accessory));
    }

    private static ItemContainerContents with(ItemContainerContents items, int slot, ItemStack stack) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < Math.max(items.getSlots(), slot + 1); i++) stacks.add(i == slot ? stack : copyOf(items, i));
        return ItemContainerContents.fromItems(stacks);
    }
}
