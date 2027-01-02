package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.fletching.FletchingEntry;
import com.dhtdesign.toolleveling.fletching.FletchingFill;
import com.dhtdesign.toolleveling.fletching.FletchingMenu;
import com.dhtdesign.toolleveling.fletching.FletchingOptions;
import com.dhtdesign.toolleveling.fletching.FletchingRecipes;
import com.dhtdesign.toolleveling.network.fletching.FletchingRecipesPayload;
import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.Identifier;

/** Discovered by EMI only when it is installed. */
@EmiEntrypoint
public final class FletchingEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        FletchingPage.openEmi = null;
        if (!FletchingRecipes.enabled()) return;
        registry.removeRecipes(recipe -> FletchingRecipes.isBoltGridRecipe(recipe.getId()));
        EmiStack station = EmiStack.of(Items.FLETCHING_TABLE);
        EmiRecipeCategory category = new EmiRecipeCategory(FletchingOptions.CATEGORY, station);
        registry.addCategory(category);
        registry.addWorkstation(category, station);
        for (FletchingEntry entry : FletchingRecipesPayload.received()) {
            registry.addRecipe(new Recipe(category, entry));
        }
        registry.addRecipeHandler(ModMenus.FLETCHING, new FillHandler());
        FletchingPage.openEmi = () -> EmiApi.displayRecipeCategory(category);
    }

    private static final class Recipe extends BasicEmiRecipe {
        private final FletchingEntry entry;

        Recipe(EmiRecipeCategory category, FletchingEntry entry) {
            super(category, Identifier.fromNamespaceAndPath(entry.id().getNamespace(), "/" + entry.id().getPath()), 124, 24);
            this.entry = entry;
            for (var part : entry.parts()) inputs.add(EmiIngredient.of(part.stream().map(EmiStack::of).toList()));
            outputs.add(EmiStack.of(entry.result()));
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

    /** The "+" button. EMI's own handler can't switch tabs, so our server moves the items. */
    private static final class FillHandler implements EmiRecipeHandler<FletchingMenu> {
        private static final int MISSING = 0x44FF0000; // the red that EMI puts over its own slots

        private static FletchingFill.Plan plan(EmiRecipe recipe, EmiCraftContext<FletchingMenu> context) {
            return context.getScreenHandler().planFill(((Recipe) recipe).entry, false);
        }

        @Override
        public EmiPlayerInventory getInventory(AbstractContainerScreen<FletchingMenu> screen) {
            return new EmiPlayerInventory(screen.getMenu().fillSources().stream().map(EmiStack::of).toList());
        }

        @Override
        public boolean supportsRecipe(EmiRecipe recipe) {
            return recipe instanceof Recipe;
        }

        @Override
        public boolean canCraft(EmiRecipe recipe, EmiCraftContext<FletchingMenu> context) {
            return plan(recipe, context).possible();
        }

        @Override
        public boolean craft(EmiRecipe recipe, EmiCraftContext<FletchingMenu> context) {
            FletchingPage.fill(context.getScreenHandler(), ((Recipe) recipe).entry, context.getAmount() > 1);
            return true;
        }

        @Override
        public List<ClientTooltipComponent> getTooltip(EmiRecipe recipe, EmiCraftContext<FletchingMenu> context) {
            Component problem = FletchingPage.problem(((Recipe) recipe).entry, plan(recipe, context));
            return problem == null ? List.of() : List.of(ClientTooltipComponent.create(problem.getVisualOrderText()));
        }

        @Override
        public void render(EmiRecipe recipe, EmiCraftContext<FletchingMenu> context, List<Widget> widgets, GuiGraphicsExtractor g) {
            for (int part : plan(recipe, context).missing()) {
                for (Widget widget : widgets) {
                    if (!(widget instanceof SlotWidget slot) || slot.getStack() != recipe.getInputs().get(part)) continue;
                    var box = slot.getBounds();
                    g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), MISSING);
                }
            }
        }
    }
}
