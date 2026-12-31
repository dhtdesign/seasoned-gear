package com.dhtdesign.toolleveling.utilityupgrade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/** Saved separately from the contents, so using the last item does not forget its type. */
public record RestockSettings(boolean enabled, int mode, int reserve, List<ItemStackTemplate> known) {
    public static final int ALL = 0, KNOWN = 1, SELECTED = 2;
    public static final int MAX_KNOWN = 128;
    public static final RestockSettings DEFAULT = new RestockSettings(true, KNOWN, 0, List.of());
    public static final Codec<RestockSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("enabled", true).forGetter(RestockSettings::enabled),
            Codec.intRange(ALL, SELECTED).optionalFieldOf("mode", KNOWN).forGetter(RestockSettings::mode),
            Codec.intRange(0, 64).optionalFieldOf("reserve", 0).forGetter(RestockSettings::reserve),
            ItemStackTemplate.CODEC.listOf(0, MAX_KNOWN).optionalFieldOf("known", List.of()).forGetter(RestockSettings::known)
    ).apply(i, RestockSettings::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, RestockSettings> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, RestockSettings::enabled,
            ByteBufCodecs.VAR_INT, RestockSettings::mode,
            ByteBufCodecs.VAR_INT, RestockSettings::reserve,
            ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_KNOWN)), RestockSettings::known,
            RestockSettings::new);

    public RestockSettings {
        known = List.copyOf(known);
    }

    public boolean remembers(ItemStack stack) {
        return known.stream().anyMatch(t -> ItemStack.isSameItemSameComponents(t.create(), stack));
    }

    public RestockSettings remember(ItemStack stack) {
        if (stack.isEmpty() || remembers(stack)) return this;
        List<ItemStackTemplate> types = new ArrayList<>(known);
        if (types.size() >= MAX_KNOWN) types.removeFirst();
        types.add(ItemStackTemplate.fromNonEmptyStack(stack.copyWithCount(1)));
        return new RestockSettings(enabled, mode, reserve, types);
    }
}
