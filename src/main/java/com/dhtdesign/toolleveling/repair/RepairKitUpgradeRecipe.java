package com.dhtdesign.toolleveling.repair;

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
import net.minecraft.world.item.crafting.TransmuteRecipe;

/**
 * A normal shaped recipe, except that the Repair Kit in the grid passes everything on to the result:
 * its stored durability, name and Soulbound card.
 * Used by data/toolleveling/recipe/repair_kit.json and advanced_repair_kit.json.
 */
public class RepairKitUpgradeRecipe extends ShapedRecipe {

    private static final MapCodec<RepairKitUpgradeRecipe> OWN_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.upgraded)
    ).apply(instance, RepairKitUpgradeRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, RepairKitUpgradeRecipe> OWN_STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.upgraded,
            RepairKitUpgradeRecipe::new);

    /** The game wants the type of the recipe we extend here. Only RepairKitUpgradeRecipe ever goes through it. */
    public static final RecipeSerializer<ShapedRecipe> SERIALIZER = new RecipeSerializer<>(
            OWN_CODEC.xmap(recipe -> recipe, recipe -> (RepairKitUpgradeRecipe) recipe),
            OWN_STREAM_CODEC.map(recipe -> recipe, recipe -> (RepairKitUpgradeRecipe) recipe));

    private final ItemStackTemplate upgraded;

    public RepairKitUpgradeRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                  ShapedRecipePattern pattern, ItemStackTemplate upgraded) {
        super(commonInfo, bookInfo, pattern, upgraded);
        this.upgraded = upgraded;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.getItem() instanceof RepairKitItem) return TransmuteRecipe.createWithOriginalComponents(upgraded, stack);
        }
        return super.assemble(input);
    }

    @Override
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return SERIALIZER;
    }
}
