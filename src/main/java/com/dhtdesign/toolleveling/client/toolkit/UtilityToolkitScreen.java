package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.client.lunchbox.LunchBoxClient;
import com.dhtdesign.toolleveling.toolkit.ToolkitData;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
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
 * One tile for each workstation: picture, name, and Selected / Available / Locked. Locked ones have a padlock, and
 * pointing at them tells how to unlock them. The selected one is also named at the bottom.
 */
public class UtilityToolkitScreen extends Screen {

    private static final int COLUMNS = 4;
    private static final int TILE_WIDTH = 70;
    private static final int TILE_HEIGHT = 70;
    private static final int GAP = 3;
    private static final int PADDING = 8;
    private static final int GRID_Y = 30;
    private static final int GRID_WIDTH = COLUMNS * TILE_WIDTH + (COLUMNS - 1) * GAP;
    private static final int GRID_HEIGHT = 2 * TILE_HEIGHT + GAP;
    private static final int FOOTER_HEIGHT = 25;
    private static final int PANEL_WIDTH = GRID_WIDTH + 2 * PADDING;
    private static final int PANEL_HEIGHT = GRID_Y + GRID_HEIGHT + GAP + FOOTER_HEIGHT + PADDING;
    /** Items are 16x16: drawn at double size here. */
    private static final int ICON_SIZE = 32;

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
    private static final int LOCKED_TEXT = 0xFF5E5E5E;
    /** The tile color, half see-through: drawn over the picture of a locked workstation. */
    private static final int LOCKED_COVER = 0xA0A5A5A5;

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
        centered(graphics, title, middle, top + 7, TEXT);
        centered(graphics, UtilityToolkitClient.text("count", data.count(), Workstation.values().length), middle, top + 18, GRAY);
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
        graphics.pose().translate(middle - ICON_SIZE / 2f, y + 4);
        graphics.pose().scale(ICON_SIZE / 16f, ICON_SIZE / 16f);
        graphics.item(new ItemStack(station.item()), 0, 0);
        graphics.pose().popMatrix();
        if (!usable) {
            graphics.nextStratum(); // on top of the picture
            graphics.fill(x + 1, y + 3, x + TILE_WIDTH - 1, y + 5 + ICON_SIZE, LOCKED_COVER);
            graphics.fill(middle - 8, y + 12, middle + 8, y + 28, 0xE02B2B2B);
            LunchBoxClient.drawPadlock(graphics, middle - 3, y + 15, true, 0xFFFFFFFF);
        }

        // The name: one line in the middle of the space, or two lines
        List<FormattedCharSequence> name = font.split(station.displayName(), TILE_WIDTH - 4);
        int lines = Math.min(2, name.size());
        int nameY = y + (lines == 1 ? 43 : 38);
        for (int i = 0; i < lines; i++) {
            graphics.text(font, name.get(i), middle - font.width(name.get(i)) / 2, nameY + i * 9, usable ? TEXT : LOCKED_TEXT, false);
        }
        String status = selected ? "selected" : usable ? "available" : station.isEnabled() ? "locked" : "off";
        centered(graphics, UtilityToolkitClient.text(status), middle, y + 59, selected ? SELECTED_EDGE : usable ? GRAY : LOCKED_TEXT);
    }

    /** What you see when you point at a workstation. */
    private static List<Component> hint(ToolkitData data, Workstation station, boolean selected) {
        List<Component> lines = new ArrayList<>();
        lines.add(UtilityToolkitClient.nameWithCondition(data, station));
        if (!station.isEnabled()) {
            lines.add(UtilityToolkitClient.text("station_turned_off").withStyle(ChatFormatting.GRAY));
        } else if (!data.has(station)) {
            lines.add(UtilityToolkitClient.text("hint_install_1").withStyle(ChatFormatting.GRAY));
            lines.add(UtilityToolkitClient.text("hint_install_2", station.displayName()).withStyle(ChatFormatting.GRAY));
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
