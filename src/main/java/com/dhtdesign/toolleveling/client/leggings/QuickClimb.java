package com.dhtdesign.toolleveling.client.leggings;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.armor.leggings.Leggings;
import com.dhtdesign.toolleveling.config.ToolConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Leggings perk Quick Climb: you go up ladders, vines and other climbable blocks faster. Going down and holding on stay the same.
 * Your own game decides how you move in Minecraft, so this only runs there.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class QuickClimb {

    /**
     * Every tick you climb, Minecraft sets the same upward speed for the next step (about 0.12 blocks per tick), so we can raise it
     * after the tick without it adding up. You climb while you push against the block or hold jump.
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof LocalPlayer player) || !player.onClimbable()) return;
        if (!player.horizontalCollision && !player.input.keyPresses.jump()) return;
        if (player.getAbilities().flying || player.isPassenger() || player.isInWater() || player.isInLava()) return;
        Vec3 movement = player.getDeltaMovement();
        if (movement.y <= 0 || !ToolConfig.isLoaded() || !Leggings.hasQuickClimb(player)) return;
        player.setDeltaMovement(movement.x, movement.y * (1 + ToolConfig.QUICK_CLIMB_BONUS.get()), movement.z);
    }
}
