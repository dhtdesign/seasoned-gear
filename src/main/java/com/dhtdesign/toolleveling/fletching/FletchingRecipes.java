package com.dhtdesign.toolleveling.fletching;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

public final class FletchingRecipes {
    private FletchingRecipes() {}

    public static boolean enabled() {
        return ToolConfig.isLoaded() && ToolConfig.ENABLE_FLETCHING_TABLE.get();
    }

    public static boolean gridAllowed() {
        return ToolConfig.isLoaded() && !ToolConfig.ENABLE_FLETCHING_TABLE.get();
    }

    /** Only the original grid IDs. Fletching previews use a separate path. */
    public static boolean isBoltGridRecipe(Identifier id) {
        if (id == null || !id.getNamespace().equals(ToolLeveling.MODID)) return false;
        return switch (id.getPath()) {
            case "armor_piercing_bolt", "cryogenic_bolt", "explosive_bolt",
                 "fragmentation_bolt", "high_explosive_bolt", "hollow_point_bolt",
                 "incendiary_bolt", "shock_bolt", "sniper_bolt" -> true;
            default -> false;
        };
    }

    public static boolean allowed(Identifier id) {
        return enabled() && !ToolConfig.FLETCHING_RECIPE_BLACKLIST.get().contains(id.toString())
                && (id.getNamespace().equals(ToolLeveling.MODID) ||
                    ToolConfig.FLETCHING_IMPORT_ARROW_RECIPES.get() &&
                    (id.getNamespace().equals("minecraft") || ToolConfig.FLETCHING_IMPORT_MODDED_RECIPES.get()));
    }

    public static boolean potion(ItemStack stack) {
        return stack.is(Items.LINGERING_POTION)
                || ToolConfig.FLETCHING_ALLOW_REGULAR_POTIONS.get() && stack.is(Items.POTION)
                || ToolConfig.FLETCHING_ALLOW_SPLASH_POTIONS.get() && stack.is(Items.SPLASH_POTION)
                || ToolConfig.FLETCHING_ALLOW_FLASKS.get() && stack.getItem() instanceof PotionFlaskItem && PotionFlaskItem.hasDrink(stack);
    }

    public static boolean ammo(ItemStack stack) {
        return stack.getItem() instanceof ArrowItem || stack.is(ItemTags.ARROWS);
    }

    public static int multiplier(ItemStack result) {
        if (result.is(Items.TIPPED_ARROW) || SpecialBoltItem.isBolt(result)) return 1;
        if (result.is(Items.SPECTRAL_ARROW)) return ToolConfig.SPECTRAL_ARROW_OUTPUT_MULTIPLIER.get();
        return result.is(Items.ARROW) || result.tags().anyMatch(t -> t.location().toString().equals("toolleveling:fletching_bonus_ammunition"))
                ? ToolConfig.ARROW_OUTPUT_MULTIPLIER.get() : 1;
    }

    // The recipes that can make ammunition, for the recipes that are loaded now. After a reload the game has a new RecipeMap.
    private static WeakReference<RecipeMap> listedFrom = new WeakReference<>(null);
    private static List<RecipeHolder<CraftingRecipe>> ammoRecipes = List.of();

    /** Every crafting recipe that could make an arrow or bolt, in the game's order. Only on the server. */
    static List<RecipeHolder<CraftingRecipe>> ammoRecipes(ServerLevel level) {
        RecipeMap recipes = level.recipeAccess().recipeMap();
        if (listedFrom.get() != recipes) {
            ammoRecipes = recipes.byType(RecipeType.CRAFTING).stream().filter(holder -> canMakeAmmo(holder.value())).toList();
            listedFrom = new WeakReference<>(recipes);
        }
        return ammoRecipes;
    }

    /** Only Minecraft's two normal kinds always have the same result. All others stay in the list, because their result depends on the items. */
    private static boolean canMakeAmmo(CraftingRecipe recipe) {
        if (recipe.getClass() != ShapedRecipe.class && recipe.getClass() != ShapelessRecipe.class) return true;
        return ammo(recipe.assemble(CraftingInput.EMPTY));
    }

    public record Batch(ItemStack result, int first, int second, int third, List<ItemStack> returns) {}

    /** Expand counted inputs to the original recipe grid. Only the server consumes the actual stacks. */
    public static Batch find(ServerLevel level, boolean modify, ItemStack a, ItemStack b, ItemStack c) {
        if (!enabled() || a.isEmpty() || b.isEmpty() || modify != c.isEmpty()) return null;
        if (modify && !ammo(a)) return null;
        boolean tipped = modify && a.is(Items.ARROW) && potion(b);
        boolean spectral = modify && a.is(Items.ARROW) && b.is(Items.GLOWSTONE_DUST);
        int first = tipped ? 8 : 1;
        int second = spectral ? 4 : 1;
        if (a.getCount() < first || b.getCount() < second) return null;
        ItemStack unit = a.copyWithCount(1);
        ItemStack part = b.copyWithCount(1);
        ItemStack empty = ItemStack.EMPTY;
        CraftingInput input;
        if (tipped) {
            var contents = b.get(DataComponents.POTION_CONTENTS);
            if (contents == null) return null;
            ItemStack bottle = new ItemStack(Items.LINGERING_POTION);
            bottle.set(DataComponents.POTION_CONTENTS, contents);
            input = CraftingInput.of(3, 3, List.of(unit,unit,unit,unit,bottle,unit,unit,unit,unit));
        } else if (spectral) {
            input = CraftingInput.of(3, 3, List.of(empty,part,empty,part,unit,part,empty,part,empty));
        } else {
            input = modify ? CraftingInput.of(1, 2, List.of(unit, part))
                    : CraftingInput.of(1, 3, List.of(unit, part, c.copyWithCount(1)));
        }
        for (var holder : ammoRecipes(level)) {
            CraftingRecipe recipe = holder.value();
            if (recipe instanceof BoltRecipe base) {
                if (modify || !base.matchesStation(input, level)) continue;
            } else if (recipe instanceof BoltConversion conversion) {
                if (!modify || !conversion.matchesStation(input, level)) continue;
            } else if (!recipe.matches(input, level)) continue;
            if (!allowed(holder.id().identifier())) continue;
            ItemStack output = recipe.assemble(input);
            if (!output.isItemEnabled(level.enabledFeatures()) || !ammo(output) || output.is(Items.TIPPED_ARROW) != tipped || output.is(Items.SPECTRAL_ARROW) != spectral) continue;
            if (tipped && output.getCount() != 8) continue;
            if (!modify || spectral) output.setCount(Math.min(output.getMaxStackSize(), output.getCount() * multiplier(output)));
            List<ItemStack> returns = new ArrayList<>(recipe.getRemainingItems(input));
            if (tipped && b.getItem() instanceof PotionFlaskItem) {
                ItemStack flask = b.copyWithCount(1);
                int left = PotionFlaskItem.getCharges(b) - 1;
                if (left == 0) PotionFlaskItem.clear(flask);
                else flask.set(com.dhtdesign.toolleveling.registry.ModComponents.POTION_CHARGES.get(), left);
                returns.set(4, flask);
            }
            return new Batch(output, first, second, modify ? 0 : 1, returns);
        }
        return null;
    }
}
