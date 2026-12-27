package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.toolbelt.BeltTotem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Minecraft only looks for a Totem of Undying in the hands. If there is none, this also looks in the Tool Belt.
 * NeoForge's own event for totems only knows the hands, and its death event comes after the death sound.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"), cancellable = true)
    private void toolleveling$useBeltTotem(DamageSource killingDamage, CallbackInfoReturnable<Boolean> saved) {
        if (!saved.getReturnValueZ() && BeltTotem.save((LivingEntity) (Object) this, killingDamage)) saved.setReturnValue(true);
    }
}
