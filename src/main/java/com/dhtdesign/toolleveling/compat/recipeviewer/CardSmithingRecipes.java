package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

/** Compatible, paired previews of the real universal smithing recipe. Never registered as game recipes. */
final class CardSmithingRecipes {
    static final Identifier CATEGORY = Identifier.fromNamespaceAndPath("toolleveling", "card_smithing");
    static final Identifier UNIVERSAL_ID = Identifier.fromNamespaceAndPath("toolleveling", "card_upgrade");
    static final int WIDTH = 124;
    static final int HEIGHT = 24;

    private CardSmithingRecipes() {}

    record Variant(ItemStack base, ItemStack upgraded, UpgradeCards.Card type) {}
    record Entry(Identifier id, ItemStack card, List<Variant> variants) {}

    static List<Entry> all() {
        Map<Item, List<Variant>> byCard = new LinkedHashMap<>();
        List<Item> items = BuiltInRegistries.ITEM.stream().toList();
        for (UpgradeCards.Card type : UpgradeCards.ALL) {
            ItemStack card = new ItemStack(type.card().get());
            for (Item item : items) {
                Variant variant = preview(type, card, item);
                if (variant != null) byCard.computeIfAbsent(card.getItem(), ignored -> new ArrayList<>()).add(variant);
            }
        }
        // Void Filter has two compatible uses (gear and Toolkit Trash Can), but only one addition item.
        List<Entry> entries = new ArrayList<>();
        byCard.forEach((card, variants) -> entries.add(new Entry(
                Identifier.fromNamespaceAndPath(CATEGORY.getNamespace(), CATEGORY.getPath() + "/"
                        + BuiltInRegistries.ITEM.getKey(card).getPath()), new ItemStack(card), List.copyOf(variants))));
        return List.copyOf(entries);
    }

    private static Variant preview(UpgradeCards.Card type, ItemStack card, Item item) {
        ItemStack base = new ItemStack(item);
        if (base.isEmpty()) return null;
        // Creative Flight requires the Elytra Flight card first.
        if (card.is(ModItems.CREATIVE_FLIGHT_CARD.get())) {
            var flight = UpgradeCards.forCard(new ItemStack(ModItems.FLIGHT_CARD.get()), base);
            if (flight == null) return null;
            if (!flight.alreadyHas().test(base)) flight.apply().accept(base);
        }
        if (item instanceof ShearsItem) {
            // The shears compatibility check reads the synced progression config.
            if (!ToolConfig.isLoaded()) return null;
            if (card.is(ModItems.AREA_MINING_5X5_CARD.get()) && ToolProgression.isShears(base)) {
                ToolProgression.setLevel(base, ToolConfig.IRON_MAX_LEVEL.get());
            }
        }
        // Check the same rule and priority as UpgradeSmithingRecipe.matches.
        if (!type.fits().test(base) || type.alreadyHas().test(base) || UpgradeCards.forCard(card, base) != type) return null;
        ItemStack upgraded = base.copy();
        type.apply().accept(upgraded);
        if (!type.alreadyHas().test(upgraded)) return null;
        return new Variant(base, upgraded, type);
    }
}
