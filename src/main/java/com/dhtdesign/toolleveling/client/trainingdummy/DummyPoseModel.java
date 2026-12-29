package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyJoint;
import com.dhtdesign.toolleveling.trainingdummy.DummyJoint.Limb;
import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyShape;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3f;
import org.joml.Vector3f;

/**
 * Puts the player that a Training Dummy looks like into its pose. The model with the skin, the ones with armor and the cape all go through apply, so
 * they always fit together. Players in the world don't have a pose in their render state, so nothing changes for them.
 */
public final class DummyPoseModel {

    private static final ContextKey<DummyPose> POSE = new ContextKey<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_pose"));

    /** The numbers of a custom pose. */
    private static final ContextKey<DummyShape> SHAPE = new ContextKey<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_shape"));

    private static final float PIXEL = DummyShape.PIXEL;
    private static final float HEIGHT = 32 * PIXEL;
    /** From the ground to the middle of a body that lies on it: half of its head. */
    private static final float LYING = 4 * PIXEL;
    private static final float FLYING = 0.75F;
    /** How the wings of an elytra are when a player glides. */
    private static final float WINGS_OPEN = 0.349F;
    private static final float WINGS_SPREAD = -1.4F;

    /** In the model, from the top of the body: the hips, and the elbow and the knee from the top of the arm and the leg. */
    private static final float HIPS = 12;
    private static final float ELBOW = 4;
    private static final float KNEE = 6;

    private DummyPoseModel() {
    }

    static void set(EntityRenderState state, DummyPose pose, DummyShape shape) {
        if (pose == DummyPose.STANDING) return;
        state.setRenderData(POSE, pose);
        if (pose == DummyPose.CUSTOM) state.setRenderData(SHAPE, shape);
        if (pose != DummyPose.ELYTRA || !(state instanceof HumanoidRenderState humanoid)) return;
        humanoid.elytraRotX = WINGS_OPEN;
        humanoid.elytraRotY = 0;
        humanoid.elytraRotZ = WINGS_SPREAD;
    }

    /** Anything but Standing. */
    static boolean hasPose(EntityRenderState state) {
        return state.getRenderData(POSE) != null;
    }

    /** After Minecraft has put every part where it belongs. */
    public static void apply(HumanoidModel<?> model, HumanoidRenderState state) {
        DummyPose pose = state.getRenderData(POSE);
        if (pose == null) return;
        DummyShape shape = state.getRenderData(SHAPE);
        if (shape != null) {
            apply(model, shape);
            return;
        }
        turn(model.head, pose.head);
        turn(model.body, pose.body);
        turn(model.rightArm, pose.rightArm);
        turn(model.leftArm, pose.leftArm);
        turn(model.rightLeg, pose.rightLeg);
        turn(model.leftLeg, pose.leftLeg);
    }

    private static void turn(ModelPart part, DummyPose.Part to) {
        part.setRotation(to.xRot() * Mth.DEG_TO_RAD, to.yRot() * Mth.DEG_TO_RAD, to.zRot() * Mth.DEG_TO_RAD);
        part.x += to.x();
        part.y += to.y();
        part.z += to.z();
    }

    /** The head and the arms are attached to the body, so they come along when it leans. The legs only turn with it. */
    private static void apply(HumanoidModel<?> model, DummyShape shape) {
        Matrix3f body = shape.rotation(Limb.BODY);
        turn(model.body, body, new Matrix3f());
        turn(model.head, body, shape.rotation(Limb.HEAD));
        turn(model.rightArm, body, shape.rotation(Limb.RIGHT_ARM));
        turn(model.leftArm, body, shape.rotation(Limb.LEFT_ARM));
        turn(model.rightLeg, shape.hips(), shape.rotation(Limb.RIGHT_LEG));
        turn(model.leftLeg, shape.hips(), shape.rotation(Limb.LEFT_LEG));
        bend(model.rightArm, shape.bend(Limb.RIGHT_ARM), ELBOW);
        bend(model.leftArm, shape.bend(Limb.LEFT_ARM), ELBOW);
        bend(model.rightLeg, shape.bend(Limb.RIGHT_LEG), KNEE);
        bend(model.leftLeg, shape.bend(Limb.LEFT_LEG), KNEE);
    }

