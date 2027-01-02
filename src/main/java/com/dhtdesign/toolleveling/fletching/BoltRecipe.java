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
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

public class BoltRecipe extends ShapedRecipe {

    private static final MapCodec<BoltRecipe> OWN_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.output)
    ).apply(instance, BoltRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, BoltRecipe> OWN_STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.output,
            BoltRecipe::new);

    /** The game wants the type of the recipe we extend here. Only BoltRecipe ever goes through it. */
    public static final RecipeSerializer<ShapedRecipe> SERIALIZER = new RecipeSerializer<>(
            OWN_CODEC.xmap(recipe -> recipe, recipe -> (BoltRecipe) recipe),
            OWN_STREAM_CODEC.map(recipe -> recipe, recipe -> (BoltRecipe) recipe));

    private final ItemStackTemplate output;

    public BoltRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                  ShapedRecipePattern pattern, ItemStackTemplate output) {
        super(commonInfo, bookInfo, pattern, output);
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
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return SERIALIZER;
    }
}
