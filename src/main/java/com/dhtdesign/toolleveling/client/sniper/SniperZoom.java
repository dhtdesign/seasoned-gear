package com.dhtdesign.toolleveling.client.sniper;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.sniper.SniperShotPayload;
import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBolts;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Sniper card, with a loaded crossbow in your main hand: hold right-click to zoom in like a spyglass, left-click to shoot.
 * Scrolling changes the zoom, and the last zoom is remembered (config/ClientConfig).
 * After the shot the zoom stays until you let go of right-click, so you can watch the arrow land. Only then can you load again.
 * Minecraft's own spyglass only zooms while the item is being "used", and using a loaded crossbow shoots it.
 * So the parts of the spyglass (zoom, slower mouse, round view, hidden hands, sounds) are done here.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class SniperZoom {

    /** Was the zoom on last tick? For the sounds. */
    private static boolean wasZooming;

    /** The round view grows to its full size when you zoom in, the same as with a spyglass. */
    private static final float SCOPE_START = 0.5F;
    private static final float SCOPE_FULL = 1.125F;
    private static float scopeScale = SCOPE_START;

    /** Right-click is held to aim. Not set when that click opened a door or a chest instead. */
    private static boolean aiming;

    /** Left-click has shot and is still held: it must not start mining the block in front of you. */
    private static boolean shotHeld;

    /** No shot is being watched. */
    private static final int NOT_WATCHING = -1;

    /** The hotbar slot of the crossbow that shot while right-click was held. Until you let go, it stays zoomed in and doesn't load. */
    private static int watchedSlot = NOT_WATCHING;

    /** The crossbow has shot and right-click is still held. Ends early if you switch to another slot or lose the crossbow. */
    private static boolean isWatchingShot(Minecraft mc) {
        return watchedSlot != NOT_WATCHING && mc.player != null && mc.options.keyUse.isDown()
                && mc.player.getInventory().getSelectedSlot() == watchedSlot
                && Sniper.fits(mc.player.getMainHandItem()) && Sniper.isActive(mc.player.getMainHandItem());
    }

    /** The least you can zoom in, and how much one step of the mouse wheel changes the zoom. */
    private static final double MIN_ZOOM = 1.5;
    private static final double ZOOM_STEP = 1.25;

    /** The zoom is shown for this long after scrolling, in ticks. */
    private static final int ZOOM_TEXT_STAYS = 30;
    private static final int ZOOM_TEXT_COLOR = 0xFFFFFFFF;
    private static int scrolledAt = -ZOOM_TEXT_STAYS;

    /** The zoom was changed and still has to be written to the config file. */
    private static boolean zoomChanged;

    /** The zoom you last used, but never more than the world allows. */
    private static double zoom() {
        return Math.min(ClientConfig.SNIPER_LAST_ZOOM.get(), ToolConfig.SNIPER_ZOOM.get());
    }

    public static boolean isZooming() {
        Minecraft mc = Minecraft.getInstance();
        return aiming && mc.player != null && mc.player.isAlive() && mc.gui.screen() == null
                && mc.options.keyUse.isDown() && mc.options.getCameraType().isFirstPerson()
                && (Sniper.isReady(mc.player) || isWatchingShot(mc));
    }

    /** Right-click reached the crossbow (nothing to open in front of you). Sniper.onRightClick keeps it from shooting. */
    @SubscribeEvent(receiveCanceled = true)
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() == Minecraft.getInstance().player && event.getHand() == InteractionHand.MAIN_HAND
                && Sniper.isReady(event.getEntity())) {
            aiming = true;
        }
    }

    /** Minecraft is about to act on a mouse button. It asks again and again while the button is held. */
    @SubscribeEvent
    public static void onMouseButton(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (event.isUseItem()) {
            // While zoomed in, moving the crosshair over a door or lever must not use it.
            // After a shot, the button that is still held must not load the crossbow again.
            if (isZooming() || isWatchingShot(mc)) cancel(event);
        } else if (event.isAttack()) {
            if (!mc.options.keyAttack.isDown()) shotHeld = false; // a very short click
            if (shotHeld) {
                cancel(event);
            } else if (Sniper.isReady(mc.player)) {
                cancel(event);
                shotHeld = true;
                boolean scoped = isZooming();
                if (SpecialBolts.hasLoaded(mc.player.getMainHandItem()) && !scoped) {
                    SpecialBolts.warn(mc.player);
                    return;
                }
                if (mc.options.keyUse.isDown()) watchedSlot = mc.player.getInventory().getSelectedSlot();
                ClientPacketDistributor.sendToServer(new SniperShotPayload(mc.player.getYRot(), mc.player.getXRot(), scoped));
            } else if (isWatchingShot(mc)) {
                cancel(event); // clicking again while watching must not hit or mine
                shotHeld = true;
            }
        }
    }

    private static void cancel(InputEvent.InteractionKeyMappingTriggered event) {
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    /** While right-click is held with a Sniper crossbow, also while loading it, the wheel never changes the hotbar slot. */
    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator() || !mc.options.keyUse.isDown()) return;
        if (!Sniper.fits(mc.player.getMainHandItem()) || !Sniper.isActive(mc.player.getMainHandItem())) return;
        event.setCanceled(true);
        if (!isZooming()) return;
        // Whole steps. On some computers, Shift turns the wheel sideways: Minecraft's hotbar uses that in the same way.
        int wheel = event.getAccumulatedScrollY() == 0 ? -event.getAccumulatedScrollX() : event.getAccumulatedScrollY();
        if (wheel == 0) return;
        // Up zooms in, down zooms out.
        ClientConfig.SNIPER_LAST_ZOOM.set(Mth.clamp(zoom() * Math.pow(ZOOM_STEP, wheel), MIN_ZOOM, ToolConfig.SNIPER_ZOOM.get()));
        zoomChanged = true;
        scrolledAt = ClientEvents.ticks();
    }

    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        if (event.getPlayer() == Minecraft.getInstance().player && isZooming()) {
            event.setNewFovModifier(1.0F / (float) zoom());
        }
    }

    /** Slows the mouse down with the zoom. At 10x this is exactly the spyglass: 8 times slower. */
    @SubscribeEvent
    public static void onTurn(CalculatePlayerTurnEvent event) {
        if (!isZooming()) return;
        double speed = Math.min(1.0, 1.25 / zoom());
        // Minecraft turns by (setting * 0.6 + 0.2) to the power of 3, so work back from there to the setting.
        double base = event.getMouseSensitivity() * 0.6 + 0.2;
        event.setMouseSensitivity((base * Math.cbrt(speed) - 0.2) / 0.6);
    }

    /** No hands or crossbow in view while zoomed in. */
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (isZooming()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.options.keyAttack.isDown()) shotHeld = false;
        if (!isWatchingShot(mc)) {
            watchedSlot = NOT_WATCHING;
            if (mc.player == null || !mc.options.keyUse.isDown() || !Sniper.isReady(mc.player)) aiming = false;
        }

        boolean zooming = isZooming();
        if (zooming == wasZooming) return;
        wasZooming = zooming;
        if (!zooming && zoomChanged) {
            ClientConfig.SPEC.save(); // once, not on every step of the wheel
            zoomChanged = false;
        }
        if (mc.player != null) mc.player.playSound(zooming ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F);
    }

    // ---------------- The round view ----------------

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        // Right above Minecraft's own spyglass view, so the crosshair and hotbar are drawn over it.
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS,
                Identifier.fromNamespaceAndPath("toolleveling", "sniper_scope"), SniperZoom::drawScope);
    }

    /** The same picture and size as Minecraft's spyglass (Hud.extractSpyglassOverlay), with black around it. */
    private static void drawScope(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!isZooming()) {
            scopeScale = SCOPE_START;
            return;
        }
        scopeScale = Mth.lerp(Math.min(1.0F, 0.5F * deltaTracker.getGameTimeDeltaTicks()), scopeScale, SCOPE_FULL);

        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        int size = Mth.floor(Math.min(screenWidth, screenHeight) * scopeScale);
        int left = (screenWidth - size) / 2;
        int top = (screenHeight - size) / 2;
        int right = left + size;
        int bottom = top + size;
        graphics.blit(RenderPipelines.GUI_TEXTURED, Hud.SPYGLASS_SCOPE_LOCATION, left, top, 0.0F, 0.0F, size, size, size, size);

        int black = 0xFF000000;
        graphics.fill(RenderPipelines.GUI, 0, bottom, screenWidth, screenHeight, black);
        graphics.fill(RenderPipelines.GUI, 0, 0, screenWidth, top, black);
        graphics.fill(RenderPipelines.GUI, 0, top, left, bottom, black);
        graphics.fill(RenderPipelines.GUI, right, top, screenWidth, bottom, black);

        if (ClientEvents.ticks() - scrolledAt < ZOOM_TEXT_STAYS) {
            graphics.centeredText(Minecraft.getInstance().font, String.format(Locale.ROOT, "%.1fx", zoom()),
                    screenWidth / 2, screenHeight / 2 + size / 5, ZOOM_TEXT_COLOR);
        }
    }
}
