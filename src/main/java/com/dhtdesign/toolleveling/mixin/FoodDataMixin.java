package com.dhtdesign.toolleveling.mixin;

import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Repair saved negative exhaustion from versions that refunded the lifetime sprint statistic. */
@Mixin(FoodData.class)
public abstract class FoodDataMixin {
    @Shadow
    private float exhaustionLevel;

    /** Runs when player data is loaded (including login), independently of worn gear or perk configuration. */
    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void toolleveling$repairSavedExhaustion(ValueInput input, CallbackInfo ci) {
        if (exhaustionLevel < 0.0F) exhaustionLevel = 0.0F;
    }
}
