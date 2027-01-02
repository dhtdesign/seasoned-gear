package com.dhtdesign.toolleveling.trainingdummy;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** The last weapon of a player's session and of the one before it, for the pictures in the statistics. Empty = a fist, or no session. */
public record DummyWeapons(ItemStack now, ItemStack before, DummyReport report, DummyReport previous) {
    public DummyWeapons(ItemStack now, ItemStack before) {
        this(now, before, null, null);
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, DummyReport> REPORT = StreamCodec.of(
            (buffer, report) -> {
                buffer.writeBoolean(report != null);
                if (report != null) report.write(buffer);
            }, buffer -> buffer.readBoolean() ? DummyReport.read(buffer) : null);

    public static final DummyWeapons NONE = new DummyWeapons(ItemStack.EMPTY, ItemStack.EMPTY);

    public static final StreamCodec<RegistryFriendlyByteBuf, DummyWeapons> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, DummyWeapons::now,
            ItemStack.OPTIONAL_STREAM_CODEC, DummyWeapons::before,
            REPORT, DummyWeapons::report,
            REPORT, DummyWeapons::previous,
            DummyWeapons::new);
}
