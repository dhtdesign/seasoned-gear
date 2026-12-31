package com.dhtdesign.toolleveling.quiver;

import java.util.Comparator;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouchItem;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.Fireworks;
import org.apache.commons.lang3.math.Fraction;

/**
 * The quiver: a bundle that only takes arrows (anything in the minecraft:arrows item tag, so tipped, spectral and
 * most modded arrows too), specialized bolts and damaging fireworks. It holds quiverStacks (5) stacks of arrows and
 * quiverFireworkStacks (5) shared stacks of crossbow-only ammunition. Neither section takes room from the other.
 *
 * It extends Minecraft's own BundleItem and stores its arrows the same way, in the bundle_contents component.
 * Minecraft's bundle code stops at one stack, so everything that puts arrows IN is done here.
 * Crossbow ammunition always comes after the ordinary arrows when contents are saved.
 *
 * Shooting from it and picking arrows up into it is in QuiverEvents. The tooltip and scrolling are in client/quiver/QuiverClient.
 */
public class QuiverItem extends BundleItem {

    public QuiverItem(Properties properties) {
        super(properties);
    }

    public static boolean isArrow(ItemStack stack) {
        return stack.is(ItemTags.ARROWS) || SpecialBoltItem.isBolt(stack);
    }

    /** Storage classification only: keep actual firework tests and projectile selection separate. */
    public static boolean isCrossbowAmmo(ItemStack stack) {
        return isRocket(stack) || SpecialBoltItem.isBolt(stack);
    }

    public static boolean isRocket(ItemStack stack) {
        return stack.is(Items.FIREWORK_ROCKET);
    }

    public static boolean isCombatRocket(ItemStack stack) {
        Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
        return isRocket(stack) && fireworks != null && !fireworks.explosions().isEmpty();
    }

    protected boolean fitsInside(ItemStack stack) {
        return isArrow(stack) || isCombatRocket(stack);
    }

    // ---------------- Size ----------------

    /** How many stacks of arrows fit (quiverStacks in the config). */
    public static int maxStacks() {
        return ToolConfig.isLoaded() ? ToolConfig.QUIVER_STACKS.get() : 5;
    }

    /** Shared stacks of crossbow ammo. Keep quiverFireworkStacks as the existing config key. */
    public static int maxRocketStacks() {
        return ToolConfig.isLoaded() ? ToolConfig.QUIVER_FIREWORK_STACKS.get() : 5;
    }

    public static int maxStacks(ItemStack quiver) { return UtilityUpgrades.capacity(quiver, maxStacks()); }

    public static int maxRocketStacks(ItemStack quiver) { return UtilityUpgrades.capacity(quiver, maxRocketStacks()); }

    /** How many stacks of arrows, or of rockets, are in it, e.g. 1.5 for 96 arrows. */
    private static Fraction usedStacks(BundleContents contents, boolean rockets) {
        Fraction used = Fraction.ZERO;
        for (ItemStackTemplate item : contents.items()) {
            ItemStack stack = item.create();
            if (isCrossbowAmmo(stack) == rockets) used = used.add(Fraction.getFraction(stack.getCount(), stack.getMaxStackSize()));
        }
        return used;
    }

    /** How full the part for arrows, or the part for rockets, is: 0 = empty, 1 = full. */
    public static float fullness(BundleContents contents, boolean rockets, int max) {
        float used = usedStacks(contents, rockets).floatValue();
        return used >= max ? 1f : used / max;
    }

    /** For the bar under the item: the arrows, or the rockets if there are no arrows. */
    protected float barFullness(ItemStack quiver) {
        float arrows = fullness(contents(quiver), false, maxStacks(quiver));
        return arrows > 0 ? arrows : fullness(contents(quiver), true, maxRocketStacks(quiver));
    }

    /** How many more of these arrows or rockets fit. */
    private static int quiverSpace(ItemStack quiver, ItemStack arrow) {
        BundleContents contents = contents(quiver);
        boolean rocket = isCrossbowAmmo(arrow);
        Fraction free = Fraction.getFraction(rocket ? maxRocketStacks(quiver) : maxStacks(quiver), 1).subtract(usedStacks(contents, rocket));
        return Math.max(0, free.multiplyBy(Fraction.getFraction(arrow.getMaxStackSize(), 1)).intValue());
    }

    protected int space(ItemStack quiver, ItemStack arrow) {
        return quiverSpace(quiver, arrow);
    }

    // ---------------- Clicks in the inventory ----------------

