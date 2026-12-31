package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.upgrade.UpgradeSmithingRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

/** Replace JEI's misleading universal-card preview, without changing the actual Smithing Table recipe. */
@JeiPlugin
public final class CardSmithingJeiPlugin implements IModPlugin {
    private static final IRecipeType<CardSmithingRecipes.Entry> TYPE = IRecipeType.create(CardSmithingRecipes.CATEGORY, CardSmithingRecipes.Entry.class);
    private IJeiRuntime runtime;

    @Override public Identifier getPluginUid() { return CardSmithingRecipes.CATEGORY; }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new Category(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(TYPE, CardSmithingRecipes.all());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(TYPE, Items.SMITHING_TABLE);
    }

    @Override public void onRuntimeAvailable(IJeiRuntime runtime) {
        this.runtime = runtime;
        hideUniversalPreview();
    }

    @Override public void onRuntimeRefreshed() { hideUniversalPreview(); }
    @Override public void onRuntimeUnavailable() { runtime = null; }

    private void hideUniversalPreview() {
        if (runtime == null) return;
        var manager = runtime.getRecipeManager();
        var universal = manager.createRecipeLookup(RecipeTypes.SMITHING).get()
                .filter(holder -> holder.value() instanceof UpgradeSmithingRecipe).toList();
        if (!universal.isEmpty()) manager.hideRecipes(RecipeTypes.SMITHING, universal);
    }

    private static final class Category implements IRecipeCategory<CardSmithingRecipes.Entry> {
        private final IDrawable icon;
        private final IDrawable arrow;

        Category(IGuiHelper gui) {
            icon = gui.createDrawableItemLike(Items.SMITHING_TABLE);
            arrow = gui.getRecipeArrow();
        }

        @Override public IRecipeType<CardSmithingRecipes.Entry> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("toolleveling.card_station.smithing_category"); }
        @Override public int getWidth() { return CardSmithingRecipes.WIDTH; }
        @Override public int getHeight() { return CardSmithingRecipes.HEIGHT; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public Identifier getIdentifier(CardSmithingRecipes.Entry recipe) { return recipe.id(); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, CardSmithingRecipes.Entry recipe, IFocusGroup focuses) {
            builder.addInputSlot(3, 4).setStandardSlotBackground().add(ModItems.UPGRADE_TEMPLATE.get());
            var base = builder.addInputSlot(25, 4).setStandardSlotBackground()
                    .addItemStacks(recipe.variants().stream().map(CardSmithingRecipes.Variant::base).toList());
            builder.addInputSlot(47, 4).setStandardSlotBackground().add(recipe.card());
            var output = builder.addOutputSlot(103, 4).setStandardSlotBackground()
                    .addItemStacks(recipe.variants().stream().map(CardSmithingRecipes.Variant::upgraded).toList());
            builder.createFocusLink(base, output);
        }

        @Override
        public void draw(CardSmithingRecipes.Entry recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
            arrow.draw(graphics, 72, 4);
        }
    }
}
