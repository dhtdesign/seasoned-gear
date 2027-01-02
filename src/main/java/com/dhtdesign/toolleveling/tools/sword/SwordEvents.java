package com.dhtdesign.toolleveling.tools.sword;

import com.dhtdesign.toolleveling.ToolLeveling;
import java.lang.ref.WeakReference;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.oil.WeaponOils;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.othergear.OtherGear;
import com.dhtdesign.toolleveling.tools.trident.TridentEvents;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Sword and spear behaviour:
 * - XP for killing mobs in melee.
 * - At every level ending in 0: more attack damage and faster swings, as a share of the weapon's own values.
 *   A spear's charge (hold right-click) gets the same damage bonus.
 * - Netherite swords only: Lifesteal, heals the player for the damage dealt (share set in the config).
 * - Spears hit several mobs at once and skip Minecraft's normal attack event, so their low durability warning
 *   and broken state are at the bottom of this file.
 *   (Durability perks, upgrading and the broken state work like every other tool.)
 * Tools and weapons without tiers (see OtherGear) get the same XP for kills, but not the damage and speed.
 * The sword's own perks are in SwordPerkEvents, the spear's in SpearEvents.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class SwordEvents {

    /** The item the player is fighting with: a spear that is being charged or a trident used for Riptide (they can be in either hand), otherwise the main hand. */
    public static ItemStack meleeWeapon(Player player) {
        if (player.isAutoSpinAttack()) return player.getWeaponItem();
        return isCharging(player) || player.isUsingItem() && OtherGear.isSpear(player.getUseItem()) ? player.getUseItem() : player.getMainHandItem();
    }

    /** Does this item get XP from melee kills? Swords, spears, and every tool or weapon without tiers. */
    private static boolean earnsKillXp(ItemStack stack) {
        return ToolProgression.isMeleeWeapon(stack) || OtherGear.isTool(stack);
    }

    /** Is the player charging with a leveling spear (holding right-click)? */
    public static boolean isCharging(Player player) {
        return player.isUsingItem() && ToolProgression.isSpear(player.getUseItem());
    }

    /**
     * Minecraft asks this whenever it needs a weapon's attack damage / speed (for hitting and for the tooltip).
     * We grow the weapon's own damage and speed values by the bonus (one combined number in the tooltip).
     */
    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if ((!ToolProgression.isMeleeWeapon(stack) && !OtherGear.isSpear(stack)) || !ToolConfig.isLoaded()) return;

        // Broken spear: attack speed 0. Spears only stab when fully recharged, so it can't stab until repaired.
        if ((ToolProgression.isSpear(stack) || OtherGear.isSpear(stack)) && ToolProgression.isBroken(stack)) {
            for (ItemAttributeModifiers.Entry entry : event.getDefaultModifiers().modifiers()) {
                AttributeModifier modifier = entry.modifier();
                if (!modifier.id().equals(Item.BASE_ATTACK_SPEED_ID)) continue;
                event.replaceModifier(entry.attribute(), new AttributeModifier(modifier.id(),
                        -Attributes.ATTACK_SPEED.value().getDefaultValue(), modifier.operation()), entry.slot());
            }
            return;
        }

        if (OtherGear.isSpear(stack)) return; // no damage or speed perk

        int milestones = ToolProgression.getProgress(stack).milestones(); // one per level ending in 0
        if (milestones <= 0) return;

        // The weapon's normal values, as shown in its tooltip ("6 Attack Damage", "1.6 Attack Speed"):
        // the player's base value plus the weapon's own modifier.
        double damage = 1.0; // a player's own attack damage (the attribute default of 2 is for mobs)
        double speed = Attributes.ATTACK_SPEED.value().getDefaultValue();
        for (ItemAttributeModifiers.Entry entry : event.getDefaultModifiers().modifiers()) {
            if (entry.modifier().id().equals(Item.BASE_ATTACK_DAMAGE_ID)) damage += entry.modifier().amount();
            if (entry.modifier().id().equals(Item.BASE_ATTACK_SPEED_ID)) speed += entry.modifier().amount();
        }

        double extraDamage = damage * ToolConfig.SWORD_DAMAGE_BONUS.get() * milestones;
        double extraSpeed = speed * ToolConfig.SWORD_SWING_SPEED_BONUS.get() * milestones;

        // Add the bonus INTO the weapon's own damage/speed values, so the tooltip shows one combined number.
        for (ItemAttributeModifiers.Entry entry : event.getDefaultModifiers().modifiers()) {
            AttributeModifier modifier = entry.modifier();
            double extra = modifier.id().equals(Item.BASE_ATTACK_DAMAGE_ID) ? extraDamage
                    : modifier.id().equals(Item.BASE_ATTACK_SPEED_ID) ? extraSpeed : 0;
            if (extra == 0) continue;
            event.replaceModifier(entry.attribute(),
                    new AttributeModifier(modifier.id(), modifier.amount() + extra, modifier.operation()), entry.slot());
        }
    }

    /** The mob each player is attacking: sweep hits on other mobs don't heal (see lifestealMainTargetOnly). A weak reference, or the mob could keep a player who left in memory. */
    private static final Map<Player, WeakReference<Entity>> MAIN_TARGETS = new WeakHashMap<>();
    /** The mob that just died from a player's Thorns. Its XP orbs drop right after its death. */
    private static LivingEntity killedByThorns;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttackTarget(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Entity target = event.getTarget();
        MAIN_TARGETS.put(player, new WeakReference<>(target instanceof PartEntity<?> part ? part.getParent() : target)); // the Ender Dragon has many parts
    }

    private static boolean isMainTarget(Player player, Entity mob) {
        WeakReference<Entity> target = MAIN_TARGETS.get(player);
        return target != null && target.get() == mob;
    }

    /** The world is closed: don't keep parts of it in memory. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        killedByThorns = null;
    }

    /** Health of each target just before a player's melee hit: Lifesteal doesn't count damage beyond it. */
    private static final Map<LivingEntity, Float> HEALTH_BEFORE = new WeakHashMap<>();

    /** A hit with the weapon in the player's hand: not arrows, Thorns or the bleeding of Hemorrhage Oil. */
    private static boolean isMeleeHit(DamageSource source, ServerPlayer player) {
        return source.getDirectEntity() == player && !source.is(DamageTypes.THORNS) && !source.is(WeaponOils.BLEED);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && isMeleeHit(event.getSource(), player)) {
            HEALTH_BEFORE.put(event.getEntity(), event.getEntity().getHealth());
        }
    }

    /** After something takes damage: if a player hit it with a netherite leveling sword, heal (Lifesteal). */
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (!isMeleeHit(event.getSource(), player)) return;
        Float healthBefore = HEALTH_BEFORE.remove(event.getEntity());
        if (event.getEntity() instanceof TrainingDummy) return; // or it would be free healing

        ItemStack held = meleeWeapon(player);
        if (!ToolProgression.isSword(held)) return;

        // Lifesteal: netherite swords heal the player for part of the health the mob really lost. The event also counts damage beyond its last health.
        if (SwordPerk.LIFESTEAL.isOn(held)
                && (!ToolConfig.LIFESTEAL_MAIN_TARGET_ONLY.get() || isMainTarget(player, event.getEntity()))) {
            float lost = healthBefore == null ? event.getHealthDamage() : Math.min(event.getHealthDamage(), healthBefore);
            float heal = (float) (lost * ToolConfig.SWORD_LIFESTEAL.get());
            if (heal > 0) player.heal(heal);
        }

    }

    /** Sword and spear XP comes only from kills: a mob killed by a melee hit with a leveling sword, spear or other gear gives XP based on its max health. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            killedByThorns = event.getSource().is(DamageTypes.THORNS) ? event.getEntity() : null;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (!isMeleeHit(event.getSource(), player)) return; // melee kills only
        if (event.getEntity() instanceof Player) return; // no XP for killing players

        ItemStack held = meleeWeapon(player);
        if (!earnsKillXp(held)) return;

        int xp = chanceRound(player, ToolProgression.killXp(event.getEntity(), ToolConfig.SWORD_XP_PER_KILL_HEALTH.get()));
        if (xp > 0) ToolProgression.addXp(player, held, xp);
    }

    /**
     * When a player kills a mob with a leveling sword or spear, the weapon absorbs part of the mob's experience orbs
     * (orbXpShare, at most 5%) and the player gets the rest. Tiny amounts are rounded by chance.
     */
    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getAttackingPlayer() instanceof ServerPlayer player)) return;
        if (event.getEntity() instanceof Player || TridentEvents.isTridentKill(event.getEntity())
                || event.getEntity() == killedByThorns) return; // a thrown trident takes its own share, and Thorns is no weapon
        ItemStack held = meleeWeapon(player);
        if (!earnsKillXp(held) || ToolProgression.getLevel(held) >= ToolProgression.tierMaxLevel(held.getItem())) return;

        int dropped = event.getDroppedExperience();
        int taken = Math.min(chanceRound(player, dropped * ToolConfig.SWORD_ORB_XP_SHARE.get()), dropped);
        if (taken <= 0) return;

        event.setDroppedExperience(dropped - taken);
        ToolProgression.addXp(player, held, taken);
    }

    /** Rounds by chance: 0.25 gives 1 a quarter of the time, 2.6 gives 3 sixty percent of the time. */
    private static int chanceRound(ServerPlayer player, double amount) {
        int whole = (int) amount;
        return player.getRandom().nextDouble() < amount - whole ? whole + 1 : whole;
    }

    /** Low-durability warning when hitting with a sword (pickaxes and axes get it when breaking blocks). */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isCreative()) return;
        ItemStack held = player.getMainHandItem();
        if (ToolProgression.isSword(held) && !ToolProgression.isBroken(held)) {
            ToolProgression.checkDurabilityWarnings(player, held);
        }
    }

    // ---------------- Spears: charge damage, durability and broken state ----------------

    /**
     * A spear is about to hurt something (stab or charge). Each mob it hits costs 1 durability.
     * Highest priority: before other mods change or cancel the hit.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onSpearHit(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getSource().getDirectEntity() != player || !event.getSource().is(DamageTypes.SPEAR)) return;
        ItemStack spear = meleeWeapon(player);
        if (!ToolProgression.isSpear(spear)) return;

        // Minecraft works out charge damage from your speed, without the spear's attack damage, so add the damage perk here.
        if (isCharging(player)) {
            int milestones = ToolProgression.getProgress(spear).milestones();
            event.setAmount((float) (event.getAmount() * (1.0 + ToolConfig.SWORD_DAMAGE_BONUS.get() * milestones)));
        }

        if (player.hasInfiniteMaterials() || !spear.isDamageableItem()) return;
        if (!ToolProgression.isBroken(spear)) {
            ToolProgression.checkDurabilityWarnings(player, spear);
        } else {
            // It broke on an earlier mob of the same stab: keep room for this hit, so the spear can't disappear.
            spear.setDamageValue(Math.max(0, spear.getMaxDamage() - ToolProgression.brokenAt() - 1));
        }
    }

    /** A broken spear can't start a charge. */
    @SubscribeEvent
    public static void onStartCharge(LivingEntityUseItemEvent.Start event) {
        if (!ToolProgression.isSpear(event.getItem()) || !ToolProgression.isBroken(event.getItem())) return;
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player) {
            player.sendSystemMessage(Component.literal("Your spear is broken. Repair it first.").withStyle(ChatFormatting.RED), true);
        }
    }

    /** A spear that breaks in the middle of a charge stops it. */
    @SubscribeEvent
    public static void onChargeTick(LivingEntityUseItemEvent.Tick event) {
        if (ToolProgression.isSpear(event.getItem()) && ToolProgression.isBroken(event.getItem())) event.setCanceled(true);
    }
}
