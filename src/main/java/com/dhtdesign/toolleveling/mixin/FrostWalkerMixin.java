package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.upgrade.magma.MagmaWalker;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Enchantment.class)
public abstract class FrostWalkerMixin {
    @Inject(method = "runLocationChangedEffects", at = @At("HEAD"), cancellable = true)
    private void seasonedgear$walker(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item,
                                    LivingEntity entity, CallbackInfo ci) {
        if (!(entity instanceof ServerPlayer player) || item.inSlot() != EquipmentSlot.FEET
                || !MagmaWalker.fits(item.itemStack())) return;
        if ((Object) this != level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FROST_WALKER).value()) return;
        MagmaWalker.crust(level, player, item.itemStack(), enchantmentLevel);
        if (!MagmaWalker.frostOn(item.itemStack())) ci.cancel();
    }
}
