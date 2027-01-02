package com.dhtdesign.toolleveling.armor.chestplate;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.MobPush;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.sword.SwordPerkEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What the chestplate perks do (see ChestplatePerk). Everything here runs on the server.
 * - Environmental Protection: less or no damage from hazards. (The shorter burning is an attribute, see Chestplate.)
 * - Guardian: a barrier that takes damage before your hearts do, and before vanilla's yellow absorption hearts.
 * - Shockwave: when an attack breaks that barrier, it knocks the mobs around you back.
 * - Last Stand: less damage for a while when your health gets low.
 * The void and /kill go through Guardian and Last Stand, as they go through everything else.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ChestplateEvents {

    // ---------------- Environmental Protection ----------------

    /** Share of this damage the worn chestplate takes away: 0 = nothing, 1 = all of it. */
    private static double hazardReduction(ServerPlayer player, DamageSource source) {
        if (!ChestplatePerk.ENVIRONMENTAL_PROTECTION.worksFor(player)) return 0;
        int stage = ChestplatePerk.environmentalStage(ToolProgression.getLevel(player.getItemBySlot(EquipmentSlot.CHEST)));

        if (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH) || source.is(DamageTypes.FREEZE)) {
            return stage == 1 ? ToolConfig.ENVIRONMENTAL_FIRST_REDUCTION.get() : 1;
        }
        if (stage < 2) return 0;
        if (source.is(DamageTypes.HOT_FLOOR)) return 1; // magma blocks
        if (source.is(DamageTypes.LAVA)) return ToolConfig.ENVIRONMENTAL_LAVA_REDUCTION.get();
        if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.CAMPFIRE)) {
            return ToolConfig.ENVIRONMENTAL_FIRE_REDUCTION.get();
        }
        return 0;
    }

    /** Hazards you are immune to: the hit never happens, so there is no red flash, sound or armor wear either. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded()) return;
        if (hazardReduction(player, event.getSource()) >= 1) event.setCanceled(true);
    }

    // ---------------- Taking damage ----------------

    /** After armor and enchantments, before the hearts: first the reductions, then the barrier takes what is left. */
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded()) return;
        float damage = event.getNewDamage();
        if (damage <= 0) return;

        damage *= (float) (1 - hazardReduction(player, event.getSource()));

        ChestplateTimers timers = player.getData(ModAttachments.CHESTPLATE_TIMERS);
        if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) { // the void and /kill
            if (timers.active() > 0 && ChestplatePerk.LAST_STAND.worksFor(player)) {
                damage *= (float) (1 - ToolConfig.LAST_STAND_DAMAGE_REDUCTION.get());
            }
            float barrier = player.getData(ModAttachments.GUARDIAN_BARRIER);
            if (barrier > 0 && ChestplatePerk.GUARDIAN.worksFor(player)) {
                float absorbed = Math.min(barrier, damage);
                damage -= absorbed;
                player.setData(ModAttachments.GUARDIAN_BARRIER, barrier - absorbed);
                if (absorbed >= barrier) {
                    playSound(player, SoundEvents.AMETHYST_BLOCK_BREAK, 1.0f);
                    if (isAttack(player, event.getSource()) && ChestplatePerk.SHOCKWAVE.worksFor(player)) shockwave(player);
                }
            }
        }
        if (timers.quiet() > 0) player.setData(ModAttachments.CHESTPLATE_TIMERS, timers.withQuiet(0));
        event.setNewDamage(damage);
    }

    /** Did a mob or another player do this damage, also with an arrow or an explosion? Not falling, fire, drowning or your own TNT. */
    private static boolean isAttack(ServerPlayer player, DamageSource source) {
        return source.getEntity() instanceof LivingEntity attacker && attacker != player;
    }

    /** Hostile mobs, and others that are after you (an angry wolf or iron golem). Never animals that just stand there. */
    private static void shockwave(ServerPlayer player) {
        MobPush.push(player, ToolConfig.SHOCKWAVE_RADIUS.get(), ToolConfig.SHOCKWAVE_STRENGTH.get(),
                mob -> SwordPerkEvents.isHostile(mob) || mob.getTarget() == player);
        player.level().sendParticles(ParticleTypes.GUST, player.getX(), player.getY(0.5), player.getZ(), 1, 0, 0, 0, 0);
        playSound(player, SoundEvents.WIND_CHARGE_BURST.value(), 1.0f);
    }

    /** Last Stand starts when a hit leaves you under the threshold. It helps against the hits after that one. */
    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded()) return;
        float health = player.getHealth();
        if (health <= 0 || health >= player.getMaxHealth() * ToolConfig.LAST_STAND_HEALTH_THRESHOLD.get()) return;
        ChestplateTimers timers = player.getData(ModAttachments.CHESTPLATE_TIMERS);
        if (timers.cooldown() > 0 || !ChestplatePerk.LAST_STAND.worksFor(player)) return;

        int seconds = ToolConfig.LAST_STAND_DURATION.get();
        player.setData(ModAttachments.CHESTPLATE_TIMERS,
                new ChestplateTimers(timers.quiet(), seconds * 20, ToolConfig.LAST_STAND_COOLDOWN.get() * 20));
        player.sendSystemMessage(Component.literal("Last Stand! " + ToolProgression.percent(ToolConfig.LAST_STAND_DAMAGE_REDUCTION.get())
                + " less damage for " + seconds + " seconds").withStyle(ChatFormatting.GOLD), true);
        playSound(player, SoundEvents.BEACON_ACTIVATE, 1.5f);
    }

    // ---------------- Every tick: the clocks ----------------

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !ToolConfig.isLoaded() || player.isDeadOrDying()) return;
        ChestplateTimers old = player.getData(ModAttachments.CHESTPLATE_TIMERS);
        int quiet = old.quiet();

        float barrier = player.getData(ModAttachments.GUARDIAN_BARRIER);
        float newBarrier = barrier;
        if (ChestplatePerk.GUARDIAN.worksFor(player)) {
            float full = ToolConfig.GUARDIAN_ABSORPTION.get().floatValue();
            int needed = ToolConfig.GUARDIAN_RECHARGE_TIME.get() * 20;
            if (quiet < needed) quiet++;
            if (quiet >= needed || barrier > full) newBarrier = full; // (barrier > full: the config was lowered)
        } else {
            // Taken off or broken: the barrier is gone, and the wait starts again after putting it back on.
            newBarrier = 0;
            quiet = 0;
        }
        if (newBarrier != barrier) player.setData(ModAttachments.GUARDIAN_BARRIER, newBarrier);

        ChestplateTimers now = new ChestplateTimers(quiet, Math.max(0, old.active() - 1), Math.max(0, old.cooldown() - 1));
        if (now.equals(old)) return;
        player.setData(ModAttachments.CHESTPLATE_TIMERS, now);
        if (old.cooldown() > 0 && now.cooldown() == 0 && ChestplatePerk.LAST_STAND.worksFor(player)) {
            player.sendSystemMessage(Component.literal("Last Stand is ready again.").withStyle(ChatFormatting.GREEN), true);
        }
    }

    private static void playSound(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 0.6f, pitch);
    }
}
