package com.dhtdesign.toolleveling.fletching;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

public class BoltConversion extends ShapelessRecipe {

    private static final MapCodec<BoltConversion> OWN_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            Ingredient.CODEC.listOf(2, 2).fieldOf("ingredients").forGetter(recipe -> recipe.parts),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.output)
    ).apply(instance, BoltConversion::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, BoltConversion> OWN_STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            Ingredient.CONTENTS_STREAM_CODEC.apply(net.minecraft.network.codec.ByteBufCodecs.list()), recipe -> recipe.parts,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.output,
            BoltConversion::new);

    /** The game wants the type of the recipe we extend here. Only BoltConversion ever goes through it. */
    public static final RecipeSerializer<ShapelessRecipe> SERIALIZER = new RecipeSerializer<>(
            OWN_CODEC.xmap(recipe -> recipe, recipe -> (BoltConversion) recipe),
            OWN_STREAM_CODEC.map(recipe -> recipe, recipe -> (BoltConversion) recipe));

    private final java.util.List<Ingredient> parts;
    private final ItemStackTemplate output;

    public BoltConversion(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                  java.util.List<Ingredient> parts, ItemStackTemplate output) {
        super(commonInfo, bookInfo, output, parts);
        this.parts = parts;
        this.output = output;
    }

    @Override
    public boolean isSpecial() {
        return !FletchingRecipes.gridAllowed();
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return FletchingRecipes.gridAllowed() && matchesStation(input, level);
    }

    boolean matchesStation(CraftingInput input, Level level) {
        return super.matches(input, level);
    }

    @Override
    public java.util.List<net.minecraft.world.item.crafting.display.RecipeDisplay> display() {
        return FletchingRecipes.gridAllowed() ? super.display() : java.util.List.of();
    }

    @Override
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return SERIALIZER;
    }
}
