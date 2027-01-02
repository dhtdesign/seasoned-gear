package com.dhtdesign.toolleveling.fletching;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.potion.PotionFlaskItem;
import com.dhtdesign.toolleveling.registry.ModItems;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Everything the Fletching Table can make right now, read from the loaded recipes, so arrows from other mods and data packs
 * are in it too. Only the server knows the recipes; it sends this list to the players (FletchingRecipesPayload).
 * Each entry is tried with FletchingRecipes.find, the same rule the table uses, so the amounts are the real ones.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public final class FletchingRecipeList {
    private FletchingRecipeList() {}

    private static WeakReference<RecipeMap> madeFrom = new WeakReference<>(null);
    private static List<Object> madeWith = List.of();
    private static List<FletchingEntry> entries = List.of();

    /** Kept until the recipes reload or one of the settings below changes. */
    public static List<FletchingEntry> get(ServerLevel level) {
        if (!FletchingRecipes.enabled()) return List.of();
        RecipeMap recipes = level.recipeAccess().recipeMap();
        List<Object> settings = settings();
        if (madeFrom.get() != recipes || !madeWith.equals(settings)) {
            entries = make(level);
            madeFrom = new WeakReference<>(recipes);
            madeWith = settings;
        }
        return entries;
    }

    public static FletchingEntry byId(ServerLevel level, Identifier id) {
        for (FletchingEntry entry : get(level)) {
            if (entry.id().equals(id)) return entry;
        }
        return null;
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        madeFrom = new WeakReference<>(null);
        entries = List.of();
    }

    /** Every setting that changes what the table makes. */
    private static List<Object> settings() {
        return List.of(ToolConfig.FLETCHING_IMPORT_ARROW_RECIPES.get(), ToolConfig.FLETCHING_IMPORT_MODDED_RECIPES.get(),
                ToolConfig.FLETCHING_ALLOW_REGULAR_POTIONS.get(), ToolConfig.FLETCHING_ALLOW_SPLASH_POTIONS.get(),
                ToolConfig.FLETCHING_ALLOW_FLASKS.get(), ToolConfig.ARROW_OUTPUT_MULTIPLIER.get(),
                ToolConfig.SPECTRAL_ARROW_OUTPUT_MULTIPLIER.get(), List.copyOf(ToolConfig.FLETCHING_RECIPE_BLACKLIST.get()));
    }

    /** The Craft tab first, then the Modify tab, and the long row of tipped arrows last. */
    private static List<FletchingEntry> make(ServerLevel level) {
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>(FletchingRecipes.ammoRecipes(level));
        recipes.sort(Comparator.comparingInt(holder -> rank(holder.id().identifier())));
        Map<Identifier, FletchingEntry> made = new LinkedHashMap<>();
        for (int places = 3; places >= 2; places--) {
            if (places == 2) add(made, level, ToolLeveling.id("fletching/spectral_arrow/glowstone_dust"),
                    List.of(List.of(new ItemStack(Items.ARROW)), List.of(new ItemStack(Items.GLOWSTONE_DUST))));
            for (var holder : recipes) {
                Identifier recipe = holder.id().identifier();
                if (!FletchingRecipes.allowed(recipe)) continue;
                List<List<ItemStack>> parts = parts(level, holder.value(), places);
                if (parts == null) continue;
                Identifier id = id(recipe, parts);
                add(made, level, made.containsKey(id) ? ToolLeveling.id(id.getPath() + "/" + recipe.getNamespace() + "/" + recipe.getPath()) : id, parts);
            }
        }
        addTippedArrows(made, level);
        return List.copyOf(made.values());
    }

    private static int rank(Identifier recipe) {
        return recipe.getNamespace().equals("minecraft") ? 0 : recipe.getNamespace().equals(ToolLeveling.MODID) ? 1 : 2;
    }

    /** Minecraft's and our own recipes keep the ids they had before, because EMI saves favorites by id. */
    private static Identifier id(Identifier recipe, List<List<ItemStack>> parts) {
        if (rank(recipe) == 2) return ToolLeveling.id("fletching/" + recipe.getNamespace() + "/" + recipe.getPath());
        return ToolLeveling.id("fletching/" + recipe.getPath() + "/" + BuiltInRegistries.ITEM.getKey(parts.get(1).getFirst().getItem()).getPath());
    }

    /** The items for each place from left to right, or null if this recipe has another shape than the tab. */
    private static List<List<ItemStack>> parts(ServerLevel level, CraftingRecipe recipe, int places) {
        if (recipe instanceof ShapedRecipe shaped) {
            if (shaped.getWidth() != 1 || shaped.getHeight() != places) return null;
        } else if (!(recipe instanceof ShapelessRecipe)) return null;
        List<Ingredient> ingredients = recipe.placementInfo().ingredients();
        if (ingredients.size() != places) return null;
        List<List<ItemStack>> parts = new ArrayList<>();
        for (Ingredient ingredient : ingredients) parts.add(items(level, ingredient));
        if (places == 2) {
            // Ammunition is always on the left, also if a shapeless recipe names it second
            if (recipe instanceof ShapelessRecipe && parts.get(0).stream().noneMatch(FletchingRecipes::ammo)) parts = parts.reversed();
            parts = List.of(parts.get(0).stream().filter(FletchingRecipes::ammo).toList(), parts.get(1));
        }
        return parts.stream().anyMatch(List::isEmpty) ? null : parts;
    }

    private static List<ItemStack> items(ServerLevel level, Ingredient ingredient) {
        // Ingredients of other mods can ask for more than an item, such as an enchantment. Their examples show that.
        var stacks = ingredient.isCustom() ? ingredient.display().resolveForStacks(SlotDisplayContext.fromLevel(level)).stream()
                : ingredient.items().map(ItemStack::new);
        return stacks.filter(stack -> !stack.isEmpty() && stack.isItemEnabled(level.enabledFeatures()) && ingredient.test(stack))
                .map(stack -> stack.copyWithCount(1)).toList();
    }

    /** Asks the table itself what these items make and how many it uses. Nothing is added if it makes nothing. */
    private static void add(Map<Identifier, FletchingEntry> made, ServerLevel level, Identifier id, List<List<ItemStack>> parts) {
        ItemStack[] full = new ItemStack[3];
        for (int i = 0; i < 3; i++) {
            ItemStack example = i < parts.size() ? parts.get(i).getFirst() : ItemStack.EMPTY;
            // More than any recipe needs: the table only looks at whether it is enough
            full[i] = example.isEmpty() ? example : example.copyWithCount(64);
        }
        var batch = FletchingRecipes.find(level, parts.size() == 2, full[0], full[1], full[2]);
        if (batch == null) return;
        int[] amounts = {batch.first(), batch.second(), batch.third()};
        List<List<ItemStack>> counted = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            int amount = amounts[i];
            counted.add(parts.get(i).stream().map(stack -> stack.copyWithCount(amount)).toList());
        }
        made.putIfAbsent(id, new FletchingEntry(id, List.copyOf(counted), batch.result()));
    }

    /** One entry for every potion and every kind of bottle, so a search for an effect finds its own arrow. */
    private static void addTippedArrows(Map<Identifier, FletchingEntry> made, ServerLevel level) {
        List<Item> bottles = new ArrayList<>(List.of(Items.LINGERING_POTION, Items.SPLASH_POTION, Items.POTION));
        bottles.add(ModItems.POTION_VIAL.get());
        bottles.add(ModItems.ELIXIR.get());
        for (Item item : bottles) {
            String path = "fletching/tipped_arrow/" + BuiltInRegistries.ITEM.getKey(item).getPath() + "/";
            BuiltInRegistries.POTION.listElements().forEach(potion -> {
                ItemStack bottle = new ItemStack(item);
                PotionContents contents = new PotionContents(potion);
                if (!(item instanceof PotionFlaskItem)) bottle.set(DataComponents.POTION_CONTENTS, contents);
                else if (contents.hasEffects()) PotionFlaskItem.setCharges(bottle, contents, 1); // nothing else goes into a vial or flask
                if (!FletchingRecipes.potion(bottle)) return;
                Identifier key = potion.key().identifier();
                add(made, level, ToolLeveling.id(path + key.getNamespace() + "/" + key.getPath()),
                        List.of(List.of(new ItemStack(Items.ARROW)), List.of(bottle)));
            });
        }
    }
}
