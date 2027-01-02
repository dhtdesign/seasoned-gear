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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

@JeiPlugin
public final class ChargingJeiPlugin implements IModPlugin {
    private static final IRecipeType<ChargingRecipes.Entry> UNRAVELING =
            IRecipeType.create(ChargingRecipes.UNRAVELING, ChargingRecipes.Entry.class);
    private static final IRecipeType<ChargingRecipes.Entry> KITS =
            IRecipeType.create(ChargingRecipes.KITS, ChargingRecipes.Entry.class);
    private static final IRecipeType<ChargingRecipes.Entry> BOTTLES =
            IRecipeType.create(ChargingRecipes.BOTTLES, ChargingRecipes.Entry.class);

    @Override public Identifier getPluginUid() { return ChargingRecipes.KITS; }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new Category(gui, UNRAVELING, ChargingRecipes.UNRAVELING, ModItems.UNRAVELING_CARD.get()),
                new Category(gui, KITS, ChargingRecipes.KITS, ModItems.REPAIR_KIT.get()),
                new Category(gui, BOTTLES, ChargingRecipes.BOTTLES, ModItems.POTION_VIAL.get()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(UNRAVELING, ChargingRecipes.unraveling());
        registration.addRecipes(KITS, ChargingRecipes.kits());
        registration.addRecipes(BOTTLES, ChargingRecipes.bottles());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(UNRAVELING, Items.CRAFTING_TABLE);
        registration.addCraftingStation(KITS, Items.CRAFTING_TABLE);
        registration.addCraftingStation(BOTTLES, Items.CRAFTING_TABLE);
    }

    private static final class Category implements IRecipeCategory<ChargingRecipes.Entry> {
        private final IRecipeType<ChargingRecipes.Entry> type;
        private final IDrawable icon, arrow, plus;
        private final Component title;

        Category(IGuiHelper gui, IRecipeType<ChargingRecipes.Entry> type, Identifier id, Item item) {
            this.type = type;
            icon = gui.createDrawableItemLike(item);
            arrow = gui.getRecipeArrow();
            plus = gui.getRecipePlusSign();
            title = Component.translatable("emi.category.toolleveling." + id.getPath());
        }

        @Override public IRecipeType<ChargingRecipes.Entry> getRecipeType() { return type; }
        @Override public Component getTitle() { return title; }
        @Override public int getWidth() { return ChargingRecipes.WIDTH; }
        @Override public int getHeight() { return ChargingRecipes.HEIGHT; }
        @Override public IDrawable getIcon() { return icon; }
        @Override public Identifier getIdentifier(ChargingRecipes.Entry row) { return row.id(); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, ChargingRecipes.Entry row, IFocusGroup focuses) {
            builder.addInputSlot(11, 4).setStandardSlotBackground().add(row.container());
            var in = builder.addInputSlot(51, 4).setStandardSlotBackground().addItemStacks(row.materials());
            var out = builder.addOutputSlot(117, 4).setOutputSlotBackground().addItemStacks(row.results());
            if (row.paired()) builder.createFocusLink(in, out);
        }

        @Override
        public void draw(ChargingRecipes.Entry row, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
                         double mouseX, double mouseY) {
            plus.draw(graphics, 32, 6);
            arrow.draw(graphics, 78, 4);
            var font = Minecraft.getInstance().font;
            graphics.text(font, row.gain(), (getWidth() - font.width(row.gain())) / 2, 26, ChargingRecipes.GREEN, false);
            graphics.text(font, row.hint(), (getWidth() - font.width(row.hint())) / 2, 38, 0xFF404040, false);
        }
    }
}
