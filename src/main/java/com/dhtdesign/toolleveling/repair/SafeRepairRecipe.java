package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.level.Level;

/**
 * Minecraft's "two damaged items in a crafting grid" repair, with one change: it refuses items that have XP, levels, cards or
 * anything else from this mod. That repair makes a brand new item, so all of it would be gone.
 * Takes the place of Minecraft's own recipe: data/minecraft/recipe/repair_item.json.
 */
public class SafeRepairRecipe extends CustomRecipe {

    public static final SafeRepairRecipe INSTANCE = new SafeRepairRecipe();
    public static final MapCodec<SafeRepairRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, SafeRepairRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<SafeRepairRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!RepairItemRecipe.INSTANCE.matches(input, level)) return false;
        for (int slot = 0; slot < input.size(); slot++) {
            if (hasSomethingToLose(input.getItem(slot))) return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return RepairItemRecipe.INSTANCE.assemble(input);
    }

    /** XP, a level, or any other data this mod put on the item. */
    private static boolean hasSomethingToLose(ItemStack stack) {
        for (DataComponentType<?> type : stack.getComponents().keySet()) {
            if (!stack.hasNonDefault(type)) continue;
            // Only a note about the Tool Belt slot it came from: nothing you would miss.
            if (type == ModComponents.TOOL_BELT_SLOT.get() || type == ModComponents.OLD_TOOL_BELT_ID.get()) continue;
            if (type == ModComponents.TOOL_PROGRESS.get()) {
                ToolProgress progress = ToolProgression.getProgress(stack);
                if (progress.level() > 0 || progress.xp() > 0) return true;
                continue;
            }
            Identifier id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
            if (id != null && id.getNamespace().equals("toolleveling")) return true;
        }
        return false;
    }

    @Override
    public RecipeSerializer<SafeRepairRecipe> getSerializer() {
        return ModItems.SAFE_REPAIR.get();
    }
}
