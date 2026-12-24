package com.dhtdesign.toolleveling.client.toolbelt;

import com.dhtdesign.toolleveling.toolbelt.ToolBeltMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * The window of the Tool Belt, opened with sneak + right-click or from the middle of the radial menu.
 * From top to bottom: the tool slots, how many are used, and the inventory. Same look as the Lunch Box window.
 */
public class ToolBeltScreen extends AbstractContainerScreen<ToolBeltMenu> {

    private static final int PANEL_WIDTH = 176;
    private static final int LEFT = 8;
    private static final int COUNT_Y = 40;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int EDGE_TOP = 4;
    private static final int MIDDLE_HEIGHT = 12;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private static final int GRAY = 0xFF707070;

    public ToolBeltScreen(ToolBeltMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_WIDTH, ToolBeltMenu.INVENTORY_Y + 83);
        inventoryLabelY = ToolBeltMenu.INVENTORY_Y - 11;
    }

    /** The normal Minecraft window with the item slots on it. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int bottomEdge = topPos + imageHeight - EDGE_BOTTOM;
        drawPanelPart(graphics, topPos, 0, EDGE_TOP);
        for (int y = topPos + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE_BOTTOM);
        for (Slot slot : menu.slots) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1,
                    ToolBeltMenu.SLOT, ToolBeltMenu.SLOT);
        }
    }

    private void drawPanelPart(GuiGraphicsExtractor graphics, int y, int textureY, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, leftPos, y, 0, textureY,
                PANEL_WIDTH, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** Drawn from the window's top left corner. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        graphics.text(font, ToolBeltClient.text("occupied", menu.toolCount(), menu.toolSlots()), LEFT, COUNT_Y, GRAY, false);
    }
}
