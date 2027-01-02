package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.fletching.FletchingOptions;
import com.dhtdesign.toolleveling.fletching.FletchingRecipes;
import net.minecraft.world.item.Items;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.Identifier;

/** Discovered by EMI only when it is installed. */
@EmiEntrypoint
public final class FletchingEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        if (!FletchingRecipes.enabled()) return;
        registry.removeRecipes(recipe -> FletchingRecipes.isBoltGridRecipe(recipe.getId()));
        EmiStack station = EmiStack.of(Items.FLETCHING_TABLE);
        EmiRecipeCategory category = new EmiRecipeCategory(FletchingOptions.CATEGORY, station);
        registry.addCategory(category);
        registry.addWorkstation(category, station);
        for (FletchingOptions entry : FletchingOptions.viewerEntries()) {
            registry.addRecipe(new Recipe(category, entry));
        }
    }

    private static final class Recipe extends BasicEmiRecipe {
        Recipe(EmiRecipeCategory category, FletchingOptions recipe) {
            super(category, Identifier.fromNamespaceAndPath(recipe.id().getNamespace(), "/" + recipe.id().getPath()), 124, 24);
            inputs.add(EmiStack.of(recipe.base()));
            inputs.add(EmiStack.of(recipe.part()));
            if (!recipe.tail().isEmpty()) inputs.add(EmiStack.of(recipe.tail()));
            outputs.add(EmiStack.of(recipe.result()));
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(inputs.get(0), 2, 2);
            widgets.addSlot(inputs.get(1), 24, 2);
            if (inputs.size() == 3) widgets.addSlot(inputs.get(2), 46, 2);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 72, 3);
            widgets.addSlot(outputs.getFirst(), 98, 0).large(true).recipeContext(this);
        }
    }
}
