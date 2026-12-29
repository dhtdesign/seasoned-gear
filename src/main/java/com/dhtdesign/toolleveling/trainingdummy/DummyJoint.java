package com.dhtdesign.toolleveling.trainingdummy;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/**
 * Everything that has a slider in a custom pose: one number each, in whole degrees, or in 16ths of a block to move the whole body. A world
 * remembers them by their name. For arms and legs, more is always further away from the body, so left and right have the same numbers in a pose that is symmetrical.
 */
public enum DummyJoint implements StringRepresentable {

    HEAD_UP(Limb.HEAD, Kind.UP, 90), HEAD_TURN(Limb.HEAD, Kind.TURN, 90), HEAD_SIDE(Limb.HEAD, Kind.SIDE, 90),
    BODY_LEAN(Limb.BODY, Kind.LEAN, 90), BODY_TURN(Limb.BODY, Kind.TURN, 90), BODY_SIDE(Limb.BODY, Kind.SIDE, 90),
    RIGHT_ARM_UP(Limb.RIGHT_ARM, Kind.UP, 180), RIGHT_ARM_SIDE(Limb.RIGHT_ARM, Kind.SIDE, 180), RIGHT_ARM_TURN(Limb.RIGHT_ARM, Kind.TURN, 90),
    RIGHT_ELBOW(Limb.RIGHT_ARM, Kind.BEND, 120), RIGHT_ITEM(Limb.RIGHT_ITEM, Kind.UP, 180),
    LEFT_ARM_UP(Limb.LEFT_ARM, Kind.UP, 180), LEFT_ARM_SIDE(Limb.LEFT_ARM, Kind.SIDE, 180), LEFT_ARM_TURN(Limb.LEFT_ARM, Kind.TURN, 90),
    LEFT_ELBOW(Limb.LEFT_ARM, Kind.BEND, 120), LEFT_ITEM(Limb.LEFT_ITEM, Kind.UP, 180),
    RIGHT_LEG_UP(Limb.RIGHT_LEG, Kind.UP, 180), RIGHT_LEG_SIDE(Limb.RIGHT_LEG, Kind.SIDE, 180), RIGHT_LEG_TURN(Limb.RIGHT_LEG, Kind.TURN, 90),
    RIGHT_KNEE(Limb.RIGHT_LEG, Kind.BEND, 120),
    LEFT_LEG_UP(Limb.LEFT_LEG, Kind.UP, 180), LEFT_LEG_SIDE(Limb.LEFT_LEG, Kind.SIDE, 180), LEFT_LEG_TURN(Limb.LEFT_LEG, Kind.TURN, 90),
    LEFT_KNEE(Limb.LEFT_LEG, Kind.BEND, 120),
    LEAN(Limb.WHOLE, Kind.LEAN, 180), TURN(Limb.WHOLE, Kind.TURN, 180), SIDE(Limb.WHOLE, Kind.SIDE, 180), HEIGHT(Limb.WHOLE, Kind.HEIGHT, 32),
    FRONT(Limb.WHOLE, Kind.FRONT, 16), ACROSS(Limb.WHOLE, Kind.ACROSS, 16),
    RIGHT_ITEM_SIDE(Limb.RIGHT_ITEM, Kind.SIDE, 180), RIGHT_ITEM_TURN(Limb.RIGHT_ITEM, Kind.TURN, 180),
    LEFT_ITEM_SIDE(Limb.LEFT_ITEM, Kind.SIDE, 180), LEFT_ITEM_TURN(Limb.LEFT_ITEM, Kind.TURN, 180);

    /** The parts you can choose in the window, in this order. */
    public enum Limb {
        HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG, WHOLE, RIGHT_ITEM, LEFT_ITEM;

        /** Not a part of the body, but what is in one hand. */
        public boolean isItem() {
            return this == RIGHT_ITEM || this == LEFT_ITEM;
        }

        public List<DummyJoint> joints() {
            return Arrays.stream(DummyJoint.values()).filter(joint -> joint.limb == this).toList();
        }

        /** The same part on the other side of the body. */
        public Limb other() {
            return switch (this) {
                case RIGHT_ARM -> LEFT_ARM;
                case LEFT_ARM -> RIGHT_ARM;
                case RIGHT_LEG -> LEFT_LEG;
                case LEFT_LEG -> RIGHT_LEG;
                case RIGHT_ITEM -> LEFT_ITEM;
                case LEFT_ITEM -> RIGHT_ITEM;
                default -> this;
            };
        }
    }

    public enum Kind {
        UP, LEAN, TURN, SIDE, BEND, HEIGHT, FRONT, ACROSS;

        /** Moves the body, and doesn't turn anything. */
        public boolean isDistance() {
            return this == HEIGHT || this == FRONT || this == ACROSS;
        }
    }

    public final Limb limb;
    public final Kind kind;
    public final int least;
    public final int most;

    DummyJoint(Limb limb, Kind kind, int most) {
        this.limb = limb;
        this.kind = kind;
        this.most = most;
        least = kind == Kind.BEND ? 0 : -most; // elbows and knees bend one way
    }

    static DummyJoint of(Limb limb, Kind kind) {
        for (DummyJoint joint : values()) {
            if (joint.limb == limb && joint.kind == kind) return joint;
        }
        throw new IllegalArgumentException(limb + " has no " + kind);
    }

    /** What the window calls it. */
    public String key() {
        return kind.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
