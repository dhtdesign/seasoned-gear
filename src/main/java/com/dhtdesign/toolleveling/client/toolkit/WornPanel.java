package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.toolkit.WornSlots;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** The panel with the armor you wear and your offhand, left of the Toolkit's Smithing Table and Anvil. */
final class WornPanel {

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final int X = WornSlots.X - WornSlots.EDGE;
    private static final int WIDTH = size(1);
    private static final int HEIGHT = size(WornSlots.COUNT);

    private WornPanel() {}

    /** How wide or high a side panel is with this many slots next to or below each other. */
    static int size(int slots) {
        return 2 * WornSlots.EDGE + slots * WornSlots.SLOT;
    }

    static void draw(GuiGraphicsExtractor graphics, int left, int top) {
        WindowParts.window(graphics, left + X, top, WIDTH, HEIGHT);
    }

    /** The empty boxes of every slot from this one on. Minecraft's picture of the window has none for ours. */
    static void drawSlots(GuiGraphicsExtractor graphics, AbstractContainerMenu menu, int first, int left, int top) {
        for (int i = first; i < menu.slots.size(); i++) {
            Slot slot = menu.getSlot(i);
            if (!slot.isActive()) continue;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, left + slot.x - 1, top + slot.y - 1, WornSlots.SLOT, WornSlots.SLOT);
        }
    }

    /** A click next to a slot in the panel must not throw away the item on the mouse pointer. */
    static boolean contains(double mouseX, double mouseY, int left, int top) {
        double x = mouseX - left - X;
        double y = mouseY - top;
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}
