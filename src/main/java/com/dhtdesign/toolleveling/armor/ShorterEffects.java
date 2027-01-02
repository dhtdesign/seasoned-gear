package com.dhtdesign.toolleveling.armor;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.chestplate.ChestplatePerk;
import com.dhtdesign.toolleveling.armor.leggings.Leggings;
import com.dhtdesign.toolleveling.config.ToolConfig;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * Bad effects that end sooner: Purity (chestplate) for Poison and Wither, Quick Recovery (leggings) for Slowness and Weakness.
 * It counts at the moment you get the effect. Putting the armor on later doesn't change an effect you already have.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ShorterEffects {

    /** Effects of 2 seconds or less stay as they are. Blocks like the wither rose give one again and again while you touch them. */
    private static final int SHORT_EFFECT_TICKS = 40;

    /** True while we give the shorter effect ourselves, so that one isn't made shorter again. */
    private static boolean replacing = false;

    /** Minecraft asks if you can get this effect: we say no, and give you the shorter one instead. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (replacing || !(event.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded()) return;
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.isInfiniteDuration() || effect.getDuration() <= SHORT_EFFECT_TICKS) return;
        double reduction = reduction(player, effect.getEffect());
        if (reduction <= 0 || !event.getApplicationResult()) return;

        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        replacing = true;
        try {
            player.addEffect(effect.withScaledDuration((float) (1 - reduction)), event.getEffectSource());
        } finally {
            replacing = false;
        }
    }

    private static double reduction(ServerPlayer player, Holder<MobEffect> effect) {
        if (effect.equals(MobEffects.POISON) || effect.equals(MobEffects.WITHER)) {
            return ChestplatePerk.PURITY.worksFor(player) ? ToolConfig.PURITY_REDUCTION.get() : 0;
        }
        if (effect.equals(MobEffects.SLOWNESS) || effect.equals(MobEffects.WEAKNESS)) {
            return Leggings.hasQuickRecovery(player) ? ToolConfig.QUICK_RECOVERY_REDUCTION.get() : 0;
        }
        return 0;
    }
}
