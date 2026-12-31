package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBolts;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep normal arrows exactly as they are: only authorized special bolts use launch speed for damage. */
@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @ModifyExpressionValue(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;length()D"))
    private double toolleveling$boltDamageSpeed(double speed) {
        return SpecialBolts.damageSpeed((AbstractArrow)(Object)this, speed);
    }

    @Inject(method = "tryPickup", at = @At("HEAD"), cancellable = true)
    private void toolleveling$noBoltPickup(Player player, CallbackInfoReturnable<Boolean> info) {
        AbstractArrow arrow = (AbstractArrow)(Object)this;
        if (SpecialBoltItem.isBolt(arrow.getPickupItemStackOrigin())) info.setReturnValue(false);
    }

    @Inject(method = "onHitEntity", at = @At("RETURN"))
    private void toolleveling$boltEntityImpact(EntityHitResult hit, CallbackInfo info) {
        SpecialBolts.impact((AbstractArrow)(Object)this, hit.getLocation(), hit.getEntity());
    }

    @Inject(method = "onHitBlock", at = @At("RETURN"))
    private void toolleveling$boltBlockImpact(BlockHitResult hit, CallbackInfo info) {
        SpecialBolts.impact((AbstractArrow)(Object)this, hit.getLocation(), null);
    }
}
