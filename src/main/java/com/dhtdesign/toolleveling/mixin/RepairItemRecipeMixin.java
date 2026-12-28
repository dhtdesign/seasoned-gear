package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Two damaged items in a crafting grid make a new one without a level. Minecraft gives it the highest max durability of the two,
 * which would include the durability perks of a leveled item. Here it gets the normal durability, so it is the same as any new item
 * (autocrafters look at that too).
 */
@Mixin(RepairItemRecipe.class)
public abstract class RepairItemRecipeMixin {

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void toolleveling$normalDurability(CraftingInput input, CallbackInfoReturnable<ItemStack> info) {
        ItemStack result = info.getReturnValue();
        if (result.isEmpty()) return;
        int max = 0;
        for (ItemStack item : input.items()) {
            if (!item.isEmpty()) max = Math.max(max, ToolProgression.durabilityWithoutPerks(item));
        }
        if (max > 0) ToolProgression.lowerMaxDurability(result, max);
    }
}
