package com.dhtdesign.toolleveling.client.pick;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.ToolSettingPayload;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.pick.VeinShape;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Choosing Vein Miner's shape: hold the Vein Miner key (Sneak) and scroll, with a pickaxe that has more than one shape.
 * A dark panel above the hotbar shows the shapes and the chosen one, while you hold the key and look at a block, and shortly
 * after scrolling. Scrolling only asks the server; the panel changes when the server sends the pickaxe back.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class VeinShapeHud {

    private static final int BOX = 20;
    private static final int BOX_GAP = 2;
    private static final int PADDING = 6;
    private static final int LINE = 11;
    private static final int MIN_WIDTH = 150;
    /** Just above the messages over the hotbar. */
    private static final int ABOVE_BOTTOM = 72;
    /** On a lower screen the title and the hint are left out, so the crosshair stays free. */
    private static final int SMALL_SCREEN = 300;
    /** How long the panel stays after scrolling, in ticks. */
    private static final int STAYS = 30;

    private static final int PANEL_COLOR = 0xD0202020;
    private static final int BOX_COLOR = 0xFF383838;
    private static final int BOX_EDGE_COLOR = 0xFF555555;
    private static final int SQUARE_COLOR = 0xFF9ADDD0;
    private static final int CHOSEN_COLOR = 0xFFFFD75E;
    private static final int TEXT_COLOR = 0xFFB8B8B8;

    private static int scrolledAt = -STAYS;

    /** With more than one shape to choose from, the wheel changes the shape and not the hotbar slot. Not in creative, where Vein Miner doesn't run. */
    private static boolean canScroll(Player player) {
        return player != null && !player.isSpectator() && !player.isCreative() && ToolConfig.isLoaded() && ToolConfig.VEIN_MINER_SCROLLING.get()
                && ToolProgression.veinMinerOn(player.getMainHandItem())
                && VeinShape.available(player.getMainHandItem()).size() > 1;
    }

    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (!ClientEvents.veinKeyHeld() || !canScroll(Minecraft.getInstance().player)) return;
        event.setCanceled(true);
        // Whole steps. On some computers, Shift turns the wheel sideways: Minecraft's hotbar uses that in the same way.
        int wheel = event.getAccumulatedScrollY() == 0 ? -event.getAccumulatedScrollX() : event.getAccumulatedScrollY();
        if (wheel == 0) return;
        // Like the hotbar: up goes left, down goes right.
        scrolledAt = ClientEvents.ticks();
        ClientPacketDistributor.sendToServer(new ToolSettingPayload(
                wheel > 0 ? ToolSettingPayload.VEIN_SHAPE_PREVIOUS : ToolSettingPayload.VEIN_SHAPE_NEXT));
    }

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath("toolleveling", "vein_shapes"), VeinShapeHud::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.hud.isHidden() || !canScroll(mc.player)) return; // hidden = F1
        boolean aiming = ClientEvents.veinKeyHeld() && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK;
        if (!aiming && ClientEvents.ticks() - scrolledAt >= STAYS) return;

        ItemStack pickaxe = mc.player.getMainHandItem();
        List<VeinShape> shapes = VeinShape.available(pickaxe);
        VeinShape chosen = VeinShape.of(pickaxe);
        String title = "Vein Miner \u2022 Level " + ToolProgression.getLevel(pickaxe);
        String hint = (ClientEvents.VEIN_MINER_KEY.isUnbound() ? mc.options.keyShift : ClientEvents.VEIN_MINER_KEY)
                .getTranslatedKeyMessage().getString() + " + Scroll to change shape";
        boolean small = graphics.guiHeight() < SMALL_SCREEN;

        int boxesWidth = shapes.size() * (BOX + BOX_GAP) - BOX_GAP;
        int width = Math.max(MIN_WIDTH, Math.max(boxesWidth, small ? 0 : mc.font.width(hint)) + 2 * PADDING);
        int height = 2 * PADDING + BOX + (small ? 1 : 4) * LINE;
        int middle = graphics.guiWidth() / 2;
        int y = graphics.guiHeight() - ABOVE_BOTTOM - height;
        graphics.fill(middle - width / 2, y, middle - width / 2 + width, y + height, PANEL_COLOR);

        y += PADDING;
        if (!small) {
            graphics.centeredText(mc.font, title, middle, y, TEXT_COLOR);
            y += LINE;
        }
        graphics.centeredText(mc.font, chosen.label(), middle, y, CHOSEN_COLOR);
        y += LINE;
        if (!small) {
            graphics.centeredText(mc.font, sizeText(pickaxe, chosen), middle, y, TEXT_COLOR);
            y += LINE;
        }
        for (int i = 0; i < shapes.size(); i++) {
            drawBox(graphics, shapes.get(i), shapes.get(i) == chosen, middle - boxesWidth / 2 + i * (BOX + BOX_GAP), y);
        }
        if (!small) graphics.centeredText(mc.font, hint, middle, y + BOX + 3, TEXT_COLOR);
    }

    /** The most it can mine, when everything is solid. */
    private static String sizeText(ItemStack pickaxe, VeinShape shape) {
        int most = ToolProgression.veinSize(pickaxe);
        if (!shape.isTunnel()) return most + " connected blocks";
        int depth = shape.depth(most);
        if (shape.isDiagonal()) return depth + (depth == 1 ? " block " : " blocks ") + "diagonally " + (shape == VeinShape.MINING_TUNNEL ? "down" : "up");
        return depth + (depth == 1 ? " block deep" : " blocks deep");
    }

    /** A little picture: the tunnel seen from the front, diagonal ones from the side, or a plus sign for Shapeless. */
    private static void drawBox(GuiGraphicsExtractor graphics, VeinShape shape, boolean chosen, int x, int y) {
        graphics.fill(x, y, x + BOX, y + BOX, chosen ? CHOSEN_COLOR : BOX_EDGE_COLOR);
        graphics.fill(x + 1, y + 1, x + BOX - 1, y + BOX - 1, BOX_COLOR);
        // 3 by 3 little squares of 3 pixels, with 1 pixel between them. Row 0 is the bottom one.
        for (int column = 0; column < 3; column++) {
            for (int row = 0; row < 3; row++) {
                boolean filled = switch (shape) {
                    case SHAPELESS -> column == 1 || row == 1;
                    case TUNNEL_1X1 -> column == 1 && row == 0;
                    case MINING_TUNNEL -> row == 2 - column;
                    case ESCAPE_TUNNEL -> row == column;
                    case TUNNEL_1X2 -> column == 1 && row < 2;
                    case TUNNEL_3X3 -> true;
                };
                int left = x + 5 + column * 4;
                int top = y + 13 - row * 4;
                if (filled) graphics.fill(left, top, left + 3, top + 3, SQUARE_COLOR);
            }
        }
    }
}
