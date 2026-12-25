package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.client.lunchbox.LunchBoxClient;
import com.dhtdesign.toolleveling.toolkit.TrashCanMenu;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The window of the Utility Toolkit's Trash Can: like a chest, with a red warning between the trash and the inventory,
 * and a button at the top that protects gear.
 * What the slots do is in toolkit/TrashCanMenu. Same look as the Tool Belt window.
 */
public class TrashCanScreen extends AbstractContainerScreen<TrashCanMenu> {

    private static final int PANEL_WIDTH = 176;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int EDGE_TOP = 4;
    private static final int MIDDLE_HEIGHT = 12;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private static final int RED = 0xFFA82A2A;
    private static final int GRAY = 0xFF606060;

    // The "Protect gear" button, in the top right corner
    private static final int BUTTON_Y = 4;
    private static final int BUTTON_HEIGHT = 12;
    private static final int BUTTON_RIGHT = PANEL_WIDTH - 7;
    private static final int BUTTON_ON = 0xFFB4C99C;
    private static final int BUTTON_ON_EDGE = 0xFF3A7A2A;
    private static final int BUTTON_OFF = 0xFFA5A5A5;
    private static final int BUTTON_OFF_EDGE = 0xFF606060;
    private static final int BUTTON_HOVERED_EDGE = 0xFFFFFFFF;
    private static final int TEXT = 0xFF404040;

    public TrashCanScreen(TrashCanMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_WIDTH, menu.inventoryY() + 83);
        inventoryLabelY = menu.inventoryY() - 11;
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
                    TrashCanMenu.SLOT, TrashCanMenu.SLOT);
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
        boolean deletes = menu.deletesOnClose();
        Component text = UtilityToolkitClient.text(deletes ? "trash_warning" : "trash_returned");
        graphics.text(font, text, (PANEL_WIDTH - font.width(text)) / 2, menu.trashBottom() + 3, deletes ? RED : GRAY, false);
        drawButton(graphics, isOverButton(mouseX, mouseY));
    }

    // ---------------- The "Protect gear" button ----------------

    /** Wide enough for ON and OFF, so it doesn't change size. */
    private int buttonWidth() {
        return 15 + Math.max(font.width(UtilityToolkitClient.text("trash_protect_on")), font.width(UtilityToolkitClient.text("trash_protect_off")));
    }

    private boolean isOverButton(double mouseX, double mouseY) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        return x >= BUTTON_RIGHT - buttonWidth() && x < BUTTON_RIGHT && y >= BUTTON_Y && y < BUTTON_Y + BUTTON_HEIGHT;
    }

    private void drawButton(GuiGraphicsExtractor graphics, boolean hovered) {
        boolean on = menu.protectsGear();
        int x = BUTTON_RIGHT - buttonWidth();
        graphics.fill(x, BUTTON_Y, BUTTON_RIGHT, BUTTON_Y + BUTTON_HEIGHT, on ? BUTTON_ON : BUTTON_OFF);
        graphics.outline(x, BUTTON_Y, buttonWidth(), BUTTON_HEIGHT, hovered ? BUTTON_HOVERED_EDGE : on ? BUTTON_ON_EDGE : BUTTON_OFF_EDGE);
        LunchBoxClient.drawPadlock(graphics, x + 3, BUTTON_Y + 1, on, on ? BUTTON_ON_EDGE : TEXT);
        graphics.text(font, UtilityToolkitClient.text(on ? "trash_protect_on" : "trash_protect_off"), x + 13, BUTTON_Y + 2, TEXT, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || !isOverButton(event.x(), event.y())) return super.mouseClicked(event, doubleClick);
        Minecraft mc = Minecraft.getInstance();
        int button = menu.protectsGear() ? TrashCanMenu.PROTECT_OFF : TrashCanMenu.PROTECT_ON;
        menu.clickMenuButton(mc.player, button); // shows right away
        mc.gameMode.handleInventoryButtonClick(menu.containerId, button); // the server does the same
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        return true;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (isOverButton(mouseX, mouseY)) {
            String key = menu.protectsGear() ? "trash_protect_hint_on" : "trash_protect_hint_off";
            graphics.setTooltipForNextFrame(font, List.of(UtilityToolkitClient.text(key),
                    UtilityToolkitClient.text("trash_protect_hint_what").withStyle(ChatFormatting.GRAY),
                    UtilityToolkitClient.text("trash_protect_hint_click").withStyle(ChatFormatting.YELLOW)), Optional.empty(), mouseX, mouseY);
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }

    /** Protected gear says why it can't be put in the trash. */
    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (!menu.protectsGear() || !TrashCanMenu.isGear(stack)) return lines;
        lines = new ArrayList<>(lines);
        lines.add(UtilityToolkitClient.text("trash_protected_item").withStyle(ChatFormatting.GREEN));
        return lines;
    }
}
