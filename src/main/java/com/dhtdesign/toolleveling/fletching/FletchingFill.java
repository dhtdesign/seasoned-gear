package com.dhtdesign.toolleveling.fletching;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Plans what the "+" button of JEI and EMI does, without touching a real item: it works on copies and gives back how the
 * slots and the inventory look afterward. The server puts that in place, the player's game only reads whether it can be done.
 */
public final class FletchingFill {
    private FletchingFill() {}

    /**
     * missing: the places without enough ingredients. full: what is in the slots now has no room in the inventory.
     * inputs (always three) and inventory are only there if neither is the case.
     */
    public record Plan(List<Integer> missing, boolean full, List<ItemStack> inputs, List<ItemStack> inventory) {
        public boolean possible() {
            return missing.isEmpty() && !full;
        }
    }

    /** All of one item the player has, in the slots and the inventory together. */
    private static final class Supply {
        final ItemStack item;
        int count;

        Supply(ItemStack item) {
            this.item = item;
        }
    }

    /** max: as many batches as fit. Otherwise one batch, or one more if this recipe is already in the slots. */
    public static Plan plan(FletchingEntry entry, List<ItemStack> inputs, List<ItemStack> inventory, boolean max) {
        List<Supply> supplies = new ArrayList<>();
        count(supplies, inputs);
        count(supplies, inventory);
        Supply[] best = choose(entry, supplies, inputs, max);
        if (best == null) return new Plan(missing(entry, supplies), false, List.of(), List.of());

        int most = batches(entry, best);
        int one = Math.min(most, inSlots(entry, best, inputs) + 1);
        Plan plan = move(entry, best, max ? most : one, inputs, inventory);
        return max && plan.full() && one < most ? move(entry, best, one, inputs, inventory) : plan;
    }

