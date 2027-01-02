package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.lunchbox.LunchBoxClient;
import com.dhtdesign.toolleveling.client.toolbelt.ToolBeltRadialScreen;
import com.dhtdesign.toolleveling.toolkit.ToolkitData;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.mojang.blaze3d.platform.InputConstants;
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
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Sneak + right-click with a Utility Toolkit: choose which workstation right-click opens.
 * A round menu that looks like the one of the Tool Belt (ToolBeltRadialScreen): one segment for each workstation, clockwise from the top.
 * The selected one has a yellow edge. Locked ones are dark with a padlock, and pointing at them tells how to unlock them.
 * The middle names the one you point at. A click on an unlocked one selects it and closes the menu.
 */
public class UtilityToolkitScreen extends Screen {

    private static final int INNER = ToolBeltRadialScreen.INNER;
    private static final int OUTER = ToolBeltRadialScreen.OUTER;
    private static final int MIDDLE = ToolBeltRadialScreen.MIDDLE;
    /** Items are 16x16: drawn at double size here. */
    private static final int ICON_SIZE = 32;
    /** The Trash Can is not an item, so it has its own picture: textures/gui/sprites/toolkit/trash_can.png */
    private static final Identifier TRASH_CAN_SPRITE = ToolLeveling.id("toolkit/trash_can");

    /** Half see-through: drawn over the segment and picture of a locked workstation. */
    private static final int LOCKED_COVER = 0x9018191F;
    private static final int GREEN = 0xFF6CFF7A;

    /** Where the Toolkit is in the player's inventory. */
    private final int slot;

    public UtilityToolkitScreen(int slot) {
        super(UtilityToolkitClient.text("title"));
        this.slot = slot;
    }

