package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Charging the repair kit: put one kit (normal or crude) and any number of charge items (ingots, gems, their blocks) in a crafting grid.
 * The result is the same kit with more points. One item is used from each filled slot, like any recipe.
 * Built like vanilla's RepairItemRecipe (checked against the 26.3 game jar).
 */
public class RepairKitChargeRecipe extends CustomRecipe {

    public static final RepairKitChargeRecipe INSTANCE = new RepairKitChargeRecipe();
    public static final MapCodec<RepairKitChargeRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, RepairKitChargeRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<RepairKitChargeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack kit = ItemStack.EMPTY;
        int added = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof RepairKitItem) {
                if (!kit.isEmpty()) return false; // only one kit at a time
                kit = stack;
                continue;
            }
            int points = RepairKitItem.pointsFor(stack);
            if (points <= 0) return false; // something that can't charge the kit
            added += points;
        }
        // Needs a kit, at least one charge item, and room for all the points, so nothing is ever wasted.
        return !kit.isEmpty() && added > 0
                && RepairKitItem.getPoints(kit) + added <= RepairKitItem.maxPoints(kit);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack kit = ItemStack.EMPTY;
        int added = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof RepairKitItem) kit = stack;
            else added += RepairKitItem.pointsFor(stack);
        }
        if (kit.isEmpty()) return ItemStack.EMPTY;
        ItemStack result = kit.copyWithCount(1);
        RepairKitItem.setPoints(result, RepairKitItem.getPoints(kit) + added); // matches() made sure they fit
        return result;
    }

    @Override
    public RecipeSerializer<RepairKitChargeRecipe> getSerializer() {
        return ModItems.REPAIR_KIT_CHARGE.get();
    }
}
