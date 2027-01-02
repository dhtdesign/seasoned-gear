package com.dhtdesign.toolleveling.upgrade.sniper;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import com.dhtdesign.toolleveling.trainingdummy.DummyReport;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Sniper-only ammunition. The server authorizes one scoped shot, then marks its projectile persistently. */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class SpecialBolts {
    private static final String SPEED = "toolleveling.bolt_launch_speed";
    private static final String EXPLODED = "toolleveling.bolt_exploded";
    private static final String IMMUNE_UNTIL = "toolleveling.shock_immune_until";
    private static final String STUN_UNTIL = "toolleveling.shock_stun_until";
    private static final ThreadLocal<ServerPlayer> SCOPED_SHOT = new ThreadLocal<>();

    public static boolean canLoad(LivingEntity holder, ItemStack weapon) {
        return holder instanceof Player player && !player.isSpectator()
                && weapon == player.getMainHandItem() && Sniper.fits(weapon) && Sniper.isActive(weapon);
    }

    public static boolean hasLoaded(ItemStack weapon) {
        return weapon.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
                .itemCopies().anyMatch(SpecialBoltItem::isBolt);
    }

    public static void scopedShot(ServerPlayer player, Runnable shoot) {
        SCOPED_SHOT.set(player);
        try { shoot.run(); }
        finally { SCOPED_SHOT.remove(); }
    }

    public static boolean authorized(LivingEntity shooter, ItemStack weapon) {
        return shooter == SCOPED_SHOT.get() && canLoad(shooter, weapon);
    }

    public static void warn(Player player) {
        player.sendOverlayMessage(Component.translatable("toolleveling.sniper.bolt_scope_required")
                .withStyle(ChatFormatting.RED));
    }

    /** NeoForge's crossbow shooting hook runs before it clears charged projectiles. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRelease(ArrowLooseEvent event) {
        if (hasLoaded(event.getBow()) && !authorized(event.getEntity(), event.getBow())) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer player) warn(player);
        }
    }

    /** Run after the Sniper Card has aimed the arrow. The speed is saved even if the world is closed mid-flight. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof AbstractArrow arrow)
                || !SpecialBoltItem.isBolt(arrow.getPickupItemStackOrigin())) return;
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (arrow.getPersistentData().contains(SPEED)) return;
        if (!(arrow.getOwner() instanceof ServerPlayer player) || SCOPED_SHOT.get() != player
                || arrow.getWeaponItem() == null || !Sniper.isActive(arrow.getWeaponItem())) {
            event.setCanceled(true); // bows, dispensers and unauthorized shots cannot use special bolts
            return;
        }
        arrow.getPersistentData().putDouble(SPEED, arrow.getDeltaMovement().length());
    }

    private static SpecialBoltItem.Kind activeKind(AbstractArrow arrow) {
        return arrow.getPersistentData().contains(SPEED) ? SpecialBoltItem.kind(arrow.getPickupItemStackOrigin()) : null;
    }

    /** Vanilla uses impact speed in its damage formula. Substitute only that number, not actual flight physics. */
    public static double damageSpeed(AbstractArrow arrow, double actualSpeed) {
        if (activeKind(arrow) == null) return actualSpeed;
        double launch = arrow.getPersistentData().getDoubleOr(SPEED, actualSpeed);
        return Double.isFinite(launch) && launch > 0 ? launch : actualSpeed;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        // Ground movement is stopped by Slowness VII. Cancel actual direct melee attacks during the stun.
        if (source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker
                && attacker.getPersistentData().getLongOr(STUN_UNTIL, 0) > attacker.level().getGameTime()
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                    || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO) || source.is(DamageTypes.SPEAR))) {
            event.setCanceled(true);
            return;
        }
        if (!source.is(DamageTypes.ARROW) || !(source.getDirectEntity() instanceof AbstractArrow arrow)) return;
        if (event.getEntity() instanceof TrainingDummy dummy && !dummy.settings().enabled(DummySettings.AMMO)) return;
        SpecialBoltItem.Kind kind = activeKind(arrow);
        if (kind == SpecialBoltItem.Kind.ARMOR_PIERCING) {
            float kept = (float) (1 - ToolConfig.SNIPER_BOLT_ARMOR_IGNORE.get());
            event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> {
                float damage = container.getNewDamage(); // before armor
                TrainingDummy.bonus(event.getEntity(), DummyReport.Bonus.ARMOR_PIERCING, (damage - reduction * kept) / (damage - reduction));
                return reduction * kept;
            });
        } else if (kind == SpecialBoltItem.Kind.HOLLOW_POINT && event.getEntity().getArmorValue() == 0) {
            float bonus = 1f + ToolConfig.SNIPER_BOLT_HOLLOW_BONUS.get().floatValue();
            event.setAmount(event.getAmount() * bonus);
            TrainingDummy.bonus(event.getEntity(), DummyReport.Bonus.HOLLOW_POINT, bonus);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !event.getSource().is(DamageTypes.ARROW)
                || !(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)) return;
        LivingEntity target = event.getEntity();
        SpecialBoltItem.Kind kind = activeKind(arrow);
        if (target instanceof TrainingDummy dummy && (!dummy.settings().enabled(DummySettings.AMMO)
                || !dummy.settings().enabled(kind == SpecialBoltItem.Kind.INCENDIARY ? DummySettings.FIRE : DummySettings.STATUS))) return;
        if (kind == SpecialBoltItem.Kind.INCENDIARY) {
            target.igniteForSeconds(ToolConfig.SNIPER_BOLT_FIRE_SECONDS.get().floatValue());
        } else if (kind == SpecialBoltItem.Kind.CRYOGENIC) {
            int duration = ToolConfig.SNIPER_BOLT_CRYO_SECONDS.get() * 20;
            if (duration <= 0) return;
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, 2));
            if (target.canFreeze()) target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze()));
        } else if (kind == SpecialBoltItem.Kind.SHOCK) {
            int duration = ToolConfig.SNIPER_BOLT_SHOCK_SECONDS.get() * 20;
            if (duration <= 0) return;
            long now = target.level().getGameTime();
            var data = target.getPersistentData();
            if (now < data.getLongOr(STUN_UNTIL, 0) || now < data.getLongOr(IMMUNE_UNTIL, 0)) return;
            data.putLong(STUN_UNTIL, now + duration);
            data.putLong(IMMUNE_UNTIL, now + duration + 20L * ToolConfig.SHOCK_IMMUNITY.get());
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, 6));
        }
    }

    /** One area effect on the first vanilla impact. It cannot repeat with Piercing or after reloading the world. */
    public static void impact(AbstractArrow arrow, Vec3 point, Entity directTarget) {
        if (!(arrow.level() instanceof ServerLevel level) || arrow.getPersistentData().contains(EXPLODED)) return;
        SpecialBoltItem.Kind kind = activeKind(arrow);
        if (kind != SpecialBoltItem.Kind.EXPLOSIVE && kind != SpecialBoltItem.Kind.HIGH_EXPLOSIVE
                && kind != SpecialBoltItem.Kind.FRAGMENTATION) return;
        arrow.getPersistentData().putBoolean(EXPLODED, true);
        if (kind == SpecialBoltItem.Kind.FRAGMENTATION) {
            fragment(level, arrow, point, directTarget);
        } else {
            float power = (kind == SpecialBoltItem.Kind.HIGH_EXPLOSIVE
                    ? ToolConfig.SNIPER_BOLT_HIGH_EXPLOSION_POWER : ToolConfig.SNIPER_BOLT_EXPLOSION_POWER).get().floatValue();
            if (power > 0) level.explode(arrow, point.x, point.y, point.z, power, false, Level.ExplosionInteraction.NONE);
        }
        arrow.discard();
    }

    /** The Fragmentation splash that is being dealt right now, or null. */
    private static DamageSource splash;

    /** The blast or splash around a special bolt, not its direct hit. The crossbow's damage perk doesn't raise it. */
    public static boolean isAreaDamage(DamageSource source) {
        return source == splash || source.is(DamageTypeTags.IS_EXPLOSION) && source.getDirectEntity() instanceof AbstractArrow arrow
                && SpecialBoltItem.isBolt(arrow.getPickupItemStackOrigin());
    }

    /** Fixed-radius secondary damage, not a second explosion. The direct hit, owner, allies and blocked PvP are excluded. */
    private static void fragment(ServerLevel level, AbstractArrow arrow, Vec3 point, Entity directTarget) {
        double radius = ToolConfig.SNIPER_BOLT_FRAGMENT_RADIUS.get();
        float damage = ToolConfig.SNIPER_BOLT_FRAGMENT_DAMAGE.get().floatValue();
        if (radius <= 0 || damage <= 0) return;
        Entity owner = arrow.getOwner();
        var source = arrow.damageSources().arrow(arrow, owner == null ? arrow : owner);
        level.sendParticles(ParticleTypes.CRIT, point.x, point.y, point.z, 20, 0.35, 0.35, 0.35, 0.12);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(radius))) {
            if (!target.isAlive() || target.isSpectator() || target == owner || target == directTarget
                    || target.getBoundingBox().getCenter().distanceToSqr(point) > radius * radius) continue;
            if (owner != null && owner.isAlliedTo(target)) continue;
            if (owner instanceof Player player && target instanceof Player other && !player.canHarmPlayer(other)) continue;
            if (level.clip(new ClipContext(point, target.getEyePosition(), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, arrow)).getType() != HitResult.Type.MISS) continue;
            if (target instanceof TrainingDummy dummy && !dummy.settings().enabled(DummySettings.AMMO)) continue;
            splash = source;
            try { target.hurtServer(level, source, damage); }
            finally { splash = null; }
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        SpecialBoltItem.Kind kind = SpecialBoltItem.kind(event.getItemStack());
        if (kind == null) return;
        event.getToolTip().add(Component.translatable("item.toolleveling.special_bolt.requires").withStyle(ChatFormatting.GOLD));
        event.getToolTip().add(Component.translatable("item.toolleveling.special_bolt.no_falloff").withStyle(ChatFormatting.GRAY));
        if (kind != SpecialBoltItem.Kind.SNIPER) event.getToolTip().add(kind.effect().copy().withStyle(ChatFormatting.GRAY));
        if (kind == SpecialBoltItem.Kind.SHOCK && ToolConfig.isLoaded()) {
            event.getToolTip().add(Component.translatable("toolleveling.shock_timing",
                    ToolConfig.SNIPER_BOLT_SHOCK_SECONDS.get(), ToolConfig.SHOCK_IMMUNITY.get()).withStyle(ChatFormatting.GRAY));
        }
        event.getToolTip().add(Component.translatable("item.toolleveling.special_bolt.consumed").withStyle(ChatFormatting.DARK_GRAY));
    }
}