    /** Quiver on the cursor, clicked on a slot: left-click picks up its arrows, right-click puts a stack in an empty slot. */
    @Override
    public boolean overrideStackedOnOther(ItemStack quiver, Slot slot, ClickAction action, Player player) {
        if (quiver.getCount() != 1) return false; // never copy arrows into stacked quivers
        ItemStack other = slot.getItem();
        if (action == ClickAction.PRIMARY && !other.isEmpty()) {
            int fits = fitsInside(other) ? space(quiver, other) : 0;
            ItemStack taken = fits > 0 ? slot.safeTake(other.getCount(), fits, player) : ItemStack.EMPTY;
            putInFront(quiver, taken);
            finishClick(player, taken.isEmpty() ? SoundEvents.BUNDLE_INSERT_FAIL : SoundEvents.BUNDLE_INSERT);
            return true;
        }
        if (action == ClickAction.SECONDARY && other.isEmpty()) {
            BundleContents.Mutable contents = contents(quiver).asMutable();
            ItemStack removed = contents.removeOne(); // the arrows chosen by scrolling, or the first ones
            if (removed == null) return true;
            quiver.set(DataComponents.BUNDLE_CONTENTS, contents.toImmutable());
            int before = removed.getCount();
            ItemStack rest = slot.safeInsert(removed); // not every slot takes arrows (an armor slot, for example)
            boolean placed = rest.getCount() < before;
            putInFront(quiver, rest);
            if (placed) finishClick(player, SoundEvents.BUNDLE_REMOVE_ONE);
            return true;
        }
        return false;
    }

    /** Something on the cursor (or nothing), clicked on the quiver. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack quiver, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (quiver.getCount() != 1) return false; // never copy arrows into stacked quivers
        boolean handled;
        if (action == ClickAction.PRIMARY && !other.isEmpty()) {
            int fits = fitsInside(other) && slot.allowModification(player) ? space(quiver, other) : 0;
            ItemStack taken = fits > 0 ? other.split(Math.min(fits, other.getCount())) : ItemStack.EMPTY;
            putInFront(quiver, taken);
            finishClick(player, taken.isEmpty() ? SoundEvents.BUNDLE_INSERT_FAIL : SoundEvents.BUNDLE_INSERT);
            handled = true;
        } else {
            handled = super.overrideOtherStackedOnMe(quiver, other, slot, action, player, carried); // taking a stack out
        }
        // Curios slots hand out a copy of their item, so the changed quiver must be put back or arrows would be lost.
        if (handled) slot.set(quiver);
        return handled;
    }

    /** The bundle's sound, and telling the open screen that something changed. */
    private static void finishClick(Player player, SoundEvent sound) {
        if (sound == SoundEvents.BUNDLE_INSERT_FAIL) player.playSound(sound, 1.0f, 1.0f);
        else player.playSound(sound, 0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f);
        player.containerMenu.slotsChanged(player.getInventory());
    }

    // ---------------- Bar under the item, picture in the tooltip ----------------

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(MAX_BAR_WIDTH, 1 + Mth.floor(barFullness(stack) * (MAX_BAR_WIDTH - 1)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barFullness(stack) >= 1f ? 0xFFFF5454 : 0xFF7087FF; // red when full, blue otherwise, like a bundle
    }

    /** What the tooltip draws: see client/quiver/QuiverClient. */
    public record Tooltip(BundleContents contents, int arrowStacks, int crossbowStacks) implements TooltipComponent {
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        // super decides whether to show it at all (it can be hidden with tooltip_display)
        return super.getTooltipImage(stack).map(shown -> new Tooltip(contents(stack), maxStacks(stack), maxRocketStacks(stack)));
    }

    // ---------------- The arrows inside ----------------

    protected static BundleContents contents(ItemStack quiver) {
        return quiver.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
    }

    private static List<ItemStack> arrows(ItemStack quiver) {
        return new ArrayList<>(contents(quiver).itemCopies().toList());
    }

    /** Saves the ordinary arrows, and after them the crossbow ammunition. */
    public static void setArrows(ItemStack quiver, List<ItemStack> arrows) {
        List<ItemStackTemplate> items = new ArrayList<>();
        for (ItemStack arrow : arrows) {
            if (!arrow.isEmpty() && !isCrossbowAmmo(arrow)) items.add(ItemStackTemplate.fromNonEmptyStack(arrow));
        }
        for (ItemStack rocket : arrows) {
            if (!rocket.isEmpty() && isCrossbowAmmo(rocket)) items.add(ItemStackTemplate.fromNonEmptyStack(rocket));
        }
        quiver.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(items));
        for (ItemStack item : arrows) UtilityUpgrades.remember(quiver, item);
    }

