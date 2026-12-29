package com.dhtdesign.toolleveling.trainingdummy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * The pose of a player as a decoration, and copies of items for the poses that hold something. Like the custom armor, nobody can get the copies.
 * They stay when you try a pose with empty hands.
 *
 * @param held    in the right hand. Never changed, only for looking at
 * @param offhand the same in the left hand, only for a custom pose
 * @param shape   the custom pose, also while another one is chosen
 */
public record DummyPosture(DummyPose pose, ItemStack held, ItemStack offhand, DummyShape shape) {

    public static final DummyPosture DEFAULT = new DummyPosture(DummyPose.STANDING, ItemStack.EMPTY, ItemStack.EMPTY, DummyShape.DEFAULT);

    /** Without the item if its mod is gone. */
    public static final Codec<DummyPosture> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DummyPose.CODEC.lenientOptionalFieldOf("pose", DummyPose.STANDING).forGetter(DummyPosture::pose),
            ItemStack.lenientOptionalFieldOf("held").forGetter(DummyPosture::held),
            ItemStack.lenientOptionalFieldOf("offhand").forGetter(DummyPosture::offhand),
            DummyShape.CODEC.lenientOptionalFieldOf("custom", DummyShape.DEFAULT).forGetter(DummyPosture::shape)
    ).apply(instance, DummyPosture::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DummyPosture> STREAM_CODEC = StreamCodec.composite(
            DummyPose.STREAM_CODEC, DummyPosture::pose,
            ItemStack.OPTIONAL_STREAM_CODEC, DummyPosture::held,
            ItemStack.OPTIONAL_STREAM_CODEC, DummyPosture::offhand,
            DummyShape.STREAM_CODEC, DummyPosture::shape,
            DummyPosture::new);

    public DummyPosture withPose(DummyPose pose) {
        return new DummyPosture(pose, held, offhand, shape);
    }

    public DummyPosture withShape(DummyShape shape) {
        return new DummyPosture(pose, held, offhand, shape);
    }

    public DummyPosture withHeld(ItemStack stack) {
        return new DummyPosture(pose, copy(stack), offhand, shape);
    }

    public DummyPosture withOffhand(ItemStack stack) {
        return new DummyPosture(pose, held, copy(stack), shape);
    }

    /** The items change hands. */
    public DummyPosture swapped() {
        return new DummyPosture(pose, offhand, held, shape);
    }

    /** What you see in the right hand. */
    public ItemStack shownRight() {
        return pose.holds ? held : ItemStack.EMPTY;
    }

    public ItemStack shownLeft() {
        return pose == DummyPose.CUSTOM ? offhand : ItemStack.EMPTY;
    }

    /** A copy of one of these. What is inside a shulker box, a bundle or a book is left out: you can't see it, and it can be a lot. */
    private static ItemStack copy(ItemStack stack) {
        ItemStack copy = stack.copyWithCount(1);
        copy.remove(DataComponents.CONTAINER);
        copy.remove(DataComponents.BUNDLE_CONTENTS);
        copy.remove(DataComponents.WRITABLE_BOOK_CONTENT);
        copy.remove(DataComponents.WRITTEN_BOOK_CONTENT);
        return copy;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof DummyPosture posture && pose == posture.pose && ItemStack.matches(held, posture.held)
                && ItemStack.matches(offhand, posture.offhand) && shape.equals(posture.shape);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * pose.hashCode() + ItemStack.hashItemAndComponents(held)) + shape.hashCode();
    }
}
