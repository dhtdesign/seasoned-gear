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
 * What a Tool Belt remembers, saved on the item as toolleveling:tool_belt: the tool in each slot.
 * It never changes by itself: every with... method returns a changed copy that must be put back on the item.
 */
public record ToolBeltData(ItemContainerContents tools) {

    /** The most slots a belt can have: one row in its window. */
    public static final int MAX_SLOTS = 8;

    public static final ToolBeltData EMPTY = new ToolBeltData(ItemContainerContents.EMPTY);

    public static final Codec<ToolBeltData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemContainerContents.CODEC.optionalFieldOf("tools", ItemContainerContents.EMPTY).forGetter(ToolBeltData::tools)
    ).apply(instance, ToolBeltData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToolBeltData> STREAM_CODEC =
            ItemContainerContents.STREAM_CODEC.map(ToolBeltData::new, ToolBeltData::tools);

    /** How many slots are in use, counted up to the last one with a tool in it. */
    public int usedSlots() {
        return tools.getSlots();
    }

    /** A copy of the tool in this slot. Changing it does not change the belt. */
    public ItemStack get(int slot) {
        if (slot < 0 || slot >= tools.getSlots()) return ItemStack.EMPTY;
        return tools.getTemplateInSlot(slot).map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }

    /** How many tools are in the belt. */
    public int count() {
        int count = 0;
        for (int slot = 0; slot < usedSlots(); slot++) {
            if (!get(slot).isEmpty()) count++;
        }
        return count;
    }

    public ToolBeltData withTool(int slot, ItemStack tool) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < Math.max(usedSlots(), slot + 1); i++) stacks.add(i == slot ? tool : get(i));
        return new ToolBeltData(ItemContainerContents.fromItems(stacks));
    }
}
