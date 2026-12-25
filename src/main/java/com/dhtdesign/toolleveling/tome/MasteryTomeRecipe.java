package com.dhtdesign.toolleveling.tome;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.othergear.OtherGear;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Smithing table: leveling item + Mastery Tome = the same item, 5 levels higher (2 from level 40 on). The template slot stays empty.
 * The item keeps everything else (enchantments, cards, XP toward the next level) and gets the perks of the new levels.
 * A tome can't take an item past its level cap: at the cap the smithing table refuses it, and just below the cap the
 * extra levels are lost (client/tome/MasteryTomeClient warns about that in the result's tooltip).
 */
public class MasteryTomeRecipe implements SmithingRecipe {

    public static final MasteryTomeRecipe INSTANCE = new MasteryTomeRecipe();
    public static final MapCodec<MasteryTomeRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, MasteryTomeRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<MasteryTomeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    // Made the first time they're needed (items must be registered first).
    private Ingredient base;
    private Ingredient addition;
    private PlacementInfo placementInfo;

    /** No template needed. */
    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.empty();
    }

    /** Every item that can level up. */
    @Override
    public Ingredient baseIngredient() {
        Ingredient result = base;
        if (result == null) {
            result = Ingredient.of(BuiltInRegistries.ITEM.stream().filter(item -> ToolProgression.tierIndex(item) >= 0 || OtherGear.couldLevel(item)));
            base = result;
        }
        return result;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        if (addition == null) addition = Ingredient.of(ModItems.MASTERY_TOME.get());
        return Optional.of(addition);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack gear = input.base();
        return ToolConfig.MASTERY_TOME_ENABLED.get()
                && input.template().isEmpty()
                && input.addition().is(ModItems.MASTERY_TOME.get())
                && ToolProgression.isLevelingTool(gear)
                && ToolProgression.getLevel(gear) < ToolProgression.tierMaxLevel(gear.getItem());
    }

    /** How many levels a tome gives an item of this level: 5, but from level 40 on only 2, because those levels take far more XP. */
    public static int levelsAt(int level) {
        int normal = ToolConfig.MASTERY_TOME_LEVELS.get();
        int high = Math.min(normal, ToolConfig.MASTERY_TOME_HIGH_LEVELS.get());
        // Just below level 40: up to 40, but never fewer than the high-level number.
        return Math.max(high, Math.min(normal, ToolConfig.MASTERY_TOME_HIGH_FROM.get() - level));
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        ItemStack result = input.base().copyWithCount(1);
        ToolProgression.addLevels(result, levelsAt(ToolProgression.getLevel(result)));
        return result;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        PlacementInfo result = placementInfo;
        if (result == null) {
            result = PlacementInfo.createFromOptionals(
                    List.of(templateIngredient(), Optional.of(baseIngredient()), additionIngredient()));
            placementInfo = result;
        }
        return result;
    }

    @Override
    public RecipeSerializer<MasteryTomeRecipe> getSerializer() {
        return ModItems.MASTERY_TOME_SMITHING.get();
    }
}
