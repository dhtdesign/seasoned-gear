package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.ToolLeveling;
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
import net.minecraft.world.item.Items;

@EmiEntrypoint
public final class ChargingEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        add(registry, ChargingRecipes.UNRAVELING, EmiStack.of(ModItems.UNRAVELING_CARD.get()), ChargingRecipes.unraveling());
        add(registry, ChargingRecipes.KITS, EmiStack.of(ModItems.REPAIR_KIT.get()), ChargingRecipes.kits());
        add(registry, ChargingRecipes.BOTTLES, EmiStack.of(ModItems.POTION_VIAL.get()), ChargingRecipes.bottles());
    }

    private static void add(EmiRegistry registry, Identifier id, EmiStack icon, List<ChargingRecipes.Entry> rows) {
        var category = new EmiRecipeCategory(id, icon);
        registry.addCategory(category);
        registry.addWorkstation(category, EmiStack.of(Items.CRAFTING_TABLE));
        for (var row : rows) registry.addRecipe(new Recipe(category, row));
    }

    private static final class Recipe extends BasicEmiRecipe {
        private final List<EmiStack> materials;
        private final List<EmiStack> results;
        private final int seed;
        private final Component gain, hint;

        Recipe(EmiRecipeCategory category, ChargingRecipes.Entry row) {
            super(category, ToolLeveling.id("/" + row.id().getPath()),
                    ChargingRecipes.WIDTH, ChargingRecipes.HEIGHT);
            materials = row.materials().stream().map(stack -> EmiStack.of(stack)).toList();
            results = row.results().stream().map(stack -> EmiStack.of(stack)).toList();
            inputs.add(EmiStack.of(row.container()));
            inputs.add(EmiIngredient.of(materials));
            outputs.addAll(results);
            seed = row.id().hashCode();
            gain = row.gain();
            hint = row.hint();
        }

        @Override public boolean supportsRecipeTree() { return false; }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(inputs.getFirst(), 10, 3);
            widgets.addTexture(EmiTexture.PLUS, 32, 6);
            widgets.addTexture(EmiTexture.EMPTY_ARROW, 78, 4);
            if (results.size() > 1) {
                // Both slots sample the same index, even for potions with the same base item.
                widgets.addGeneratedSlot(r -> materials.get(r.nextInt(materials.size())), seed, 50, 3);
                widgets.addGeneratedSlot(r -> results.get(r.nextInt(results.size())), seed, 116, 3).recipeContext(this);
            } else {
                widgets.addSlot(inputs.get(1), 50, 3);
                widgets.addSlot(results.getFirst(), 116, 3).recipeContext(this);
            }
            var font = Minecraft.getInstance().font;
            widgets.addText(gain, (getDisplayWidth() - font.width(gain)) / 2, 26, ChargingRecipes.GREEN, false);
            widgets.addText(hint, (getDisplayWidth() - font.width(hint)) / 2, 38, 0xFF404040, false);
        }
    }
}
