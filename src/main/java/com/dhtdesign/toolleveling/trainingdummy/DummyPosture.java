package com.dhtdesign.toolleveling.trainingdummy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * The pose of a player as a decoration, and a copy of an item for the poses that hold one. Like the custom armor, nobody can get the copy.
 * It stays when you try a pose with empty hands.
 *
 * @param held never changed, only for looking at
 */
public record DummyPosture(DummyPose pose, ItemStack held) {

    public static final DummyPosture DEFAULT = new DummyPosture(DummyPose.STANDING, ItemStack.EMPTY);

    /** Without the item if its mod is gone. */
    public static final Codec<DummyPosture> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DummyPose.CODEC.lenientOptionalFieldOf("pose", DummyPose.STANDING).forGetter(DummyPosture::pose),
            ItemStack.lenientOptionalFieldOf("held").forGetter(DummyPosture::held)
    ).apply(instance, DummyPosture::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DummyPosture> STREAM_CODEC = StreamCodec.composite(
            DummyPose.STREAM_CODEC, DummyPosture::pose,
            ItemStack.OPTIONAL_STREAM_CODEC, DummyPosture::held,
            DummyPosture::new);

    public DummyPosture withPose(DummyPose pose) {
        return new DummyPosture(pose, held);
    }

    /** With a copy of one of these. What is inside a shulker box, a bundle or a book is left out: you can't see it, and it can be a lot. */
    public DummyPosture withHeld(ItemStack stack) {
        ItemStack copy = stack.copyWithCount(1);
        copy.remove(DataComponents.CONTAINER);
        copy.remove(DataComponents.BUNDLE_CONTENTS);
        copy.remove(DataComponents.WRITABLE_BOOK_CONTENT);
        copy.remove(DataComponents.WRITTEN_BOOK_CONTENT);
        return new DummyPosture(pose, copy);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof DummyPosture posture && pose == posture.pose && ItemStack.matches(held, posture.held);
    }

    @Override
    public int hashCode() {
        return 31 * pose.hashCode() + ItemStack.hashItemAndComponents(held);
    }
}
