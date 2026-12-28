package com.dhtdesign.toolleveling.tools.sword;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.sword.SwordRechargePayload;
import com.dhtdesign.toolleveling.tools.RandomCriticals;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What the four unlockable sword perks do (levels, switches and texts are in SwordPerk; XP, damage bonus and Lifesteal in SwordEvents).
 *
 * - Wide Sweep: a sweeping attack also hits mobs that stand a bit further away than Minecraft's own sweep reaches.
 * - Executioner: more damage against enemies that are low on health.
 * - Battle Frenzy: kills make you attack faster for a while. Putting the sword away ends it.
 * - Finishing Blow: a kill with a fully charged attack recharges the sword at once.
 */
@EventBusSubscriber(modid = "toolleveling")
public class SwordPerkEvents {

    private static final Identifier FRENZY_ID = Identifier.fromNamespaceAndPath("toolleveling", "battle_frenzy");
    /** Minecraft calls an attack fully charged (strong hit, sweep, critical) above this share of the cooldown. */
    private static final float FULL_CHARGE = 0.9F;
    /** More ticks than any weapon needs to recharge. */
    private static final int RECHARGED = 1000;

    /** Wide Sweep: mobs to hit at the end of this tick, once we know that the main hit worked. */
    private static final Map<UUID, Sweep> SWEEPS = new HashMap<>();
    /** Battle Frenzy: who has it. */
    private static final Map<UUID, Frenzy> FRENZIES = new HashMap<>();
    /** Finishing Blow: ticks left in which we (again) recharge the player's sword. */
    private static final Map<UUID, Integer> RECHARGES = new HashMap<>();
    /** Whose Battle Frenzy comes from a defeated Training Dummy. */
    private static final Set<UUID> DUMMY_FRENZIES = new HashSet<>();
    /** Whose sword was recharged by a defeated Training Dummy, and the time of that attack. */
    private static final Map<UUID, Long> DUMMY_RECHARGES = new HashMap<>();

    /** True while Wide Sweep deals its own hits: those always come from a fully charged attack. */
    private static boolean wideHits = false;

    private record Sweep(ItemStack sword, int tick, List<LivingEntity> targets, float damage, float charge) {
    }

    private record Frenzy(ServerPlayer player, ItemStack sword, int stacks, long endTime) {
    }

    // ---------------- Wide Sweep ----------------