    /** Moves the part around the hips, together with the body, and then turns it by itself. */
    private static void turn(ModelPart part, Matrix3f body, Matrix3f own) {
        Vector3f place = body.transform(new Vector3f(part.x, part.y - HIPS, part.z));
        part.setPos(place.x, place.y + HIPS, place.z);
        setRotation(part, new Matrix3f(body).mul(own));
    }

    private static void setRotation(ModelPart part, Matrix3f rotation) {
        Vector3f angles = DummyShape.angles(rotation);
        part.setRotation(angles.x, angles.y, angles.z);
    }

    private static void bend(ModelPart part, float angle, float joint) {
        ((BendablePart) (Object) part).toolleveling$bend(angle, joint);
    }

    /** The hand is below the elbow. */
    public static void bendHand(EntityRenderState state, HumanoidArm arm, PoseStack poseStack) {
        DummyShape shape = state.getRenderData(SHAPE);
        if (shape == null) return;
        float angle = shape.bend(arm == HumanoidArm.RIGHT ? Limb.RIGHT_ARM : Limb.LEFT_ARM);
        if (angle != 0) new DummyBend(angle, ELBOW, 0).turn(poseStack);
    }

    /** The hand is already where it should be: only the item turns in it, such as a sword that points up. */
    public static void turnItem(EntityRenderState state, HumanoidArm arm, PoseStack poseStack) {
        DummyPose pose = state.getRenderData(POSE);
        if (pose == null) return;
        DummyShape shape = state.getRenderData(SHAPE);
        boolean right = arm == HumanoidArm.RIGHT;
        if (shape == null) {
            if (right && pose.itemTurn != 0) poseStack.rotateDegrees(Axis.XP, pose.itemTurn);
            return;
        }
        int mirror = right ? 1 : -1;
        poseStack.rotateDegrees(Axis.XP, shape.get(right ? DummyJoint.RIGHT_ITEM : DummyJoint.LEFT_ITEM));
        poseStack.rotateDegrees(Axis.YP, mirror * shape.get(right ? DummyJoint.RIGHT_ITEM_TURN : DummyJoint.LEFT_ITEM_TURN));
        poseStack.rotateDegrees(Axis.ZP, -mirror * shape.get(right ? DummyJoint.RIGHT_ITEM_SIDE : DummyJoint.LEFT_ITEM_SIDE));
    }

    /** Lies down, sits down and so on, for the whole body with everything on it. The player looks to the south at 0. */
    static void move(EntityRenderState state, float yaw, PoseStack poseStack) {
        DummyPose pose = state.getRenderData(POSE);
        if (pose == null) return;
        poseStack.rotateDegrees(Axis.YP, 180 - yaw); // from here on, forwards is -z
        DummyShape shape = state.getRenderData(SHAPE);
        if (shape != null) {
            poseStack.translate(-shape.get(DummyJoint.ACROSS) * DummyShape.STEP, (DummyShape.MIDDLE + shape.get(DummyJoint.HEIGHT)) * PIXEL, -shape.get(DummyJoint.FRONT) * DummyShape.STEP);
            poseStack.rotateDegrees(Axis.YP, -shape.get(DummyJoint.TURN)); // to the same side as the head
            poseStack.rotateDegrees(Axis.XP, -shape.get(DummyJoint.LEAN));
            poseStack.rotateDegrees(Axis.ZP, shape.get(DummyJoint.SIDE));
            poseStack.translate(0, -DummyShape.MIDDLE * PIXEL, 0);
        } else if (!(state instanceof LivingEntityRenderState living && living.isUpsideDown)) { // on its head, the legs don't matter
            poseStack.translate(0, -pose.stance.lower * PIXEL, 0);
        }
        switch (pose.stance) {
            case LIE -> lie(poseStack, LYING, 90);
            case PRONE -> lie(poseStack, LYING, -84);
            case FLY -> lie(poseStack, FLYING, -72);
            case FLIPPED -> {
                poseStack.translate(0, HEIGHT, 0);
                poseStack.rotateDegrees(Axis.ZP, 180);
            }
            default -> { }
        }
        poseStack.rotateDegrees(Axis.YP, yaw - 180);
    }

    /** Turns around the middle of the body. */
    private static void lie(PoseStack poseStack, float up, float angle) {
        poseStack.translate(0, up, 0);
        poseStack.rotateDegrees(Axis.XP, angle);
        poseStack.translate(0, -HEIGHT / 2, 0);
    }
}
