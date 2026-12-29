package com.dhtdesign.toolleveling.trainingdummy;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityDimensions;

/**
 * How a player stands, sits or lies as a decoration. To add one: a line here, and its name in the language file. The window shows them in this
 * order, and a world remembers them by their name.
 */
public enum DummyPose implements StringRepresentable {

    /** Minecraft's own, with arms that move a little. */
    STANDING("standing", Stance.STAND, Part.STILL, Part.STILL, Part.STILL, Part.STILL, Part.STILL, Part.STILL),
    SNEAKING("sneaking", Stance.STAND, at(0, 0, 0, 0, 4.2F, 0), at(28.6F, 0, 0, 0, 3.2F, 0), at(23, 0, 3, 0, 3.2F, 0), at(23, 0, -3, 0, 3.2F, 0), at(0, 0, 0, 0, 0.2F, 4), at(0, 0, 0, 0, 0.2F, 4)),
    SLEEPING("sleeping", Stance.LIE, Part.STILL, Part.STILL, Part.RIGHT_ARM, Part.LEFT_ARM, Part.STILL, Part.STILL),
    SWIMMING("swimming", Stance.PRONE, at(-70, 0, 0), Part.STILL, at(-172, 0, -10), at(8, 0, -40), at(16, 0, 0), at(0, 0, 0)),
    ELYTRA("elytra", Stance.FLY, at(-62, 0, 0), Part.STILL, at(10, 0, 16), at(10, 0, -16), at(4, 0, 3), at(4, 0, -3)),
    SITTING("sitting", Stance.LOW, Part.STILL, Part.STILL, at(-36, 0, 0), at(-36, 0, 0), at(-81, 18, 4.5F), at(-81, -18, -4.5F)),
    WAVING("waving", Stance.STAND, at(0, 8, -5), Part.STILL, Part.RIGHT_ARM, at(0, 0, -150), Part.STILL, Part.STILL),
    CHEERING("cheering", Stance.STAND, at(-14, 0, 0), Part.STILL, at(0, 0, 152), at(0, 0, -152), Part.STILL, Part.STILL),
    POINTING("pointing", Stance.STAND, at(0, 34, 0), Part.STILL, at(-92, 48, 0), at(8, 0, -6), Part.STILL, Part.STILL),
    CROSSED("crossed", Stance.STAND, at(4, 0, 0), Part.STILL, at(-52, -48, 0), at(-58, 48, 0), Part.STILL, Part.STILL),
    HOLDING("holding", Stance.STAND, 0, Part.STILL, Part.STILL, at(-22, 0, 4), Part.LEFT_ARM, Part.STILL, Part.STILL),
    SWORD_UP("sword_up", Stance.STAND, -62, at(-8, -6, 0), Part.STILL, at(-168, 0, -22), at(12, 0, -8), at(8, 0, 2), at(-10, 0, -2)),
    GUARD("guard", Stance.STAND, -136, Part.STILL, Part.STILL, at(-46, -26, 0), at(-50, 44, 0), at(0, 0, 4), at(0, 0, -4)),
    SALUTE("salute", Stance.STAND, at(-4, 0, 0), Part.STILL, at(-142, 10, 2), Part.LEFT_ARM, Part.STILL, Part.STILL),
    THINKING("thinking", Stance.STAND, at(12, -10, 0), Part.STILL, at(-100, -36, 0), at(-48, 42, 0), Part.STILL, Part.STILL),
    FACEPALM("facepalm", Stance.STAND, at(24, 0, 0), Part.STILL, at(-124, -30, 0), at(4, 0, -4), Part.STILL, Part.STILL),
    ZOMBIE("zombie", Stance.STAND, Part.STILL, Part.STILL, at(-92, 0, 3), at(-86, 0, -3), Part.STILL, Part.STILL),
    T_POSE("t_pose", Stance.STAND, Part.STILL, Part.STILL, at(0, 0, 90), at(0, 0, -90), Part.STILL, Part.STILL),
    DAB("dab", Stance.STAND, at(34, -28, 0), Part.STILL, at(-100, -58, 0), at(0, 0, -118), Part.STILL, Part.STILL),
    RUNNING("running", Stance.RUN, Part.STILL, at(6, 0, 0), at(48, 0, 4), at(-52, 0, -4), at(-46, 0, 0), at(46, 0, 0)),
    DISCO("disco", Stance.STAND, at(-10, 22, 0), Part.STILL, at(0, 0, 146), at(-24, 0, -36), at(0, 0, 12), at(0, 0, -10)),
    BOWING("bowing", Stance.STAND, at(52, 0, 0, 0, 3.7F, -8.6F), at(46, 0, 0, 0, 3.7F, -8.6F), at(40, 0, 4, 0, 3.9F, -7.4F), at(-26, 34, 0, 0, 3.9F, -7.4F), Part.STILL, Part.STILL),
    KNEELING("kneeling", Stance.LOW, at(18, 0, 0), Part.STILL, at(-52, -36, 0), at(-52, 36, 0), at(86, 0, 2), at(86, 0, -2)),
    CHAIR("chair", Stance.LOW, Part.STILL, Part.STILL, at(-34, 0, 2), at(-34, 0, -2), at(-86, 5, 0), at(-86, -5, 0)),
    WELCOME("welcome", Stance.STAND, at(-6, 0, 0), Part.STILL, at(-34, 0, 52), at(-34, 0, -52), Part.STILL, Part.STILL),
    FLIPPED("flipped", Stance.FLIPPED, Part.STILL, Part.STILL, at(-176, 0, -18), at(-176, 0, 18), at(0, 0, 10), at(0, 0, -10)),
    MEDITATE("meditate", Stance.FLOAT, at(8, 0, 0), Part.STILL, at(-28, 0, 16), at(-28, 0, -16), at(-84, -34, 0), at(-84, 34, 0)),
    ARCHER("archer", Stance.STAND, 0, Part.STILL, Part.STILL, at(-90, -6, 0), at(-90, 38, 0), at(8, 0, 3), at(-8, 0, -3)),
    BATTLE("battle", Stance.STAND, 14, at(4, 0, 0), Part.STILL, at(-60, 22, 0), at(-30, 24, 0), at(20, 0, 4), at(-22, 0, -4)),
    /** The one with sliders: see DummyShape. Both of its hands can have an item. */
    CUSTOM("custom", Stance.STAND, 0, Part.STILL, Part.STILL, Part.RIGHT_ARM, Part.LEFT_ARM, Part.STILL, Part.STILL);

