package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingSync;
import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingRecipe;
import com.dhtdesign.toolleveling.oil.WeaponOilItem;
import com.dhtdesign.toolleveling.potion.PotionChargeRecipe;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.repair.RepairKitMaterials;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;

/** One material per example. Only bottle variants have different outputs in the same row. */
final class ChargingRecipes {
    static final Identifier UNRAVELING = id("unraveling");
    static final Identifier KITS = id("repair_kit_charging");
    static final Identifier BOTTLES = id("alchemical_filling");
    static final int WIDTH = 146;
    static final int HEIGHT = 49;
    static final int GREEN = 0xFF24651F;

    private ChargingRecipes() {}

    record Entry(Identifier id, ItemStack container, List<ItemStack> materials, List<ItemStack> results,
                 Component gain, Component hint) {
        boolean paired() { return results.size() > 1; }
    }

    private static Identifier id(String path) {
        return ToolLeveling.id(path);
    }

    private static Identifier key(Identifier category, ItemStack stack, String suffix) {
        return id(category.getPath() + "/" + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath() + "/" + suffix);
    }

    static List<Entry> unraveling() {
        return UnravelingSync.examples().stream().map(row -> new Entry(
                id("unraveling/" + row.id().getNamespace() + "/" + row.id().getPath()),
                UnravelingRecipe.shears(), row.materials(), List.of(row.result()),
                Component.translatable("toolleveling.unraveling.cost", row.wear()),
                Component.translatable("toolleveling.unraveling.slots", row.count()))).toList();
    }

    static List<Entry> kits() {
        Map<Integer, List<ItemStack>> byValue = new TreeMap<>();
        RepairKitMaterials.acceptedMaterials().forEach((name, value) -> {
            var item = BuiltInRegistries.ITEM.getValue(Identifier.parse(name));
            byValue.computeIfAbsent(value, ignored -> new ArrayList<>()).add(new ItemStack(item));
        });
        var rows = new ArrayList<Entry>();
        var numbers = NumberFormat.getIntegerInstance(Locale.US);
        for (var item : List.of(ModItems.CRUDE_REPAIR_KIT.get(), ModItems.REPAIR_KIT.get(),
                ModItems.ADVANCED_REPAIR_KIT.get())) {
            var kit = new ItemStack(item);
            int capacity = RepairKitItem.capacity(kit);
            byValue.forEach((value, materials) -> {
                if (value <= 0 || value > capacity) return;
                var result = kit.copy();
                RepairKitItem.setStored(result, value);
                rows.add(new Entry(key(KITS, kit, value.toString()), kit, List.copyOf(materials), List.of(result),
                        Component.translatable("toolleveling.charging.durability", numbers.format(value)),
                        Component.translatable("toolleveling.charging.capacity", numbers.format(capacity))));
            });
        }
        return rows;
    }

    static List<Entry> bottles() {
        var potions = new ArrayList<ItemStack>();
        BuiltInRegistries.POTION.listElements().forEach(potion ->
                potions.add(PotionContents.createItemStack(Items.POTION, potion)));
        var oils = new ArrayList<ItemStack>();
        var concentrated = new ArrayList<ItemStack>();
        BuiltInRegistries.ITEM.stream().forEach(item -> {
            if (item instanceof WeaponOilItem oil)
                (oil.concentrated() ? concentrated : oils).add(new ItemStack(item));
        });
        var rows = new ArrayList<Entry>();
        for (var item : List.of(ModItems.POTION_VIAL.get(), ModItems.ELIXIR.get())) {
            var container = new ItemStack(item);
            fill(rows, container, "potions", potions);
            fill(rows, container, "oils", oils);
            fill(rows, container, "concentrated_oils", concentrated);
        }
        return rows;
    }

    private static void fill(List<Entry> rows, ItemStack container, String group, List<ItemStack> candidates) {
        var inputs = new ArrayList<ItemStack>();
        var outputs = new ArrayList<ItemStack>();
        for (var bottle : candidates) {
            var grid = CraftingInput.of(2, 1, List.of(container, bottle));
            var filled = PotionChargeRecipe.INSTANCE.assemble(grid);
            if (filled.isEmpty()) continue;
            inputs.add(bottle);
            outputs.add(filled);
        }
        if (outputs.isEmpty()) return;
        int capacity = PotionFlaskItem.maxCharges(container);
        rows.add(new Entry(key(BOTTLES, container, group), container, List.copyOf(inputs), List.copyOf(outputs),
                Component.translatable("toolleveling.charging.charge", capacity),
                Component.translatable("toolleveling.charging.batch", Math.min(8, capacity))));
    }
}
