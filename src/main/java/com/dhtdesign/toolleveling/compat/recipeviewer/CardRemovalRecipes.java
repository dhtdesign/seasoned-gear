package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Display-only Card Station recovery examples, one recipe per recoverable card. */
final class CardRemovalRecipes {
    static final Identifier CATEGORY = ToolLeveling.id("card_removal");
    static final int WIDTH = 124;
    static final int HEIGHT = 49;

    private CardRemovalRecipes() {}

    record Variant(ItemStack equipped, ItemStack returned) {}
    record Entry(Identifier id, ItemStack card, List<Variant> variants) {}

    static List<Entry> all() {
        List<Entry> entries = new ArrayList<>();
        for (CardSmithingRecipes.Entry smithing : CardSmithingRecipes.all()) {
            List<Variant> variants = new ArrayList<>();
            for (CardSmithingRecipes.Variant variant : smithing.variants()) {
                ItemStack equipped = variant.upgraded();
                // The exact Card Station predicate excludes Toolkit unlocks and prerequisites that cannot be removed yet.
                if (!UpgradeCards.removable(equipped).contains(variant.type())) continue;
                ItemStack returned = equipped.copy();
                variant.type().takeOff().accept(returned);
                variants.add(new Variant(equipped, returned));
            }
            if (variants.isEmpty()) continue;
            Identifier id = Identifier.fromNamespaceAndPath(CATEGORY.getNamespace(), CATEGORY.getPath() + "/"
                    + BuiltInRegistries.ITEM.getKey(smithing.card().getItem()).getPath());
            entries.add(new Entry(id, smithing.card(), List.copyOf(variants)));
        }
        return List.copyOf(entries);
    }

    /** The configured Survival price. Creative players are free, as in CardStationMenu. */
    public static ItemStack payment() {
        var cost = ToolConfig.CARD_REMOVAL_FRAGMENT_COST;
        return com.dhtdesign.toolleveling.cardstation.StationRules.fragments(ToolConfig.isLoaded() ? cost.get() : cost.getDefault());
    }

    static Component costText() {
        return Component.translatable("toolleveling.card_station.removal_cost", payment().getCount());
    }

    static Component hint() {
        return Component.translatable("toolleveling.card_station.removal_hint");
    }
}
