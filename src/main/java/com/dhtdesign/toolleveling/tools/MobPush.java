package com.dhtdesign.toolleveling.tools;

import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Pushes mobs away from a player without hurting them. Used by Shield Bash (shield) and Shockwave (chestplate).
 * It never pushes tamed animals or mobs behind a wall. Knockback resistance counts, and mobs don't get angry from it.
 */
public class MobPush {

    /** Pushes every mob within `range` blocks that `which` accepts. Returns how many. strength: 0.4 is a normal hit, 1.0 is about 5 blocks. */
    public static int push(ServerPlayer player, double range, double strength, Predicate<Mob> which) {
        ServerLevel level = player.level();
        Vec3 center = player.getBoundingBox().getCenter();
        int pushed = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(range))) {
            if (!mob.isAlive() || mob.getBoundingBox().distanceToSqr(center) > range * range) continue;
            if (mob instanceof OwnableEntity pet && pet.getOwnerReference() != null || player.isAlliedTo(mob)) continue;
            if (!which.test(mob) || !player.hasLineOfSight(mob)) continue;
            mob.knockback(strength, player.getX() - mob.getX(), player.getZ() - mob.getZ(), player.damageSources().playerAttack(player), 0);
            pushed++;
        }
        return pushed;
    }
}
