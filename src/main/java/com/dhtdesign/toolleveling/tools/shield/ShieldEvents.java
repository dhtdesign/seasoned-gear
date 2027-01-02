package com.dhtdesign.toolleveling.tools.shield;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Shields level up:
 * - XP for every successful block (shieldBlockXpPerDamage per point of damage blocked, at least 1).
 * - A small share of the XP orbs from mobs you kill while holding the shield (shieldOrbXpShare, 3%).
 * - Quick Guard (level 10): blocks from the first moment.
 * - Unshaken (level 20): an axe disables it for a shorter time.
 * - Thorns (level 30): blocked attacks send shieldThornsShare (25%) of the blocked damage back to the attacker.
 * - Broken at a few uses left instead of breaking: a broken shield can't block until repaired.
 * Shield Bash (level 40) and Deflection (level 50) have their own files. Levels and texts of all five are in ShieldPerk.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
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

        rememberDisabled(player, shield, event.getDamageSource());

        // Thorns: hurt whoever attacked (also the shooter of a blocked arrow).
        if (ShieldPerk.THORNS.isUnlocked(shield) && event.getDamageSource().getEntity() instanceof LivingEntity attacker && attacker != player) {
            float reflected = (float) (blocked * ToolConfig.SHIELD_THORNS_SHARE.get());
            if (reflected > 0) {
                attacker.hurtServer((ServerLevel) player.level(), player.damageSources().thorns(player), reflected);
            }
        }

        int xp = Math.max(1, chanceRound(player, blocked * ToolConfig.SHIELD_BLOCK_XP_PER_DAMAGE.get()));
        ToolProgression.addXp(player, shield, xp);
    }

    // ---------------- Quick Guard ----------------

    /**
     * A shield only blocks once you have used it for a short time (0.25 seconds). Minecraft counts that from the total use time,
     * so we take the delay off that time at the start. This runs on the client and the server.
     */
    @SubscribeEvent
    public static void onStartUsing(LivingEntityUseItemEvent.Start event) {
        BlocksAttacks blocksAttacks = event.getItem().get(DataComponents.BLOCKS_ATTACKS);
        if (blocksAttacks == null || !(event.getEntity() instanceof Player) || !ShieldPerk.QUICK_GUARD.works(event.getItem())) return;
        event.setDuration(Math.max(1, event.getDuration() - blocksAttacks.blockDelayTicks()));
    }

    // ---------------- Unshaken ----------------

    /** Players whose shield was just hit by an axe, with how long it stays disabled. */
    private static final Map<UUID, Disabled> DISABLED = new HashMap<>();

    private record Disabled(ItemStack shield, int ticks) {
    }

    /** Minecraft disables the shield right after the block, for the full time. We change that in the next tick, so here we only note it. */
    private static void rememberDisabled(ServerPlayer player, ItemStack shield, DamageSource source) {
        if (!ShieldPerk.UNSHAKEN.works(shield) || source.is(DamageTypeTags.IS_PROJECTILE)
                || !(source.getDirectEntity() instanceof LivingEntity attacker)) return;
        BlocksAttacks blocksAttacks = shield.get(DataComponents.BLOCKS_ATTACKS);
        float seconds = attacker.getSecondsToDisableBlocking();
        if (blocksAttacks == null || seconds <= 0) return;
        double ticks = seconds * 20 * blocksAttacks.disableCooldownScale() * (1 - ToolConfig.UNSHAKEN_REDUCTION.get());
        DISABLED.put(player.getUUID(), new Disabled(shield, (int) Math.round(ticks)));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (DISABLED.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) return;
        Disabled disabled = DISABLED.remove(player.getUUID());
        if (disabled == null || !player.getCooldowns().isOnCooldown(disabled.shield())) return;
        if (disabled.ticks() > 0) player.getCooldowns().addCooldown(disabled.shield(), disabled.ticks()); // replaces the longer one
        else player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(disabled.shield()));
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
