package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.client.lunchbox.LunchBoxClient;
import com.dhtdesign.toolleveling.toolkit.ToolkitData;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * Sneak + right-click with a Utility Toolkit: choose which workstation right-click opens.
 * One tile for each workstation, 3x3: picture, name, and Selected / Available / Locked. Locked ones are dark with a padlock, and
 * pointing at them tells how to unlock them. The selected one is also named at the bottom.
 */
public class UtilityToolkitScreen extends Screen {

    private static final int COLUMNS = 3;
    private static final int ROWS = 3;
    private static final int TILE_WIDTH = 98; // fits "Cartography Table" on one line
    /** Three rows must fit in 240 pixels, the least height a Minecraft window has. */
    private static final int TILE_HEIGHT = 56;
    private static final int GAP = 3;
    private static final int PADDING = 8;
    private static final int GRID_Y = 27;
    private static final int GRID_WIDTH = COLUMNS * TILE_WIDTH + (COLUMNS - 1) * GAP;
    private static final int GRID_HEIGHT = ROWS * TILE_HEIGHT + (ROWS - 1) * GAP;
    private static final int FOOTER_HEIGHT = 25;
    private static final int PANEL_WIDTH = GRID_WIDTH + 2 * PADDING;
    private static final int PANEL_HEIGHT = GRID_Y + GRID_HEIGHT + GAP + FOOTER_HEIGHT + PADDING;
    /** Items are 16x16: drawn at double size here. */
    private static final int ICON_SIZE = 32;
    /** The Trash Can is not an item, so it has its own picture: textures/gui/sprites/toolkit/trash_can.png */
    private static final Identifier TRASH_CAN_SPRITE = Identifier.fromNamespaceAndPath("toolleveling", "toolkit/trash_can");

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int CHEST_WIDTH = 176;
    private static final int EDGE = 7;
    private static final int EDGE_TOP = 4;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int MIDDLE_HEIGHT = 12;

    private static final int TEXT = 0xFF404040;
    private static final int GRAY = 0xFF606060;
    private static final int TILE = 0xFFA5A5A5;
    private static final int TILE_HOVERED = 0xFFB8B8B8;
    private static final int TILE_EDGE = 0xFF606060;
    private static final int SELECTED_TILE = 0xFFB4C99C;
    private static final int SELECTED_EDGE = 0xFF3A7A2A;
    /** Half see-through black: drawn over the tile and picture of a locked workstation. The text on it is light. */
    private static final int LOCKED_COVER = 0x70000000;
    private static final int LOCKED_NAME = 0xFFD8D8D8;
    private static final int LOCKED_STATUS = 0xFFB0B0B0;

    /** Where the Toolkit is in the player's inventory. */
    private final int slot;
    private int left;
    private int top;

    public UtilityToolkitScreen(int slot) {
        super(UtilityToolkitClient.text("title"));
        this.slot = slot;
    }

