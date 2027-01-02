package com.dhtdesign.toolleveling.fletching;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/** Built-in examples for the two viewers and modifier buttons. The server always resolves the actual recipe. */
public record FletchingOptions(Identifier id, ItemStack base, ItemStack part, ItemStack tail, ItemStack result) {
    public static final Identifier CATEGORY = Identifier.fromNamespaceAndPath("toolleveling", "fletching");

    public int source(Inventory inventory) {
        var items = inventory.getNonEquipmentItems();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.is(part.getItem()) && stack.getCount() >= part.getCount()
                    && (!result.is(Items.TIPPED_ARROW) || FletchingRecipes.potion(stack))) return i;
        }
        return -1;
    }

    public static List<FletchingOptions> forAmmo(ItemStack ammo) {
        if (ammo.isEmpty()) return List.of();
        return all().stream().filter(entry -> entry.tail.isEmpty() && ammo.is(entry.base.getItem())).toList();
    }

    /** Keep every potion paired with its own output when a player searches by effect. */
    public static List<FletchingOptions> viewerEntries() {
        List<FletchingOptions> entries = new ArrayList<>();
        for (var option : all()) {
            if (!option.result.is(Items.TIPPED_ARROW)) {
                entries.add(option);
                continue;
            }
            BuiltInRegistries.POTION.listElements().forEach(potion -> {
                var key = potion.key().identifier();
                var displayId = Identifier.fromNamespaceAndPath("toolleveling",
                        option.id.getPath() + "/" + key.getNamespace() + "/" + key.getPath());
                ItemStack bottle = option.part.copy();
                bottle.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS, new PotionContents(potion));
                entries.add(new FletchingOptions(displayId, option.base, bottle, ItemStack.EMPTY,
                        PotionContents.createItemStack(Items.TIPPED_ARROW, potion).copyWithCount(8)));
            });
        }
        return entries;
    }

    public static List<FletchingOptions> hints(boolean modify, ItemStack first, ItemStack second, ItemStack third) {
        return all().stream().filter(entry -> entry.tail.isEmpty() == modify
                && (first.isEmpty() || first.is(entry.base.getItem()))
                && (second.isEmpty() || second.is(entry.part.getItem()))
                && (third.isEmpty() || third.is(entry.tail.getItem()))).toList();
    }

    /** Whether one of the examples uses this item in this place of the Craft tab. */
    static boolean craftPart(int slot, ItemStack stack) {
        return all().stream().anyMatch(entry -> !entry.tail.isEmpty()
                && stack.is((slot == 0 ? entry.base : slot == 1 ? entry.part : entry.tail).getItem()));
    }

    private static List<FletchingOptions> all() {
        List<FletchingOptions> entries = new ArrayList<>();
        if (!FletchingRecipes.enabled()) return entries;
        add(entries, "minecraft:arrow", new ItemStack(Items.FLINT), new ItemStack(Items.STICK),
                new ItemStack(Items.FEATHER), new ItemStack(Items.ARROW, 4));
        add(entries, "minecraft:spectral_arrow", new ItemStack(Items.ARROW), new ItemStack(Items.GLOWSTONE_DUST, 4),
                ItemStack.EMPTY, new ItemStack(Items.SPECTRAL_ARROW, 2));
        for (Item item : List.of(Items.LINGERING_POTION, Items.SPLASH_POTION, Items.POTION)) {
            ItemStack potion = PotionContents.createItemStack(item, Potions.POISON);
            if (FletchingRecipes.potion(potion)) add(entries, "minecraft:tipped_arrow", new ItemStack(Items.ARROW, 8),
                    potion, ItemStack.EMPTY, PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.POISON).copyWithCount(8));
        }
        if (ToolConfig.FLETCHING_ALLOW_FLASKS.get()) {
            for (Item item : List.of(ModItems.POTION_VIAL.get(), ModItems.ELIXIR.get())) {
                ItemStack flask = new ItemStack(item);
                com.dhtdesign.toolleveling.potion.PotionFlaskItem.setCharges(flask, new PotionContents(Potions.POISON), 1);
                add(entries, "minecraft:tipped_arrow", new ItemStack(Items.ARROW, 8), flask, ItemStack.EMPTY,
                        PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.POISON).copyWithCount(8));
            }
        }
        add(entries, "toolleveling:sniper_bolt", new ItemStack(Items.NETHERITE_SCRAP), new ItemStack(Items.IRON_INGOT),
                new ItemStack(Items.FEATHER), new ItemStack(ModItems.SNIPER_BOLT.get(), 8));
        bolt(entries, ModItems.SNIPER_BOLT.get(), Items.IRON_NUGGET, ModItems.ARMOR_PIERCING_BOLT.get());
        bolt(entries, ModItems.SNIPER_BOLT.get(), Items.PACKED_ICE, ModItems.CRYOGENIC_BOLT.get());
        bolt(entries, ModItems.SNIPER_BOLT.get(), Items.GUNPOWDER, ModItems.EXPLOSIVE_BOLT.get());
        bolt(entries, ModItems.SNIPER_BOLT.get(), Items.IRON_BARS, ModItems.FRAGMENTATION_BOLT.get());
        bolt(entries, ModItems.EXPLOSIVE_BOLT.get(), Items.TNT, ModItems.HIGH_EXPLOSIVE_BOLT.get());
        bolt(entries, ModItems.SNIPER_BOLT.get(), Items.COPPER_INGOT, ModItems.HOLLOW_POINT_BOLT.get());
        bolt(entries, ModItems.SNIPER_BOLT.get(), Items.BLAZE_POWDER, ModItems.INCENDIARY_BOLT.get());
        bolt(entries, ModItems.SNIPER_BOLT.get(), Items.REDSTONE, ModItems.SHOCK_BOLT.get());
        return entries;
    }

    private static void bolt(List<FletchingOptions> entries, Item ammo, Item modifier, Item result) {
        add(entries, BuiltInRegistries.ITEM.getKey(result).toString(), new ItemStack(ammo),
                new ItemStack(modifier), ItemStack.EMPTY, new ItemStack(result));
    }

    private static void add(List<FletchingOptions> entries, String key, ItemStack base, ItemStack part,
                            ItemStack tail, ItemStack result) {
        Identifier recipe = Identifier.parse(key);
        if (!FletchingRecipes.allowed(recipe)) return;
        String suffix = recipe.getPath() + "/" + BuiltInRegistries.ITEM.getKey(part.getItem()).getPath();
        result.setCount(Math.min(result.getMaxStackSize(), result.getCount() * FletchingRecipes.multiplier(result)));
        entries.add(new FletchingOptions(Identifier.fromNamespaceAndPath("toolleveling", "fletching/" + suffix),
                base, part, tail, result));
    }
}
