package com.dhtdesign.toolleveling.tools.shield;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;

/**
 * Shield perk: a blocked shot flies back at whoever shot it. From then on it is the player's: it does its normal damage and
 * a kill counts as the player's kill. Without a shooter (a dispenser) it flies where the player looks.
 *
 * Works on arrows (also from other mods), tridents of Drowned, blaze and ghast fireballs, wither skulls, shulker bullets and wind charges.
 * Not on tridents thrown by players, so nobody loses theirs, and not on potions and fireworks, which burst on impact.
 *
 * Fireballs, skulls and wind charges explode or disappear when they hit a shield, so we step in just before the hit. The shield still
 * blocks it in the normal way first (Minecraft's applyItemBlocking): angle, durability, XP and Thorns are the same as without this perk.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class Deflection {

    /** Shots that were sent back, by whom and when. */
    private static final Map<Entity, Returned> RETURNED = new WeakHashMap<>();
    /** So long a returned shot can't hit the player who sent it back: it starts right next to them. */
    private static final int SAFE_TICKS = 5;
    /** Minecraft won't change the direction of a wind charge that a player threw less than 5 ticks ago. */
    private static final int NEW_WIND_CHARGE_TICKS = 5;
    private static final double ARROW_GRAVITY = 0.05;

    private record Returned(UUID player, long time) {
    }

    /** Was this shot sent back by a shield? (Then it didn't come from the player's own bow.) */
    public static boolean isReturned(Entity projectile) {
        return RETURNED.containsKey(projectile);
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (!(projectile.level() instanceof ServerLevel level) || !(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded()) return;

        Returned returned = RETURNED.get(projectile);
        if (returned != null && returned.player().equals(player.getUUID()) && level.getGameTime() - returned.time() <= SAFE_TICKS) {
            event.setCanceled(true);
            return;
        }
        if (!ShieldPerk.DEFLECTION.worksForBlocking(player) || player.getAbilities().invulnerable) return;
        Entity shooter = projectile.getOwner();
        if (shooter == player || !canReturn(projectile, shooter)) return;
        if (shooter instanceof Player other && !player.canHarmPlayer(other)) return; // PvP is off

        DamageSource source = source(projectile, shooter);
        if (player.isInvulnerableTo(level, source)) return;
        float damage = source.type().scaling().getScalingFunction()
                .scaleDamage(source, player, damage(level, projectile, player, source), level.getDifficulty());
        ItemStack shield = player.getItemBlockingWith();
        float blocked = player.applyItemBlocking(level, source, damage);
        if (blocked <= 0) return; // from the side or behind, or a piercing arrow

        // What Minecraft does after a block.
        BlocksAttacks blocksAttacks = shield.get(DataComponents.BLOCKS_ATTACKS);
        if (blocksAttacks != null) blocksAttacks.onBlocked(level, player);
        if (shooter instanceof LivingEntity attacker) player.setLastHurtByMob(attacker);
        CriteriaTriggers.ENTITY_HURT_PLAYER.trigger(player, source, damage, damage - blocked, true);
        player.awardStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round(blocked * 10));

        sendBack(level, player, shooter, projectile);
        event.setCanceled(true);
    }

    private static boolean canReturn(Projectile projectile, Entity shooter) {
        if (projectile instanceof ThrownTrident) return shooter != null && !(shooter instanceof Player);
        if (projectile instanceof WindCharge) return projectile.tickCount > NEW_WIND_CHARGE_TICKS;
        if (projectile instanceof ShulkerBullet) return shooter instanceof LivingEntity; // it follows a target, so it needs one
        return projectile instanceof AbstractArrow || projectile instanceof SmallFireball || projectile instanceof LargeFireball
                || projectile instanceof WitherSkull || projectile instanceof AbstractWindCharge;
    }

    private static DamageSource source(Projectile projectile, Entity shooter) {
        DamageSources sources = projectile.damageSources();
        LivingEntity attacker = shooter instanceof LivingEntity living ? living : null;
        return switch (projectile) {
            case ThrownTrident trident -> sources.trident(trident, shooter);
            case AbstractArrow arrow -> sources.arrow(arrow, shooter != null ? shooter : arrow);
            case SmallFireball fireball -> sources.fireball(fireball, shooter);
            case LargeFireball fireball -> sources.fireball(fireball, shooter);
            case WitherSkull skull when attacker != null -> sources.witherSkull(skull, attacker);
            case AbstractWindCharge charge -> sources.windCharge(charge, attacker);
            default -> sources.mobProjectile(projectile, attacker);
        };
    }

    /** The damage of a hit, as in the onHitEntity of each projectile. It decides how much the shield wears and how much XP it gets. */
    private static float damage(ServerLevel level, Projectile projectile, ServerPlayer player, DamageSource source) {
        return switch (projectile) {
            case ThrownTrident trident -> 8;
            case AbstractArrow arrow -> {
                float base = (float) ToolProgression.ARROW_BASE_DAMAGE;
                if (arrow.getWeaponItem() != null) base = EnchantmentHelper.modifyDamage(level, arrow.getWeaponItem(), player, source, base);
                yield Mth.ceil(arrow.getDeltaMovement().length() * base);
            }
            case WitherSkull skull -> 8;
            case LargeFireball fireball -> 6;
            case SmallFireball fireball -> 5;
            case ShulkerBullet bullet -> 4;
            default -> 1; // wind charges
        };
    }

    private static void sendBack(ServerLevel level, ServerPlayer player, Entity shooter, Projectile projectile) {
        Returned returned = new Returned(player.getUUID(), level.getGameTime());
        if (projectile instanceof ShulkerBullet) {
            // It would keep following the player. A new one follows the shulker.
            ShulkerBullet back = new ShulkerBullet(level, player, shooter, null);
            projectile.discard();
            if (level.addFreshEntity(back)) RETURNED.put(back, returned);
            return;
        }

        Vec3 eyes = player.getEyePosition();
        boolean aimed = shooter != null && shooter.isAlive() && shooter.level() == level;
        Vec3 target = aimed ? shooter.getBoundingBox().getCenter() : eyes.add(player.getLookAngle().scale(20));
        // Start in front of the player, unless there is a block.
        Vec3 start = eyes.add(target.subtract(eyes).normalize());
        if (level.clip(new ClipContext(eyes, start, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS) {
            projectile.setPos(start);
        }

        boolean arrow = projectile instanceof AbstractArrow;
        double speed = Math.max(projectile.getDeltaMovement().length(), arrow ? 1.0 : 0.5);
        Vec3 way = target.subtract(projectile.position());
        if (arrow && aimed) {
            // Aim higher, because it falls on the way.
            double ticks = Math.min(40, way.length() / speed);
            way = way.add(0, ARROW_GRAVITY * ticks * ticks / 2, 0);
        }
        Vec3 direction = way;
        // Minecraft's own way to give a shot to somebody else. It leaves arrows of mobs impossible to pick up.
        projectile.deflect((shot, by, random, power) -> shot.shoot(direction.x, direction.y, direction.z, (float) speed, 0),
                player, EntityReference.of(player), true, 1.0);
        RETURNED.put(projectile, returned);
    }
}
