package com.dhtdesign.toolleveling.tools.bow;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.shield.Deflection;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBolts;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Bows and crossbows level up:
 * - XP for the bow that shot the arrow when it kills a mob: bowXpPerKillHealth (10%) of its max health, plus bowOrbXpShare (5%) of its XP orbs.
 * - Levels ending in 0: draw (bow) / load (crossbow) drawSpeedBonus (20%) faster, and arrows deal
 *   bowDamageBonus (15%) more damage, each milestone on top of the last (6 -> 6.9 -> 7.9 ...).
 *   The extra damage from Power isn't raised by this (bowPowerPerkShare), or bows would hit far harder than crossbows.
 * - Broken at a few uses left: it can't be drawn until repaired. Every shot at 10% durability or less shows a warning.
 * The special perks of bows (not crossbows) are in BowPerk and BowPerkEvents.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class BowEvents {

    /**
     * Real ticks each entity has been drawing, so the faster draw works the same on client and server.
     * One map for each side: in singleplayer both run in the same game and see the same player as equal, so in one shared
     * map every tick would be counted twice.
     */
    private static final Map<LivingEntity, Draw> CLIENT_DRAW_TICKS = new WeakHashMap<>();
    private static final Map<LivingEntity, Draw> SERVER_DRAW_TICKS = new WeakHashMap<>();

    /** ticks = real ticks since the draw started, extra = ticks that Quick Nock added on top of the normal draw speed. */
    private record Draw(int ticks, double extra) {
        static final Draw START = new Draw(0, 0);
    }

    private static Map<LivingEntity, Draw> drawTicks(LivingEntity entity) {
        return entity.level().isClientSide() ? CLIENT_DRAW_TICKS : SERVER_DRAW_TICKS;
    }

    /** The leveling bow/crossbow the player is holding (main hand first), or EMPTY. */
    private static ItemStack heldBow(Player player) {
        ItemStack main = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (ToolProgression.isBow(main)) return main;
        ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
        return ToolProgression.isBow(off) ? off : ItemStack.EMPTY;
    }

    /** Start drawing: broken bows can't be drawn. */
    @SubscribeEvent
    public static void onStartDraw(LivingEntityUseItemEvent.Start event) {
        ItemStack stack = event.getItem();
        if (!ToolProgression.isBow(stack)) return;
        if (ToolProgression.isBroken(stack)) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer player) {
                player.sendSystemMessage(Component.literal("Your bow is broken. Repair it first.").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        drawTicks(event.getEntity()).put(event.getEntity(), Draw.START);
    }

    /**
     * While drawing: skip ahead so the bow charges faster. Minecraft measures the draw as
     * (use duration - ticks remaining), so lowering "ticks remaining" makes it charge sooner.
     */
    @SubscribeEvent
    public static void onDrawTick(LivingEntityUseItemEvent.Tick event) {
        ItemStack stack = event.getItem();
        if (!ToolProgression.isBow(stack)) return;
        float multiplier = ToolProgression.drawSpeedMultiplier(stack, event.getEntity());
        LivingEntity entity = event.getEntity();
        // Quick Nock can start in the middle of a draw: then only the rest of it gets faster.
        double speed = BowPerkEvents.quickNockSpeed(entity, stack, multiplier);
        Draw before = drawTicks(entity).getOrDefault(entity, Draw.START);
        Draw draw = new Draw(before.ticks() + 1, before.extra() + speed - multiplier);
        drawTicks(entity).put(entity, draw);
        if (multiplier <= 1.0f && draw.extra() <= 0) return; // normal speed

        int useDuration = stack.getUseDuration(entity);
        int counted = useDuration - event.getDuration();      // ticks Minecraft thinks have passed
        int wanted = (int) Math.floor(draw.ticks() * multiplier + draw.extra()); // ticks that should have passed at the faster speed
        if (wanted > counted) {
            event.setDuration(Math.max(1, useDuration - wanted));
        }
    }

    // ---------------- Durability ----------------

    /**
     * An arrow or firework leaves the bow/crossbow. Minecraft takes the durability right after this
     * (1 per arrow, 3 per firework, and Multishot shoots three), so this is the moment to warn.
     */
    @SubscribeEvent
    public static void onShot(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        ItemStack bow = ItemStack.EMPTY;
        ServerPlayer player = null;
        int cost = 1;
        if (event.getEntity() instanceof RicochetArrow) return; // costs durability when it hits, see BowPerkEvents
        if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof ServerPlayer owner) {
            player = owner;
            bow = shotFrom(owner, arrow.getWeaponItem());
        } else if (event.getEntity() instanceof FireworkRocketEntity firework && firework.isShotAtAngle()
                && firework.getOwner() instanceof ServerPlayer owner) {
            player = owner;
            bow = heldBow(owner);
            if (!bow.is(Items.CROSSBOW)) return; // only crossbows shoot fireworks
            cost = 3;
        }
        if (bow.isEmpty() || !bow.isDamageableItem() || player.isCreative()) return;

        // Already broken: this is a later arrow of the same Multishot, the player has just been told.
        if (!ToolProgression.isBroken(bow)) ToolProgression.checkDurabilityWarnings(player, bow, cost);
    }

    /**
     * Takes the durability of one shot, called by ProjectileWeaponItemMixin. Minecraft could destroy a nearly broken bow, so
     * that one first gets room for the whole cost. Afterwards it has lost what the shot really cost (Unbreaking can save
     * some or all of it), but it never wears past the broken point and never gains uses.
     */
    public static void wear(ItemStack bow, int cost, Runnable takeDurability) {
        int broken = bow.getMaxDamage() - ToolProgression.brokenAt(); // the damage value at which it is broken
        int before = bow.getDamageValue();
        int room = Math.max(0, broken - cost);
        if (!ToolProgression.isBow(bow) || !bow.isDamageableItem() || before <= room) {
            takeDurability.run();
            return;
        }
        bow.setDamageValue(room);
        takeDurability.run();
        if (bow.isEmpty()) return;
        int lost = bow.getDamageValue() - room;
        bow.setDamageValue(Math.max(before, Math.min(before + lost, broken)));
    }

    /** The bow/crossbow in the player's hands that shot this arrow (the arrow only knows a copy of it), or EMPTY. */
    private static ItemStack shotFrom(Player player, ItemStack weaponCopy) {
        if (weaponCopy == null || !ToolProgression.isBow(weaponCopy)) return ItemStack.EMPTY;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (ItemStack.isSameItemSameComponents(held, weaponCopy)) return held;
        }
        return ItemStack.EMPTY;
    }

    // ---------------- Arrow damage ----------------

    /** Damage multiplier of each arrow shot from a leveling bow, remembered from the moment it was shot. */
    private static final Map<Entity, Double> ARROW_MULTIPLIER = new WeakHashMap<>();
    /** The bow/crossbow that shot each arrow: the item itself, so XP goes to it also when it is no longer in your hand. */
    private static final Map<Entity, ItemStack> ARROW_BOW = new WeakHashMap<>();

    /** A new arrow shot with a leveling bow/crossbow: remember the bow and its damage multiplier. Thrown tridents are no bow shots. */
    @SubscribeEvent
    public static void onArrowSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return; // only freshly shot arrows
        if (event.getEntity() instanceof RicochetArrow) return; // knows its bow and its damage already
        if (!(event.getEntity() instanceof AbstractArrow arrow) || !(arrow.getOwner() instanceof Player player)) return;
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null || !ToolProgression.isBow(weapon)) return;
        ItemStack bow = shotFrom(player, weapon);
        if (!bow.isEmpty()) ARROW_BOW.put(arrow, bow);
        double multiplier = ToolProgression.arrowDamageMultiplier(weapon);
        if (multiplier > 1.0) ARROW_MULTIPLIER.put(arrow, multiplier);
    }

    /** A Ricochet bounce: this bow gets the XP. */
    static void rememberBow(RicochetArrow arrow, ItemStack bow) {
        ARROW_BOW.put(arrow, bow);
    }

    /** The bow/crossbow that shot this arrow, if the player still has it. EMPTY = not shot from a leveling bow (a trident), or put away. */
    static ItemStack bowOf(Player player, Entity direct) {
        if (!(direct instanceof AbstractArrow arrow)) return ItemStack.EMPTY;
        if (Deflection.isReturned(arrow)) return ItemStack.EMPTY; // a shield sent it back, it never came from the player's bow
        ItemStack weapon = arrow instanceof RicochetArrow bounce ? bounce.shotWith() : arrow.getWeaponItem();
        if (weapon == null || !ToolProgression.isBow(weapon)) return ItemStack.EMPTY;

        ItemStack shotWith = ARROW_BOW.get(arrow);
        Inventory inventory = player.getInventory();
        ItemStack similar = ItemStack.EMPTY;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (held == shotWith) return held;
            if (similar.isEmpty() && isSameBow(held, weapon)) similar = held;
        }
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack == shotWith) return stack;
            if (similar.isEmpty() && isSameBow(stack, weapon)) similar = stack;
        }
        // Moving an item can make a new copy of it, and after a restart the arrow only knows what its bow looked like.
        return similar;
    }

    /** The durability and level may have changed since the shot, so look at the kind of bow and its enchantments. */
    private static boolean isSameBow(ItemStack stack, ItemStack weapon) {
        return ItemStack.isSameItem(stack, weapon) && stack.getTagEnchantments().equals(weapon.getTagEnchantments());
    }

    /** When such an arrow hits: multiply the damage, but not the part that comes from Power. Longshot never raises that part.
     *  The blast and splash of special bolts stay as they are. */
    @SubscribeEvent
    public static void onArrowHit(LivingDamageEvent.Pre event) {
        Entity direct = event.getSource().getDirectEntity();
        if (direct == null || SpecialBolts.isAreaDamage(event.getSource())) return;
        double multiplier = ARROW_MULTIPLIER.getOrDefault(direct, 1.0);
        double longshot = BowPerkEvents.longshotBonus(direct, event.getEntity());
        if (multiplier <= 1.0 && longshot <= 0) return;
        double enchantDamage = enchantDamage(direct, event);
        double normal = ToolProgression.arrowDamageMultiplier(multiplier, enchantDamage);
        double total = normal + longshot * multiplier * ToolProgression.ARROW_BASE_DAMAGE / (ToolProgression.ARROW_BASE_DAMAGE + Math.max(0, enchantDamage));
        event.setNewDamage((float) (event.getNewDamage() * total));
        TrainingDummy.perk(event.getEntity(), total / normal);
    }

    /** What Power (and any modded damage enchantment) added to this arrow's own 2 damage, asked the same way the arrow does. */
    private static double enchantDamage(Entity direct, LivingDamageEvent.Pre event) {
        if (!(direct instanceof AbstractArrow arrow) || !(arrow.level() instanceof ServerLevel level)) return 0;
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon == null) return 0;
        float base = (float) ToolProgression.ARROW_BASE_DAMAGE;
        return EnchantmentHelper.modifyDamage(level, weapon, event.getEntity(), event.getSource(), base) - base;
    }

    /** The mob that was just killed with an arrow, and the bow. Its XP orbs drop right after its death. */
    private static LivingEntity killedMob;
    private static ItemStack killedWith = ItemStack.EMPTY;

    /** A mob killed by an arrow from a leveling bow/crossbow: XP from its health, for the bow that shot the arrow. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        killedMob = null;
        killedWith = ItemStack.EMPTY;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getEntity() instanceof Player) return;
        ItemStack bow = bowOf(player, event.getSource().getDirectEntity());
        if (bow.isEmpty()) return;
        killedMob = event.getEntity();
        killedWith = bow;
        int xp = chanceRound(player, ToolProgression.killXp(event.getEntity(), ToolConfig.BOW_XP_PER_KILL_HEALTH.get()));
        if (xp > 0) ToolProgression.addXp(player, bow, xp);
    }

    /** The world is closed: don't keep parts of it in memory. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        killedMob = null;
        killedWith = ItemStack.EMPTY;
    }

    /** ...and a share of its XP orbs. */
    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getAttackingPlayer() instanceof ServerPlayer player) || event.getEntity() != killedMob) return;
        ItemStack bow = killedWith;
        if (bow.isEmpty() || ToolProgression.getLevel(bow) >= ToolProgression.tierMaxLevel(bow.getItem())) return;

        int dropped = event.getDroppedExperience();
        int taken = Math.min(chanceRound(player, event.getOriginalExperience() * ToolConfig.BOW_ORB_XP_SHARE.get()), dropped);
        if (taken <= 0) return;
        event.setDroppedExperience(dropped - taken);
        ToolProgression.addXp(player, bow, taken);
    }

    private static int chanceRound(Player player, double amount) {
        int whole = (int) amount;
        return player.getRandom().nextDouble() < amount - whole ? whole + 1 : whole;
    }
}
