package com.dhtdesign.toolleveling.fletching;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/** Pick one destination on the server. Never spill a full stack into another ingredient slot. */
final class FletchingTransfer {
    private FletchingTransfer() {}

    static int destination(ServerLevel level, Container inputs, boolean modify, ItemStack stack) {
        if (modify) {
            // Tipping and spectral recipes expand to a 3x3 grid before crafting.
            int slot = FletchingRecipes.ammo(stack) ? 0 : 1;
            if (!fits(inputs.getItem(slot), stack)) return -1;
            ItemStack ammo = slot == 0 ? stack : inputs.getItem(0);
            ItemStack part = slot == 1 ? stack : inputs.getItem(1);
            if (ammo.isEmpty() || ammo.is(Items.ARROW)) {
                if ((part.isEmpty() || part.is(Items.GLOWSTONE_DUST)) && enabled("spectral_arrow")) return slot;
                if ((part.isEmpty() || FletchingRecipes.potion(part)) && enabled("tipped_arrow")) return slot;
            }
        }

        int count = modify ? 2 : 3;
        for (var holder : level.recipeAccess().recipeMap().byType(RecipeType.CRAFTING)) {
            var recipe = holder.value();
            if (recipe instanceof ShapedRecipe shaped) {
                if (shaped.getWidth() != 1 || shaped.getHeight() != count) continue;
            } else if (!(recipe instanceof ShapelessRecipe)) continue;
            List<Ingredient> parts = recipe.placementInfo().ingredients();
            if (parts.size() != count || !FletchingRecipes.allowed(holder.id().identifier())) continue;
            // Shapeless conversions can list the modifier before the ammunition.
            if (modify && recipe instanceof ShapelessRecipe) {
                ItemStack ammo = FletchingRecipes.ammo(stack) ? stack : inputs.getItem(0);
                ItemStack part = FletchingRecipes.ammo(stack) ? inputs.getItem(1) : stack;
                if ((!ammo.isEmpty() && !parts.get(0).test(ammo)) || (!part.isEmpty() && !parts.get(1).test(part))) {
                    parts = List.of(parts.get(1), parts.get(0));
                }
            }
            for (int slot = 0; slot < count; slot++) {
                if (modify && (slot == 0) != FletchingRecipes.ammo(stack)) continue;
                if (!fits(inputs.getItem(slot), stack) || !parts.get(slot).test(stack)) continue;
                CraftingInput sample = sample(inputs, parts, slot, stack);
                if (sample == null) continue;
                boolean matches = recipe instanceof BoltRecipe base ? base.matchesStation(sample, level)
                        : recipe instanceof BoltConversion bolt ? bolt.matchesStation(sample, level)
                        : recipe.matches(sample, level);
                if (!matches) continue;
                ItemStack result = recipe.assemble(sample);
                if (FletchingRecipes.ammo(result) && result.isItemEnabled(level.enabledFeatures())
                        && !result.is(Items.TIPPED_ARROW) && !result.is(Items.SPECTRAL_ARROW)) return slot;
            }
        }
        return -1;
    }

    /** Whether any arrow or bolt recipe uses this item in this place of the Craft tab, whatever is in the other places. */
    static boolean accepts(ServerLevel level, int slot, ItemStack stack) {
        Container none = new SimpleContainer(3);
        for (var holder : level.recipeAccess().recipeMap().byType(RecipeType.CRAFTING)) {
            var recipe = holder.value();
            boolean shapeless = recipe instanceof ShapelessRecipe;
            if (!shapeless && !(recipe instanceof ShapedRecipe shaped && shaped.getWidth() == 1 && shaped.getHeight() == 3)) continue;
            List<Ingredient> parts = recipe.placementInfo().ingredients();
            if (parts.size() != 3 || !FletchingRecipes.allowed(holder.id().identifier())) continue;
            for (int part = 0; part < 3; part++) {
                // A shapeless recipe has no order, so its parts fit in every place.
                if (!shapeless && part != slot || !parts.get(part).test(stack)) continue;
                CraftingInput sample = sample(none, parts, part, stack);
                if (sample == null || !(recipe instanceof BoltRecipe bolt ? bolt.matchesStation(sample, level) : recipe.matches(sample, level))) continue;
                ItemStack result = recipe.assemble(sample);
                if (FletchingRecipes.ammo(result) && result.isItemEnabled(level.enabledFeatures())
                        && !result.is(Items.TIPPED_ARROW) && !result.is(Items.SPECTRAL_ARROW)) return true;
            }
        }
        return false;
    }

    private static boolean enabled(String path) {
        return FletchingRecipes.allowed(net.minecraft.resources.Identifier.withDefaultNamespace(path));
    }

    private static boolean fits(ItemStack current, ItemStack incoming) {
        return current.isEmpty() || ItemStack.isSameItemSameComponents(current, incoming)
                && current.getCount() < current.getMaxStackSize();
    }

    /** Fill missing positions with representative ingredients only for checking the output type. */
    private static CraftingInput sample(Container inputs, List<Ingredient> parts, int slot, ItemStack incoming) {
        List<ItemStack> grid = new ArrayList<>(parts.size());
        for (int i = 0; i < parts.size(); i++) {
            Ingredient ingredient = parts.get(i);
            ItemStack item = i == slot ? incoming : inputs.getItem(i);
            if (item.isEmpty()) {
                item = ingredient.items().map(holder -> holder.value().getDefaultInstance())
                        .filter(ingredient::test).findFirst().orElse(ItemStack.EMPTY);
            }
            if (item.isEmpty() || !ingredient.test(item)) return null;
            grid.add(item.copyWithCount(1));
        }
        return CraftingInput.of(1, parts.size(), grid);
    }
}
