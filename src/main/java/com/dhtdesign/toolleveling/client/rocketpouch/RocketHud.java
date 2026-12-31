package com.dhtdesign.toolleveling.client.rocketpouch;

import com.dhtdesign.toolleveling.client.quiver.QuiverRadialScreen;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.rocketpouch.RocketBoost;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Above the hotbar while you glide: a rocket in the center, its flight on the left, and how many are left on the right.
 * These are the rockets the Rocket Boost key uses next.
 * Only shows if there are rockets without stars in your Rocket Pouches. The number is red when they are almost used up.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class RocketHud {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    /** This many or fewer = red. */
    private static final int FEW = 5;

    /** The picture of the rocket is narrower than its 16x16 item: where it starts, and how wide it is without the fuse. */
    private static final int ROCKET_LEFT = 6;
    private static final int ROCKET_WIDTH = 5;
    private static final int ROCKET_TOP = 2;
    private static final int ROCKET_HEIGHT = 13;
    /** The dark shape of the rocket, drawn over it during the cooldown. */
    private static final Identifier DARK_ROCKET = Identifier.fromNamespaceAndPath("toolleveling", "rocketpouch/rocket_cooldown");
    /** Between the rocket and the numbers, the same on both sides. */
    private static final int GAP = 8;

    /** The rockets to show. Looked up once per tick, not every frame. */
    private static int updatedAt = -1;
    private static ItemStack rockets = ItemStack.EMPTY;

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.OVERLAY_MESSAGE,
                Identifier.fromNamespaceAndPath("toolleveling", "rockets_left"), RocketHud::draw);
    }

    /** The rocket turns dark when one is used, and fills up again from the bottom until the next one can be used. */
    private static void drawRocket(GuiGraphicsExtractor graphics, int x, int y, float cooldown) {
        graphics.item(rockets, x, y);
        if (cooldown <= 0f) return;
        int dark = Mth.ceil(cooldown * ROCKET_HEIGHT);
        graphics.enableScissor(x, y, x + 16, y + ROCKET_TOP + dark);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, DARK_ROCKET, x, y, 16, 16);
        graphics.disableScissor();
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !player.isFallFlying() || player.isSpectator() || mc.gui.hud.isHidden()) return; // hidden = F1
        if (updatedAt != ClientEvents.ticks()) {
            updatedAt = ClientEvents.ticks();
            rockets = RocketBoost.nextRockets(player);
        }
        if (rockets.isEmpty()) return;

        // Just above the place where Minecraft shows messages such as "No safe rockets in the Rocket Pouch".
        int message = Math.max(Math.max(mc.gui.hud.leftHeight, mc.gui.hud.rightHeight) + 9, 68);
        int textY = graphics.guiHeight() - message - 16;
        int left = graphics.guiWidth() / 2 - ROCKET_WIDTH / 2;
        int right = left + ROCKET_WIDTH;

        String flight = String.valueOf(RocketBoost.flight(rockets));
        int flightWidth = QuiverRadialScreen.SMALL_ICON + 1 + mc.font.width(flight) - 1; // the last pixel of a number is empty
        QuiverRadialScreen.drawNumber(graphics, mc.font, QuiverRadialScreen.FLIGHT, flight, left - GAP - flightWidth, textY, WHITE);
        drawRocket(graphics, left - ROCKET_LEFT, textY - 5, // -5: its middle is level with the numbers
                RocketBoost.cooldown(player, deltaTracker.getGameTimeDeltaPartialTick(false)));
        graphics.text(mc.font, String.valueOf(rockets.getCount()), right + GAP, textY, rockets.getCount() > FEW ? WHITE : RED);
    }
}