    private ItemStack toolkit() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? ItemStack.EMPTY : mc.player.getInventory().getItem(slot);
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;
    }

    /** Closes when the Toolkit is gone from its slot. */
    @Override
    public void tick() {
        if (!UtilityToolkitItem.isToolkit(toolkit())) Minecraft.getInstance().gui.setScreen(null);
    }

    private int tileX(Workstation station) {
        return left + PADDING + station.ordinal() % COLUMNS * (TILE_WIDTH + GAP);
    }

    private int tileY(Workstation station) {
        return top + GRID_Y + station.ordinal() / COLUMNS * (TILE_HEIGHT + GAP);
    }

    /** The workstation the mouse is on, or null. */
    private Workstation stationAt(double mouseX, double mouseY) {
        for (Workstation station : Workstation.values()) {
            int x = tileX(station);
            int y = tileY(station);
            if (mouseX >= x && mouseX < x + TILE_WIDTH && mouseY >= y && mouseY < y + TILE_HEIGHT) return station;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Workstation station = stationAt(event.x(), event.y());
        if (station == null || event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        if (UtilityToolkitItem.canUse(toolkit(), station)) {
            UtilityToolkitClient.select(toolkit(), true, slot, station);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
        return true;
    }

    // ---------------- Drawing ----------------

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        ItemStack toolkit = toolkit();
        if (!UtilityToolkitItem.isToolkit(toolkit)) return; // closes on the next tick
        ToolkitData data = UtilityToolkitItem.data(toolkit);
        Workstation selected = UtilityToolkitItem.selected(toolkit);
        Workstation hovered = stationAt(mouseX, mouseY);
        int middle = left + PANEL_WIDTH / 2;

        drawPanel(graphics);
        centered(graphics, title, middle, top + 6, TEXT);
        centered(graphics, UtilityToolkitClient.text("count", data.count(), Workstation.values().length), middle, top + 16, GRAY);
        for (Workstation station : Workstation.values()) {
            drawTile(graphics, data, station, station == selected, station == hovered);
        }

        int footerY = top + GRID_Y + GRID_HEIGHT + GAP;
        graphics.fill(left + PADDING, footerY, left + PADDING + GRID_WIDTH, footerY + FOOTER_HEIGHT, 0xFFB5B5B5);
        centered(graphics, UtilityToolkitClient.text("active"), middle, footerY + 3, GRAY);
        centered(graphics, UtilityToolkitClient.nameWithCondition(data, selected), middle, footerY + 14, TEXT);

        if (hovered != null) graphics.setComponentTooltipForNextFrame(font, hint(data, hovered, hovered == selected), mouseX, mouseY);
    }

    private void drawTile(GuiGraphicsExtractor graphics, ToolkitData data, Workstation station, boolean selected, boolean hovered) {
        int x = tileX(station);
        int y = tileY(station);
        int middle = x + TILE_WIDTH / 2;
        boolean usable = data.has(station) && station.isEnabled();
        graphics.fill(x, y, x + TILE_WIDTH, y + TILE_HEIGHT, selected ? SELECTED_TILE : usable && hovered ? TILE_HOVERED : TILE);
        graphics.outline(x, y, TILE_WIDTH, TILE_HEIGHT, selected ? SELECTED_EDGE : TILE_EDGE);

        graphics.pose().pushMatrix();
        graphics.pose().translate(middle - ICON_SIZE / 2f, y + 2);
        graphics.pose().scale(ICON_SIZE / 16f, ICON_SIZE / 16f);
        if (station == Workstation.TRASH_CAN) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, TRASH_CAN_SPRITE, 0, 0, 16, 16);
        else graphics.item(new ItemStack(station.item()), 0, 0);
        graphics.pose().popMatrix();
        if (!usable) {
            graphics.nextStratum(); // on top of the picture
            graphics.fill(x + 1, y + 1, x + TILE_WIDTH - 1, y + TILE_HEIGHT - 1, LOCKED_COVER);
            graphics.fill(middle - 8, y + 10, middle + 8, y + 26, 0xE02B2B2B);
            LunchBoxClient.drawPadlock(graphics, middle - 3, y + 13, true, 0xFFFFFFFF);
        }

        // Only the first line of a name that is too long in some language. Pointing at the tile shows all of it.
        FormattedCharSequence name = font.split(station.displayName(), TILE_WIDTH - 2).getFirst();
        graphics.text(font, name, middle - font.width(name) / 2, y + 35, usable ? TEXT : LOCKED_NAME, false);
        String status = selected ? "selected" : usable ? "available" : station.isEnabled() ? "locked" : "off";
        centered(graphics, UtilityToolkitClient.text(status), middle, y + 45, selected ? SELECTED_EDGE : usable ? GRAY : LOCKED_STATUS);
    }

    /** What you see when you point at a workstation. */
    private static List<Component> hint(ToolkitData data, Workstation station, boolean selected) {
        List<Component> lines = new ArrayList<>();
        lines.add(UtilityToolkitClient.nameWithCondition(data, station));
        if (!station.isEnabled()) {
            lines.add(UtilityToolkitClient.text("station_turned_off").withStyle(ChatFormatting.GRAY));
        } else if (!data.has(station)) {
            lines.add(UtilityToolkitClient.text("hint_install_1").withStyle(ChatFormatting.GRAY));
            lines.add(UtilityToolkitClient.text("hint_install_2", station.unlockItemName()).withStyle(ChatFormatting.GRAY));
            if (station == Workstation.TRASH_CAN) lines.add(VoidFilter.cardHint());
        } else {
            lines.add(UtilityToolkitClient.text(selected ? "hint_selected" : "hint_click").withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    private void centered(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.text(font, text, x - font.width(text) / 2, y, color, false);
    }

    /** The normal Minecraft window, made wider than the chest it comes from by repeating its middle. */
    private void drawPanel(GuiGraphicsExtractor graphics) {
        int bottomEdge = top + PANEL_HEIGHT - EDGE;
        drawPanelRow(graphics, top, 0, EDGE_TOP);
        for (int y = top + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelRow(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelRow(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE);
    }

    private void drawPanelRow(GuiGraphicsExtractor graphics, int y, int textureY, int rowHeight) {
        int rightEdge = left + PANEL_WIDTH - EDGE;
        int middleWidth = CHEST_WIDTH - 2 * EDGE;
        drawPanelPart(graphics, left, y, 0, textureY, EDGE, rowHeight);
        for (int x = left + EDGE; x < rightEdge; x += middleWidth) {
            drawPanelPart(graphics, x, y, EDGE, textureY, Math.min(middleWidth, rightEdge - x), rowHeight);
        }
        drawPanelPart(graphics, rightEdge, y, CHEST_WIDTH - EDGE, textureY, EDGE, rowHeight);
    }

    private void drawPanelPart(GuiGraphicsExtractor graphics, int x, int y, int textureX, int textureY, int partWidth, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, textureX, textureY,
                partWidth, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
