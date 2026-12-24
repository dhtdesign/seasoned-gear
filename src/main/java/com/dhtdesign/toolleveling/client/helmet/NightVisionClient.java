package com.dhtdesign.toolleveling.client.helmet;

import com.dhtdesign.toolleveling.armor.helmet.Helmet;
import com.dhtdesign.toolleveling.config.ToolConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3fc;

/**
 * Draws the helmet's Night Vision: like the potion, a bit less bright (helmetNightVisionStrength), and without giving you the effect.
 * So it can't flicker, shows no effect icon, and a real Night Vision potion keeps running untouched underneath.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class NightVisionClient {

    /** Only for your own view, not while you spectate through another entity. */
    private static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        return player != null && mc.getCameraEntity() == player && Helmet.nightVisionActive(player);
    }

    /** How bright, compared to the potion (1 = the same). While you have the real potion effect you get its full brightness. */
    private static float strength() {
        if (Minecraft.getInstance().player.hasEffect(MobEffects.NIGHT_VISION)) return 1.0f;
        return ToolConfig.HELMET_NIGHT_VISION_STRENGTH.get().floatValue();
    }

    /** What Minecraft's lightmap shader makes of a light value, with the Brightness slider (0 = Moody, 1 = Bright). */
    private static float onScreen(float light, float slider) {
        float dark = 1.0f - light;
        float bright = 1.0f - dark * dark * dark * dark;
        return light + (bright - light) * slider;
    }

    /**
     * The night vision intensity that looks `strength` times as bright as the potion in full darkness.
     * The Brightness slider lifts dark colors much more than bright ones, so on Bright an intensity of 0.85 would look
     * 97% as bright. We search for the value that really gives 85% on screen.
     */
    private static float intensityFor(float strength, LightmapRenderState state) {
        if (strength >= 1.0f) return 1.0f;
        Vector3fc color = state.nightVisionColor;
        float full = Math.min(1.0f, Math.max(color.x(), Math.max(color.y(), color.z())));
        float slider = Math.min(1.0f, Math.max(0.0f, state.brightness));
        float wanted = onScreen(full, slider) * strength;
        float low = 0.0f, high = 1.0f;
        for (int i = 0; i < 12; i++) {
            float middle = (low + high) / 2;
            if (onScreen(full * middle, slider) < wanted) low = middle;
            else high = middle;
        }
        return high;
    }

    /** Brightens the light in the world. Runs after Minecraft worked out the light and before it draws it. */
    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        if (!active()) return;
        LightmapRenderState state = Minecraft.getInstance().gameRenderer.gameRenderState().lightmapRenderState;
        state.nightVisionEffectIntensity = intensityFor(strength(), state);
    }

    /** Brightens the fog and horizon the same way the potion does (not underwater, and not during Darkness). */
    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() == FogType.WATER || !active()) return;
        if (Minecraft.getInstance().player.hasEffect(MobEffects.DARKNESS)) return;
        float red = event.getRed(), green = event.getGreen(), blue = event.getBlue();
        if (red <= 0 || green <= 0 || blue <= 0) return;
        float full = 1.0f / Math.max(red, Math.max(green, blue)); // what the potion does
        float scale = 1.0f + (full - 1.0f) * strength();
        event.setRed(red * scale);
        event.setGreen(green * scale);
        event.setBlue(blue * scale);
    }
}
