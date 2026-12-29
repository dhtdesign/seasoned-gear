package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.client.trainingdummy.DummyPoseModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The poses of a Training Dummy that is a player. Minecraft sets every arm and leg itself just before this. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void toolleveling$pose(HumanoidRenderState state, CallbackInfo info) {
        DummyPoseModel.apply((HumanoidModel<?>) (Object) this, state);
    }
}
