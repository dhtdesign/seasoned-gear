package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.fletching.FletchingOptions;
import com.dhtdesign.toolleveling.fletching.FletchingRecipes;
import net.minecraft.world.item.Items;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Discovered by JEI only when it is installed. No dependency from common mod code. */
@JeiPlugin
public final class FletchingJeiPlugin implements IModPlugin {
    private static final IRecipeType<FletchingOptions> TYPE = IRecipeType.create(FletchingOptions.CATEGORY, FletchingOptions.class);

    @Override public Identifier getPluginUid() { return FletchingOptions.CATEGORY; }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(TYPE, FletchingOptions.viewerEntries());

    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (FletchingRecipes.enabled()) registration.addCraftingStation(TYPE, Items.FLETCHING_TABLE);

    }

    private IJeiRuntime runtime;

    @Override public void onRuntimeAvailable(IJeiRuntime runtime) {
        this.runtime = runtime;
        hideGridBolts();
    }

    @Override public void onRuntimeRefreshed() { hideGridBolts(); }
    @Override public void onRuntimeUnavailable() { runtime = null; }

    private void hideGridBolts() {
        if (runtime == null || !FletchingRecipes.enabled()) return;
        var manager = runtime.getRecipeManager();
        var bolts = manager.createRecipeLookup(RecipeTypes.CRAFTING).get()
                .filter(holder -> FletchingRecipes.isBoltGridRecipe(holder.id().identifier())).toList();
        if (!bolts.isEmpty()) manager.hideRecipes(RecipeTypes.CRAFTING, bolts);
    }

    private static final class Category implements IRecipeCategory<FletchingOptions> {
        private final IDrawable icon;
        private final IDrawable arrow;

        Category(IGuiHelper gui) {
            icon = gui.createDrawableItemLike(Items.FLETCHING_TABLE);
            arrow = gui.getRecipeArrow();
        }

        @Override public IRecipeType<FletchingOptions> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("block.minecraft.fletching_table"); }
        @Override public int getWidth() { return 124; }
        @Override public int getHeight() { return 24; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public Identifier getIdentifier(FletchingOptions recipe) { return recipe.id(); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, FletchingOptions recipe, IFocusGroup focuses) {
            builder.addInputSlot(3, 3).setStandardSlotBackground().add(recipe.base());
            builder.addInputSlot(25, 3).setStandardSlotBackground().add(recipe.part());
            if (!recipe.tail().isEmpty()) builder.addInputSlot(47, 3).setStandardSlotBackground().add(recipe.tail());
            builder.addOutputSlot(103, 3).setOutputSlotBackground().add(recipe.result());
        }

        @Override
        public void draw(FletchingOptions recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
            arrow.draw(graphics, 72, 3);
        }
    }
}
