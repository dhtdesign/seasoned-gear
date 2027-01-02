package com.dhtdesign.toolleveling.upgrade;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/**
 * Combining two of the same item in an anvil. Minecraft makes a copy of the left one and only takes the enchantments and durability
 * of the right one, so a level 40 pickaxe on the right would be lost. Here:
 * - the item with the higher level is the one you keep, with its XP, perks and settings;
 * - it gets the upgrade cards it doesn't have yet from the other one, with their settings. (Both have the same card: one is used up.)
 * - an enchantment that is switched out on either of them stays too.
 * The enchantments, the repair and the price stay Minecraft's own.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class AnvilCombine {

    /** Cards that are one piece of data, with their settings in it. The others are in takeCards. */
    private static final List<Supplier<? extends DataComponentType<?>>> SIMPLE_CARDS = List.of(
            ModComponents.TORCH_PLACING, ModComponents.AUTO_SMELT, ModComponents.VOID_FILTER, ModComponents.MAGNET,
            ModComponents.STEP_ASSIST, ModComponents.MAGMA_WALKER, ModComponents.FROST_WALKER_ON, ModComponents.CRASH_GUARD, ModComponents.ADVANCED_CRASH_GUARD,
            ModComponents.OCEAN, ModComponents.DIVERS_LENS, ModComponents.SOULBOUND);

    // Low priority: after the changes of other mods, but before AncientTome.keepExtraLevels.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        ItemStack combined = event.getOutput(); // Minecraft's result: the left item with everything it takes from the right one
        if (combined.isEmpty() || !combined.isDamageableItem() || !right.is(left.getItem()) || !combined.is(left.getItem())) return;
        // Only a new name: Minecraft leaves the right item in the anvil then, so nothing may be taken from it.
        if (combined.getDamageValue() == left.getDamageValue() && right.getTagEnchantments().isEmpty()) return;

        boolean rightIsBetter = isBetter(right, left);
        ItemStack result = rightIsBetter ? withCombined(right, left, combined) : combined;
        ItemStack other = rightIsBetter ? left : right;
        takeCards(result, other);
        EnchantSwitch.takeSpare(result, other);
        event.setOutput(result);
    }

    /** Higher level, or the same level with more XP. */
    private static boolean isBetter(ItemStack item, ItemStack than) {
        int level = ToolProgression.getLevel(item);
        int otherLevel = ToolProgression.getLevel(than);
        if (level != otherLevel) return level > otherLevel;
        return ToolProgression.getProgress(item).xp() > ToolProgression.getProgress(than).xp();
    }

    /** The right item, with the enchantments, name and repair that Minecraft worked out for the left one. */
    private static ItemStack withCombined(ItemStack right, ItemStack left, ItemStack combined) {
        ItemStack result = right.copy();
        EnchantmentHelper.setEnchantments(result, combined.getTagEnchantments());
        result.copyFrom(DataComponents.REPAIR_COST, combined);
        // No name on the left and none typed: the right item keeps its own.
        if (combined.has(DataComponents.CUSTOM_NAME) || left.has(DataComponents.CUSTOM_NAME)) result.copyFrom(DataComponents.CUSTOM_NAME, combined);
        // Minecraft's own sum: the durability of both together, and 12% more.
        int max = result.getMaxDamage();
        int uses = ToolProgression.usesLeft(left) + ToolProgression.usesLeft(right) + max * 12 / 100;
        result.setDamageValue(Math.max(0, max - uses));
        return result;
    }

    /** Puts the cards on the item that only the other one has. A new card in UpgradeCards needs a line here too. */
    private static void takeCards(ItemStack item, ItemStack other) {
        for (Supplier<? extends DataComponentType<?>> card : SIMPLE_CARDS) {
            if (!item.has(card.get())) take(item, other, card.get());
        }
        // The 5x5 card replaces the 3x3 card.
        if (AreaMiner.has5x5Upgrade(other) && !AreaMiner.has5x5Upgrade(item) || !AreaMiner.hasUpgrade(item)) {
            take(item, other, ModComponents.AREA_MINING.get());
            take(item, other, ModComponents.AREA_MINING_5X5.get());
        }
        // Creative Flight is an upgrade of Elytra Flight. Together they are three pieces of data that belong together.
        if (FlightEvents.hasFlight(other) && !FlightEvents.hasFlight(item)
                || FlightEvents.hasCreativeFlight(other) && !FlightEvents.hasCreativeFlight(item)) {
            item.copyFrom(DataComponents.GLIDER, other);
            item.copyFrom(ModComponents.FLIGHT_OFF.get(), other);
            item.copyFrom(ModComponents.CREATIVE_FLIGHT.get(), other);
        }
        if (Sniper.hasUpgrade(other) && !Sniper.hasUpgrade(item)) {
            Sniper.install(item);
            take(item, other, ModComponents.MULTISHOT_CHOSEN.get());
        }
    }

    private static <T> void take(ItemStack item, ItemStack other, DataComponentType<T> data) {
        if (other.has(data)) item.copyFrom(data, other);
    }
}
