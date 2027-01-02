package com.dhtdesign.toolleveling.tools.bow;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.bow.HunterMarkPayload;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.sword.SwordPerkEvents;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What the special bow perks do (levels, switches and texts are in BowPerk; XP, draw speed and damage of all bows in BowEvents).
 *
 * - Steady Aim: fully drawn arrows leave the bow closer to the crosshair.
 * - Longshot: fully drawn arrows do more damage the further they flew.
 * - Hunter's Mark: fully drawn hits outline hostile mobs, on the archer's screen only (client/bow/HunterMarkOutline).
 * - Quick Nock: killing a hostile mob makes the next draw shorter.
 * - Ricochet: fully drawn hits on hostile mobs can bounce to others nearby (RicochetArrow).
 *
 * An arrow carries a copy of its bow, so what counts is the bow's level and switches at the moment of the shot.
 * Minecraft marks arrows from a fully drawn bow as critical: that is how we know them.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class BowPerkEvents {

    // ---------------- The shot: Steady Aim, where it started, and using up Quick Nock ----------------

    /** Further from the crosshair than Minecraft's random spread can be: this arrow was shot at an angle on purpose (Multishot). */
    private static final double MOST_SPREAD = 0.04;

    /** Where each fully drawn arrow was shot from. */
    private static final Map<Entity, Vec3> SHOT_FROM = new WeakHashMap<>();

    @SubscribeEvent
    public static void onArrowSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk() || event.getEntity() instanceof RicochetArrow) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof ServerPlayer player)) return;
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || !ToolProgression.isNormalBow(weapon)) return;
        stopQuickNock(player); // it was for this shot
        if (!arrow.isCritArrow()) return;
        SHOT_FROM.put(arrow, arrow.position());
        steady(arrow, player, BowPerk.STEADY_AIM.valueFor(weapon));
    }

    /** Turns the arrow part of the way back to the crosshair. Its speed stays the same. */
    private static void steady(AbstractArrow arrow, ServerPlayer player, double reduction) {
        if (reduction <= 0) return;
        // Minecraft adds the player's own movement to the arrow after the random spread.
        Vec3 push = player.getKnownMovement();
        if (player.onGround()) push = new Vec3(push.x, 0, push.z);
        Vec3 flight = arrow.getDeltaMovement().subtract(push);
        double speed = flight.length();
        if (speed < 0.01) return;
        Vec3 look = player.getLookAngle();
        Vec3 spread = flight.scale(1 / speed).subtract(look);
        if (spread.length() > MOST_SPREAD) return;

        arrow.setDeltaMovement(look.add(spread.scale(1 - reduction)).normalize().scale(speed).add(push));
        Vec3 movement = arrow.getDeltaMovement();
        arrow.setYRot((float) (Mth.atan2(movement.x, movement.z) * 180 / Math.PI));
        arrow.setXRot((float) (Mth.atan2(movement.y, movement.horizontalDistance()) * 180 / Math.PI));
        arrow.yRotO = arrow.getYRot();
        arrow.xRotO = arrow.getXRot();
    }

    // ---------------- Longshot ----------------

    /** Extra share of the arrow's own damage for this hit, 0.30 = +30%. Used by BowEvents.onArrowHit. */
    static double longshotBonus(Entity direct, LivingEntity target) {
        Vec3 from = SHOT_FROM.get(direct);
        if (from == null || !(direct instanceof AbstractArrow arrow) || !arrow.isCritArrow() || TrainingDummy.ignoresPerks(target)) return 0;
        ItemStack weapon = arrow.getWeaponItem();
        double most = weapon == null ? 0 : BowPerk.LONGSHOT.valueFor(weapon);
        if (most <= 0) return 0;
        double start = ToolConfig.LONGSHOT_MIN_DISTANCE.get();
        double full = Math.max(start + 0.01, ToolConfig.LONGSHOT_MAX_DISTANCE.get());
        double distance = from.distanceTo(target.getBoundingBox().getCenter());
        return most * Mth.clamp((distance - start) / (full - start), 0, 1);
    }

    // ---------------- Hits: Hunter's Mark and Ricochet ----------------

    /** A bounce does its own fixed damage, before armor. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBounceHits(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof RicochetArrow bounce)) return;
        event.setAmount(bounce.damage());
        TrainingDummy.perkHit(event.getEntity());
    }

    /** An arrow did damage. */
    @SubscribeEvent
    public static void onHit(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level) || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)) return;

        if (arrow instanceof RicochetArrow bounce) {
            ItemStack bow = BowEvents.bowOf(player, bounce);
            if (bow.isEmpty()) return;
            if (!TrainingDummy.keepsDurability(target)) payForBounce(player, bow);
            bounceOn(level, player, bow, bounce, target, bounce.shotWith(), bounce.bounce() + 1, bounce.baseHit(), bounce.alreadyHit());
            return;
        }

        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || !arrow.isCritArrow() || !SwordPerkEvents.isHostile(target) || TrainingDummy.ignoresPerks(target)) return;

        double seconds = BowPerk.HUNTERS_MARK.valueFor(weapon);
        if (seconds > 0 && target.isAlive()) {
            PacketDistributor.sendToPlayer(player, new HunterMarkPayload(target.getId(), (int) Math.round(seconds * 20)));
        }

        if (player.getRandom().nextDouble() < BowPerk.RICOCHET.valueFor(weapon)) {
            ItemStack bow = BowEvents.bowOf(player, arrow);
            if (bow.isEmpty()) return;
            // The arrow's own damage with the bow's level bonus. Without Power, the critical bonus and Longshot.
            double baseHit = Mth.ceil(arrow.getDeltaMovement().length() * ToolProgression.ARROW_BASE_DAMAGE)
                    * ToolProgression.arrowDamageMultiplier(weapon);
            Set<Integer> alreadyHit = new HashSet<>();
            alreadyHit.add(target.getId());
            bounceOn(level, player, bow, arrow, target, weapon, 1, baseHit, alreadyHit);
        }
    }

    // ---------------- Ricochet ----------------

    /** Shoots the next bounce from the mob that was just hit, if there is another mob to go to. */
    private static void bounceOn(ServerLevel level, ServerPlayer player, ItemStack bow, AbstractArrow arrow, LivingEntity from,
                                 ItemStack shotWith, int bounce, double baseHit, Set<Integer> alreadyHit) {
        List<?> shares = ToolConfig.RICOCHET_DAMAGE.get();
        if (bounce > shares.size() || !canPayForBounce(player, bow)) return;
        float damage = (float) (baseHit * ((Number) shares.get(bounce - 1)).doubleValue());
        LivingEntity target = nextTarget(level, player, arrow, from, alreadyHit);
        if (target == null || damage <= 0) return;

        alreadyHit.add(target.getId());
        RicochetArrow next = new RicochetArrow(level, player, startOf(from, target), target, shotWith, bounce, baseHit, damage, alreadyHit);
        BowEvents.rememberBow(next, bow); // XP for a kill goes to this bow
        level.addFreshEntity(next);
        level.playSound(null, next.getX(), next.getY(), next.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.5f, 1.8f);
    }

    /** The nearest hostile mob around `from` that this shot hasn't hit and that no block is in front of, or null. */
    private static LivingEntity nextTarget(ServerLevel level, ServerPlayer player, AbstractArrow arrow, LivingEntity from, Set<Integer> alreadyHit) {
        double radius = ToolConfig.RICOCHET_RADIUS.get();
        Vec3 start = from.getBoundingBox().getCenter();
        LivingEntity nearest = null;
        double nearestDistance = radius * radius;
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(radius))) {
            double distance = from.distanceToSqr(mob);
            if (distance > nearestDistance || mob == from || alreadyHit.contains(mob.getId()) || !isBounceTarget(player, arrow, mob)) continue;
            // The slow check last.
            if (level.clip(new ClipContext(start, mob.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, from))
                    .getType() != HitResult.Type.MISS) continue;
            nearest = mob;
            nearestDistance = distance;
        }
        return nearest;
    }

    private static boolean isBounceTarget(ServerPlayer player, AbstractArrow arrow, LivingEntity mob) {
        return SwordPerkEvents.isHostile(mob) && !TrainingDummy.ignoresPerks(mob) && !(mob instanceof Player) && mob.canBeHitByProjectile() && !mob.isInvulnerable()
                && !player.isAlliedTo(mob) && !(mob instanceof OwnableEntity pet && pet.getOwnerReference() != null)
                && !(mob instanceof NeutralMob neutral && !neutral.isAngry()) // don't start a fight with calm zombified piglins
                && mob.getType() != EntityTypes.ENDERMAN // arrows never hit them, they teleport away
                && mob.deflection(arrow) == ProjectileDeflection.NONE;
    }

    /** Just outside the mob that was hit, on the side of the next one. Inside it, players would see the arrow get stuck. */
    private static Vec3 startOf(LivingEntity from, LivingEntity target) {
        AABB box = from.getBoundingBox();
        Vec3 center = box.getCenter();
        Vec3 goal = target.getBoundingBox().getCenter();
        Vec3 edge = box.inflate(0.4).clip(goal, center).orElse(null);
        return edge != null ? edge : center.lerp(goal, 0.5); // no edge: the two stand inside each other
    }

    private static boolean canPayForBounce(ServerPlayer player, ItemStack bow) {
        return player.hasInfiniteMaterials() || !bow.isDamageableItem()
                || ToolProgression.usesLeft(bow) - ToolConfig.RICOCHET_DURABILITY.get() >= ToolProgression.brokenAt();
    }

    /** Unbreaking counts. Never wears the bow past the broken point. */
    private static void payForBounce(ServerPlayer player, ItemStack bow) {
        int cost = ToolConfig.RICOCHET_DURABILITY.get();
        if (cost <= 0 || player.hasInfiniteMaterials() || !bow.isDamageableItem() || !canPayForBounce(player, bow)) return;
        int before = ToolProgression.usesLeft(bow);
        bow.hurtAndBreak(cost, player.level(), player, item -> { });
        int after = ToolProgression.usesLeft(bow);
        if (after < before) ToolProgression.warnDurability(player, bow, before, after);
    }

    // ---------------- Quick Nock ----------------

    /** Who has a faster next shot, with which bow and until when. The player's own game only knows that it's active (ModAttachments.QUICK_NOCK_READY). */
    private static final Map<UUID, Nock> NOCKS = new HashMap<>();

    private record Nock(ItemStack bow, long endTime, boolean fromDummy) {
    }

    /** Also for kills by a bounce. The bow must still be in a hand. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onKill(LivingDeathEvent event) {
        onDefeat(event.getSource(), event.getEntity());
    }

    /** Something died, or a Training Dummy went down (that one has no death event). */
    public static void onDefeat(DamageSource source, LivingEntity defeated) {
        if (!(source.getEntity() instanceof ServerPlayer player) || !SwordPerkEvents.isHostile(defeated)) return;
        ItemStack bow = BowEvents.bowOf(player, source.getDirectEntity());
        if (!BowPerk.QUICK_NOCK.isOn(bow) || !isInHand(player, bow)) return;
        NOCKS.put(player.getUUID(), new Nock(bow, player.level().getGameTime() + Math.round(ToolConfig.QUICK_NOCK_SECONDS.get() * 20),
                defeated instanceof TrainingDummy));
        player.setData(ModAttachments.QUICK_NOCK_READY, true);
    }

    /** The player hits something that is not a Training Dummy: a faster draw from a dummy ends. */
    public static void endDummyBonus(ServerPlayer player) {
        Nock nock = NOCKS.get(player.getUUID());
        if (nock != null && nock.fromDummy()) stopQuickNock(player);
    }

    private static boolean isInHand(Player player, ItemStack bow) {
        return player.getMainHandItem() == bow || player.getOffhandItem() == bow;
    }

    private static void stopQuickNock(ServerPlayer player) {
        if (NOCKS.remove(player.getUUID()) != null) player.setData(ModAttachments.QUICK_NOCK_READY, false);
    }

    /** Ends when the bow leaves the hands, the perk is switched off or the time is up. A draw that already started keeps it. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Nock nock = NOCKS.get(player.getUUID());
        if (nock == null) return;
        boolean drawing = player.isUsingItem() && player.getUseItem() == nock.bow();
        if (!isInHand(player, nock.bow()) || !BowPerk.QUICK_NOCK.isOn(nock.bow())
                || (player.level().getGameTime() >= nock.endTime() && !drawing)) stopQuickNock(player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        NOCKS.remove(event.getEntity().getUUID());
    }

    /**
     * How fast this bow draws right now, on the server and in the player's own game. multiplier = its speed from the level perks.
     * Quick Nock never makes a whole draw shorter than quickNockMinDrawTicks.
     */
    static double quickNockSpeed(LivingEntity shooter, ItemStack bow, double multiplier) {
        if (!(shooter instanceof Player player) || !Boolean.TRUE.equals(player.getExistingDataOrNull(ModAttachments.QUICK_NOCK_READY))
                || !BowPerk.QUICK_NOCK.isOn(bow)) return multiplier;
        double faster = multiplier / (1 - Math.min(0.9, BowPerk.QUICK_NOCK.valueFor(bow)));
        double most = (double) BowItem.MAX_DRAW_DURATION / ToolConfig.QUICK_NOCK_MIN_DRAW_TICKS.get();
        return Math.max(multiplier, Math.min(faster, most));
    }
}
