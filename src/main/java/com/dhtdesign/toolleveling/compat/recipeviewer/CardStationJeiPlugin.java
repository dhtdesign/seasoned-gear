package com.dhtdesign.toolleveling.compat.recipeviewer;

import com.dhtdesign.toolleveling.registry.ModItems;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Discovered by JEI only when it is installed. No dependency from common mod code. */
@JeiPlugin
public final class CardStationJeiPlugin implements IModPlugin {
    private static final IRecipeType<CardStationRecipes.Entry> TYPE = IRecipeType.create(CardStationRecipes.CATEGORY, CardStationRecipes.Entry.class);

    private static final IRecipeType<CardRemovalRecipes.Entry> REMOVAL_TYPE = IRecipeType.create(CardRemovalRecipes.CATEGORY, CardRemovalRecipes.Entry.class);

    @Override public Identifier getPluginUid() { return CardStationRecipes.CATEGORY; }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Category(gui), new RemovalCategory(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(TYPE, CardStationRecipes.all());
        registration.addRecipes(REMOVAL_TYPE, CardRemovalRecipes.all());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(TYPE, ModItems.CARD_STATION.get());
        registration.addCraftingStation(REMOVAL_TYPE, ModItems.CARD_STATION.get());
    }

    private static final class Category implements IRecipeCategory<CardStationRecipes.Entry> {
        private final IDrawable icon;
        private final IDrawable arrow;

        Category(IGuiHelper gui) {
            icon = gui.createDrawableItemLike(ModItems.CARD_STATION.get());
            arrow = gui.getRecipeArrow();
        }

        @Override public IRecipeType<CardStationRecipes.Entry> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("toolleveling.card_station.utility_category"); }
        @Override public int getWidth() { return 124; }
        @Override public int getHeight() { return 46; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public Identifier getIdentifier(CardStationRecipes.Entry recipe) { return recipe.id(); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, CardStationRecipes.Entry recipe, IFocusGroup focuses) {
            builder.addInputSlot(3, 3).setStandardSlotBackground().add(recipe.gear());
            if (!recipe.upgrade().isEmpty()) builder.addInputSlot(25, 3).setStandardSlotBackground().add(recipe.upgrade());
            if (!recipe.template().isEmpty()) builder.addInputSlot(47, 3).setStandardSlotBackground().add(recipe.template());
            builder.addOutputSlot(103, 3).setOutputSlotBackground().add(recipe.result());
        }

        @Override
        public void draw(CardStationRecipes.Entry recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
            arrow.draw(graphics, 72, 3);
            Component hint = recipe.hint();
            Component note = recipe.note();
            graphics.text(Minecraft.getInstance().font, note, (getWidth() - Minecraft.getInstance().font.width(note)) / 2, 35, 0xFF404040, false);
            var font = Minecraft.getInstance().font;
            graphics.text(font, hint, (getWidth() - font.width(hint)) / 2, 24, 0xFF404040, false);
        }
    }

    private static final class RemovalCategory implements IRecipeCategory<CardRemovalRecipes.Entry> {
        private final IDrawable icon;
        private final IDrawable arrow;
        private final IDrawable plus;

        RemovalCategory(IGuiHelper gui) {
            icon = gui.createDrawableItemLike(ModItems.AREA_MINING_CARD.get());
            arrow = gui.getRecipeArrow();
            plus = gui.getRecipePlusSign();
        }

        @Override public IRecipeType<CardRemovalRecipes.Entry> getRecipeType() { return REMOVAL_TYPE; }
        @Override public Component getTitle() { return Component.translatable("toolleveling.card_station.removal_category"); }
        @Override public int getWidth() { return CardRemovalRecipes.WIDTH; }
        @Override public int getHeight() { return CardRemovalRecipes.HEIGHT; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public Identifier getIdentifier(CardRemovalRecipes.Entry recipe) { return recipe.id(); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, CardRemovalRecipes.Entry recipe, IFocusGroup focuses) {
            builder.addInputSlot(22, 4).setStandardSlotBackground().add(CardRemovalRecipes.payment());
            var input = builder.addInputSlot(2, 4).setStandardSlotBackground()
                    .addItemStacks(recipe.variants().stream().map(CardRemovalRecipes.Variant::equipped).toList());
            var returned = builder.addOutputSlot(67, 4).setStandardSlotBackground()
                    .addItemStacks(recipe.variants().stream().map(CardRemovalRecipes.Variant::returned).toList());
            builder.addOutputSlot(103, 4).setStandardSlotBackground().add(recipe.card());
            builder.createFocusLink(input, returned); // Same equipment variant in both slots.
        }

        @Override
        public void draw(CardRemovalRecipes.Entry recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
            arrow.draw(graphics, 40, 4);
            plus.draw(graphics, 87, 7);
            var font = Minecraft.getInstance().font;
            Component cost = CardRemovalRecipes.costText();
            Component hint = CardRemovalRecipes.hint();
            graphics.text(font, cost, (getWidth() - font.width(cost)) / 2, 26, 0xFF276A24, false);
            graphics.text(font, hint, (getWidth() - font.width(hint)) / 2, 38, 0xFF404040, false);
        }
    }
}
