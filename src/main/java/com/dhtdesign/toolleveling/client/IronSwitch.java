package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * The on/off switch in the windows of the Tool Belt, the Picnic Basket and the Advanced Repair Kit.
 * The pictures are 1 pixel bigger on every side than the switch, for the white border while the mouse is on it.
 */
public final class IronSwitch {

    public static final int WIDTH = 25;
    public static final int HEIGHT = 13;
    private static final int BORDER = 1;

    private static final Identifier ON = sprite("on");
    private static final Identifier ON_HOVERED = sprite("on_hovered");
    private static final Identifier OFF = sprite("off");
    private static final Identifier OFF_HOVERED = sprite("off_hovered");
    private static final Identifier LOCKED = sprite("locked");

    private IronSwitch() {
    }

    private static Identifier sprite(String name) {
        return ToolLeveling.id("switch/" + name);
    }

    /** A switch that can't be used (active = false) is gray with a padlock. */
    public static void draw(GuiGraphicsExtractor graphics, int x, int y, boolean on, boolean active, boolean hovered) {
        Identifier picture = !active ? LOCKED : on ? hovered ? ON_HOVERED : ON : hovered ? OFF_HOVERED : OFF;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, picture, x - BORDER, y - BORDER, WIDTH + 2 * BORDER, HEIGHT + 2 * BORDER);
    }
}
