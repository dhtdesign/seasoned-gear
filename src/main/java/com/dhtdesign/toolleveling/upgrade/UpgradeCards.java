package com.dhtdesign.toolleveling.upgrade;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import com.dhtdesign.toolleveling.upgrade.crashguard.CrashGuard;
import com.dhtdesign.toolleveling.upgrade.diverslens.DiversLens;
import com.dhtdesign.toolleveling.upgrade.flight.FlightEvents;
import com.dhtdesign.toolleveling.upgrade.ocean.OceanCard;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import com.dhtdesign.toolleveling.upgrade.stepassist.StepAssist;
import com.dhtdesign.toolleveling.upgrade.magma.MagmaWalker;
import com.dhtdesign.toolleveling.upgrade.torch.TorchPlacer;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilterData;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Every upgrade card the Upgrade Smithing Template can put on an item.
 * To add a new card: register the card item in ModItems, then add one Card line to CARDS below.
 *
 * fits        = which items the card goes on: anyOf(a list of items), or a rule like Soulbound::fits
 * alreadyHas  = true if the item already has this upgrade (then the smithing table refuses it)
 * apply       = what the upgrade does to the item
 * takeOff     = undoes that, when the Card Station takes the card off again. The card's settings are lost
 */
public class UpgradeCards {

    public record Card(Supplier<? extends Item> card, Predicate<ItemStack> fits,
                       Predicate<ItemStack> alreadyHas, Consumer<ItemStack> apply,
                       Consumer<ItemStack> takeOff) {
    }

    private static Predicate<ItemStack> anyOf(List<Item> items) {
        return stack -> items.contains(stack.getItem());
    }

    /** Every item in the game (other mods too) that at least one card fits on. */
    public static Stream<Item> allBaseItems() {
        return BuiltInRegistries.ITEM.stream().filter(item -> {
            ItemStack stack = new ItemStack(item);
            return ALL.stream().anyMatch(card -> card.fits().test(stack));
        });
    }

    /** Shears, and every vanilla pickaxe, axe, shovel, hoe and sword, wood to netherite. */
    private static final List<Item> ALL_TOOLS = List.of(
            Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.COPPER_PICKAXE, Items.IRON_PICKAXE,
            Items.GOLDEN_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE,
            Items.WOODEN_AXE, Items.STONE_AXE, Items.COPPER_AXE, Items.IRON_AXE,
            Items.GOLDEN_AXE, Items.DIAMOND_AXE, Items.NETHERITE_AXE,
            Items.WOODEN_SHOVEL, Items.STONE_SHOVEL, Items.COPPER_SHOVEL, Items.IRON_SHOVEL,
            Items.GOLDEN_SHOVEL, Items.DIAMOND_SHOVEL, Items.NETHERITE_SHOVEL,
            Items.WOODEN_HOE, Items.STONE_HOE, Items.COPPER_HOE, Items.IRON_HOE,
            Items.GOLDEN_HOE, Items.DIAMOND_HOE, Items.NETHERITE_HOE,
            Items.WOODEN_SWORD, Items.STONE_SWORD, Items.COPPER_SWORD, Items.IRON_SWORD,
            Items.GOLDEN_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD, Items.SHEARS);

    /** The tools above, and the ranged weapons. */
    private static final List<Item> MAGNET_ITEMS = Stream.concat(ALL_TOOLS.stream(),
            Stream.of(Items.BOW, Items.CROSSBOW, Items.TRIDENT)).toList();

    /** Every vanilla pickaxe, wood to netherite. */
    private static final List<Item> ALL_PICKAXES = List.of(
            Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.COPPER_PICKAXE, Items.IRON_PICKAXE,
            Items.GOLDEN_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE);

    /** Shears, and every vanilla pickaxe, shovel and hoe, wood to netherite. */
    private static final List<Item> AREA_MINING_TOOLS = Stream.concat(ALL_PICKAXES.stream(), Stream.of(
            Items.WOODEN_SHOVEL, Items.STONE_SHOVEL, Items.COPPER_SHOVEL, Items.IRON_SHOVEL,
            Items.GOLDEN_SHOVEL, Items.DIAMOND_SHOVEL, Items.NETHERITE_SHOVEL,
            Items.WOODEN_HOE, Items.STONE_HOE, Items.COPPER_HOE, Items.IRON_HOE,
            Items.GOLDEN_HOE, Items.DIAMOND_HOE, Items.NETHERITE_HOE, Items.SHEARS)).toList();

