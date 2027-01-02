package com.dhtdesign.toolleveling.upgrade.magnet;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Magnet card (any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or trident). It has two ways to collect:
 * - Physical attraction: the drops fly to the player, who picks them up as normal (see MagnetPull). For blocks broken with the tool
 *   (extra blocks from Vein Miner, 3x3 and 5x5 Mining, Lumberjack and so on included), mobs killed in melee, and wool,
 *   mushrooms and honeycomb from leveling shears. Their experience orbs fly along.
 * - Instant collection: loot and XP of mobs killed with an arrow, a firework or a thrown trident go straight to the player, from
 *   any distance. The weapon that shot counts, whatever is in the player's hand by then. What doesn't fit drops at the player's feet.
 * The Void Filter card also starts from the two drop events here, so it always goes first (see VoidFilter).
 * Costs no durability or hunger. Switch it on/off in Tool Settings.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class Magnet {

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.MAGNET.get());
    }

    public static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModComponents.MAGNET.get(), false) && ToolConfig.MAGNET_ENABLED.get();
    }

    // ---------------- The tool in the hand ----------------

    /** Can this tool pull things to the player right now? It must be in a hand, switched on and not broken. */
    static boolean canPull(Player player, ItemStack tool) {
        return !tool.isEmpty() && (player.getMainHandItem() == tool || player.getOffhandItem() == tool)
                && isOn(tool) && !ToolProgression.isBroken(tool);
    }

    /** The tool in the player's hand that made these drops, or EMPTY if it can't pull. `used` can be a copy: Minecraft gives drops a copy of the tool. */
    private static ItemStack toolInHand(Player player, ItemStack used) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (used == off && canPull(player, off)) return off;
        if (ItemStack.isSameItem(main, used) && canPull(player, main)) return main;
        return ItemStack.isSameItem(off, used) && canPull(player, off) ? off : ItemStack.EMPTY;
    }

    // ---------------- Blocks ----------------

    // Lowest priority: runs after our own XP counting (which reads the drops) and after other mods changed the drops.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (event.isCanceled() || !(event.getBreaker() instanceof ServerPlayer player)) return;
        VoidFilter.filterBlockDrops(player, event); // unwanted items must be gone before we pull the rest
        ItemStack tool = toolInHand(player, event.getTool());
        if (tool.isEmpty()) return;
        for (ItemEntity drop : event.getDrops()) MagnetPull.start(drop, player, tool, true);
        int xp = event.getDroppedExperience();
        if (xp > 0 && ToolConfig.MAGNET_ATTRACT_EXPERIENCE.get() && event.getLevel().getGameRules().get(GameRules.BLOCK_DROPS)) {
            dropOrbs(event.getLevel(), Vec3.atCenterOf(event.getPos()), xp, player, tool, true);
            event.setDroppedExperience(0);
        }
    }

    /** Like ExperienceOrb.award, but as new orbs: that one can add the XP to an orb that was already lying there. */
    private static void dropOrbs(ServerLevel level, Vec3 pos, int xp, ServerPlayer player, ItemStack tool, boolean fromAnywhere) {
        while (xp > 0) {
            int value = ExperienceOrb.getExperienceValue(xp);
            xp -= value;
            ExperienceOrb orb = new ExperienceOrb(level, pos, Vec3.ZERO, value);
            MagnetPull.start(orb, player, tool, fromAnywhere);
            level.addFreshEntity(orb);
        }
    }

    // ---------------- Wool, honeycomb and other drops that aren't in the world yet ----------------

    /** Set while dropItems runs: items that appear now belong to this player and tool. */
    private record Dropping(ServerPlayer player, ItemStack tool) {}
    private static Dropping dropping = null;

    /** Both cards, in the right order: the Void Filter destroys unwanted items, `spawn` drops the rest, and Magnet pulls what it dropped. */
    public static void dropItems(ServerPlayer player, ItemStack tool, List<ItemStack> drops, Consumer<ItemStack> spawn) {
        List<ItemStack> wanted = VoidFilter.withoutSelected(tool, drops);
        ItemStack held = toolInHand(player, tool);
        dropping = held.isEmpty() ? null : new Dropping(player, held);
        try {
            wanted.forEach(spawn);
        } finally {
            dropping = null;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAppears(EntityJoinLevelEvent event) {
        if (event.isCanceled() || event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (dropping != null && event.getEntity() instanceof ItemEntity item) {
            MagnetPull.start(item, dropping.player(), dropping.tool(), true);
        } else if (event.getEntity() instanceof FireworkRocketEntity firework) {
            rememberCrossbow(firework);
        }
    }

    // ---------------- Mobs ----------------

    /** A mob killed by a player, with the weapon that did it. `ranged` = by something that was shot or thrown. */
    private record Kill(LivingEntity mob, ServerPlayer player, ItemStack weapon, boolean ranged) {}

    /** The last kill. The mob's XP drops right after its death, and that event doesn't say what killed it. */
    private static Kill lastKill = null;

    /** Fireworks don't remember the crossbow that shot them, so we do. A copy, like arrows have. */
    private static final Map<FireworkRocketEntity, ItemStack> CROSSBOWS = new WeakHashMap<>();

    private static void rememberCrossbow(FireworkRocketEntity firework) {
        if (!firework.isShotAtAngle() || !(firework.getOwner() instanceof ServerPlayer player)) return;
        ItemStack main = player.getMainHandItem();
        ItemStack crossbow = main.getItem() instanceof CrossbowItem ? main : player.getOffhandItem();
        if (crossbow.getItem() instanceof CrossbowItem) CROSSBOWS.put(firework, crossbow.copy());
    }

    /** null = no player or no weapon behind it, or a killed player: we never take another player's things. */
    private static Kill killOf(LivingEntity mob, DamageSource source) {
        if (mob instanceof Player || !(source.getEntity() instanceof ServerPlayer player)) return null;
        Entity direct = source.getDirectEntity();
        boolean ranged = direct instanceof Projectile;
        if (!ranged && direct != player) return null;
        ItemStack weapon = direct instanceof FireworkRocketEntity ? CROSSBOWS.get(direct) : source.getWeaponItem();
        return weapon == null || weapon.isEmpty() ? null : new Kill(mob, player, weapon, ranged);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled() || event.getEntity().level().isClientSide()) return;
        lastKill = killOf(event.getEntity(), event.getSource());
    }

    /** The world is closed: don't keep parts of it in memory. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        lastKill = null;
    }

    // Lowest priority: gear takes its share of the XP first.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMobExperience(LivingExperienceDropEvent event) {
        Kill kill = lastKill;
        if (event.isCanceled() || kill == null || kill.mob() != event.getEntity()) return;
        lastKill = null;
        int xp = event.getDroppedExperience();
        if (xp <= 0 || !ToolConfig.MAGNET_ATTRACT_EXPERIENCE.get() || !(kill.mob().level() instanceof ServerLevel level)) return;

        if (isInstant(kill)) {
            giveExperience(kill.player(), xp);
        } else {
            ItemStack tool = toolInHand(kill.player(), kill.weapon());
            if (tool.isEmpty()) return;
            dropOrbs(level, kill.mob().position(), xp, kill.player(), tool, false);
        }
        event.setDroppedExperience(0);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMobDrops(LivingDropsEvent event) {
        if (event.isCanceled() || !(event.getSource().getEntity() instanceof ServerPlayer)) return;
        VoidFilter.filterMobDrops(event); // unwanted items must be gone before we collect the rest
        Kill kill = killOf(event.getEntity(), event.getSource());
        if (kill == null) return;
        if (isInstant(kill)) {
            collect(kill.player(), event.getDrops());
            return;
        }
        ItemStack tool = toolInHand(kill.player(), kill.weapon());
        if (tool.isEmpty()) return;
        for (ItemEntity drop : event.getDrops()) MagnetPull.start(drop, kill.player(), tool, false);
    }

    // ---------------- Instant collection for ranged kills ----------------

    /** false = physical attraction, or nothing at all. */
    private static boolean isInstant(Kill kill) {
        ServerPlayer player = kill.player();
        if (!kill.ranged() || !ToolConfig.MAGNET_RANGED_INSTANT_PICKUP.get() || !isOn(kill.weapon())) return false;
        if (!player.isAlive() || player.isRemoved() || player.isSpectator()) return false;
        return ToolConfig.MAGNET_RANGED_UNLIMITED_RANGE.get()
                || player.level() == kill.mob().level() && player.distanceTo(kill.mob()) <= ToolConfig.MAGNET_RANGE.get();
    }

    /** Moves the drops into the inventory. Whatever doesn't fit drops at the player's feet, or stays at the mob (magnetRangedOverflowAtPlayer). */
    private static void collect(ServerPlayer player, Collection<ItemEntity> drops) {
        boolean pickedUp = false;
        Iterator<ItemEntity> it = drops.iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            ItemStack stack = drop.getItem();
            int before = stack.getCount();
            QuiverEvents.store(player, stack); // arrows go into a quiver first
            if (!stack.isEmpty()) player.getInventory().add(stack);
            if (stack.getCount() < before) pickedUp = true;
            if (stack.isEmpty()) {
                it.remove();
            } else if (ToolConfig.MAGNET_RANGED_OVERFLOW_AT_PLAYER.get()) {
                if (player.level() == drop.level()) {
                    drop.setPos(player.position());
                    drop.setDeltaMovement(Vec3.ZERO);
                } else { // the player went through a portal while the arrow was in the air
                    it.remove();
                    ItemEntity atPlayer = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack, 0, 0, 0);
                    atPlayer.setDefaultPickUpDelay();
                    player.level().addFreshEntity(atPlayer);
                }
            }
        }
        if (pickedUp) playSound(player, true);
    }

    /** The same as picking up an orb, so Mending gets its share. */
    private static void giveExperience(ServerPlayer player, int xp) {
        ExperienceOrb orb = new ExperienceOrb(player.level(), player.getX(), player.getY(), player.getZ(), xp);
        int delay = player.takeXpDelay;
        player.takeXpDelay = 0; // normally one orb per 2 ticks
        orb.playerTouch(player);
        player.takeXpDelay = delay;
        if (orb.isRemoved()) playSound(player, false);
        else ExperienceOrb.award(player.level(), player.position(), xp); // another mod said no
    }

    /** Minecraft's pickup sounds. Your own game normally plays them when it sees the item, but here there is nothing to see. */
    private static void playSound(ServerPlayer player, boolean item) {
        float random = player.getRandom().nextFloat() - player.getRandom().nextFloat();
        if (item) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, random * 1.4f + 2.0f);
        } else {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.1f, random * 0.35f + 0.9f);
        }
    }

    // ---------------- Config: magnetAttractWhenFull and magnetOwnDropsOnly ----------------

    /** Could the player pick up at least a part of this stack? */
    static boolean hasRoom(Player player, ItemStack stack) {
        return player.getInventory().getFreeSlot() != -1 || player.getInventory().getSlotWithRemainingSpace(stack) != -1
                || QuiverItem.isArrow(stack) && !QuiverEvents.findQuivers(player).isEmpty();
    }

    /** Only with magnetOwnDropsOnly = false: also pull loose items and orbs around the player, except what a player threw away. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 0 || ToolConfig.MAGNET_OWN_DROPS_ONLY.get()) return;
        ItemStack tool = canPull(player, player.getMainHandItem()) ? player.getMainHandItem() : player.getOffhandItem();
        if (!canPull(player, tool) || player.isSpectator() || !player.isAlive()) return;
        double range = ToolConfig.MAGNET_RANGE.get();
        for (Entity entity : player.level().getEntities(player, player.getBoundingBox().inflate(range), Magnet::isLoose)) {
            if (entity.distanceTo(player) <= range) MagnetPull.start(entity, player, tool, false);
        }
    }

    private static boolean isLoose(Entity entity) {
        if (MagnetPull.wasPulled(entity)) return false;
        if (entity instanceof ExperienceOrb) return ToolConfig.MAGNET_ATTRACT_EXPERIENCE.get();
        return entity instanceof ItemEntity item && item.getOwner() == null && item.getTarget() == null && !item.hasPickUpDelay();
    }

    // ---------------- Switch ----------------

    /** Called from the Tool Settings screen (see ToolSettingPayload). */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!hasUpgrade(stack)) return;
        if (!ToolConfig.MAGNET_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Magnet is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        boolean nowOn = !stack.getOrDefault(ModComponents.MAGNET.get(), false);
        stack.set(ModComponents.MAGNET.get(), nowOn);
        player.sendSystemMessage(Component.literal("Magnet: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }
}
