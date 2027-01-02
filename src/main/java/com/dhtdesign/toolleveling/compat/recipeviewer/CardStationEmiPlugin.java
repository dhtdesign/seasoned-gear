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
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Discovered by EMI only when it is installed. */
@EmiEntrypoint
public final class CardStationEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        EmiStack station = EmiStack.of(ModItems.CARD_STATION.get());
        EmiRecipeCategory category = new EmiRecipeCategory(CardStationRecipes.CATEGORY, station);
        registry.addCategory(category);
        registry.addWorkstation(category, station);
        for (CardStationRecipes.Entry entry : CardStationRecipes.all()) {
            registry.addRecipe(new Recipe(category, entry));
        }
        EmiRecipeCategory removal = new EmiRecipeCategory(CardRemovalRecipes.CATEGORY, EmiStack.of(ModItems.AREA_MINING_CARD.get()));
        registry.addCategory(removal);
        registry.addWorkstation(removal, station);
        for (CardRemovalRecipes.Entry entry : CardRemovalRecipes.all()) {
            registry.addRecipe(new RemovalRecipe(removal, entry));
        }
    }

    private static final class Recipe extends BasicEmiRecipe {
        private final CardStationRecipes.Entry recipe;
        Recipe(EmiRecipeCategory category, CardStationRecipes.Entry recipe) {
            super(category, Identifier.fromNamespaceAndPath(recipe.id().getNamespace(), "/" + recipe.id().getPath()), 124, 46);
            this.recipe = recipe;
            inputs.add(EmiStack.of(recipe.gear()));
            if (!recipe.upgrade().isEmpty()) inputs.add(EmiStack.of(recipe.upgrade()));
            if (!recipe.template().isEmpty()) inputs.add(EmiStack.of(recipe.template()));
            outputs.add(EmiStack.of(recipe.result()));
        }

        /** An in-place operation, not a way to craft more copies of the input gear. */
        @Override public boolean supportsRecipeTree() { return false; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(inputs.get(0), 2, 2);
            if (inputs.size() > 1) widgets.addSlot(inputs.get(1), 24, 2);
            if (inputs.size() == 3) widgets.addSlot(inputs.get(2), 46, 2);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 72, 3);
            widgets.addSlot(outputs.getFirst(), 98, 0).large(true).recipeContext(this);
            Component hint = recipe.hint();
            Component note = recipe.note();
            widgets.addText(note, (getDisplayWidth() - Minecraft.getInstance().font.width(note)) / 2, 35, 0xFF404040, false);
            int x = (getDisplayWidth() - Minecraft.getInstance().font.width(hint)) / 2;
            widgets.addText(hint, x, 24, 0xFF404040, false);
        }
    }

    private static final class RemovalRecipe extends BasicEmiRecipe {
        private record Pair(EmiStack equipped, EmiStack returned) {}
        private final List<Pair> variants;
        private final int seed;

        RemovalRecipe(EmiRecipeCategory category, CardRemovalRecipes.Entry recipe) {
            super(category, Identifier.fromNamespaceAndPath(recipe.id().getNamespace(), "/" + recipe.id().getPath()),
                    CardRemovalRecipes.WIDTH, CardRemovalRecipes.HEIGHT);
            seed = recipe.id().hashCode();
            variants = recipe.variants().stream().map(variant -> {
                EmiStack returned = EmiStack.of(variant.returned());
                // Returning the original gear is a remainder, not a second craftable copy of it.
                return new Pair(EmiStack.of(variant.equipped()).setRemainder(returned), returned);
            }).toList();
            inputs.add(EmiIngredient.of(variants.stream().map(Pair::equipped).toList()));
            inputs.add(EmiStack.of(CardRemovalRecipes.payment()));
            outputs.add(EmiStack.of(recipe.card()));
        }

        @Override public boolean supportsRecipeTree() { return false; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            // The generated slots use the same seed and ordered list, so both show the same gear.
            widgets.addGeneratedSlot(random -> variants.get(random.nextInt(variants.size())).equipped(), seed, 1, 3);
            widgets.addSlot(inputs.get(1), 21, 3);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 40, 4);
            widgets.addGeneratedSlot(random -> variants.get(random.nextInt(variants.size())).returned(), seed, 66, 3);
            widgets.addTexture(EmiTexture.PLUS, 87, 7);
            widgets.addSlot(outputs.getFirst(), 102, 3).recipeContext(this);
            var font = Minecraft.getInstance().font;
            Component cost = CardRemovalRecipes.costText();
            Component hint = CardRemovalRecipes.hint();
            widgets.addText(cost, (getDisplayWidth() - font.width(cost)) / 2, 26, 0xFF276A24, false);
            widgets.addText(hint, (getDisplayWidth() - font.width(hint)) / 2, 38, 0xFF404040, false);
        }
    }
}