    private static void count(List<Supply> supplies, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;
            Supply supply = null;
            for (Supply other : supplies) {
                if (ItemStack.isSameItemSameComponents(other.item, stack)) supply = other;
            }
            if (supply == null) supplies.add(supply = new Supply(stack));
            supply.count += stack.getCount();
        }
    }

    /** One kind of item for every place, or null. What is already in the slots wins, and for max whatever gives the most batches. */
    private static Supply[] choose(FletchingEntry entry, List<Supply> supplies, List<ItemStack> inputs, boolean max) {
        int places = entry.parts().size();
        List<List<Supply>> choices = new ArrayList<>();
        for (int part = 0; part < places; part++) {
            int place = part;
            choices.add(supplies.stream().filter(supply -> entry.fits(place, supply.item)).toList());
        }
        Supply[] best = null;
        long bestScore = 0;
        int combinations = choices.stream().mapToInt(List::size).reduce(1, (a, b) -> a * b);
        for (int number = 0; number < combinations; number++) {
            Supply[] chosen = new Supply[places];
            int rest = number;
            for (int part = 0; part < places; part++) {
                chosen[part] = choices.get(part).get(rest % choices.get(part).size());
                rest /= choices.get(part).size();
            }
            int batches = batches(entry, chosen);
            if (batches == 0) continue;
            int present = inSlots(entry, chosen, inputs) > 0 ? 1 : 0;
            long score = max ? batches * 2L + present : batches + present * 1000L;
            if (score > bestScore) {
                best = chosen;
                bestScore = score;
            }
        }
        return best;
    }

    /** How many batches these items are enough for. Two places can use the same item. */
    private static int batches(FletchingEntry entry, Supply[] chosen) {
        int batches = Integer.MAX_VALUE;
        for (int part = 0; part < chosen.length; part++) {
            int needed = 0;
            for (int other = 0; other < chosen.length; other++) {
                if (chosen[other] == chosen[part]) needed += entry.amount(other);
            }
            batches = Math.min(batches, chosen[part].count / needed);
            batches = Math.min(batches, chosen[part].item.getMaxStackSize() / entry.amount(part));
        }
        return batches;
    }

    /** How many batches of exactly these items are in the slots now. */
    private static int inSlots(FletchingEntry entry, Supply[] chosen, List<ItemStack> inputs) {
        int batches = Integer.MAX_VALUE;
        for (int part = 0; part < inputs.size(); part++) {
            ItemStack stack = inputs.get(part);
            if (part >= chosen.length) {
                if (!stack.isEmpty()) return 0;
            } else if (ItemStack.isSameItemSameComponents(stack, chosen[part].item)) {
                batches = Math.min(batches, stack.getCount() / entry.amount(part));
            } else return 0;
        }
        return batches;
    }

    private static List<Integer> missing(FletchingEntry entry, List<Supply> supplies) {
        List<Integer> missing = new ArrayList<>();
        int[] left = supplies.stream().mapToInt(supply -> supply.count).toArray();
        for (int part = 0; part < entry.parts().size(); part++) {
            int found = -1;
            for (int i = 0; i < left.length && found < 0; i++) {
                if (left[i] >= entry.amount(part) && supplies.get(i).item.getMaxStackSize() >= entry.amount(part)
                        && entry.fits(part, supplies.get(i).item)) found = i;
            }
            if (found < 0) missing.add(part);
            else left[found] -= entry.amount(part);
        }
        // Only if two places want the same item and the order above was unlucky
        if (missing.isEmpty()) missing.add(entry.parts().size() - 1);
        return missing;
    }

    private static Plan move(FletchingEntry entry, Supply[] chosen, int batches, List<ItemStack> inputs, List<ItemStack> inventory) {
        List<ItemStack> oldInputs = copy(inputs);
        List<ItemStack> bag = copy(inventory);
        List<ItemStack> newInputs = new ArrayList<>();
        for (int part = 0; part < inputs.size(); part++) {
            if (part >= chosen.length) {
                newInputs.add(ItemStack.EMPTY);
                continue;
            }
            int needed = entry.amount(part) * batches;
            ItemStack filled = chosen[part].item.copyWithCount(needed);
            // From the slots first, then the inventory, and the hotbar last
            needed = take(oldInputs, 0, oldInputs.size(), filled, needed);
            needed = take(bag, Math.min(Inventory.SELECTION_SIZE, bag.size()), bag.size(), filled, needed);
            needed = take(bag, 0, Math.min(Inventory.SELECTION_SIZE, bag.size()), filled, needed);
            if (needed > 0) throw new IllegalStateException("Counted more " + filled + " than there is");
            newInputs.add(filled);
        }
        for (ItemStack stack : oldInputs) {
            if (!putBack(bag, stack)) return new Plan(List.of(), true, List.of(), List.of());
        }
        return new Plan(List.of(), false, newInputs, bag);
    }

    private static List<ItemStack> copy(List<ItemStack> stacks) {
        List<ItemStack> copies = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) copies.add(stack.copy());
        return copies;
    }

    /** Takes up to this many of the item out of these places. Returns how many are still needed. */
    private static int take(List<ItemStack> from, int start, int end, ItemStack item, int needed) {
        for (int i = start; i < end && needed > 0; i++) {
            ItemStack stack = from.get(i);
            if (!ItemStack.isSameItemSameComponents(stack, item)) continue;
            int taken = Math.min(needed, stack.getCount());
            stack.shrink(taken);
            needed -= taken;
            if (stack.isEmpty()) from.set(i, ItemStack.EMPTY);
        }
        return needed;
    }

    /** Fills up stacks of the same item first, then the empty places. False if not all of it fits. */
    private static boolean putBack(List<ItemStack> bag, ItemStack stack) {
        for (int i = 0; i < bag.size() && !stack.isEmpty(); i++) {
            ItemStack other = bag.get(i);
            if (!ItemStack.isSameItemSameComponents(other, stack)) continue;
            int moved = Math.min(stack.getCount(), other.getMaxStackSize() - other.getCount());
            if (moved <= 0) continue;
            other.grow(moved);
            stack.shrink(moved);
        }
        for (int i = 0; i < bag.size() && !stack.isEmpty(); i++) {
            if (bag.get(i).isEmpty()) bag.set(i, stack.split(stack.getMaxStackSize()));
        }
        return stack.isEmpty();
    }
}
