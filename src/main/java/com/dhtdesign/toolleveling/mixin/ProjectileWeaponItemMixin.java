package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBolts;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A special bolt is always one paid shot. All ordinary ammo stays on vanilla's loading path. */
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
}
