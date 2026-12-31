package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.oil.WeaponOils;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class OilPlayerAttackMixin {
    @WrapMethod(method = "attack")
    private void toolleveling$oilAttack(Entity target, Operation<Void> original) {
        Player player = (Player)(Object)this;
        WeaponOils.attack(player, player.getWeaponItem(), target, WeaponOils.fullCharge(player), () -> original.call(target));
    }
}
