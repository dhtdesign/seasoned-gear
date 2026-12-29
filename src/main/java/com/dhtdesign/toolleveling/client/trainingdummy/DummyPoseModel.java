package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Puts the player that a Training Dummy looks like into its pose. The model with the skin, the ones with armor and the cape all go through apply, so
 * they always fit together. Players in the world don't have a pose in their render state, so nothing changes for them.
 */
public final class DummyPoseModel {

    private static final ContextKey<DummyPose> POSE = new ContextKey<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_pose"));

    /** A block has 16 pixels, and Minecraft draws players a bit smaller. */
    private static final float PIXEL = 0.9375F / 16;
    private static final float HEIGHT = 32 * PIXEL;
    /** From the ground to the middle of a body that lies on it: half of its head. */
    private static final float LYING = 4 * PIXEL;
    private static final float FLYING = 0.75F;
    /** How the wings of an elytra are when a player glides. */
    private static final float WINGS_OPEN = 0.349F;
    private static final float WINGS_SPREAD = -1.4F;

    private DummyPoseModel() {
    }

    static void set(EntityRenderState state, DummyPose pose) {
        if (pose == DummyPose.STANDING) return;
        state.setRenderData(POSE, pose);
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

    /** The hand is already where it should be: only the item turns in it, such as a sword that points up. */
    public static void turnItem(EntityRenderState state, HumanoidArm arm, PoseStack poseStack) {
        DummyPose pose = arm == HumanoidArm.RIGHT ? state.getRenderData(POSE) : null;
        if (pose != null && pose.itemTurn != 0) poseStack.rotateDegrees(Axis.XP, pose.itemTurn);
    }

    /** Lies down, sits down and so on, for the whole body with everything on it. The player looks to the south at 0. */
    static void move(EntityRenderState state, float yaw, PoseStack poseStack) {
        DummyPose pose = state.getRenderData(POSE);
        if (pose == null) return;
        poseStack.rotateDegrees(Axis.YP, 180 - yaw); // from here on, forwards is -z
        poseStack.translate(0, -pose.stance.lower * PIXEL, 0);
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
