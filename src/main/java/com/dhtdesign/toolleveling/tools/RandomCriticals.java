package com.dhtdesign.toolleveling.tools;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.sword.SwordEvents;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;

/**
 * Random critical hits: every melee hit with a leveling sword, axe, spear or trident has a small chance (randomCriticalChance)
 * to be critical without jumping. Works at every level.
 *
 * - Same as Minecraft's own critical hit: 50% more damage from the weapon itself, not from its enchantments.
 * - Swords, axes and tridents need a full attack bar, like Minecraft's critical hits, so fast clicking doesn't give more chances.
 *   Spears can only stab when they are fully recharged.
 * - A random critical hit still sweeps. Otherwise a lucky hit would spare the mobs around the target.
 * - Minecraft has no critical melee hits on the Ender Dragon, and neither do we.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class RandomCriticals {

    /** Minecraft's own critical hit damage. */
    private static final float MULTIPLIER = 1.5F;
    /** Minecraft calls an attack fully charged above this share of the cooldown. */
    private static final float FULL_CHARGE = 0.9F;

    /** The player whose current attack is a random critical hit. Set again by every attack, just before its sweep. */
    private static UUID luckyAttacker;
    /** The mob that a spear is hitting critically right now. */
    private static LivingEntity spearTarget;

    private static boolean roll(ServerPlayer player, Entity target) {
        if (target instanceof EnderDragon || TrainingDummy.ignoresPerks(target)
                || target instanceof TrainingDummy dummy && dummy.isLike(EntityTypes.ENDER_DRAGON)) return false;
        return player.getRandom().nextDouble() < ToolConfig.RANDOM_CRITICAL_CHANCE.get();
    }

    // ---------------- Swords, axes and tridents ----------------

    @SubscribeEvent
    public static void onAttack(CriticalHitEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        luckyAttacker = null;
        if (event.isCriticalHit() || !(event.getTarget() instanceof LivingEntity target)) return;
        ItemStack weapon = player.getWeaponItem();
        if (!ToolProgression.isSword(weapon) && !ToolProgression.isAxe(weapon) && !ToolProgression.isTrident(weapon)) return;
        if (player.getAttackStrengthScale(0.5F) <= FULL_CHARGE || !roll(player, target)) return;

        event.setCriticalHit(true);
        event.setDamageMultiplier(MULTIPLIER);
        event.setDisableSweep(false);
        luckyAttacker = player.getUUID();
    }

    /** For Wide Sweep: Minecraft's own sweep damage grows with a critical hit, so the extra area's must too. 1 = no random critical hit. */
    public static float sweepMultiplier(Player player) {
        return isLucky(player) ? MULTIPLIER : 1;
    }

    /** Whether this player's attack, right now, is a random critical hit. */
    public static boolean isLucky(Player player) {
        return player.getUUID().equals(luckyAttacker);
    }

    // ---------------- Spears ----------------

    /**
     * Minecraft has no critical hits for stabs and charges, and no event for them, so we raise the damage here. Each mob hit has its own chance.
     * After the level bonus and Impale (highest priority), which set the damage of the hit.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onSpearHit(LivingIncomingDamageEvent event) {
        spearTarget = null;
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof ServerPlayer player) || source.getDirectEntity() != player || !source.is(DamageTypes.SPEAR)) return;
        ItemStack spear = SwordEvents.meleeWeapon(player);
        LivingEntity target = event.getEntity();
        if (!ToolProgression.isSpear(spear)) return;

        boolean critical = roll(player, target);
        if (target instanceof TrainingDummy dummy) dummy.markCritical(player, critical, critical);
        if (!critical) return;

        float base = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float enchanted = EnchantmentHelper.modifyDamage(player.level(), spear, target, source, base);
        float own; // without the enchantments
        if (SwordEvents.isCharging(player)) {
            // A charge's damage comes from your speed. SwordEvents raised all of it, the enchantment part too.
            double levelBonus = 1 + ToolConfig.SWORD_DAMAGE_BONUS.get() * ToolProgression.getProgress(spear).milestones();
            own = (float) Math.max(0, event.getAmount() - (enchanted - base) * levelBonus);
        } else {
            own = enchanted > 0 ? event.getAmount() * Math.min(1, base / enchanted) : event.getAmount();
        }
        event.setAmount(event.getAmount() + own * (MULTIPLIER - 1));
        spearTarget = target;
    }

    /** The world is closed: don't keep parts of it in memory. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        spearTarget = null;
    }

    /** The critical spear hit did damage (it wasn't blocked): show Minecraft's stars and play its sound. */
    @SubscribeEvent
    public static void onSpearDamage(LivingDamageEvent.Post event) {
        if (spearTarget != event.getEntity() || !(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        spearTarget = null;
        player.crit(event.getEntity());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, player.getSoundSource(), 1, 1);
    }
}
