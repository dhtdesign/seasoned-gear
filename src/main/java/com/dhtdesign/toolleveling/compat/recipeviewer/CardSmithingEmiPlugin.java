package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.registry.ModItems;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

/** Separate linked previews for the universal Smithing Table upgrade recipe. */
@EmiEntrypoint
public final class CardSmithingEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        EmiStack station = EmiStack.of(Items.SMITHING_TABLE);
        EmiRecipeCategory category = new EmiRecipeCategory(CardSmithingRecipes.CATEGORY, station);
        registry.addCategory(category);
        registry.addWorkstation(category, station);
        // EMI applies this filter after registration, so the built-in universal preview is removed regardless of plugin order.
        registry.removeRecipes(recipe -> CardSmithingRecipes.UNIVERSAL_ID.equals(recipe.getId()));
        for (CardSmithingRecipes.Entry entry : CardSmithingRecipes.all()) {
            registry.addRecipe(new Recipe(category, entry));
        }
    }

    private static final class Recipe extends BasicEmiRecipe {
        private record Pair(EmiStack base, EmiStack upgraded) {}
        private final List<Pair> variants;
        private final int seed;

        Recipe(EmiRecipeCategory category, CardSmithingRecipes.Entry recipe) {
            super(category, Identifier.fromNamespaceAndPath(recipe.id().getNamespace(), "/" + recipe.id().getPath()),
                    CardSmithingRecipes.WIDTH, CardSmithingRecipes.HEIGHT);
            seed = recipe.id().hashCode();
            variants = recipe.variants().stream().map(v -> new Pair(EmiStack.of(v.base()), EmiStack.of(v.upgraded()))).toList();
            inputs.add(EmiStack.of(ModItems.UPGRADE_TEMPLATE.get()));
            inputs.add(EmiIngredient.of(variants.stream().map(Pair::base).toList()));
            inputs.add(EmiStack.of(recipe.card()));
            outputs.addAll(variants.stream().map(Pair::upgraded).toList());
        }

        /** The alternatives are mutually exclusive and the operation changes an existing item. */
        @Override public boolean supportsRecipeTree() { return false; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(inputs.get(0), 2, 3);
            widgets.addGeneratedSlot(random -> variants.get(random.nextInt(variants.size())).base(), seed, 24, 3);
            widgets.addSlot(inputs.get(2), 46, 3);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 72, 4);
            widgets.addGeneratedSlot(random -> variants.get(random.nextInt(variants.size())).upgraded(), seed, 102, 3).recipeContext(this);
        }
    }
}
