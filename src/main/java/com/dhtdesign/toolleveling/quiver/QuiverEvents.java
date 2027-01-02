package com.dhtdesign.toolleveling.quiver;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.torch.TorchShot;
import com.dhtdesign.toolleveling.compat.CuriosCompat;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBolts;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What the quiver does while you carry it (in its Curios slot if Curios is installed, or anywhere in the inventory):
 * - Bows and crossbows shoot its arrows. Order: arrows in your other hand, then the quiver, then loose arrows.
 *   In the quiver, the kind chosen in the radial menu goes first (client/quiver/QuiverRadialScreen).
 * - Crossbows also shoot its damaging firework rockets, but only after you chose them in that menu.
 *   Flight rockets are stored separately in the Rocket Pouch.
 * - Arrows you walk over go into the quiver first: dropped arrow items, and arrows stuck in blocks that
 *   Minecraft lets you pick up. What doesn't fit goes to the inventory as normal. Rockets always go to the inventory.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class QuiverEvents {

    /** All quivers the player carries: the Curios slot first, then the inventory. */
    public static List<ItemStack> findQuivers(Player player) {
        List<ItemStack> quivers = new ArrayList<>();
        if (ModCompat.curiosLoaded()) quivers.addAll(CuriosCompat.findQuivers(player));
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(ModItems.QUIVER.get())) quivers.add(stack);
        }
        return quivers;
    }

    // ---------------- Shooting ----------------

    /**
     * Arrows given to a bow, and the quiver they came from. Minecraft takes the used arrow off the stack we give it,
     * but that stack is a copy, so afterwards we take the same number out of the quiver.
     * This way Infinity, Creative mode and Multishot follow Minecraft's own rules.
     */
    private record Handed(ItemStack quiver, ItemStack arrows, ItemStack kind, int count) {
    }

    /** Server side only. */
    private static final Map<Player, Handed> HANDED = new WeakHashMap<>();

    /** A bow or crossbow looks for an arrow. */
    @SubscribeEvent
    public static void onGetProjectile(LivingGetProjectileEvent event) {
        ItemStack weapon = event.getProjectileWeaponItemStack();
        if (SpecialBoltItem.isBolt(event.getProjectileItemStack()) && !SpecialBolts.canLoad(event.getEntity(), weapon)) {
            event.setProjectileItemStack(ItemStack.EMPTY);
        }
        if (!(event.getEntity() instanceof Player player)) return;
        if (!(weapon.getItem() instanceof ProjectileWeaponItem bow)) return;
        boolean server = !player.level().isClientSide();
        if (server) takeUsedArrows(player);
        if (TorchShot.selected(weapon)) {
            event.setProjectileItemStack(TorchShot.projectile(player));
            return;
        }

        // Arrows (or fireworks for a crossbow) held in a hand were put there on purpose: they go first.
        ItemStack found = event.getProjectileItemStack();
        if (SpecialBolts.canLoad(player, weapon) && SpecialBoltItem.isBolt(player.getOffhandItem())) {
            event.setProjectileItemStack(player.getOffhandItem());
            return;
        }
        if (!found.isEmpty() && (found == player.getOffhandItem() || found == player.getMainHandItem())) return;

        Next next = nextArrow(player, usable(player, bow, weapon));
        if (next == null) return;
        ItemStack arrows = next.arrows();
        event.setProjectileItemStack(arrows);
        if (server) HANDED.put(player, new Handed(next.quiver(), arrows, arrows.copy(), arrows.getCount()));
    }

    /** The arrows that are shot next (a copy), and the quiver they are in. */
    private record Next(ItemStack quiver, ItemStack arrows) {
    }

    /** Does this weapon shoot firework rockets? Minecraft only lets crossbows do that, with rockets held in a hand. */
    private static boolean shootsRockets(ItemStack weapon) {
        return weapon.getItem() instanceof ProjectileWeaponItem bow
                && bow.getSupportedHeldProjectiles(weapon).test(new ItemStack(Items.FIREWORK_ROCKET));
    }

    /** What this weapon can shoot from a quiver. */
    private static Predicate<ItemStack> usable(Player player, ProjectileWeaponItem bow, ItemStack weapon) {
        Predicate<ItemStack> arrows = bow.getAllSupportedProjectiles(weapon);
        boolean rockets = shootsRockets(weapon);
        boolean bolts = SpecialBolts.canLoad(player, weapon);
        return stack -> SpecialBoltItem.isBolt(stack) ? bolts
                : QuiverItem.isRocket(stack) ? rockets && QuiverItem.isCombatRocket(stack) : arrows.test(stack);
    }

    /**
     * The rocket chosen in the radial menu, else the arrow chosen there, else the first arrows.
     * A chosen kind that is used up is skipped. Rockets that were not chosen are never shot.
     */
    private static Next nextArrow(Player player, Predicate<ItemStack> usable) {
        List<ItemStack> quivers = findQuivers(player);
        // Special bolts are never an automatic fallback. They must be explicitly selected.
        for (ItemStack quiver : quivers) {
            ItemStack chosen = QuiverItem.firstArrow(quiver, arrow -> SpecialBoltItem.isBolt(arrow)
                    && usable.test(arrow) && QuiverItem.isChosen(quiver, arrow));
            if (!chosen.isEmpty()) return new Next(quiver, chosen);
        }
        for (boolean rockets : new boolean[]{true, false}) {
            for (ItemStack quiver : quivers) {
                ItemStack chosen = QuiverItem.firstArrow(quiver, arrow -> !SpecialBoltItem.isBolt(arrow) && QuiverItem.isRocket(arrow) == rockets
                        && usable.test(arrow) && QuiverItem.isChosen(quiver, arrow));
                if (!chosen.isEmpty()) return new Next(quiver, chosen);
            }
        }
        for (ItemStack quiver : quivers) {
            ItemStack arrows = QuiverItem.firstArrow(quiver, arrow -> !SpecialBoltItem.isBolt(arrow) && !QuiverItem.isRocket(arrow) && usable.test(arrow));
            if (!arrows.isEmpty()) return new Next(quiver, arrows);
        }
        return null;
    }

    // ---------------- Choosing in the radial menu ----------------

    /**
     * The arrows to choose from, and for a crossbow the rockets: one stack per kind, with the total number of that kind in all quivers as its count.
     * Empty if there is no bow or crossbow in the main hand.
     */
    public static List<ItemStack> choices(Player player) {
        List<ItemStack> kinds = new ArrayList<>();
        ItemStack weapon = player.getMainHandItem();
        if (!(weapon.getItem() instanceof ProjectileWeaponItem bow)) return kinds;
        Predicate<ItemStack> usable = usable(player, bow, weapon);
        for (ItemStack quiver : findQuivers(player)) {
            for (ItemStack arrow : QuiverItem.allArrows(quiver)) {
                if (!usable.test(arrow)) continue;
                ItemStack same = null;
                for (ItemStack kind : kinds) {
                    if (ItemStack.isSameItemSameComponents(kind, arrow)) same = kind;
                }
                if (same == null) kinds.add(arrow);
                else same.grow(arrow.getCount());
            }
        }
        ItemStack torches = TorchShot.choice(player);
        if (!torches.isEmpty()) kinds.add(torches);
        return kinds;
    }

    /** Is there something to choose? With one kind of arrow there isn't, but one kind of rocket can be turned on and off. */
    public static boolean canChoose(List<ItemStack> choices) {
        return choices.stream().anyMatch(stack -> stack.is(net.minecraft.world.item.Items.TORCH)) || choices.size() > 1 || isOnlyRocket(choices)
                || (choices.size() == 1 && SpecialBoltItem.isBolt(choices.getFirst()));
    }

    /** Only one kind of rocket and no arrows: choosing that rocket again goes back to loose arrows. */
    public static boolean isOnlyRocket(List<ItemStack> choices) {
        return choices.size() == 1 && QuiverItem.isRocket(choices.getFirst());
    }

    /** The arrow the bow in the main hand takes from the quiver next, or EMPTY. */
    public static ItemStack nextArrow(Player player) {
        ItemStack weapon = player.getMainHandItem();
        if (!(weapon.getItem() instanceof ProjectileWeaponItem bow)) return ItemStack.EMPTY;
        if (TorchShot.selected(weapon)) return TorchShot.choice(player);
        Next next = nextArrow(player, usable(player, bow, weapon));
        return next == null ? ItemStack.EMPTY : next.arrows();
    }

    /** Server: the player picked this kind in the radial menu. No arrows move. With several quivers it counts for all. */
    public static void choose(Player player, ItemStack kind) {
        List<ItemStack> choices = choices(player);
        for (ItemStack choice : choices) {
            if (!ItemStack.isSameItemSameComponents(choice, kind)) continue;
            if (TorchShot.choose(player, kind)) return;
            boolean rocket = QuiverItem.isRocket(choice);
            boolean bolt = SpecialBoltItem.isBolt(choice);
            boolean sameAsNext = ItemStack.isSameItemSameComponents(nextArrow(player), choice);
            boolean stop = (isOnlyRocket(choices) || bolt) && sameAsNext;
            boolean sniper = SpecialBolts.canLoad(player, player.getMainHandItem());
            boolean backToArrows = !rocket && shootsRockets(player.getMainHandItem());
            for (ItemStack quiver : findQuivers(player)) {
                if (bolt || stop && rocket || backToArrows) QuiverItem.stopRockets(quiver);
                if (sniper) QuiverItem.stopBolts(quiver);
                if (!stop) QuiverItem.choose(quiver, choice);
            }
            return;
        }
    }

    /** Takes the arrows out of the quiver that the bow really used since we handed them over (often 0: only aiming). */
    private static void takeUsedArrows(Player player) {
        Handed handed = HANDED.remove(player);
        if (handed == null) return;
        int used = handed.count() - handed.arrows().getCount();
        if (used > 0) QuiverItem.remove(handed.quiver(), handed.kind(), used);
    }

    /** Bow: the arrow just left, so the used arrow comes out of the quiver right away. */
    @SubscribeEvent
    public static void onArrowShot(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof Player player) {
            takeUsedArrows(player);
        }
    }

    /** Crossbow: loading finishes during the player's tick, so check at the end of it. */
    @SubscribeEvent
    public static void onPlayerTickEnd(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            takeUsedArrows(player);
            if (player.isAlive() && player.tickCount % 20 == 0) returnFlightRockets(player);
        }
    }

    /** Old quivers may contain flight rockets. Remove them before returning them, never silently delete them. */
    private static void returnFlightRockets(ServerPlayer player) {
        for (ItemStack quiver : findQuivers(player)) {
            List<ItemStack> kept = new ArrayList<>();
            List<ItemStack> returned = new ArrayList<>();
            for (ItemStack stack : QuiverItem.allArrows(quiver)) {
                if (QuiverItem.isRocket(stack) && !QuiverItem.isCombatRocket(stack)) returned.add(stack);
                else kept.add(stack);
            }
            if (returned.isEmpty()) continue;
            QuiverItem.setArrows(quiver, kept);
            if (returned.stream().anyMatch(rocket -> QuiverItem.isChosen(quiver, rocket))) QuiverItem.stopRockets(quiver);
            for (ItemStack rocket : returned) {
                // In Creative, add() may destroy overflow. Drop instead when no empty slot is available.
                if (player.getInventory().getFreeSlot() >= 0) player.getInventory().add(rocket);
                if (!rocket.isEmpty()) {
                    ItemEntity dropped = player.drop(rocket, false, Prediction.SERVER_ONLY);
                    if (dropped != null) dropped.setUnlimitedLifetime();
                }
            }
            player.sendSystemMessage(Component.translatable("toolleveling.rocket_pouch.migrated"));
        }
    }

    // ---------------- Picking up ----------------

    /** Puts arrows in the player's quivers and shrinks the stack by what fit. Returns how many went in. */
    public static int store(Player player, ItemStack stack) {
        if (!QuiverItem.isArrow(stack)) return 0;
        int stored = 0;
        for (ItemStack quiver : findQuivers(player)) {
            if (stack.isEmpty()) break;
            stored += QuiverItem.insert(quiver, stack);
        }
        return stored;
    }

    /** Walking over dropped arrow items. Low priority: other mods can still forbid the pickup first. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || event.canPickup().isFalse()) return;
        ItemEntity entity = event.getItemEntity();
        ItemStack stack = entity.getItem();
        if (!QuiverItem.isArrow(stack)) return;
        // The same rules Minecraft uses: not just thrown, and not reserved for someone else.
        boolean allowed = event.canPickup().isTrue() || !entity.hasPickUpDelay()
                && (entity.getTarget() == null || entity.getTarget().equals(player.getUUID()));
        if (!allowed) return;

        ItemStack before = stack.copy();
        int stored = store(player, stack);
        if (stored <= 0) return;

        EventHooks.fireItemPickupPost(entity, player, before);
        player.awardStat(Stats.ITEM_PICKED_UP.get(before.getItem()), stored);
        player.take(entity, stored); // the fly-to-player animation and pop sound
        if (stack.isEmpty()) {
            entity.discard();
            stack.setCount(stored); // like Minecraft does, so the line below still knows which item it was
            player.onItemPickup(entity);
            event.setCanPickup(TriState.FALSE); // nothing left for Minecraft to pick up
        } // otherwise Minecraft now puts the rest in the inventory
    }

    /**
     * Walking over arrows stuck in blocks. There is no event for these, so we look for them just before Minecraft does,
     * in the same area around the player. Only arrows Minecraft lets you pick up: not Infinity or skeleton arrows.
     */
    @SubscribeEvent
    public static void onPlayerTickStart(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator() || !player.isAlive()) return;
        List<AbstractArrow> arrows = player.level().getEntitiesOfClass(AbstractArrow.class,
                player.getBoundingBox().inflate(1.0, 0.5, 1.0), QuiverEvents::canPickUp);
        for (AbstractArrow arrow : arrows) {
            if (store(player, arrow.getPickupItemStackOrigin().copy()) <= 0) continue;
            player.take(arrow, 1);
            arrow.discard();
        }
    }

    private static boolean canPickUp(AbstractArrow arrow) {
        return arrow.isAlive()
                && arrow.pickup == AbstractArrow.Pickup.ALLOWED
                && arrow.shakeTime <= 0
                && !arrow.isPushedByFluid() // Minecraft's public way to say "stuck in a block"
                && !SpecialBoltItem.isBolt(arrow.getPickupItemStackOrigin())
                && QuiverItem.isArrow(arrow.getPickupItemStackOrigin()); // not tridents
    }
}
