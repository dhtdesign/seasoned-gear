package com.dhtdesign.toolleveling.potion;

import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Charging a Potion Vial or Elixir: put one in a crafting grid with drinkable potions, 1 charge per potion.
 * All potions must be the same, and the same as what is already inside. One potion is used from each filled slot.
 * No empty bottles come back.
 * Emptying: a filled one alone in the grid gives it back empty, so it can take another potion.
 */
public class PotionChargeRecipe extends CustomRecipe {

    public static final PotionChargeRecipe INSTANCE = new PotionChargeRecipe();
    public static final MapCodec<PotionChargeRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, PotionChargeRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<PotionChargeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assemble(input).isEmpty();
    }

    /** The charged (or emptied) flask, or empty if these items don't fit together. */
    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack flask = ItemStack.EMPTY;
        PotionContents potion = null;
        int added = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof PotionFlaskItem) {
                if (!flask.isEmpty()) return ItemStack.EMPTY; // only one at a time
                flask = stack;
                continue;
            }
            if (!PotionFlaskItem.canCharge(stack)) return ItemStack.EMPTY;
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (potion != null && !potion.equals(contents)) return ItemStack.EMPTY; // mixed potions
            potion = contents;
            added++;
        }
        if (flask.isEmpty()) return ItemStack.EMPTY;

        int charges = PotionFlaskItem.getCharges(flask);
        if (potion == null) { // no potions in the grid: empty the flask
            if (charges <= 0) return ItemStack.EMPTY; // already empty
            ItemStack emptied = flask.copyWithCount(1);
            PotionFlaskItem.setCharges(emptied, PotionContents.EMPTY, 0);
            return emptied;
        }
        if (charges > 0 && !potion.equals(flask.get(DataComponents.POTION_CONTENTS))) return ItemStack.EMPTY; // another potion inside
        if (charges + added > PotionFlaskItem.maxCharges(flask)) return ItemStack.EMPTY; // doesn't fit, so nothing is wasted

        ItemStack result = flask.copyWithCount(1);
        PotionFlaskItem.setCharges(result, potion, charges + added);
        return result;
    }

    @Override
    public RecipeSerializer<PotionChargeRecipe> getSerializer() {
        return ModItems.POTION_CHARGE.get();
    }
}
