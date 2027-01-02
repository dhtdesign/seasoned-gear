package com.dhtdesign.toolleveling.compat.guideme;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingSync;
import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingRecipe;
import com.dhtdesign.toolleveling.compat.recipeviewer.CardStationRecipes;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.fletching.FletchingOptions;
import com.dhtdesign.toolleveling.fletching.FletchingRecipes;
import com.dhtdesign.toolleveling.potion.PotionChargeRecipe;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.repair.RepairKitChargeRecipe;
import com.dhtdesign.toolleveling.tome.MasteryTomeRecipe;
import com.dhtdesign.toolleveling.toolkit.Workstation;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import guideme.document.block.LytBlockContainer;
import guideme.document.block.LytSlotGrid;
import guideme.document.block.recipes.LytStandardRecipeBox;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.*;

/** These holders belong only to the guide layout. They never enter the recipe manager. */
public final class GuidePanels {
    private GuidePanels() {}

    public static boolean append(LytBlockContainer parent, MdxJsxElementFields tag) {
        String id = tag.getAttributeString("id", "");
        if (!id.startsWith("toolleveling:")) return false;
        // A disabled table restores the real grid recipe, including data pack overrides.
        if ("bolt".equals(tag.getAttributeString("seasoned", ""))) {
            if (!FletchingRecipes.enabled()) return false;
            id = "toolleveling:guide/ammo/" + Identifier.parse(id).getPath();
        }
        if (!id.startsWith("toolleveling:guide/")) return false;
        String key = id.substring("toolleveling:guide/".length());
        try {
            if (key.equals("unraveling/all")) {
                // Collapse only our bundled dye variants. Keep custom datapack recipes visible.
                var rows = UnravelingSync.examples().stream().filter(row -> {
                    var keyId = row.id();
                    return !ToolLeveling.MODID.equals(keyId.getNamespace())
                            || !keyId.getPath().matches("unraveling/(orange|magenta|light_blue|yellow|lime|pink|gray|light_gray|cyan|purple|blue|brown|green|red|black)_(banner|bed|carpet)");
                }).toList();
                for (var row : rows) {
                    var items = new ItemStack[1 + row.count()];
                    items[0] = UnravelingRecipe.shears();
                    var material = row.materials().stream().filter(stack -> stack.getItem() == Items.WOOL.white())
                            .findFirst().orElse(row.materials().getFirst());
                    Arrays.fill(items, 1, items.length, material);
                    var display = new Panel(Items.CRAFTING_TABLE, "Unraveling (" + row.wear() + " durability)",
                            Math.min(3, items.length), items, row.result());
                    parent.append(display.box(row.id()));
                }
                return !rows.isEmpty();
            }
            var panel = example(key, tag);
            if (panel == null) return false;
            parent.append(panel.box(Identifier.parse(id)));
            return true;
        } catch (RuntimeException | LinkageError error) {
            System.getLogger("Seasoned Gear").log(System.Logger.Level.WARNING, "Guide preview " + id, error);
            return false; // GuideME renders the tag's fallback text.
        }
    }

    private record Panel(Item icon, String title, int width, ItemStack[] inputs, ItemStack... outputs) {
        private static LytSlotGrid grid(int columns, ItemStack[] stacks) {
            var grid = new LytSlotGrid(columns, (stacks.length + columns - 1) / columns);
            grid.setRenderEmptySlots(true);
            for (int i = 0; i < stacks.length; i++) {
                if (!stacks[i].isEmpty()) grid.setItem(i % columns, i / columns,
                        ItemStackTemplate.fromNonEmptyStack(stacks[i]));
            }
            return grid;
        }

