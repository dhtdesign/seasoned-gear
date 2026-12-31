package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.registry.ModItems;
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

    public record Entry(Identifier id, ItemStack gear, ItemStack upgrade, ItemStack template, ItemStack result) {}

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
        return List.copyOf(entries);
    }
}
