package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.trading.GearsmithTrades;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives a Gearsmith its trades at the moment the game gives any villager the trades of a new level.
 * Minecraft's own trades are json files, and those can't read their prices from our config. NeoForge has no event for this.
 */
@Mixin(Villager.class)
public abstract class VillagerMixin {

    // Right after the game added the trades from json files, and before it works out this player's discounts.
    @Inject(method = "updateTrades",
            at = @At(value = "INVOKE", shift = At.Shift.AFTER,
                    target = "Lnet/minecraft/world/entity/npc/villager/Villager;addOffersFromTradeSet(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/trading/MerchantOffers;Lnet/minecraft/resources/ResourceKey;)V"))
    private void toolleveling$addGearsmithTrades(ServerLevel level, CallbackInfo callback) {
        Villager villager = (Villager) (Object) this;
        GearsmithTrades.addOffers(villager, level, villager.getOffers());
    }
}
