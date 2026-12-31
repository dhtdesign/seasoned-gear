package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.oil.WeaponOils;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.PiercingWeapon;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PiercingWeapon.class)
public abstract class OilPiercingWeaponMixin {
    @WrapMethod(method = "attack")
    private void toolleveling$oilStab(LivingEntity attacker, EquipmentSlot slot, Operation<Void> original) {
        WeaponOils.attack(attacker, attacker.getItemBySlot(slot), null, WeaponOils.fullCharge(attacker), () -> original.call(attacker, slot));
    }
}
