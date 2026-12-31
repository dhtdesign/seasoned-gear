package com.dhtdesign.toolleveling.potion;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.oil.OilType;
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
 * Charging an Alchemical Vial or Flask: combine it with matching potions or matching finished oils.
 * Each bottle contributes one charge; never mix different contents. One bottle is used from each filled slot.
 * No empty bottles come back.
 * Emptying: a filled one alone in the grid gives it back empty, so it can take another potion or oil.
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
        OilType oil = null;
        boolean concentrated = false;
        int added = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof PotionFlaskItem) {
                if (!flask.isEmpty()) return ItemStack.EMPTY; // only one at a time
                flask = stack;
                continue;
            }
            OilType bottle = PotionFlaskItem.bottleOil(stack);
            if (bottle != null) {
                if (potion != null || oil != null && (oil != bottle || concentrated != PotionFlaskItem.bottleConcentrated(stack))) return ItemStack.EMPTY;
                oil = bottle;
                concentrated = PotionFlaskItem.bottleConcentrated(stack);
            } else {
                if (oil != null || !PotionFlaskItem.canCharge(stack)) return ItemStack.EMPTY;
                PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
                if (potion != null && !potion.equals(contents)) return ItemStack.EMPTY;
                potion = contents;
            }
            added++;
        }
        if (flask.isEmpty()) return ItemStack.EMPTY;

        int charges = PotionFlaskItem.getCharges(flask);
        if (added == 0) { // no bottles in the grid: empty the flask
            if (charges <= 0) return ItemStack.EMPTY; // already empty
            ItemStack emptied = flask.copyWithCount(1);
            PotionFlaskItem.clear(emptied);
            emptied.remove(ModComponents.RESTOCK_SELECTED.get());
            UtilityUpgrades.change(emptied, 4);
            return emptied;
        }
        if (charges > 0 && (oil != null ? (oil != PotionFlaskItem.oil(flask) || concentrated != PotionFlaskItem.concentrated(flask))
                : PotionFlaskItem.oil(flask) != null || !potion.equals(flask.get(DataComponents.POTION_CONTENTS)))) return ItemStack.EMPTY;
        if (charges + added > PotionFlaskItem.maxCharges(flask)) return ItemStack.EMPTY; // doesn't fit, so nothing is wasted

        ItemStack result = flask.copyWithCount(1);
        if (oil != null) PotionFlaskItem.setOil(result, oil, concentrated, charges + added);
        else PotionFlaskItem.setCharges(result, potion, charges + added);
        return result;
    }

    @Override
    public RecipeSerializer<PotionChargeRecipe> getSerializer() {
        return ModItems.POTION_CHARGE.get();
    }
}
