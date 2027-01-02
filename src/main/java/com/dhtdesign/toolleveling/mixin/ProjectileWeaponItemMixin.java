package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.tools.bow.BowEvents;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBolts;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A special bolt is always one paid shot; all ordinary ammo stays on vanilla's loading path. A nearly broken bow isn't destroyed by a shot. */
@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {
    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    private static void toolleveling$loadBolt(ItemStack weapon, ItemStack projectile, LivingEntity shooter,
                                             CallbackInfoReturnable<List<ItemStack>> info) {
        if (!SpecialBoltItem.isBolt(projectile)) return;
        if (!SpecialBolts.canLoad(shooter, weapon)) {
            info.setReturnValue(List.of());
            return;
        }
        ItemStack bolt = shooter.hasInfiniteMaterials() ? projectile.copyWithCount(1) : projectile.split(1);
        if (projectile.isEmpty() && shooter instanceof Player player) player.getInventory().removeItem(projectile);
        info.setReturnValue(bolt.isEmpty() ? List.of() : List.of(bolt));
    }

    /** Each arrow or firework costs durability right after it is shot. */
    @WrapOperation(method = "shoot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private void toolleveling$wear(ItemStack weapon, int cost, LivingEntity shooter, EquipmentSlot slot, Operation<Void> original) {
        if (shooter instanceof ServerPlayer player && !player.hasInfiniteMaterials()) {
            BowEvents.wear(weapon, cost, () -> original.call(weapon, cost, shooter, slot));
        } else {
            original.call(weapon, cost, shooter, slot);
        }
    }
}
