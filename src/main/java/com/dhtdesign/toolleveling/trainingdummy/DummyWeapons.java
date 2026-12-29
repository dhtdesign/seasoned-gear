package com.dhtdesign.toolleveling.trainingdummy;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** The last weapon of a player's session and of the one before it, for the pictures in the statistics. Empty = a fist, or no session. */
public record DummyWeapons(ItemStack now, ItemStack before) {

    public static final DummyWeapons NONE = new DummyWeapons(ItemStack.EMPTY, ItemStack.EMPTY);

    public static final StreamCodec<RegistryFriendlyByteBuf, DummyWeapons> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, DummyWeapons::now,
            ItemStack.OPTIONAL_STREAM_CODEC, DummyWeapons::before,
            DummyWeapons::new);
}
