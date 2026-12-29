package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.client.trainingdummy.BendablePart;
import com.dhtdesign.toolleveling.client.trainingdummy.DummyBend;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elbows and knees for the custom pose of a Training Dummy. Every other model only pays for one check.
 * It comes before other mods that draw model parts in their own way, such as Sodium: they don't know about a bend.
 */
@Mixin(value = ModelPart.class, priority = 500)
public abstract class ModelPartMixin implements BendablePart {

    @Shadow
    public boolean visible;
    @Shadow
    public boolean skipDraw;
    @Shadow
    @Final
    private List<ModelPart.Cube> cubes;
    @Shadow
    @Final
    private Map<String, ModelPart> children;

    /** Null = straight. */
    @Unique
    private DummyBend toolleveling$bend;

    @Shadow
    public abstract void translateAndRotate(PoseStack poseStack);

    @Override
    public void toolleveling$bend(float angle, float joint) {
        toolleveling$bend = angle == 0 ? null : new DummyBend(angle, joint, 0);
    }

    @Inject(method = "resetPose", at = @At("HEAD"))
    private void toolleveling$straighten(CallbackInfo info) {
        toolleveling$bend = null;
    }

    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"), cancellable = true)
    private void toolleveling$drawBent(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color, CallbackInfo info) {
        DummyBend bend = toolleveling$bend;
        if (bend == null) return;
        info.cancel();
        if (!visible) return;
        poseStack.pushPose();
        translateAndRotate(poseStack);
        if (!skipDraw) for (ModelPart.Cube cube : cubes) bend.draw(cube, poseStack.last(), buffer, light, overlay, color);
        for (ModelPart child : children.values()) toolleveling$drawChild(child, bend, poseStack, buffer, light, overlay, color);
        poseStack.popPose();
    }

    /** A sleeve bends with its arm. Something that is turned itself stays stiff, on the half that it is attached to. */
    @Unique
    private static void toolleveling$drawChild(ModelPart child, DummyBend bend, PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        ModelPartMixin part = (ModelPartMixin) (Object) child;
        boolean straight = child.xRot == 0 && child.yRot == 0 && child.zRot == 0 && child.xScale == 1 && child.yScale == 1 && child.zScale == 1;
        if (straight) {
            DummyBend before = part.toolleveling$bend;
            part.toolleveling$bend = bend.from(child);
            child.render(poseStack, buffer, light, overlay, color);
            part.toolleveling$bend = before;
            return;
        }
        poseStack.pushPose();
        if (child.y > bend.joint()) bend.turn(poseStack);
        child.render(poseStack, buffer, light, overlay, color);
        poseStack.popPose();
    }
}
