package com.dhtdesign.toolleveling.rocketpouch;

import com.mojang.serialization.MapCodec;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BundleContents;

/** Shaped recipe: eight safe rockets around an empty bundle. */
public class RocketPouchRecipe extends ShapedRecipe {

    private static final MapCodec<RocketPouchRecipe> OWN_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.upgraded)
    ).apply(instance, RocketPouchRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, RocketPouchRecipe> OWN_STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.upgraded,
            RocketPouchRecipe::new);

    /** The game wants the type of the recipe we extend here. Only RocketPouchRecipe ever goes through it. */
    public static final RecipeSerializer<ShapedRecipe> SERIALIZER = new RecipeSerializer<>(
            OWN_CODEC.xmap(recipe -> recipe, recipe -> (RocketPouchRecipe) recipe),
            OWN_STREAM_CODEC.map(recipe -> recipe, recipe -> (RocketPouchRecipe) recipe));

    private final ItemStackTemplate upgraded;

    public RocketPouchRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                  ShapedRecipePattern pattern, ItemStackTemplate upgraded) {
        super(commonInfo, bookInfo, pattern, upgraded);
        this.upgraded = upgraded;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!super.matches(input, level)) return false;
        int rockets = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (RocketPouchItem.accepts(stack)) rockets++;
            else if (!stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).items().isEmpty()
                    || QuiverItem.isRocket(stack)) return false;
        }
        return rockets == 8;
    }

    @Override
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return SERIALIZER;
    }
}