    /**
     * Fires just before the main hit of every attack. Minecraft sweeps mobs that are within 1 block of the target AND within
     * the player's own reach. We make both longer, and remember the mobs that only our bigger area catches.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onSweep(SweepAttackEvent event) {
        if (!event.isSweeping() || !(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack sword = player.getMainHandItem();
        if (!SwordPerk.WIDE_SWEEP.isOn(sword)) return;
        double extra = SwordPerk.extraSweep(ToolProgression.getLevel(sword));
        if (extra <= 0) return;

        Entity target = event.getTarget();
        Entity whole = target instanceof PartEntity<?> part ? part.getParent() : target; // the Ender Dragon has many parts
        AABB normalArea = sword.getSweepHitBox(player, target);
        double normalReach = Mth.square(player.entityInteractionRange());
        double longReach = Mth.square(player.entityInteractionRange() + extra);

        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, normalArea.inflate(extra, 0, extra), mob ->
                mob != player && mob != whole && mob.isAlive()
                        && !TrainingDummy.ignoresPerks(mob)
                        && !player.isAlliedTo(mob) // your team and your own pets
                        && !(mob instanceof ArmorStand stand && stand.isMarker())
                        && player.distanceToSqr(mob) < longReach
                        && !(mob.getBoundingBox().intersects(normalArea) && player.distanceToSqr(mob) < normalReach) // Minecraft hits these itself
                        && player.hasLineOfSight(mob));
        if (targets.isEmpty()) return;

        // The same damage as Minecraft's own sweep, so Sweeping Edge counts too, and a random critical hit.
        float charge = player.getAttackStrengthScale(0.5F);
        double base = player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.2 + charge * charge * 0.8) * RandomCriticals.sweepMultiplier(player);
        float damage = (float) (1 + player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO) * base);
        SWEEPS.put(player.getUUID(), new Sweep(sword, player.tickCount, targets, damage, charge));
    }

    private static void sweepWide(ServerPlayer player, Sweep sweep) {
        // Only when the main hit worked (not blocked by a shield, for example). Minecraft notes the time of the last hit that did.
        if (player.getLastHurtMobTimestamp() != sweep.tick() || !player.isAlive() || player.getMainHandItem() != sweep.sword()) return;

        ServerLevel level = player.level();
        DamageSource source = sweep.sword().getDamageSource(player);
        double pushX = Mth.sin(player.getYRot() * (float) (Math.PI / 180.0));
        double pushZ = -Mth.cos(player.getYRot() * (float) (Math.PI / 180.0));
        wideHits = true;
        try {
            for (LivingEntity mob : sweep.targets()) {
                if (!mob.isAlive() || mob.level() != level) continue;
                float damage = EnchantmentHelper.modifyDamage(level, sweep.sword(), mob, source, sweep.damage()) * sweep.charge();
                if (!mob.hurtServer(level, source, damage)) continue;
                mob.knockback(0.4F, pushX, pushZ, source, damage);
                EnchantmentHelper.doPostAttackEffects(level, mob, source);
            }
        } finally {
            wideHits = false;
        }
    }

    // ---------------- Executioner ----------------

    /** Every sword hit, sweeps included. */
    @SubscribeEvent
    public static void onHit(LivingIncomingDamageEvent event) {
        ServerPlayer player = swordAttacker(event.getSource());
        if (player == null) return;
        ItemStack sword = player.getMainHandItem();
        LivingEntity target = event.getEntity();
        if (TrainingDummy.ignoresPerks(target)) return;
        if (wideHits) TrainingDummy.perkHit(target);
        if (!SwordPerk.EXECUTIONER.isOn(sword)
                || target.getHealth() >= target.getMaxHealth() * ToolConfig.EXECUTIONER_HEALTH.get()) return;
        double multiplier = 1 + SwordPerk.executionerDamage(ToolProgression.getLevel(sword));
        event.setAmount((float) (event.getAmount() * multiplier));
        TrainingDummy.perk(target, multiplier);
    }

    // ---------------- Kills: Battle Frenzy and Finishing Blow ----------------

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onKill(LivingDeathEvent event) {
        onKill(event.getSource(), event.getEntity());
    }

    /** A Training Dummy with Simulated Health went down. It never dies, so there is no death event. */
    public static void onDefeat(DamageSource source, TrainingDummy dummy) {
        ServerPlayer player = swordAttacker(source);
        if (player == null) return;
        onKill(source, dummy);
        if (FRENZIES.containsKey(player.getUUID())) DUMMY_FRENZIES.add(player.getUUID());
        if (RECHARGES.containsKey(player.getUUID())) DUMMY_RECHARGES.put(player.getUUID(), player.level().getGameTime());
    }

    private static void onKill(DamageSource source, LivingEntity killed) {
        ServerPlayer player = swordAttacker(source);
        if (player == null || !isHostile(killed)) return;
        ItemStack sword = player.getMainHandItem();

        // First, because Battle Frenzy changes the cooldown. The cooldown itself only starts again after all hits of the attack.
        if (SwordPerk.FINISHING_BLOW.isOn(sword) && (wideHits || player.getAttackStrengthScale(0.5F) > FULL_CHARGE)) {
            RECHARGES.put(player.getUUID(), 2);
        }
        if (SwordPerk.BATTLE_FRENZY.isOn(sword)) addFrenzy(player, sword);
    }