    private ItemStack toolkit() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? ItemStack.EMPTY : mc.player.getInventory().getItem(slot);
    }

    /** Closes when the Toolkit is gone from its slot. */
    @Override
    public void tick() {
        if (!UtilityToolkitItem.isToolkit(toolkit())) Minecraft.getInstance().gui.setScreen(null);
    }

    /** The workstation in this direction, also outside the circle like in the Tool Belt's menu. Null in the middle. */
    private Workstation stationAt(double mouseX, double mouseY) {
        double x = mouseX - width / 2;
        double y = mouseY - height / 2;
        if (x * x + y * y < INNER * INNER) return null;
        int count = Workstation.values().length;
        double turn = Math.atan2(x, -y) / (2 * Math.PI); // 0 = up, clockwise
        return Workstation.values()[(int) Math.floorMod(Math.round(turn * count), (long) count)];
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Workstation station = stationAt(event.x(), event.y());
        if (station == null || event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        if (UtilityToolkitItem.canUse(toolkit(), station)) {
            UtilityToolkitClient.select(toolkit(), true, slot, station);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            onClose();
        }
        return true;
    }

    // ---------------- Drawing ----------------

    /** Only a little darker, without blur, like the Tool Belt's menu. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, ToolBeltRadialScreen.DIM);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        ItemStack toolkit = toolkit();
        if (!UtilityToolkitItem.isToolkit(toolkit)) return; // closes on the next tick
        ToolkitData data = UtilityToolkitItem.data(toolkit);
        Workstation selected = UtilityToolkitItem.selected(toolkit);
        Workstation hovered = stationAt(mouseX, mouseY);
        Workstation[] stations = Workstation.values();
        int centerX = width / 2;
        int centerY = height / 2;
        float size = Mth.TWO_PI / stations.length;

        for (Workstation station : stations) {
            boolean isHovered = station == hovered;
            int edge = station == selected ? ToolBeltRadialScreen.EDGE_IN_HAND : isHovered ? ToolBeltRadialScreen.EDGE_HOVERED : ToolBeltRadialScreen.EDGE;
            float from = (station.ordinal() - 0.5f) * size;
            ToolBeltRadialScreen.ring(graphics, centerX, centerY, INNER, OUTER, from, from + size,
                    isHovered ? ToolBeltRadialScreen.SEGMENT_HOVERED : ToolBeltRadialScreen.SEGMENT);
            ToolBeltRadialScreen.ring(graphics, centerX, centerY, OUTER, OUTER + (isHovered || station == selected ? 2 : 1), from, from + size, edge);
        }
        ToolBeltRadialScreen.ring(graphics, centerX, centerY, 0, MIDDLE, 0, Mth.TWO_PI, ToolBeltRadialScreen.MIDDLE_COLOR);
        ToolBeltRadialScreen.ring(graphics, centerX, centerY, MIDDLE, MIDDLE + 1, 0, Mth.TWO_PI, ToolBeltRadialScreen.EDGE);

        graphics.nextStratum(); // on top of the segments
        for (Workstation station : stations) drawPicture(graphics, station, iconX(station, size), iconY(station, size));
        graphics.nextStratum(); // on top of the pictures
        for (Workstation station : stations) {
            if (isUsable(data, station)) continue;
            float from = (station.ordinal() - 0.5f) * size;
            ToolBeltRadialScreen.ring(graphics, centerX, centerY, INNER, OUTER, from, from + size, LOCKED_COVER);
        }
        graphics.nextStratum();
        for (Workstation station : stations) {
            if (isUsable(data, station)) continue;
            int x = iconX(station, size);
            int y = iconY(station, size);
            graphics.fill(x - 6, y - 7, x + 7, y + 8, 0xE02B2B2B);
            LunchBoxClient.drawPadlock(graphics, x - 3, y - 4, true, ToolBeltRadialScreen.WHITE);
        }

        drawMiddle(graphics, data, hovered, selected, centerX, centerY);
        if (hovered != null && !isUsable(data, hovered)) {
            graphics.setComponentTooltipForNextFrame(font, lockedHint(hovered), mouseX, mouseY);
        }
    }

    private int iconX(Workstation station, float size) {
        return width / 2 + Math.round(Mth.sin(station.ordinal() * size) * (INNER + OUTER) / 2f);
    }

    private int iconY(Workstation station, float size) {
        return height / 2 - Math.round(Mth.cos(station.ordinal() * size) * (INNER + OUTER) / 2f);
    }

    private static boolean isUsable(ToolkitData data, Workstation station) {
        return data.has(station) && station.isEnabled();
    }

    /** x and y are the middle of the picture. */
    private static void drawPicture(GuiGraphicsExtractor graphics, Workstation station, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x - ICON_SIZE / 2f, y - ICON_SIZE / 2f);
        graphics.pose().scale(ICON_SIZE / 16f, ICON_SIZE / 16f);
        if (station == Workstation.TRASH_CAN) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, TRASH_CAN_SPRITE, 0, 0, 16, 16);
        else graphics.item(new ItemStack(station.item()), 0, 0);
        graphics.pose().popMatrix();
    }

    /** The workstation you point at, or else the selected one, and how many are unlocked. */
    private void drawMiddle(GuiGraphicsExtractor graphics, ToolkitData data, Workstation hovered, Workstation selected, int x, int y) {
        Workstation shown = hovered == null ? selected : hovered;
        List<FormattedCharSequence> name = font.split(UtilityToolkitClient.nameWithCondition(data, shown), ToolBeltRadialScreen.MIDDLE_TEXT_WIDTH);
        int lines = Math.min(2, name.size());
        int lineY = y - 14 - 5 * (lines - 1);
        for (int i = 0; i < lines; i++) {
            graphics.centeredText(font, name.get(i), x, lineY, ToolBeltRadialScreen.WHITE);
            lineY += 10;
        }
        String status = shown == selected ? "selected" : isUsable(data, shown) ? "hint_click" : shown.isEnabled() ? "locked" : "off";
        graphics.centeredText(font, UtilityToolkitClient.text(status), x, lineY + 2, shown == selected ? GREEN : ToolBeltRadialScreen.GRAY);
        graphics.centeredText(font, data.count() + " / " + Workstation.values().length, x, lineY + 17, ToolBeltRadialScreen.GRAY);
    }

    /** What you see when you point at a workstation you can't use: how to unlock it. */
    private static List<Component> lockedHint(Workstation station) {
        Component name = station.displayName();
        if (!station.isEnabled()) return List.of(name, UtilityToolkitClient.text("station_turned_off").withStyle(ChatFormatting.GRAY));
        Component how = UtilityToolkitClient.text("hint_install_1").withStyle(ChatFormatting.GRAY);
        Component with = UtilityToolkitClient.text("hint_install_2", station.unlockItemName()).withStyle(ChatFormatting.GRAY);
        return station == Workstation.TRASH_CAN ? List.of(name, how, with, VoidFilter.cardHint()) : List.of(name, how, with);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
