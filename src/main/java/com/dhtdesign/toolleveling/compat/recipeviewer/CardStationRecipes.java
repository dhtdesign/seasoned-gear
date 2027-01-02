package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.cardstation.StationRules;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Display-only recipes shared by JEI and EMI. Installation remains in CardStationMenu. */
public final class CardStationRecipes {
    public static final Identifier CATEGORY = Identifier.fromNamespaceAndPath("toolleveling", "card_station");

    private CardStationRecipes() {}

    public record Entry(Identifier id, ItemStack gear, ItemStack upgrade, ItemStack template, ItemStack result) {
        public Component hint() {
            if (result.is(ModItems.MASTERY_FRAGMENT.get()))
                return Component.translatable("toolleveling.card_station.salvage_preview", ToolProgression.getLevel(gear));
            if (result.is(ModItems.MASTERY_TOME.get()))
                return Component.translatable("toolleveling.card_station.mastery_preview",
                        ToolConfig.isLoaded() ? ToolConfig.MASTERY_TOME_XP_LEVELS.get() : ToolConfig.MASTERY_TOME_XP_LEVELS.getDefault());
            return Component.translatable("toolleveling.card_station.recipe_hint");
        }
        public Component note() {
            if (result.is(ModItems.MASTERY_FRAGMENT.get()) && StationRules.perCard() > 0)
                return Component.translatable("toolleveling.card_station.salvage_bonus", StationRules.perCard());
            if (result.is(ModItems.MASTERY_TOME.get()) && (!ToolConfig.isLoaded() || ToolConfig.TOME_REQUIRE_TABLE.get()))
                return Component.translatable("toolleveling.card_station.near_table",
                        ToolConfig.isLoaded() ? ToolConfig.TOME_TABLE_RANGE.get() : ToolConfig.TOME_TABLE_RANGE.getDefault());
            return Component.empty();
        }
    }

    public static Entry mastery() {
        int count = ToolConfig.isLoaded() ? ToolConfig.TOME_FRAGMENT_COST.get() : ToolConfig.TOME_FRAGMENT_COST.getDefault();
        return new Entry(Identifier.fromNamespaceAndPath("toolleveling", "card_station/mastery"),
                new ItemStack(ModItems.BLANK_MASTERY_TOME.get()), StationRules.fragments(count), ItemStack.EMPTY,
                new ItemStack(ModItems.MASTERY_TOME.get()));
    }

    public static List<Entry> salvage() {
        var levels = new java.util.TreeSet<Integer>();
        levels.addAll(ToolConfig.isLoaded() ? ToolConfig.SALVAGE_LEVELS.get() : ToolConfig.SALVAGE_LEVELS.getDefault());
        int min = ToolConfig.isLoaded() ? ToolConfig.SALVAGE_MIN.get() : ToolConfig.SALVAGE_MIN.getDefault();
        if (!levels.isEmpty() && min > levels.first()) levels.add(min);
        List<Entry> entries = new ArrayList<>();
        for (int level : levels) {
            int amount = StationRules.yieldAt(level);
            if (amount <= 0) continue;
            for (var item : List.of(Items.NETHERITE_PICKAXE, Items.BOW, Items.NETHERITE_SWORD, Items.SHEARS)) {
                var gear = new ItemStack(item);
                if (ToolConfig.isLoaded() && level > ToolProgression.tierMaxLevel(item)) continue;
                if (ToolConfig.isLoaded() && !ToolConfig.SALVAGE_PLAYER_GEAR.get()) {
                    if (!ToolConfig.LEVELED_LOOT_ENABLED.get() || level > ToolConfig.LEVELED_LOOT_MAX_LEVEL.get()) continue;
                    gear.set(ModComponents.LEVELED_LOOT.get(), true);
                }
                gear.set(ModComponents.TOOL_PROGRESS.get(), new ToolProgress(0, level, (level+5)/10, level/10, false));
                if (ToolConfig.isLoaded() && !StationRules.rejection(gear).isEmpty()) continue;
                entries.add(new Entry(Identifier.fromNamespaceAndPath("toolleveling", "card_station/salvage_" + level),
                        gear, ItemStack.EMPTY, ItemStack.EMPTY, StationRules.fragments(amount)));
                break;
            }
        }
        return entries;
    }

    public static List<Entry> all() {
        List<Entry> entries = new ArrayList<>();
        List<Item> gearItems = List.of(ModItems.QUIVER.get(), ModItems.ROCKET_POUCH.get(),
                ModItems.ADVANCED_LUNCH_BOX.get(), ModItems.POTION_VIAL.get(), ModItems.ELIXIR.get());
        List<Item> upgrades = List.of(ModItems.REINFORCED_STORAGE_UPGRADE.get(), ModItems.RESTOCKING_UPGRADE.get());
        for (Item material : upgrades) {
            ItemStack upgrade = new ItemStack(material);
            UtilityUpgrades.Upgrade type = UtilityUpgrades.Upgrade.of(upgrade);
            for (Item gearItem : gearItems) {
                ItemStack gear = new ItemStack(gearItem);
                ItemStack result = gear.copy();
                // The same validation and components as an actual installation, on a fresh preview only.
                if (!UtilityUpgrades.install(result, type)) continue;
                ItemStack template = UtilityUpgrades.requiresTemplate() ? new ItemStack(ModItems.UPGRADE_TEMPLATE.get()) : ItemStack.EMPTY;
                Identifier id = Identifier.fromNamespaceAndPath(CATEGORY.getNamespace(), CATEGORY.getPath() + "/"
                        + BuiltInRegistries.ITEM.getKey(material).getPath() + "/" + BuiltInRegistries.ITEM.getKey(gearItem).getPath());
                entries.add(new Entry(id, gear, upgrade.copy(), template, result));
            }
        }
        entries.addAll(salvage());
        if (!ToolConfig.isLoaded() || ToolConfig.MASTERY_TOME_ENABLED.get()) entries.add(mastery());
        return List.copyOf(entries);
    }
}
