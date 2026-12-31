package com.dhtdesign.toolleveling.rocketpouch;

import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModComponents;
import java.util.Optional;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.Fireworks;

/** Six shared stacks of flight rockets. Uses the same bundle clicks and stack merging as the Quiver. */
public class RocketPouchItem extends QuiverItem {
    public RocketPouchItem(Properties properties) { super(properties); }

    /** Vanilla and NeoForge container insertion checks (including the Tool Belt) both respect this. */
    @Override public boolean canFitInsideContainerItems() { return false; }
    @Override public boolean canFitInsideContainerItems(ItemStack stack) { return false; }

    public static boolean accepts(ItemStack stack) {
        Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
        return isRocket(stack) && fireworks != null && fireworks.explosions().isEmpty()
                && fireworks.flightDuration() >= 1 && fireworks.flightDuration() <= 3;
    }

    public static int flight(ItemStack stack) {
        Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
        return fireworks == null ? 0 : fireworks.flightDuration();
    }

    public static int capacity() {
        return 64 * (ToolConfig.isLoaded() ? ToolConfig.ROCKET_POUCH_STACKS.get() : 6);
    }

    public static int capacity(ItemStack pouch) { return UtilityUpgrades.capacity(pouch, capacity()); }

    public static int count(BundleContents contents) {
        return contents.items().stream().mapToInt(item -> item.count()).sum();
    }

    @Override protected boolean fitsInside(ItemStack stack) { return accepts(stack); }

    @Override protected int space(ItemStack pouch, ItemStack rocket) {
        return Math.max(0, capacity(pouch) - count(contents(pouch)));
    }

    /** Keep stacks of the same flight together, including rockets with different cosmetic components. */
    @Override protected void putInFront(ItemStack pouch, ItemStack rocket) {
        if (rocket.isEmpty()) return;
        super.putInFront(pouch, rocket);
        List<ItemStack> rockets = allArrows(pouch);
        rockets.sort(Comparator.comparingInt(RocketPouchItem::flight));
        setArrows(pouch, rockets);
    }

    @Override protected float barFullness(ItemStack stack) {
        return Math.min(1f, (float) count(contents(stack)) / capacity(stack));
    }

    /** Missing component means automatic selection. Keep the existing saved manual values compatible. */
    public static int manualFlight(ItemStack pouch) {
        return pouch.getOrDefault(ModComponents.ROCKET_POUCH_FLIGHT.get(), 0);
    }

    public static int[] flightCounts(ItemStack pouch) {
        int[] counts = new int[3];
        for (ItemStack rocket : allArrows(pouch)) {
            if (accepts(rocket)) counts[flight(rocket) - 1] += rocket.getCount();
        }
        return counts;
    }

    public static int selected(ItemStack pouch) {
        return RocketFlightSelection.choose(manualFlight(pouch), flightCounts(pouch));
    }

    public static void select(ItemStack pouch, int flight) {
        if (flight >= 1 && flight <= 3) pouch.set(ModComponents.ROCKET_POUCH_FLIGHT.get(), flight);
        else pouch.remove(ModComponents.ROCKET_POUCH_FLIGHT.get());
    }

    /** Successful insertion returns to automatic selection. Failed clicks and rejected rockets do not. */
    @Override
    public boolean overrideStackedOnOther(ItemStack pouch, Slot slot, ClickAction action, Player player) {
        int before = count(contents(pouch));
        boolean handled = super.overrideStackedOnOther(pouch, slot, action, player);
        if (handled && count(contents(pouch)) > before) {
            select(pouch, 0);
            RocketPouches.resetSelection(player);
        }
        return handled;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack pouch, ItemStack other, Slot slot, ClickAction action,
                                           Player player, SlotAccess carried) {
        int before = count(contents(pouch));
        boolean handled = super.overrideOtherStackedOnMe(pouch, other, slot, action, player, carried);
        if (handled && count(contents(pouch)) > before) {
            select(pouch, 0);
            RocketPouches.resetSelection(player);
            slot.set(pouch); // Curios may hold a copy of the stack.
        }
        return handled;
    }

    public record PouchTooltip(BundleContents contents, int selected, int capacity) implements TooltipComponent {}

    @Override public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return super.getTooltipImage(stack).map(shown -> new PouchTooltip(contents(stack), selected(stack), capacity(stack)));
    }
}
