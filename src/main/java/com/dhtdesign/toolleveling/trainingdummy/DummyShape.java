package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyJoint.Kind;
import com.dhtdesign.toolleveling.trainingdummy.DummyJoint.Limb;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * A custom pose: where every slider is. The head and the arms come along when the body leans or turns, and the legs only when it turns. Their own
 * numbers are what is on top of that.
 *
 * @param values one for each DummyJoint, in that order
 */
public record DummyShape(List<Integer> values) {

    /** Pixels of the model from the ground to the middle of the body, around which all of it turns. */
    public static final int MIDDLE = 16;
    /** The size of such a pixel in blocks: Minecraft draws players a bit smaller. */
    public static final float PIXEL = 0.9375F / 16;

    /** Like Standing. */
    public static final DummyShape DEFAULT = of(DummyPose.STANDING);

    /** By name, and without the ones at 0. A name from a newer version of the mod is left out. */
    public static final Codec<DummyShape> CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT).xmap(DummyShape::fromNames, DummyShape::toNames);

    public static final StreamCodec<ByteBuf, DummyShape> STREAM_CODEC = ByteBufCodecs.SHORT.map(Short::intValue, Integer::shortValue)
            .apply(ByteBufCodecs.list(DummyJoint.values().length)).map(DummyShape::new, DummyShape::values);

    static final EntityDataSerializer<DummyShape> SERIALIZER = EntityDataSerializer.forValueType(STREAM_CODEC);

    @EventBusSubscriber(modid = "toolleveling")
    public static class Registration {
        @SubscribeEvent
        public static void register(RegisterEvent event) {
            event.register(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, Identifier.fromNamespaceAndPath("toolleveling", "dummy_shape"), () -> SERIALIZER);
        }
    }

    /** Always complete and within the limits: it can come from another computer or from a command. */
    public DummyShape {
        List<Integer> complete = new ArrayList<>();
        for (DummyJoint joint : DummyJoint.values()) {
            complete.add(joint.ordinal() < values.size() ? Mth.clamp(values.get(joint.ordinal()), joint.least, joint.most) : 0);
        }
        values = List.copyOf(complete);
    }

    private static DummyShape fromNames(Map<String, Integer> names) {
        List<Integer> values = new ArrayList<>();
        for (DummyJoint joint : DummyJoint.values()) values.add(names.getOrDefault(joint.getSerializedName(), 0));
        return new DummyShape(values);
    }

    private Map<String, Integer> toNames() {
        Map<String, Integer> names = new LinkedHashMap<>();
        for (DummyJoint joint : DummyJoint.values()) {
            if (get(joint) != 0) names.put(joint.getSerializedName(), get(joint));
        }
        return names;
    }

    public int get(DummyJoint joint) {
        return values.get(joint.ordinal());
    }

    private int get(Limb limb, Kind kind) {
        return get(DummyJoint.of(limb, kind));
    }

    public DummyShape with(DummyJoint joint, int value) {
        List<Integer> changed = new ArrayList<>(values);
        changed.set(joint.ordinal(), value);
        return new DummyShape(changed);
    }

    /** Left becomes right. */
    public DummyShape mirrored() {
        DummyShape mirrored = this;
        for (DummyJoint joint : DummyJoint.values()) {
            Limb other = joint.limb.other();
            boolean flips = other == joint.limb && (joint.kind == Kind.TURN || joint.kind == Kind.SIDE || joint.kind == Kind.ACROSS);
            mirrored = mirrored.with(DummyJoint.of(other, joint.kind), flips ? -get(joint) : get(joint));
        }
        return mirrored;
    }

    // ---------------- To and from Minecraft's model ----------------

    /** How far Minecraft turns this part of its model, in radians. For the head and the arms it is on top of the body, and for the legs on top of the hips. */
    public Matrix3f rotation(Limb limb) {
        float side = isLeft(limb) ? -1 : 1;
        float forwards = limb == Limb.BODY ? get(limb, Kind.LEAN) : -get(limb, Kind.UP);
        return rotation(forwards, side * get(limb, Kind.TURN), side * get(limb, Kind.SIDE));
    }

    /** How far the hips turn both legs, in radians. They turn with the body, but stay down when it leans, or it couldn't bow. */
    public Matrix3f hips() {
        return rotation(0, get(DummyJoint.BODY_TURN), 0);
    }

    /** How far the elbow or the knee turns the lower half, in radians. An elbow bends forwards and a knee backwards. */
    public float bend(Limb limb) {
        boolean arm = limb == Limb.RIGHT_ARM || limb == Limb.LEFT_ARM;
        return (arm ? -1 : 1) * get(limb, Kind.BEND) * Mth.DEG_TO_RAD;
    }

    private static boolean isLeft(Limb limb) {
        return limb == Limb.LEFT_ARM || limb == Limb.LEFT_LEG;
    }

    private static Matrix3f rotation(float x, float y, float z) {
        return new Matrix3f().rotationZYX(z * Mth.DEG_TO_RAD, y * Mth.DEG_TO_RAD, x * Mth.DEG_TO_RAD);
    }

    /** Turned this far to a side, the other two angles turn around the same line. The sine of almost 90 degrees. */
    private static final float QUARTER_TURN = 0.99999F;

    /**
     * The three angles that Minecraft's model needs for a rotation, in radians. At a turn of exactly 90 degrees there are many right answers and JOML
     * gives a wrong one, which put a head upside down. There, everything goes into the last angle.
     */
    public static Vector3f angles(Matrix3f rotation) {
        if (Math.abs(rotation.m02) < QUARTER_TURN) return rotation.getEulerAnglesZYX(new Vector3f());
        return new Vector3f(0, rotation.m02 < 0 ? Mth.HALF_PI : -Mth.HALF_PI, (float) Math.atan2(-rotation.m10, rotation.m11));
    }

    private static Matrix3f rotation(DummyPose.Part part) {
        return rotation(part.xRot(), part.yRot(), part.zRot());
    }

    /** One of the other poses, to change something about it. */
    public static DummyShape of(DummyPose pose) {
        DummyShape shape = new DummyShape(List.of());
        Matrix3f withoutBody = rotation(pose.body).transpose();
        shape = shape.with(Limb.HEAD, new Matrix3f(withoutBody).mul(rotation(pose.head)));
        shape = shape.with(Limb.BODY, rotation(pose.body));
        shape = shape.with(Limb.RIGHT_ARM, new Matrix3f(withoutBody).mul(rotation(pose.rightArm)));
        shape = shape.with(Limb.LEFT_ARM, new Matrix3f(withoutBody).mul(rotation(pose.leftArm)));
        Matrix3f withoutHips = shape.hips().transpose();
        shape = shape.with(Limb.RIGHT_LEG, new Matrix3f(withoutHips).mul(rotation(pose.rightLeg)));
        shape = shape.with(Limb.LEFT_LEG, new Matrix3f(withoutHips).mul(rotation(pose.leftLeg)));
        shape = shape.with(DummyJoint.RIGHT_ITEM, Math.round(pose.itemTurn));
        return switch (pose.stance) {
            case LIE -> shape.with(DummyJoint.LEAN, -90).with(DummyJoint.HEIGHT, -12);
            case PRONE -> shape.with(DummyJoint.LEAN, 84).with(DummyJoint.HEIGHT, -12);
            case FLY -> shape.with(DummyJoint.LEAN, 72).with(DummyJoint.HEIGHT, -3);
            case FLIPPED -> shape.with(DummyJoint.SIDE, 180);
            default -> shape.with(DummyJoint.HEIGHT, -Math.round(pose.stance.lower));
        };
    }

    private DummyShape with(Limb limb, Matrix3f rotation) {
        Vector3f angles = angles(rotation).mul(Mth.RAD_TO_DEG);
        int side = isLeft(limb) ? -1 : 1;
        int forwards = Math.round(angles.x);
        return with(DummyJoint.of(limb, limb == Limb.BODY ? Kind.LEAN : Kind.UP), limb == Limb.BODY ? forwards : -forwards)
                .with(DummyJoint.of(limb, Kind.TURN), side * Math.round(angles.y))
                .with(DummyJoint.of(limb, Kind.SIDE), side * Math.round(angles.z));
    }

    // ---------------- In the world ----------------

    /** How far one step to the front or to the side is, in blocks. */
    public static final float STEP = 1 / 16F;

    /** From where it stands to where its body is, to the front and to the side. To the side is what someone sees who looks at its face. */
    Vec3 aside(float yaw, float scale) {
        int front = get(DummyJoint.FRONT);
        int across = get(DummyJoint.ACROSS);
        if (front == 0 && across == 0) return Vec3.ZERO;
        return new Vec3(across, 0, front).scale(STEP * scale).yRot(-yaw * Mth.DEG_TO_RAD);
    }

    /** The same pose above its own place. */
    public DummyShape centered() {
        return with(DummyJoint.FRONT, 0).with(DummyJoint.ACROSS, 0);
    }

    /** How far that is, in blocks. */
    public float distance() {
        return Mth.length(get(DummyJoint.FRONT), get(DummyJoint.ACROSS)) * STEP;
    }

    /** How low and how high the body reaches, in blocks above the ground. */
    public record Reach(float low, float high) {}

    public Reach reach() {
        // From the hips, in pixels, with Minecraft's directions for a model: y is down, and z is backwards.
        List<Vector3f> corners = new ArrayList<>();
        Matrix3f body = rotation(Limb.BODY);
        corner(corners, body, new Vector3f(0, -12, 0), rotation(Limb.HEAD), new Vector3f(4, -8, 4));
        corner(corners, body, new Vector3f(0, -12, 0), rotation(Limb.HEAD), new Vector3f(4, 0, 4));
        for (Limb limb : List.of(Limb.RIGHT_ARM, Limb.LEFT_ARM, Limb.RIGHT_LEG, Limb.LEFT_LEG)) {
            boolean arm = limb == Limb.RIGHT_ARM || limb == Limb.LEFT_ARM;
            int side = isLeft(limb) ? 1 : -1;
            Vector3f from = arm ? new Vector3f(side * 5, -10, 0) : new Vector3f(side * 2, 0, 0);
            Vector3f joint = rotation(limb).transform(new Vector3f(0, arm ? 4 : 6, 0)).add(from);
            Matrix3f lower = rotation(limb).rotateX(bend(limb));
            // More around a hand, for what is in it.
            corner(corners, arm ? body : hips(), joint, lower, arm ? new Vector3f(4, 9, 4) : new Vector3f(2, 6, 2));
        }
        Matrix3f whole = new Matrix3f().rotateX(-get(DummyJoint.LEAN) * Mth.DEG_TO_RAD).rotateZ(get(DummyJoint.SIDE) * Mth.DEG_TO_RAD);
        float low = Float.MAX_VALUE;
        float high = -Float.MAX_VALUE;
        for (Vector3f corner : corners) {
            float y = whole.transform(new Vector3f(-corner.x, 12 - corner.y - MIDDLE, corner.z)).y + MIDDLE + get(DummyJoint.HEIGHT);
            low = Math.min(low, y);
            high = Math.max(high, y);
        }
        return new Reach(low * PIXEL, high * PIXEL);
    }

    /** The four corners at the end of a part that turns around a place on the body. */
    private static void corner(List<Vector3f> corners, Matrix3f body, Vector3f around, Matrix3f rotation, Vector3f end) {
        for (int i = 0; i < 4; i++) {
            Vector3f corner = new Vector3f(i % 2 == 0 ? end.x : -end.x, end.y, i < 2 ? end.z : -end.z);
            corners.add(body.transform(rotation.transform(corner).add(around)));
        }
    }

    private static boolean isFlat(int angle) {
        int tilt = Math.abs(angle);
        return tilt > 45 && tilt < 135;
    }

    /** The box you can click on. It always starts on the ground. */
    EntityDimensions box() {
        float height = get(DummyJoint.HEIGHT);
        if (isFlat(get(DummyJoint.LEAN)) || isFlat(get(DummyJoint.SIDE))) return EntityDimensions.scalable(1, Mth.clamp((MIDDLE + height + 5) * PIXEL, 0.5F, 3.2F));
        return EntityDimensions.scalable(0.6F, Mth.clamp(1.8F + height * PIXEL, 0.5F, 3.7F));
    }

    /** Whether it sits, so that it looks right on the lower half of stairs. */
    boolean sits() {
        return Math.abs(get(DummyJoint.LEAN)) < 45 && Math.abs(get(DummyJoint.SIDE)) < 45 && get(DummyJoint.HEIGHT) <= -7
                && get(DummyJoint.RIGHT_LEG_UP) >= 60 && get(DummyJoint.LEFT_LEG_UP) >= 60;
    }
}