    /**
     * One part of Minecraft's player model: how far it turns, in degrees, and how far it moves, in pixels of the model, both in the model's own
     * directions. Up is -y and forwards is -z.
     */
    public record Part(float xRot, float yRot, float zRot, float x, float y, float z) {

        private static final Part STILL = at(0, 0, 0);
        private static final Part RIGHT_ARM = at(0, 0, 3);
        private static final Part LEFT_ARM = at(0, 0, -3);
    }

    /** What the whole body does, and the box you can click on. */
    public enum Stance {
        STAND(0, 0.6F, 1.8F),
        /** The legs reach less far down when they are apart. */
        RUN(3.4F, 0.6F, 1.8F),
        /** The body is right on the ground, or on whatever it sits on. */
        LOW(10, 0.6F, 1.3F),
        /** Sits in the air. */
        FLOAT(5, 0.6F, 1.6F),
        /** On its back, with the feet where it looks. */
        LIE(0, 1, 0.5F),
        /** On its stomach, with the head where it looks. */
        PRONE(0, 1, 0.6F),
        /** The same, but in the air and with the head a bit higher. */
        FLY(0, 1, 1.4F),
        /** On its head and hands. */
        FLIPPED(0, 0.6F, 1.8F);

        /** How much lower than normal it is, in pixels of the model. */
        public final float lower;
        final EntityDimensions box;

        Stance(float lower, float width, float height) {
            this.lower = lower;
            box = EntityDimensions.scalable(width, height);
        }

        /** Whether you see more of it from the side. */
        public boolean isLong() {
            return this == LIE || this == PRONE || this == FLY;
        }
    }

    public static final Codec<DummyPose> CODEC = StringRepresentable.fromEnum(DummyPose::values);
    public static final StreamCodec<ByteBuf, DummyPose> STREAM_CODEC = ByteBufCodecs.idMapper(ByIdMap.continuous(DummyPose::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), DummyPose::ordinal);

    private final String name;
    public final Stance stance;
    /** Whether it can have an item in its right hand. */
    public final boolean holds;
    /** How far the item turns in the hand, in degrees. At 0 it is as in the hand of any player. */
    public final float itemTurn;
    public final Part head;
    public final Part body;
    public final Part rightArm;
    public final Part leftArm;
    public final Part rightLeg;
    public final Part leftLeg;

    DummyPose(String name, Stance stance, Part head, Part body, Part rightArm, Part leftArm, Part rightLeg, Part leftLeg) {
        this(name, stance, false, 0, head, body, rightArm, leftArm, rightLeg, leftLeg);
    }

    /** With an item in its hand. */
    DummyPose(String name, Stance stance, float itemTurn, Part head, Part body, Part rightArm, Part leftArm, Part rightLeg, Part leftLeg) {
        this(name, stance, true, itemTurn, head, body, rightArm, leftArm, rightLeg, leftLeg);
    }

    DummyPose(String name, Stance stance, boolean holds, float itemTurn, Part head, Part body, Part rightArm, Part leftArm, Part rightLeg, Part leftLeg) {
        this.name = name;
        this.stance = stance;
        this.holds = holds;
        this.itemTurn = itemTurn;
        this.head = head;
        this.body = body;
        this.rightArm = rightArm;
        this.leftArm = leftArm;
        this.rightLeg = rightLeg;
        this.leftLeg = leftLeg;
    }

    /** Whether it needs something to sit on, such as the lower half of stairs. */
    boolean needsSeat() {
        return this == SITTING || this == CHAIR;
    }

    private static Part at(float xRot, float yRot, float zRot) {
        return at(xRot, yRot, zRot, 0, 0, 0);
    }

    private static Part at(float xRot, float yRot, float zRot, float x, float y, float z) {
        return new Part(xRot, yRot, zRot, x, y, z);
    }

    /** Whether a player named Dinnerbone or Grumm is on its head in this pose. The others would end up in the ground, and a custom pose stays as it was made. */
    public boolean canFlip() {
        return this != CUSTOM && (stance == Stance.STAND || stance == Stance.RUN);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
