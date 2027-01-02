package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.armor.leggings.Leggings;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

/** Reduce the actual vanilla exhaustion charges instead of issuing negative refunds from statistics. */
@Mixin(ServerPlayer.class)
public abstract class SprintExhaustionMixin {

    /** Only the sprint branch, between the sprint and crouch statistics. Swimming and walking remain unchanged. */
    @ModifyArg(method = "checkMovementStatistics",
            slice = @Slice(
                    from = @At(value = "FIELD", target = "Lnet/minecraft/stats/Stats;SPRINT_ONE_CM:Lnet/minecraft/resources/Identifier;"),
                    to = @At(value = "FIELD", target = "Lnet/minecraft/stats/Stats;CROUCH_ONE_CM:Lnet/minecraft/resources/Identifier;")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V"),
            index = 0, require = 1, allow = 1)
    private float toolleveling$sprintExhaustion(float charged) {
        return Leggings.sprintExhaustion((ServerPlayer) (Object) this, charged);
    }

    /** Vanilla's first exhaustion call in jumpFromGround is the sprint-jump branch; the second is a normal jump. */
    @ModifyArg(method = "jumpFromGround",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 0),
            index = 0, require = 1, allow = 1)
    private float toolleveling$sprintJumpExhaustion(float charged) {
        return Leggings.sprintExhaustion((ServerPlayer) (Object) this, charged);
    }
}
