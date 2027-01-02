package com.dhtdesign.toolleveling.client.helmet;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.diverslens.DiversLens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Draws the Diver's Lens: moves the water's fog so far away that you never see it.
 * The fog at the edge of your render distance stays, so chunks still don't appear out of nothing.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class DiversLensClient {

    /** Water only. Under Blindness or Darkness the fog comes from that effect, not from the water, so it stays. */
    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getType() != FogType.WATER || !(event.getEnvironment() instanceof WaterFogEnvironment)) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.getCameraEntity() != player || !DiversLens.isActive(player)) return; // only for your own view

        event.setNearPlaneDistance(Float.MAX_VALUE);
        event.setFarPlaneDistance(Float.MAX_VALUE);
        FogData fog = event.getFogData();
        fog.skyEnd = Math.max(fog.skyEnd, fog.renderDistanceEnd);
        fog.cloudEnd = Math.max(fog.cloudEnd, fog.renderDistanceEnd);
    }
}