    /** The player who made this hit with a leveling sword in the hand, or null for anything else (arrows, spears, Thorns ...). */
    private static ServerPlayer swordAttacker(DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player) || source.getDirectEntity() != player || !source.is(DamageTypes.PLAYER_ATTACK)) return null;
        return ToolProgression.isSword(player.getMainHandItem()) ? player : null;
    }

    /** Monsters, not animals, villagers or players. The bow perks use it too. */
    public static boolean isHostile(LivingEntity entity) {
        if (entity instanceof TrainingDummy dummy && dummy.mob() != null && dummy.mob().isAnimal()) return false;
        return entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER;
    }

    /** The player hits something that is not a Training Dummy: what a dummy gave them ends before this hit. */
    public static void endDummyBonuses(ServerPlayer player) {
        UUID id = player.getUUID();
        if (DUMMY_FRENZIES.contains(id)) endFrenzy(player);
        Long attackTime = DUMMY_RECHARGES.remove(id);
        if (attackTime == null) return;
        RECHARGES.remove(id);
        setCooldown(player, (int) Math.min(RECHARGED, player.level().getGameTime() - attackTime)); // where it would be without the perk
    }

    // ---------------- Battle Frenzy ----------------

    private static void addFrenzy(ServerPlayer player, ItemStack sword) {
        Frenzy old = FRENZIES.get(player.getUUID());
        int stacks = old != null && old.player() == player && old.sword() == sword ? old.stacks() : 0;
        stacks = Math.min(stacks + 1, ToolConfig.BATTLE_FRENZY_MAX_STACKS.get());
        long endTime = player.level().getGameTime() + Math.round(ToolConfig.BATTLE_FRENZY_SECONDS.get() * 20);
        FRENZIES.put(player.getUUID(), new Frenzy(player, sword, stacks, endTime));

        // Not saved with the player, and Minecraft tells the client about it by itself.
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(FRENZY_ID,
                    stacks * ToolConfig.BATTLE_FRENZY_SPEED.get(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    /** Ends when the time is up, the sword leaves the hand (also for another sword) or the perk is switched off. */
    private static void checkFrenzy(ServerPlayer player) {
        Frenzy frenzy = FRENZIES.get(player.getUUID());
        if (frenzy == null) return;
        if (frenzy.player() == player && player.getMainHandItem() == frenzy.sword() && SwordPerk.BATTLE_FRENZY.isOn(frenzy.sword())
                && player.level().getGameTime() < frenzy.endTime()) return;
        endFrenzy(player);
    }

    private static void endFrenzy(ServerPlayer player) {
        FRENZIES.remove(player.getUUID());
        DUMMY_FRENZIES.remove(player.getUUID());
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed != null) speed.removeModifier(FRENZY_ID);
    }

    // ---------------- Finishing Blow ----------------

    /** Minecraft's protected "ticks since the last attack" counter. Looked up on first use. */
    private static Field cooldownField;

    /** Fills the attack cooldown. Also called on the player's own game, for the attack indicator and the sword's position. */
    public static void recharge(Player player) {
        setCooldown(player, RECHARGED);
    }

    private static void setCooldown(Player player, int ticks) {
        try {
            if (cooldownField == null) cooldownField = ObfuscationReflectionHelper.findField(LivingEntity.class, "attackStrengthTicker");
            cooldownField.setInt(player, ticks);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Can't recharge the sword", e);
        }
    }

    /** A new attack uses up the recharged cooldown, so don't fill it again after this one. */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        RECHARGES.remove(player.getUUID());
        DUMMY_RECHARGES.remove(player.getUUID());
    }

    /**
     * Every attack is followed by a swing message from the client that also resets the cooldown, and that one can arrive a tick later.
     * So we fill the cooldown at the end of two ticks.
     */
    private static void checkRecharge(ServerPlayer player) {
        Integer ticks = RECHARGES.remove(player.getUUID());
        if (ticks == null || !SwordPerk.FINISHING_BLOW.isOn(player.getMainHandItem())) return;
        recharge(player);
        PacketDistributor.sendToPlayer(player, SwordRechargePayload.INSTANCE);
        if (ticks > 1) RECHARGES.put(player.getUUID(), ticks - 1);
    }

    // ---------------- End of the player's tick: all normal hits are done ----------------

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Sweep sweep = SWEEPS.remove(player.getUUID());
        if (sweep != null) sweepWide(player, sweep);
        checkRecharge(player);
        checkFrenzy(player);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        SWEEPS.remove(id);
        FRENZIES.remove(id);
        RECHARGES.remove(id);
        DUMMY_FRENZIES.remove(id);
        DUMMY_RECHARGES.remove(id);
    }
}
