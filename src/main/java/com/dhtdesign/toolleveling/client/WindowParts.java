package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Parts for windows that look like Tool Settings: the window itself, the dark square with an item in it, the XP bar,
 * colored boxes that you click, and a steel slider to choose a page.
 * Used by the Advanced Repair Kit and Area Mining Settings.
 */
public final class WindowParts {

    public static final int TEXT_COLOR = 0xFF404040;
    public static final int GRAY_TEXT_COLOR = 0xFF505050;
    public static final int HEADING_COLOR = 0xFF707070;
    public static final int GREEN_TEXT_COLOR = 0xFF187A2E;
    public static final int RED_TEXT_COLOR = 0xFFA83232;
    public static final int BLUE_TEXT_COLOR = 0xFF2A4D86;

    /** The same box colors as in Tool Settings. */
    public static final int GREEN_BOX = 0xFFB4D2AE;
    public static final int RED_BOX = 0xFFD3B4B0;
    public static final int BLUE_BOX = 0xFFA9BFDC;
    public static final int GRAY_BOX = 0xFFA4A4A4;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int CHEST_WIDTH = 176;
    private static final int EDGE_SIDE = 8;
    private static final int EDGE_TOP = 4;
    /** A part below the top edge with only the side borders and the plain background: repeated to fill the height. */
    private static final int MIDDLE_HEIGHT = 12;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;

    private static final Identifier XP_BAR_BACKGROUND = Identifier.withDefaultNamespace("hud/experience_bar_background");
    private static final Identifier XP_BAR_PROGRESS = Identifier.withDefaultNamespace("hud/experience_bar_progress");
    private static final int XP_BAR_TEXTURE_WIDTH = 182;
    private static final int XP_BAR_HEIGHT = 5;

    private WindowParts() {
    }

    /** The 16x16 symbol on a side tab: textures/gui/sprites/tab/NAME.png. */
    public static Identifier tabIcon(String name) {
        return ToolLeveling.id("tab/" + name);
    }

    /** The normal Minecraft window in any size, made from the pieces of the chest window. */
    public static void window(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        int bottomEdge = y + height - EDGE_BOTTOM;
        windowRow(graphics, x, y, width, 0, EDGE_TOP);
        for (int rowY = y + EDGE_TOP; rowY < bottomEdge; rowY += MIDDLE_HEIGHT) {
            windowRow(graphics, x, rowY, width, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - rowY));
        }
        windowRow(graphics, x, bottomEdge, width, EDGE_BOTTOM_Y, EDGE_BOTTOM);
    }

    private static void windowRow(GuiGraphicsExtractor graphics, int left, int y, int width, int textureY, int rowHeight) {
        int rightEdge = left + width - EDGE_SIDE;
        int middleWidth = CHEST_WIDTH - 2 * EDGE_SIDE;
        windowPiece(graphics, left, y, 0, textureY, EDGE_SIDE, rowHeight);
        for (int x = left + EDGE_SIDE; x < rightEdge; x += middleWidth) {
            windowPiece(graphics, x, y, EDGE_SIDE, textureY, Math.min(middleWidth, rightEdge - x), rowHeight);
        }
        windowPiece(graphics, rightEdge, y, CHEST_WIDTH - EDGE_SIDE, textureY, EDGE_SIDE, rowHeight);
    }

    private static void windowPiece(GuiGraphicsExtractor graphics, int x, int y, int textureX, int textureY, int width, int height) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, textureX, textureY, width, height, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** The dark square with a big picture of an item. scale: 3 = three times as big as in a slot. */
    public static void itemBox(GuiGraphicsExtractor graphics, int x, int y, int size, ItemStack item, int scale) {
        graphics.fill(x, y, x + size, y + size, 0xFFFFFFFF);
        graphics.fill(x, y, x + size - 1, y + size - 1, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + size - 1, y + size - 1, 0xFF1A1A1A);
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + (size - 16 * scale) / 2f, y + (size - 16 * scale) / 2f);
        graphics.pose().scale(scale, scale);
        graphics.item(item, 0, 0);
        graphics.pose().popMatrix();
    }

    /** Minecraft's XP bar, filled for a part between 0 and 1. At most 182 wide. */
    public static void xpBar(GuiGraphicsExtractor graphics, int x, int y, int width, float part) {
        xpBarPart(graphics, XP_BAR_BACKGROUND, x, y, width, width);
        xpBarPart(graphics, XP_BAR_PROGRESS, x, y, width, Math.round(Math.clamp(part, 0f, 1f) * width));
    }

    /** The left part of the picture, and its last pixels as the right end. */
    private static void xpBarPart(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int fullWidth, int width) {
        int end = 4;
        int middle = Math.min(width, fullWidth - end);
        if (middle > 0) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, XP_BAR_TEXTURE_WIDTH, XP_BAR_HEIGHT, 0, 0, x, y, middle, XP_BAR_HEIGHT);
        if (width > middle) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, XP_BAR_TEXTURE_WIDTH, XP_BAR_HEIGHT, XP_BAR_TEXTURE_WIDTH - end, 0,
                    x + middle, y, width - middle, XP_BAR_HEIGHT);
        }
    }

    /** A colored box like in Tool Settings. Its edge is white while the mouse is on it. */
    public static void box(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color, boolean hovered) {
        graphics.fill(x, y, x + width, y + height, hovered ? 0xFFFFFFFF : 0xFF000000);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFE6E6E6);
        graphics.fill(x + 2, y + 2, x + width - 1, y + height - 1, 0xFF8F8F8F);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, color);
    }

    /** The groove of a steel slider. Draw it first, then a sliderPart for every choice. */
    public static void slider(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, Steel.OUTLINE);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, Steel.SLOT);
        graphics.fill(x + 1, y + height / 2 + 1, x + width - 1, y + height - 1, Steel.SLOT_LOW);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 3, Steel.DARK);
    }

    /** One choice of a slider. The chosen one is the light steel handle. */
    public static void sliderPart(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int width, int height,
                                  boolean chosen, boolean active, boolean hovered) {
        if (chosen) Steel.knob(graphics, x, y - 1, width, height + 2, true, false);
        int color = chosen ? Steel.INK : !active ? Steel.GRAY : hovered ? Steel.WHITE : Steel.PALE;
        graphics.text(font, text, x + (width - font.width(text) + 1) / 2, y + (height - 8) / 2, color, !chosen);
    }

    /** Text without a shadow, with its middle at x. */
    public static void centered(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, color, false);
    }
}
