package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import net.minecraft.advancements.triggers.PlayerHurtEntityTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A few advancements only need a hit (Take Aim, A Throwaway Joke, Over-Overkill). Hits on a Training Dummy don't count for them. */
@Mixin(PlayerHurtEntityTrigger.class)
public abstract class PlayerHurtEntityTriggerMixin {

    @Inject(method = "trigger", at = @At("HEAD"), cancellable = true)
    private void toolleveling$notOnDummies(ServerPlayer player, Entity victim, DamageSource source, float dealt, float taken, boolean blocked, CallbackInfo info) {
        if (victim instanceof TrainingDummy) info.cancel();
    }
}