        LytStandardRecipeBox<?> box(Identifier id) {
            var ingredients = Arrays.stream(inputs).filter(s -> !s.isEmpty())
                    .map(s -> Ingredient.of(s.getItem())).toList();
            var preview = new ShapelessRecipe(new Recipe.CommonInfo(false),
                    new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                    ItemStackTemplate.fromNonEmptyStack(outputs[0]), ingredients);
            var holder = new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), preview);
            return LytStandardRecipeBox.builder().icon(icon).title(title)
                    .input(grid(width, inputs)).output(grid(outputs.length, outputs)).build(holder);
        }
    }

    private static ItemStack stack(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(name)));
    }

    private static Panel example(String key, MdxJsxElementFields tag) {
        String[] parts = key.split("/");
        String name = parts[1];
        return switch (parts[0]) {
            case "ammo" -> ammo(name);
            case "brew" -> {
                ItemStack bottle = name.equals("base_weapon_oil")
                        ? PotionContents.createItemStack(Items.POTION, Potions.WATER)
                        : stack("toolleveling:" + (name.startsWith("concentrated_")
                                ? name.substring("concentrated_".length()) : "base_weapon_oil"));
                var oil = stack("toolleveling:" + name);
                yield new Panel(Items.BREWING_STAND, "Brewing", 3, new ItemStack[]{
                        ItemStack.EMPTY, stack(tag.getAttributeString("reagent", "")), ItemStack.EMPTY,
                        bottle, bottle, bottle}, oil, oil, oil);
            }
            case "charge" -> {
                var base = stack("toolleveling:" + name);
                var material = name.endsWith("repair_kit") ? new ItemStack(Items.IRON_INGOT)
                        : name.equals("elixir") ? stack("toolleveling:venom_oil")
                        : PotionContents.createItemStack(Items.POTION, Potions.HEALING);
                var input = CraftingInput.of(2, 1, java.util.List.of(base, material));
                CraftingRecipe recipe = name.endsWith("repair_kit")
                        ? RepairKitChargeRecipe.INSTANCE : PotionChargeRecipe.INSTANCE;
                if (!recipe.matches(input, Minecraft.getInstance().level)) yield null;
                yield new Panel(Items.CRAFTING_TABLE, "Crafting", 2,
                        new ItemStack[]{base, material, ItemStack.EMPTY, ItemStack.EMPTY}, recipe.assemble(input));
            }
            case "station" -> CardStationRecipes.all().stream()
                    .filter(e -> e.upgrade().is(stack("toolleveling:" + name).getItem())
                            && e.gear().is(stack("toolleveling:" + parts[2]).getItem()))
                    .map(e -> new Panel(ModItems.CARD_STATION.get(), "Card Station · Upgrades", 3,
                            new ItemStack[]{e.gear(), e.upgrade(), e.template()}, e.result()))
                    .findFirst().orElse(null);
            case "salvage" -> CardStationRecipes.salvage().stream().findFirst()
                    .map(e -> new Panel(ModItems.CARD_STATION.get(), "Card Station · Salvage", 1,
                            new ItemStack[]{e.gear()}, e.result())).orElse(null);
            case "mastery" -> {
                if (ToolConfig.isLoaded() && !ToolConfig.MASTERY_TOME_ENABLED.get()) yield null;
                var e = CardStationRecipes.mastery();
                yield new Panel(ModItems.CARD_STATION.get(), "Card Station · Mastery", 2,
                        new ItemStack[]{e.gear(), e.upgrade()}, e.result());
            }
            case "tome" -> {
                var input = new SmithingRecipeInput(ItemStack.EMPTY, new ItemStack(Items.DIAMOND_PICKAXE),
                        new ItemStack(ModItems.MASTERY_TOME.get()));
                if (!MasteryTomeRecipe.INSTANCE.matches(input, Minecraft.getInstance().level)) yield null;
                yield new Panel(Items.SMITHING_TABLE, "Smithing", 3,
                        new ItemStack[]{input.template(), input.base(), input.addition()},
                        MasteryTomeRecipe.INSTANCE.assemble(input));
            }
            case "toolkit" -> {
                for (var station : Workstation.values()) {
                    if (station.getSerializedName().equals(name) && station.isEnabled())
                        yield smith(new ItemStack(ModItems.UTILITY_TOOLKIT.get()), new ItemStack(station.item()), false);
                }
                yield null;
            }
            case "card", "remove" -> {
                var gear = parts[2].equals("shears") ? new ItemStack(Items.SHEARS)
                        : parts[2].equals("crossbow") ? new ItemStack(Items.CROSSBOW)
                        : stack("minecraft:diamond_" + parts[2]);
                if (name.equals("creative_flight_card")) {
                    var flight = UpgradeCards.forCard(new ItemStack(ModItems.FLIGHT_CARD.get()), gear);
                    if (flight == null) yield null;
                    flight.apply().accept(gear);
                }
                yield smith(gear, stack("toolleveling:" + name), parts[0].equals("remove"));
            }
            default -> null;
        };
    }

    private static Panel smith(ItemStack gear, ItemStack addition, boolean remove) {
        var card = UpgradeCards.forCard(addition, gear);
        if (card == null || card.alreadyHas().test(gear)) return null;
        var upgraded = gear.copy();
        card.apply().accept(upgraded);
        if (!card.alreadyHas().test(upgraded)) return null;
        if (remove) {
            if (!UpgradeCards.removable(upgraded).contains(card)) return null;
            var returned = upgraded.copy();
            card.takeOff().accept(returned);
            return new Panel(ModItems.CARD_STATION.get(), "Card Station · Cards", 2,
                    new ItemStack[]{upgraded, com.dhtdesign.toolleveling.cardstation.StationRules.fragments(
                            ToolConfig.CARD_REMOVAL_FRAGMENT_COST.get())}, returned, addition);
        }
        return new Panel(Items.SMITHING_TABLE, "Smithing", 3,
                new ItemStack[]{new ItemStack(ModItems.UPGRADE_TEMPLATE.get()), gear, addition}, upgraded);
    }

    private static Panel ammo(String name) {
        boolean craft = name.equals("arrow") || name.equals("sniper_bolt");
        for (var e : FletchingOptions.hints(!craft, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY)) {
            if (!BuiltInRegistries.ITEM.getKey(e.result().getItem()).getPath().equals(name)) continue;
            return new Panel(Items.FLETCHING_TABLE, craft ? "Fletching Table · Craft" : "Fletching Table · Modify",
                    craft ? 3 : 2, craft ? new ItemStack[]{e.base(), e.part(), e.tail()}
                            : new ItemStack[]{e.base(), e.part()}, e.result());
        }
        return null;
    }
}
