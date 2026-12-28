package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.tools.othergear.OtherGear;
import com.dhtdesign.toolleveling.trainingdummy.DummyDurability;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Changes one number in Minecraft's own code: how much damage an item gets when it wears.
 * NeoForge has no event for that, and gear from other mods can wear in ways we don't know about. So this is the only place where
 * we can keep every leveling item from disappearing. What happens with the number is in OtherGear.limitDamage.
 * Hits on a Training Dummy don't wear items at all, unless it's set to (trainingdummy/DummyDurability).
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @ModifyVariable(
            method = "applyDamage(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), argsOnly = true)
    private int toolleveling$limitDamage(int newDamage, int sameDamage, LivingEntity user, Consumer<ItemStack> onBreak) {
        ItemStack stack = (ItemStack) (Object) this;
        if (DummyDurability.isFreeHit()) return Math.min(newDamage, stack.getDamageValue());
        int limited = OtherGear.limitDamage(stack, newDamage, user);
        DummyDurability.onWear(stack, limited - stack.getDamageValue(), user);
        return limited;
    }

    /** A melee hit is done, and the weapon wears. */
    @WrapMethod(method = "postHurtEnemy")
    private void toolleveling$postHurtEnemy(LivingEntity mob, LivingEntity attacker, Operation<Void> original) {
        DummyDurability.meleeHit(mob, () -> original.call(mob, attacker));
    }
}
