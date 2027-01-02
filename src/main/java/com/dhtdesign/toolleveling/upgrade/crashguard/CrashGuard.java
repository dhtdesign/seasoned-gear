package com.dhtdesign.toolleveling.upgrade.crashguard;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The Crash Guard cards: less damage when you crash while gliding, into a wall or into the ground.
 * - Crash Guard: crashGuardCardReduction (30%), crafted.
 * - Advanced Crash Guard: advancedCrashGuardReduction (60%), only found in End City chests (see CrashGuardLoot). It replaces the normal one.
 * They go on helmets, and it doesn't matter what you glide with. Always active, no switch.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class CrashGuard {

    /** Has one of the two cards. */
    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.CRASH_GUARD.get()) || isAdvanced(stack);
    }

    public static boolean isAdvanced(ItemStack stack) {
        return stack.has(ModComponents.ADVANCED_CRASH_GUARD.get());
    }

    /** The advanced card replaces the normal one. */
    public static void installAdvanced(ItemStack stack) {
        stack.remove(ModComponents.CRASH_GUARD.get());
        stack.set(ModComponents.ADVANCED_CRASH_GUARD.get(), Unit.INSTANCE);
    }

    /** The Card Station takes off the card that is on it, so nothing is left. */
    public static void takeOff(ItemStack stack) {
        stack.remove(ModComponents.CRASH_GUARD.get());
        stack.remove(ModComponents.ADVANCED_CRASH_GUARD.get());
    }

    /**
     * Every item Minecraft or a mod counts as a helmet.
     * An item that has the card always fits, so the Card Station can take it off elytras and chestplates, where the cards went at first.
     */
    public static boolean fits(ItemStack stack) {
        return stack.is(ItemTags.HEAD_ARMOR) || hasUpgrade(stack);
    }

    /** Hitting a wall has its own damage type, hitting the ground is normal fall damage. */
    @SubscribeEvent
    public static void onCrash(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded() || !ToolConfig.CRASH_GUARD_ENABLED.get()) return;
        boolean wall = event.getSource().is(DamageTypes.FLY_INTO_WALL);
        boolean ground = event.getSource().is(DamageTypes.FALL) && player.isFallFlying();
        if (!wall && !ground) return;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!hasUpgrade(helmet) || ToolProgression.isBroken(helmet)) return;
        event.setAmount((float) (event.getAmount() * (1 - reduction(isAdvanced(helmet)))));
    }

    private static double reduction(boolean advanced) {
        return advanced ? ToolConfig.ADVANCED_CRASH_GUARD_REDUCTION.get() : ToolConfig.CRASH_GUARD_REDUCTION.get();
    }

    public static String name(ItemStack stack) {
        return isAdvanced(stack) ? "Advanced Crash Guard" : "Crash Guard";
    }

    /** The name of its tooltip picture. */
    public static String icon(ItemStack stack) {
        return isAdvanced(stack) ? "advanced_crash_guard" : "crash_guard";
    }

    /** On the advanced card itself: where to find it. */
    public static Component cardHint() {
        return Component.literal("Found in End City chests").withStyle(ChatFormatting.DARK_AQUA);
    }

    /** For the tooltip and Tool Settings. */
    public static String text(ItemStack stack) {
        return ToolProgression.percent(reduction(isAdvanced(stack))) + " less damage from crashing while gliding";
    }
}
