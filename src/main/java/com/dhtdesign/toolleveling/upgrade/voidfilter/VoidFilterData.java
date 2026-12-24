package com.dhtdesign.toolleveling.upgrade.voidfilter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * What the Void Filter card stores on a tool: the on/off switch and the items it destroys.
 * The items are saved by name (minecraft:cobblestone), so removing another mod never damages the tool.
 */
public record VoidFilterData(boolean on, List<Identifier> items) {

    /** One row of slots in the Void Filter screen. */
    public static final int MAX_ITEMS = 9;

    /** A new card: switched off, nothing selected. */
    public static final VoidFilterData EMPTY = new VoidFilterData(false, List.of());

    public static final Codec<VoidFilterData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("on").forGetter(VoidFilterData::on),
            Identifier.CODEC.listOf().fieldOf("items").forGetter(VoidFilterData::items)
    ).apply(instance, VoidFilterData::new));

    public static final StreamCodec<ByteBuf, VoidFilterData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, VoidFilterData::on,
            Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()), VoidFilterData::items,
            VoidFilterData::new);

    public VoidFilterData {
        items = List.copyOf(items); // data on an item must never change by itself
    }

    public boolean isFull() {
        return items.size() >= MAX_ITEMS;
    }

    public VoidFilterData withOn(boolean nowOn) {
        return new VoidFilterData(nowOn, items);
    }

    /** Adds the item. Nothing changes if it's already in the filter, or if the filter is full. */
    public VoidFilterData with(Identifier item) {
        if (isFull() || items.contains(item)) return this;
        List<Identifier> changed = new ArrayList<>(items);
        changed.add(item);
        return new VoidFilterData(on, changed);
    }

    public VoidFilterData without(Identifier item) {
        List<Identifier> changed = new ArrayList<>(items);
        changed.remove(item);
        return new VoidFilterData(on, changed);
    }
}