    /** The chestplates that can get Elytra Flight, and after that Creative Flight. */
    private static final List<Item> FLIGHT_CHESTPLATES = List.of(Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE);

    private static final List<Card> CARDS = List.of(
            new Card(ModItems.UNRAVELING_CARD, com.dhtdesign.toolleveling.tools.ToolProgression::isShears,
                    stack -> stack.has(ModComponents.UNRAVELING.get()),
                    stack -> stack.set(ModComponents.UNRAVELING.get(), Unit.INSTANCE),
                    stack -> stack.remove(ModComponents.UNRAVELING.get())),

            // 3x3 Mining: any pickaxe, shovel, hoe or shears (a hoe also tills 3x3). Starts switched on.
            new Card(ModItems.AREA_MINING_CARD, anyOf(AREA_MINING_TOOLS),
                    stack -> stack.has(ModComponents.AREA_MINING.get()),
                    stack -> stack.set(ModComponents.AREA_MINING.get(), true),
                    stack -> stack.remove(ModComponents.AREA_MINING.get())),

            // 5x5 Mining: diamond and netherite pickaxes, shovels and hoes, and shears from level 20. Replaces the 3x3 card, but keeps its pattern.
            new Card(ModItems.AREA_MINING_5X5_CARD, AreaMiner::fits5x5,
                    AreaMiner::has5x5Upgrade,
                    AreaMiner::install5x5,
                    AreaMiner::takeOff5x5),

            // Torch: any pickaxe. Right-click places a torch for some durability (see TorchPlacer).
            new Card(ModItems.TORCH_CARD, anyOf(ALL_PICKAXES).or(stack -> stack.is(Items.BOW)),
                    TorchPlacer::hasUpgrade,
                    stack -> stack.set(ModComponents.TORCH_PLACING.get(), Unit.INSTANCE),
                    stack -> { stack.remove(ModComponents.TORCH_PLACING.get()); stack.remove(ModComponents.TORCH_MODE.get()); }),

            // Auto Smelt: any pickaxe or shovel (also from other mods). Starts switched on.
            new Card(ModItems.AUTO_SMELT_CARD, AutoSmelt::fits,
                    AutoSmelt::hasUpgrade,
                    stack -> stack.set(ModComponents.AUTO_SMELT.get(), true),
                    stack -> stack.remove(ModComponents.AUTO_SMELT.get())),

            // Void Filter: any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or fishing rod (also from other mods).
            // Starts switched off, with nothing selected.
            new Card(ModItems.VOID_FILTER_CARD, VoidFilter::fits,
                    VoidFilter::hasUpgrade,
                    stack -> stack.set(ModComponents.VOID_FILTER.get(), VoidFilterData.EMPTY),
                    stack -> stack.remove(ModComponents.VOID_FILTER.get())),

            // Magnet: any pickaxe, axe, shovel, hoe, shears, sword, bow, crossbow or trident. Starts switched on.
            new Card(ModItems.MAGNET_CARD, anyOf(MAGNET_ITEMS),
                    stack -> stack.has(ModComponents.MAGNET.get()),
                    stack -> stack.set(ModComponents.MAGNET.get(), true),
                    stack -> stack.remove(ModComponents.MAGNET.get())),

            // Elytra Flight: diamond and netherite chestplates. Uses Minecraft's own "glider" component,
            // the same thing that lets an elytra fly, so flying works exactly like an elytra (fireworks too).
            new Card(ModItems.FLIGHT_CARD,
                    anyOf(FLIGHT_CHESTPLATES),
                    FlightEvents::hasFlight,
                    stack -> stack.set(DataComponents.GLIDER, Unit.INSTANCE),
                    FlightEvents::takeOffFlight),

            // Creative Flight: only on a chestplate that already has the Elytra Flight card. Adds the choice between the two in Tool Settings.
            new Card(ModItems.CREATIVE_FLIGHT_CARD, anyOf(FLIGHT_CHESTPLATES).and(FlightEvents::hasFlight),
                    FlightEvents::hasCreativeFlight,
                    FlightEvents::installCreativeFlight,
                    FlightEvents::takeOffCreativeFlight),

            // Crash Guard: any helmet. Always active.
            new Card(ModItems.CRASH_GUARD_CARD, CrashGuard::fits,
                    CrashGuard::hasUpgrade,
                    stack -> stack.set(ModComponents.CRASH_GUARD.get(), Unit.INSTANCE),
                    CrashGuard::takeOff),

            // Advanced Crash Guard: the same items. Replaces the normal card.
            new Card(ModItems.ADVANCED_CRASH_GUARD_CARD, CrashGuard::fits,
                    CrashGuard::isAdvanced,
                    CrashGuard::installAdvanced,
                    CrashGuard::takeOff),

            // Ocean Card: any helmet. Always active.
            new Card(ModItems.OCEAN_CARD, OceanCard::fits,
                    OceanCard::hasUpgrade,
                    stack -> stack.set(ModComponents.OCEAN.get(), Unit.INSTANCE),
                    stack -> stack.remove(ModComponents.OCEAN.get())),

            // Diver's Lens: any helmet. Starts switched on.
            new Card(ModItems.DIVERS_LENS, DiversLens::fits,
                    DiversLens::hasUpgrade,
                    stack -> stack.set(ModComponents.DIVERS_LENS.get(), true),
                    stack -> stack.remove(ModComponents.DIVERS_LENS.get())),

            // Step Assist: any boots (also from other mods). Starts switched on.
            new Card(ModItems.STEP_ASSIST_CARD, StepAssist::fits,
                    StepAssist::hasUpgrade,
                    stack -> stack.set(ModComponents.STEP_ASSIST.get(), true),
                    stack -> stack.remove(ModComponents.STEP_ASSIST.get())),

            new Card(ModItems.MAGMA_WALKER_CARD, MagmaWalker::fits,
                    MagmaWalker::installed,
                    stack -> stack.set(ModComponents.MAGMA_WALKER.get(), true),
                    stack -> stack.remove(ModComponents.MAGMA_WALKER.get())),

            // Sniper: any crossbow (also from other mods). Straight arrows, right-click zooms, left-click shoots. Not together with Multishot.
            new Card(ModItems.SNIPER_CARD, Sniper::fits,
                    Sniper::hasUpgrade,
                    Sniper::install,
                    Sniper::takeOff),

            // Soulbound: any gear, and every item that fits a Curios slot (backpacks, rings ... from any mod).
            new Card(ModItems.SOULBOUND_CARD, Soulbound::fits,
                    Soulbound::hasUpgrade,
                    stack -> stack.set(ModComponents.SOULBOUND.get(), Unit.INSTANCE),
                    stack -> stack.remove(ModComponents.SOULBOUND.get()))
    );

