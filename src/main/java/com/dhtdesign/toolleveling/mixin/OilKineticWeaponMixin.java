package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.oil.WeaponOils;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.KineticWeapon;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(KineticWeapon.class)
public abstract class OilKineticWeaponMixin {
    @WrapMethod(method = "damageEntities")
    private void toolleveling$oilCharge(ItemStack stack, int ticksRemaining, LivingEntity attacker, EquipmentSlot slot, Operation<Void> original) {
        // Vanilla already validates charge delay, speed, contact cooldown and damage before dealing a hit.
        WeaponOils.attack(attacker, stack, null, true, () -> original.call(stack, ticksRemaining, attacker, slot));
    }
}
