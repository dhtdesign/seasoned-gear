package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hits on a Training Dummy don't count in the "Damage Dealt" statistic. */
@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "damageStatsAndHearts", at = @At("HEAD"), cancellable = true)
    private void toolleveling$notOnDummies(Entity entity, float oldHealth, CallbackInfo info) {
        if (entity instanceof TrainingDummy) info.cancel();
    }
}