    /**
     * Every card, and what unlocks the workstations of a Utility Toolkit: the blocks, and the Void Filter Card for the Trash Can.
     * So the Void Filter Card is in this list twice, once for tools and once for the Toolkit.
     */
    public static final List<Card> ALL = Stream.concat(CARDS.stream(),
            Arrays.stream(Workstation.values()).filter(station -> station != Workstation.CRAFTING_TABLE) // always included
                    .map(station -> new Card(station::item,
                            stack -> UtilityToolkitItem.isToolkit(stack) && station.isEnabled(),
                            stack -> UtilityToolkitItem.data(stack).has(station),
                            stack -> UtilityToolkitItem.install(stack, station),
                            stack -> { }))).toList(); // workstations stay in the Toolkit

    /** Every card on this item. Without the ones that another card replaced: 5x5 Mining the 3x3 card, Advanced Crash Guard the normal one. */
    public static List<Card> installed(ItemStack stack) {
        if (stack.isEmpty()) return List.of();
        return CARDS.stream().filter(card -> card.fits().test(stack) && card.alreadyHas().test(stack))
                .filter(card -> !(card.card().get() == ModItems.AREA_MINING_CARD.get() && AreaMiner.has5x5Upgrade(stack)))
                .filter(card -> !(card.card().get() == ModItems.CRASH_GUARD_CARD.get() && CrashGuard.isAdvanced(stack)))
                .toList();
    }

    /** The cards the Card Station can take off this item now. Creative Flight sits on top of Elytra Flight, which can come off after it. */
    public static List<Card> removable(ItemStack stack) {
        return installed(stack).stream()
                .filter(card -> !(card.card().get() == ModItems.FLIGHT_CARD.get() && FlightEvents.hasCreativeFlight(stack)))
                .toList();
    }

    /** What this card does on this item, or null if it doesn't fit on it. */
    public static Card forCard(ItemStack cardStack, ItemStack base) {
        for (Card card : ALL) {
            if (cardStack.is(card.card().get()) && card.fits().test(base)) return card;
        }
        return null;
    }
}
