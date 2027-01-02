package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.fletching.FletchingEntry;
import com.dhtdesign.toolleveling.fletching.FletchingMenu;
import com.dhtdesign.toolleveling.fletching.FletchingOptions;
import com.dhtdesign.toolleveling.fletching.FletchingRecipes;
import com.dhtdesign.toolleveling.network.fletching.FletchingRecipesPayload;
import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferContext;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.RecipeTransferResult;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Discovered by JEI only when it is installed. No dependency from common mod code. */
@JeiPlugin
public final class FletchingJeiPlugin implements IModPlugin {
    private static final IRecipeType<FletchingEntry> TYPE = IRecipeType.create(FletchingOptions.CATEGORY, FletchingEntry.class);

    @Override public Identifier getPluginUid() { return FletchingOptions.CATEGORY; }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(TYPE, FletchingRecipesPayload.received());

    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (FletchingRecipes.enabled()) registration.addCraftingStation(TYPE, Items.FLETCHING_TABLE);

    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new FillHandler(registration.getTransferHelper()), TYPE);
    }

    private IJeiRuntime runtime;

    @Override public void onRuntimeAvailable(IJeiRuntime runtime) {
        this.runtime = runtime;
        hideGridBolts();
        FletchingPage.openJei = () -> runtime.getRecipesGui().showTypes(List.of(TYPE));
    }

    @Override public void onRuntimeRefreshed() { hideGridBolts(); }
    @Override public void onRuntimeUnavailable() {
        runtime = null;
        FletchingPage.openJei = null;
    }

    private void hideGridBolts() {
        if (runtime == null || !FletchingRecipes.enabled()) return;
        var manager = runtime.getRecipeManager();
        var bolts = manager.createRecipeLookup(RecipeTypes.CRAFTING).get()
                .filter(holder -> FletchingRecipes.isBoltGridRecipe(holder.id().identifier())).toList();
        if (!bolts.isEmpty()) manager.hideRecipes(RecipeTypes.CRAFTING, bolts);
    }

    /** The "+" button. JEI's own handler can't switch tabs, so our server moves the items. */
    private record FillHandler(IRecipeTransferHandlerHelper helper) implements IRecipeTransferHandler<FletchingMenu, FletchingEntry> {
        @Override public Class<? extends FletchingMenu> getContainerClass() { return FletchingMenu.class; }
        @Override public Optional<MenuType<FletchingMenu>> getMenuType() { return Optional.of(ModMenus.FLETCHING); }
        @Override public IRecipeType<FletchingEntry> getRecipeType() { return TYPE; }

        /** JEI wants to know when it is done. Our server doesn't answer, so that is as soon as the click is sent. */
        @Override
        public IRecipeTransferError transferRecipe(IRecipeTransferContext<FletchingEntry, FletchingMenu> context, boolean doTransfer) {
            var error = transferRecipe(context.getContainer(), context.getRecipe(), context.getRecipeSlots(),
                    context.getPlayer(), context.isMaxTransfer(), doTransfer);
            if (doTransfer) context.completeRecipeTransfer(error == null ? RecipeTransferResult.SUCCESS : RecipeTransferResult.REJECTED);
            return error;
        }

        @SuppressWarnings("removal")
        @Override
        public IRecipeTransferError transferRecipe(FletchingMenu menu, FletchingEntry recipe, IRecipeSlotsView slots,
                                                   Player player, boolean max, boolean doTransfer) {
            var plan = menu.planFill(recipe, max);
            Component problem = FletchingPage.problem(recipe, plan);
            if (problem == null) {
                if (doTransfer) FletchingPage.fill(menu, recipe, max);
                return null;
            }
            if (plan.missing().isEmpty()) return helper.createUserErrorWithTooltip(problem);
            var inputs = slots.getSlotViews(RecipeIngredientRole.INPUT);
            return helper.createUserErrorForMissingSlots(problem, plan.missing().stream().map(inputs::get).toList());
        }
    }

    private static final class Category implements IRecipeCategory<FletchingEntry> {
        private final IDrawable icon;
        private final IDrawable arrow;

        Category(IGuiHelper gui) {
            icon = gui.createDrawableItemLike(Items.FLETCHING_TABLE);
            arrow = gui.getRecipeArrow();
        }

        @Override public IRecipeType<FletchingEntry> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("block.minecraft.fletching_table"); }
        @Override public int getWidth() { return 124; }
        @Override public int getHeight() { return 24; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public Identifier getIdentifier(FletchingEntry recipe) { return recipe.id(); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, FletchingEntry recipe, IFocusGroup focuses) {
            int x = 3;
            for (var part : recipe.parts()) {
                builder.addInputSlot(x, 3).setStandardSlotBackground().addItemStacks(part);
                x += 22;
            }
            builder.addOutputSlot(103, 3).setOutputSlotBackground().add(recipe.result());
        }

        @Override
        public void draw(FletchingEntry recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
            arrow.draw(graphics, 72, 3);
        }
    }
}
