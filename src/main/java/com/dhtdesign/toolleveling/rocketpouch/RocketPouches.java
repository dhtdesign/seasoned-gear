package com.dhtdesign.toolleveling.rocketpouch;

import com.dhtdesign.toolleveling.compat.CuriosCompat;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Finds only directly carried pouches. Curios first, then inventory, never nested storage. */
public class RocketPouches {
    public static List<ItemStack> carried(Player player) {
        List<ItemStack> pouches = new ArrayList<>();
        if (ModCompat.curiosLoaded()) pouches.addAll(CuriosCompat.findRocketPouches(player));
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(ModItems.ROCKET_POUCH.get())) pouches.add(stack);
        }
        return pouches;
    }

    private static int[] counts(List<ItemStack> pouches) {
        int[] counts = new int[3];
        for (ItemStack pouch : pouches) {
            int[] stored = RocketPouchItem.flightCounts(pouch);
            for (int i = 0; i < counts.length; i++) counts[i] += stored[i];
        }
        return counts;
    }

    public static int[] counts(Player player) {
        return counts(carried(player));
    }

    public static int count(Player player, int flight) {
        return flight >= 1 && flight <= 3 ? counts(player)[flight - 1] : 0;
    }

    /** Use an available manual choice; otherwise always choose the lowest carried flight duration. */
    public static int activeFlight(Player player) {
        List<ItemStack> pouches = carried(player);
        if (pouches.isEmpty()) return 0;
        int manual = RocketPouchItem.manualFlight(pouches.getFirst());
        // A newly carried or refilled pouch returns the combined selection to automatic.
        for (ItemStack pouch : pouches) {
            if (RocketPouchItem.manualFlight(pouch) != manual) {
                manual = 0;
                break;
            }
        }
        return RocketFlightSelection.choose(manual, counts(pouches));
    }

    public static void resetSelection(Player player) {
        for (ItemStack pouch : carried(player)) RocketPouchItem.select(pouch, 0);
    }

    public static void choose(Player player, int flight) {
        if (!player.isFallFlying() || player.isSpectator() || flight < 1 || flight > 3) return;
        List<ItemStack> pouches = carried(player);
        if (counts(pouches)[flight - 1] == 0) return;
        for (ItemStack pouch : pouches) RocketPouchItem.select(pouch, flight);
    }
}
