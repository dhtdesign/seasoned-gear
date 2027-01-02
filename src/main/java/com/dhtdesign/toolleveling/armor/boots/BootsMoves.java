package com.dhtdesign.toolleveling.armor.boots;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.ArmorEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The server's part of Air Step and Windrunner. In Minecraft every player's own game decides how they move, so the jump and
 * the dash happen in client/boots/BootsMovement. It then tells the server (BootsMovePayload), which does the rest here:
 * the durability, and the wind that everyone nearby sees and hears.
 *
 * It also checks the one jump and the cooldown again, so a changed game can't flood the server with wind and sounds.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class BootsMoves {

    /** Messages can arrive a bit early or late, so allow this many ticks of difference. */
    private static final int LAG_TICKS = 10;
    /** Players who used their Air Step and haven't landed yet. */
    private static final Set<UUID> AIR_STEPPED = new HashSet<>();
    /** The server tick of each player's last Windrunner. */
    private static final Map<UUID, Integer> LAST_DASH = new HashMap<>();

    /** Landed, or in water, on a ladder or in a boat: the Air Step is back. The same rules as in BootsMovement. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (AIR_STEPPED.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.onGround() || player.isInWater() || player.isInLava() || player.onClimbable() || player.isPassenger()) {
            AIR_STEPPED.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        AIR_STEPPED.remove(event.getEntity().getUUID());
        LAST_DASH.remove(event.getEntity().getUUID());
    }

    public static void airStep(ServerPlayer player) {
        if (!canMove(player) || !BootsPerk.AIR_STEP.worksFor(player) || player.onGround() || !AIR_STEPPED.add(player.getUUID())) return;
        player.jumpFromGround(); // a normal jump for the server too, so it costs the same hunger and counts as a jump
        wear(player, ToolConfig.AIR_STEP_DURABILITY_COST.get());
        wind(player, SoundEvents.BREEZE_JUMP, 1.4f);
    }

    public static void windrunner(ServerPlayer player) {
        if (!canMove(player) || !BootsPerk.WINDRUNNER.worksFor(player)) return;
        int now = player.level().getServer().getTickCount();
        Integer last = LAST_DASH.get(player.getUUID());
        if (last != null && now - last < ToolConfig.WINDRUNNER_COOLDOWN.get() * 20 - LAG_TICKS) return;
        LAST_DASH.put(player.getUUID(), now);
        wear(player, ToolConfig.WINDRUNNER_DURABILITY_COST.get());
        wind(player, SoundEvents.WIND_CHARGE_THROW, 0.8f);
    }

    private static boolean canMove(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && !player.isPassenger();
    }

    /** Unbreaking can make the cost less. The boots stop at the broken point, so they never disappear. */
    private static void wear(ServerPlayer player, int cost) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        if (!boots.isDamageableItem()) return;
        int before = ToolProgression.usesLeft(boots);
        cost = Math.min(cost, before - ToolProgression.brokenAt());
        if (cost <= 0) return;
        boots.hurtAndBreak(cost, player, EquipmentSlot.FEET);
        int after = ToolProgression.usesLeft(boots);
        if (after < before) ArmorEvents.warn(player, boots, after);
    }

    private static void wind(ServerPlayer player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 0.5f, pitch);
        player.level().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.1, player.getZ(), 8, 0.25, 0.05, 0.25, 0.03);
    }
}
