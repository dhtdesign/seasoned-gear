package com.dhtdesign.toolleveling.tools.shield;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

/**
 * Shields level up:
 * - XP for every successful block (shieldBlockXpPerDamage per point of damage blocked, at least 1).
 * - A small share of the XP orbs from mobs you kill while holding the shield (shieldOrbXpShare, 3%).
 * - Thorns (level 30): blocked attacks send shieldThornsShare (25%) of the blocked damage back to the attacker.
 * - Broken at a few uses left instead of breaking: a broken shield can't block until repaired.
 */
@EventBusSubscriber(modid = "toolleveling")
public class ShieldEvents {

    @SubscribeEvent
    public static void onBlock(LivingShieldBlockEvent event) {
        if (!event.getBlocked() || !(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack shield = player.getUseItem();
        if (!ToolProgression.isShield(shield)) return;

        // Broken shields don't block.
        if (ToolProgression.isBroken(shield)) {
            event.setBlocked(false);
            player.sendSystemMessage(Component.literal("Your shield is broken. Repair it first.")
                    .withStyle(ChatFormatting.RED), true);
            return;
        }

        // Never wear past the broken point. Vanilla shields lose 1 + damage durability for hits of 3 or more.
        float blocked = event.getBlockedDamage();
        int vanillaWear = blocked >= 3.0f ? 1 + (int) blocked : 0;
        int room = Math.max(0, ToolProgression.usesLeft(shield) - ToolProgression.brokenAt());
        if (vanillaWear > room) event.setShieldDamage(room);
        int wear = Math.min(vanillaWear, room);
        int after = ToolProgression.usesLeft(shield) - wear;
        if (wear > 0 && after <= ToolProgression.brokenAt()) {
            player.sendSystemMessage(Component.literal("Your shield broke! Repair it to block again.")
                    .withStyle(ChatFormatting.RED), true);
        } else if (wear > 0 && after <= shield.getMaxDamage() * ToolConfig.LOW_DURABILITY_WARNING.get()) {
            player.sendSystemMessage(Component.literal("Shield durability low: " + after + " left!")
                    .withStyle(ChatFormatting.YELLOW), true);
        }

        if (blocked <= 0) return;

        // Thorns: hurt whoever attacked (also the shooter of a blocked arrow).
        if (hasThorns(shield) && event.getDamageSource().getEntity() instanceof LivingEntity attacker && attacker != player) {
            float reflected = (float) (blocked * ToolConfig.SHIELD_THORNS_SHARE.get());
            if (reflected > 0) {
                attacker.hurtServer((ServerLevel) player.level(), player.damageSources().thorns(player), reflected);
            }
        }

        int xp = Math.max(1, chanceRound(player, blocked * ToolConfig.SHIELD_BLOCK_XP_PER_DAMAGE.get()));
        ToolProgression.addXp(player, shield, xp);
    }

    /** Shield of level 30+ with Thorns allowed in the config. */
    public static boolean hasThorns(ItemStack shield) {
        return ToolProgression.isShield(shield) && ToolConfig.SHIELD_THORNS_ENABLED.get()
                && ToolProgression.getLevel(shield) >= ToolConfig.SHIELD_THORNS_LEVEL.get();
    }

    /** Kills while holding a leveling shield (either hand): it absorbs a small share of the XP orbs. */
    @SubscribeEvent
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getAttackingPlayer() instanceof ServerPlayer player)) return;
        if (event.getEntity() instanceof Player) return;
        ItemStack shield = player.getItemInHand(InteractionHand.OFF_HAND);
        if (!ToolProgression.isShield(shield)) shield = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!ToolProgression.isShield(shield) || ToolProgression.isBroken(shield)) return;
        if (ToolProgression.getLevel(shield) >= ToolProgression.tierMaxLevel(shield.getItem())) return;

        int dropped = event.getDroppedExperience();
        int taken = Math.min(chanceRound(player, event.getOriginalExperience() * ToolConfig.SHIELD_ORB_XP_SHARE.get()), dropped);
        if (taken <= 0) return;
        event.setDroppedExperience(dropped - taken);
        ToolProgression.addXp(player, shield, taken);
    }

    private static int chanceRound(Player player, double amount) {
        int whole = (int) amount;
        return player.getRandom().nextDouble() < amount - whole ? whole + 1 : whole;
    }
}
