package com.dhtdesign.toolleveling.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    /** The damage of the last hit. For half a second after it, Minecraft only lets stronger damage through. See WeaponOils.hurtByBleeding. */
    @Accessor("lastHurt")
    float toolleveling$getLastHurt();

    @Accessor("lastHurt")
    void toolleveling$setLastHurt(float damage);

    /** Ticks since the last attack: the attack cooldown. See SwordPerkEvents.recharge. */
    @Accessor("attackStrengthTicker")
    void toolleveling$setAttackCooldown(int ticks);
}
