package com.dhtdesign.toolleveling.loot;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Gear in chests sometimes has an upgrade card on it: lootCardChance (config) per item, one card that fits.
 * Simple cards can be on gear in any chest. The rare ones only in the places where you can find that card itself (see the
 * loot_modifiers of each card), and Elytra Flight only in End Cities, where the elytra is. The 5x5 and Creative Flight cards
 * are upgrades of other cards, so they are never found.
 * Not on gear from fishing: that would be an endless supply. Called by LeveledLoot.
 */
public class LootCards {

    /** A card, its switch in the config, and in which loot tables gear can have it. */
    private record LootCard(Supplier<? extends Item> card, ModConfigSpec.BooleanValue enabled, Predicate<Identifier> foundIn) {
    }

    private static final Predicate<Identifier> ANYWHERE = table -> true;

    private static final List<LootCard> CARDS = List.of(
            new LootCard(ModItems.AREA_MINING_CARD, ToolConfig.AREA_MINING_ENABLED, ANYWHERE),
            new LootCard(ModItems.TORCH_CARD, ToolConfig.TORCH_ENABLED, ANYWHERE),
            new LootCard(ModItems.MAGNET_CARD, ToolConfig.MAGNET_ENABLED, ANYWHERE),
            new LootCard(ModItems.STEP_ASSIST_CARD, ToolConfig.STEP_ASSIST_ENABLED, ANYWHERE),
            new LootCard(ModItems.AUTO_SMELT_CARD, ToolConfig.AUTO_SMELT_ENABLED, chests("bastion_")),
            new LootCard(ModItems.VOID_FILTER_CARD, ToolConfig.VOID_FILTER_ENABLED, chests("stronghold_").or(chests("end_city_"))),
            new LootCard(ModItems.FLIGHT_CARD, ToolConfig.FLIGHT_ENABLED, chests("end_city_")),
            new LootCard(ModItems.SNIPER_CARD, ToolConfig.SNIPER_ENABLED, chests("ancient_city")), // only when a mod or data pack puts crossbows there
            new LootCard(ModItems.SOULBOUND_CARD, ToolConfig.SOULBOUND_ENABLED, chests("ancient_city")));

    /** True while a fishing perk opens a chest's loot table. Loot is only made on the server's own thread. */
    private static boolean paused;

    /** Minecraft's own chests whose name starts like this. */
    private static Predicate<Identifier> chests(String name) {
        return table -> table.getNamespace().equals("minecraft") && table.getPath().startsWith("chests/" + name);
    }

    /** Makes loot without cards on it, for chest loot that doesn't come out of a chest. */
    public static <T> T without(Supplier<T> makeLoot) {
        paused = true;
        try {
            return makeLoot.get();
        } finally {
            paused = false;
        }
    }

    /** Maybe puts a card on this item. */
    static void maybeInstall(ItemStack stack, Identifier lootTable, RandomSource random) {
        if (paused || !stack.isDamageableItem() || random.nextDouble() >= ToolConfig.LOOT_CARD_CHANCE.get()) return;
        if (!UpgradeCards.removable(stack).isEmpty()) return; // another mod or data pack already put one on
        List<UpgradeCards.Card> fitting = CARDS.stream()
                .filter(card -> card.enabled().get() && card.foundIn().test(lootTable))
                .map(card -> UpgradeCards.forCard(new ItemStack(card.card().get()), stack))
                .filter(card -> card != null && !card.alreadyHas().test(stack))
                .toList();
        if (!fitting.isEmpty()) fitting.get(random.nextInt(fitting.size())).apply().accept(stack);
    }
}
