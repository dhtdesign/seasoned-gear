package com.dhtdesign.toolleveling.tools.shield;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.MobPush;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Shield perk: attack while you block to knock the mobs in front of you back. It does no damage and costs no durability.
 * The click is noticed in the player's own game (client/shield/ShieldBashClient). The server checks everything again and does the push.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ShieldBash {

    /** Mobs up to 60 degrees left or right of where you look are in front of you: this is the cosine of that angle. */
    private static final double FRONT = 0.5;

    /** The game time from which each player can bash again. */
    private static final Map<UUID, Long> READY_AT = new HashMap<>();

    /** The player clicked attack while blocking (see ShieldBashPayload). A bash that hits nobody doesn't start the cooldown. */
    public static void bash(ServerPlayer player) {
        if (player.isSpectator() || !ShieldPerk.SHIELD_BASH.worksForBlocking(player)) return;
        ServerLevel level = player.level();
        long now = level.getGameTime();
        long cooldown = Math.round(ToolConfig.SHIELD_BASH_COOLDOWN.get() * 20);
        // Never more than the whole cooldown: it can be made shorter in the config.
        long left = Math.min(cooldown, READY_AT.getOrDefault(player.getUUID(), 0L) - now);
        if (left > 0) {
            player.sendSystemMessage(Component.literal("Shield Bash is ready in " + (left + 19) / 20 + " s.").withStyle(ChatFormatting.GRAY), true);
            return;
        }

        int pushed = MobPush.push(player, ToolConfig.SHIELD_BASH_RANGE.get(), ToolConfig.SHIELD_BASH_STRENGTH.get(), mob -> isInFront(player, mob));
        if (pushed == 0) return;
        READY_AT.put(player.getUUID(), now + cooldown);
        Vec3 front = player.getEyePosition().add(Vec3.directionFromRotation(0, player.getYRot())).subtract(0, 0.5, 0);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, front.y, front.z, 1, 0, 0, 0, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0f, 0.7f);
    }

    private static boolean isInFront(ServerPlayer player, Mob mob) {
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 toMob = new Vec3(mob.getX() - player.getX(), 0, mob.getZ() - player.getZ());
        return toMob.lengthSqr() < 0.01 || toMob.normalize().dot(look) >= FRONT;
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        READY_AT.remove(event.getEntity().getUUID());
    }
}
