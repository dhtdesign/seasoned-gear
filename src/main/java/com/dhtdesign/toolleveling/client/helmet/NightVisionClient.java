package com.dhtdesign.toolleveling.client.helmet;

import com.dhtdesign.toolleveling.ToolLeveling;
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
 * Draws the helmet's Night Vision: like the potion, but only as bright as torch light (helmetNightVisionLight), and without giving you the effect.
 * So it can't flicker, shows no effect icon, and a real Night Vision potion keeps running untouched underneath.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class NightVisionClient {

    /** Only for your own view, not while you spectate through another entity. */
    private static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        return player != null && mc.getCameraEntity() == player && Helmet.nightVisionActive(player);
    }

    /** How strongly Minecraft draws block light: its lightmap uses 1.4 plus a small flicker, which we leave out. */
    private static final float BLOCK_LIGHT_FACTOR = 1.4f;

    /** The night vision intensity of the last frame (0 = none, 1 = the potion). The fog uses it too. */
    private static float intensity;

    /** How bright a block light level (torch = 14) is in Minecraft's lightmap shader, before the Brightness slider. */
    private static float blockLight(int level) {
        float part = level / 15.0f;
        return part / (4.0f - 3.0f * part) * BLOCK_LIGHT_FACTOR;
    }

    /**
     * The night vision intensity that makes full darkness as bright as a spot with the light level from the config.
     * The shader adds block light to the dimension's own light, but uses night vision instead of that light, so we count both.
     * The Brightness slider changes both the same way afterwards, so this fits every slider setting.
     */
    private static float torchIntensity(LightmapRenderState state) {
        float potion = brightest(state.nightVisionColor);
        if (potion <= 0) return 0.0f;
        float wanted = brightest(state.ambientColor) + blockLight(ToolConfig.HELMET_NIGHT_VISION_LIGHT.get());
        return Math.min(1.0f, wanted / potion);
    }

    private static float brightest(Vector3fc color) {
        return Math.max(color.x(), Math.max(color.y(), color.z()));
    }

    /** Brightens the light in the world. Runs after Minecraft worked out the light and before it draws it. */
    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        if (!active()) return;
        LightmapRenderState state = Minecraft.getInstance().gameRenderer.gameRenderState().lightmapRenderState;
        // The real potion keeps its full brightness, and Conduit Power is never made dimmer.
        boolean potion = Minecraft.getInstance().player.hasEffect(MobEffects.NIGHT_VISION);
        intensity = potion ? 1.0f : Math.max(state.nightVisionEffectIntensity, torchIntensity(state));
        state.nightVisionEffectIntensity = intensity;
    }

    /** Brightens the fog and horizon the same way the potion does, but as much weaker as the light (not underwater, and not during Darkness). */
    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getFluidInCamera() == FogType.WATER || !active()) return;
        if (Minecraft.getInstance().player.hasEffect(MobEffects.DARKNESS)) return;
        float red = event.getRed(), green = event.getGreen(), blue = event.getBlue();
        if (red <= 0 || green <= 0 || blue <= 0) return;
        float full = 1.0f / Math.max(red, Math.max(green, blue)); // what the potion does
        float scale = 1.0f + (full - 1.0f) * intensity;
        event.setRed(red * scale);
        event.setGreen(green * scale);
        event.setBlue(blue * scale);
    }
}
