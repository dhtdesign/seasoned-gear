package com.dhtdesign.toolleveling.potion;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.crafting.TransmuteRecipe;

/**
 * A normal shaped recipe, except that the Alchemical Vial in the grid passes everything on to the Flask:
 * its potion or oil, charges, name and Soulbound card. An empty vial gives an empty Flask.
 * Used by data/toolleveling/recipe/elixir.json.
 */
public class ElixirUpgradeRecipe extends ShapedRecipe {

    private static final MapCodec<ElixirUpgradeRecipe> OWN_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.upgraded)
    ).apply(instance, ElixirUpgradeRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, ElixirUpgradeRecipe> OWN_STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.upgraded,
            ElixirUpgradeRecipe::new);

    /** The game wants the type of the recipe we extend here. Only ElixirUpgradeRecipe ever goes through it. */
    public static final RecipeSerializer<ShapedRecipe> SERIALIZER = new RecipeSerializer<>(
            OWN_CODEC.xmap(recipe -> recipe, recipe -> (ElixirUpgradeRecipe) recipe),
            OWN_STREAM_CODEC.map(recipe -> recipe, recipe -> (ElixirUpgradeRecipe) recipe));

    private final ItemStackTemplate upgraded;

    public ElixirUpgradeRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                               ShapedRecipePattern pattern, ItemStackTemplate upgraded) {
        super(commonInfo, bookInfo, pattern, upgraded);
        this.upgraded = upgraded;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack vial = input.getItem(i);
            if (!(vial.getItem() instanceof PotionFlaskItem)) continue;
            ItemStack elixir = TransmuteRecipe.createWithOriginalComponents(upgraded, vial);
            // Set the charges again, so the Elixir's longer effect time from the config is applied right away
            int charges = PotionFlaskItem.getCharges(vial);
            if (charges > 0 && PotionFlaskItem.oil(vial) != null) PotionFlaskItem.setOil(elixir, PotionFlaskItem.oil(vial), PotionFlaskItem.concentrated(vial), charges);
            else if (charges > 0) PotionFlaskItem.setCharges(elixir, vial.get(DataComponents.POTION_CONTENTS), charges);
            return elixir;
        }
        return super.assemble(input);
    }

    @Override
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return SERIALIZER;
    }
}