    /** Puts arrows at the front, together with the ones of the same kind already inside. Check space() first. */
    protected void putInFront(ItemStack quiver, ItemStack stack) {
        if (stack.isEmpty()) return;
        int total = stack.getCount();
        List<ItemStack> others = new ArrayList<>();
        for (ItemStack arrow : arrows(quiver)) {
            if (ItemStack.isSameItemSameComponents(arrow, stack)) total += arrow.getCount();
            else others.add(arrow);
        }
        List<ItemStack> result = new ArrayList<>();
        while (total > 0) { // full stacks first, then what is left over
            int count = Math.min(total, stack.getMaxStackSize());
            result.add(stack.copyWithCount(count));
            total -= count;
        }
        result.addAll(others);
        setArrows(quiver, result);
    }

    // ---------------- Used by QuiverEvents ----------------

    /** A copy of the first arrow stack the weapon can shoot, or EMPTY. */
    public static ItemStack firstArrow(ItemStack quiver, Predicate<ItemStack> usable) {
        return contents(quiver).itemCopies().filter(usable).findFirst().orElse(ItemStack.EMPTY);
    }

    /** All stacks of arrows and rockets inside, as copies. */
    public static List<ItemStack> allArrows(ItemStack quiver) {
        return arrows(quiver);
    }

    /**
     * Remembers which kind of arrow or rocket to shoot. Only that: everything inside stays where it is.
     * They are remembered separately, so a bow keeps its arrow while the crossbow shoots rockets.
     */
    public static void choose(ItemStack quiver, ItemStack kind) {
        quiver.set(SpecialBoltItem.isBolt(kind) ? ModComponents.CHOSEN_SNIPER_BOLT.get()
                        : isRocket(kind) ? ModComponents.CHOSEN_ROCKET.get() : ModComponents.CHOSEN_ARROW.get(),
                ItemStackTemplate.fromNonEmptyStack(kind.copyWithCount(1)));
    }

    /** The crossbow goes back to arrows. */
    public static void stopRockets(ItemStack quiver) {
        quiver.remove(ModComponents.CHOSEN_ROCKET.get());
    }

    /** Return the active Sniper to ordinary ammunition without forgetting ordinary arrow selection. */
    public static void stopBolts(ItemStack quiver) {
        quiver.remove(ModComponents.CHOSEN_SNIPER_BOLT.get());
    }

    /** Is this the kind of arrow or rocket chosen in the radial menu? */
    public static boolean isChosen(ItemStack quiver, ItemStack arrow) {
        ItemStackTemplate chosen = quiver.get(SpecialBoltItem.isBolt(arrow) ? ModComponents.CHOSEN_SNIPER_BOLT.get()
                : isRocket(arrow) ? ModComponents.CHOSEN_ROCKET.get() : ModComponents.CHOSEN_ARROW.get());
        return chosen != null && ItemStack.isSameItemSameComponents(chosen.create(), arrow);
    }

    /** Takes arrows of this kind out of the quiver. The order of the other arrows stays the same. */
    public static void remove(ItemStack quiver, ItemStack kind, int count) {
        List<ItemStack> arrows = arrows(quiver);
        for (ItemStack arrow : arrows) {
            if (count <= 0) break;
            if (!ItemStack.isSameItemSameComponents(arrow, kind)) continue;
            int taken = Math.min(count, arrow.getCount());
            arrow.shrink(taken);
            count -= taken;
        }
        setArrows(quiver, arrows);
    }

    /**
     * Puts as many of these arrows in the quiver as fit, and shrinks the given stack by that number.
     * They fill up stacks of the same kind first, and the rest goes to the back, so picking up an arrow
     * never changes which arrow you shoot next.
     */
    public static int insert(ItemStack quiver, ItemStack stack) {
        if (quiver.getCount() != 1 || stack.isEmpty() || !(quiver.getItem() instanceof QuiverItem item) || !item.fitsInside(stack)) return 0;
        int fits = Math.min(stack.getCount(), item.space(quiver, stack));
        if (fits <= 0) return 0;

        List<ItemStack> arrows = arrows(quiver);
        int left = fits;
        for (ItemStack arrow : arrows) {
            if (left <= 0) break;
            if (!ItemStack.isSameItemSameComponents(arrow, stack)) continue;
            int added = Math.min(left, arrow.getMaxStackSize() - arrow.getCount());
            if (added <= 0) continue;
            arrow.grow(added);
            left -= added;
        }
        while (left > 0) {
            int amount = Math.min(left, stack.getMaxStackSize());
            arrows.add(stack.copyWithCount(amount));
            left -= amount;
        }
        if (quiver.getItem() instanceof RocketPouchItem)
            arrows.sort(Comparator.comparingInt(RocketPouchItem::flight));
        setArrows(quiver, arrows);
        stack.shrink(fits);
        return fits;
    }
}
