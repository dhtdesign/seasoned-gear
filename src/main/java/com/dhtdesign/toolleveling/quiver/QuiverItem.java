package com.dhtdesign.toolleveling.quiver;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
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
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;

/**
 * The quiver: a bundle that only takes arrows (anything in the minecraft:arrows item tag, so tipped, spectral and
 * most modded arrows too) and holds quiverStacks (5) stacks of them instead of one.
 *
 * It extends Minecraft's own BundleItem and stores its arrows the same way, in the bundle_contents component.
 * Minecraft's bundle code stops at one stack, so everything that puts arrows IN is done here.
 *
 * Shooting from it and picking arrows up into it is in QuiverEvents. The tooltip and scrolling are in client/quiver/QuiverClient.
 */
public class QuiverItem extends BundleItem {

    public QuiverItem(Properties properties) {
        super(properties);
    }

    public static boolean isArrow(ItemStack stack) {
        return stack.is(ItemTags.ARROWS);
    }

    // ---------------- Size ----------------

    /** How many stacks of arrows fit (quiverStacks in the config). */
    public static int maxStacks() {
        return ToolConfig.isLoaded() ? ToolConfig.QUIVER_STACKS.get() : 5;
    }

    /** How many stacks are in it, e.g. 1.5 for 96 arrows. */
    private static Fraction usedStacks(BundleContents contents) {
        return contents.weight().result().orElse(Fraction.ZERO);
    }

    /** How full it is: 0 = empty, 1 = full. */
    public static float fullness(BundleContents contents) {
        return Math.min(1f, usedStacks(contents).floatValue() / maxStacks());
    }

    /** How many more arrows of this kind fit. */
    private static int space(BundleContents contents, ItemStack arrow) {
        Fraction free = Fraction.getFraction(maxStacks(), 1).subtract(usedStacks(contents));
        return Math.max(0, free.multiplyBy(Fraction.getFraction(arrow.getMaxStackSize(), 1)).intValue());
    }

    // ---------------- Clicks in the inventory ----------------

    /** Quiver on the cursor, clicked on a slot: left-click picks up its arrows, right-click puts a stack in an empty slot. */
    @Override
    public boolean overrideStackedOnOther(ItemStack quiver, Slot slot, ClickAction action, Player player) {
        if (quiver.getCount() != 1) return false; // never copy arrows into stacked quivers
        ItemStack other = slot.getItem();
        if (action == ClickAction.PRIMARY && !other.isEmpty()) {
            int fits = isArrow(other) ? space(contents(quiver), other) : 0;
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
            int fits = isArrow(other) && slot.allowModification(player) ? space(contents(quiver), other) : 0;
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
        return Math.min(MAX_BAR_WIDTH, 1 + Mth.floor(fullness(contents(stack)) * (MAX_BAR_WIDTH - 1)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return fullness(contents(stack)) >= 1f ? 0xFFFF5454 : 0xFF7087FF; // red when full, blue otherwise, like a bundle
    }

    /** What the tooltip draws: see client/quiver/QuiverClient. */
    public record Tooltip(BundleContents contents) implements TooltipComponent {
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        // super decides whether to show it at all (it can be hidden with tooltip_display)
        return super.getTooltipImage(stack).map(shown -> new Tooltip(contents(stack)));
    }

    // ---------------- The arrows inside ----------------

    private static BundleContents contents(ItemStack quiver) {
        return quiver.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
    }

    private static List<ItemStack> arrows(ItemStack quiver) {
        return new ArrayList<>(contents(quiver).itemCopies().toList());
    }

    private static void setArrows(ItemStack quiver, List<ItemStack> arrows) {
        List<ItemStackTemplate> items = new ArrayList<>();
        for (ItemStack arrow : arrows) {
            if (!arrow.isEmpty()) items.add(ItemStackTemplate.fromNonEmptyStack(arrow));
        }
        quiver.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(items));
    }

    /** Puts arrows at the front, together with the ones of the same kind already inside. Check space() first. */
    private static void putInFront(ItemStack quiver, ItemStack stack) {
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

    /** All arrow stacks inside, as copies. */
    public static List<ItemStack> allArrows(ItemStack quiver) {
        return arrows(quiver);
    }

    /** Remembers which kind of arrow to shoot. Only that: the arrows inside stay where they are. */
    public static void choose(ItemStack quiver, ItemStack kind) {
        quiver.set(ModComponents.CHOSEN_ARROW.get(), ItemStackTemplate.fromNonEmptyStack(kind.copyWithCount(1)));
    }

    /** Is this the kind of arrow chosen in the radial menu? */
    public static boolean isChosen(ItemStack quiver, ItemStack arrow) {
        ItemStackTemplate chosen = quiver.get(ModComponents.CHOSEN_ARROW.get());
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
        if (quiver.getCount() != 1 || stack.isEmpty() || !isArrow(stack)) return 0;
        int fits = Math.min(stack.getCount(), space(contents(quiver), stack));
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
        if (left > 0) arrows.add(stack.copyWithCount(left));
        setArrows(quiver, arrows);
        stack.shrink(fits);
        return fits;
    }
}
