package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.mixin.ContainerScreenAccessor;
import com.dhtdesign.toolleveling.toolkit.ToolkitSmithingMenu;
import com.dhtdesign.toolleveling.toolkit.WornSlots;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The window of the Utility Toolkit's Smithing Table: Minecraft's own, with a panel on both sides.
 * Left is what the player wears, right are the stored templates. That panel grows, and starts a new column when one is full.
 * What the slots do is in toolkit/ToolkitSmithingMenu.
 */
public class ToolkitSmithingScreen extends SmithingScreen {

    private static final int STORAGE_PANEL_X = ToolkitSmithingMenu.STORAGE_X - WornSlots.EDGE;
    /** The black and dark gray lines on the right of a window. */
    private static final int RIGHT_LINES = 3;
    private static final int TOOLTIP_WIDTH = 140;

    private final ToolkitSmithingMenu toolkitMenu;

    public ToolkitSmithingScreen(SmithingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        toolkitMenu = (ToolkitSmithingMenu) menu;
    }

    @Override
    protected void init() {
        updateWidth();
        super.init();
        leftPos = (width - ToolkitSmithingMenu.WINDOW_WIDTH) / 2; // the window itself stays in the middle
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateWidth();
    }

    /** The right panel counts as a part of the window, so item lists like EMI and JEI stay next to it. */
    private void updateWidth() {
        setWidth(STORAGE_PANEL_X + WornPanel.size(columns()));
    }

    private void setWidth(int width) {
        ((ContainerScreenAccessor) this).toolleveling$setImageWidth(width);
    }

    private int columns() {
        return (toolkitMenu.shownStorageSlots() + ToolkitSmithingMenu.STORAGE_ROWS - 1) / ToolkitSmithingMenu.STORAGE_ROWS;
    }

    // ---------------- Drawing ----------------

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        setWidth(ToolkitSmithingMenu.WINDOW_WIDTH); // Minecraft draws the smithing table's picture this wide
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        updateWidth();
        WornPanel.draw(graphics, leftPos, topPos);
        drawStoragePanel(graphics, leftPos + STORAGE_PANEL_X, topPos);
        WornPanel.drawSlots(graphics, menu, ToolkitSmithingMenu.FIRST_WORN_SLOT, leftPos, topPos);
    }

    /** The full columns are one window. The last column can be shorter: then it is a second window that joins the first one. */
    private void drawStoragePanel(GuiGraphicsExtractor graphics, int x, int y) {
        int columns = columns();
        int lastRows = toolkitMenu.shownStorageSlots() - (columns - 1) * ToolkitSmithingMenu.STORAGE_ROWS;
        int width = WornPanel.size(columns);
        if (columns == 1 || lastRows == ToolkitSmithingMenu.STORAGE_ROWS) {
            WindowParts.window(graphics, x, y, width, WornPanel.size(columns == 1 ? lastRows : ToolkitSmithingMenu.STORAGE_ROWS));
            return;
        }
        int fullWidth = WornPanel.size(columns - 1);
        WindowParts.window(graphics, x, y, fullWidth, WornPanel.size(ToolkitSmithingMenu.STORAGE_ROWS));
        // Only the part right of the full columns, over their right edge.
        graphics.enableScissor(x + fullWidth - RIGHT_LINES, y, x + width, y + WornPanel.size(lastRows));
        WindowParts.window(graphics, x, y, width, WornPanel.size(lastRows));
        graphics.disableScissor();
    }

    // ---------------- Mouse and texts ----------------

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        return !WornPanel.contains(mouseX, mouseY, left, top) && super.hasClickedOutside(mouseX, mouseY, left, top);
    }

    private boolean isOverStorage() {
        return hoveredSlot != null && ToolkitSmithingMenu.isStorage(hoveredSlot.index);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (!isOverStorage()) return lines;
        lines = new ArrayList<>(lines);
        lines.add(UtilityToolkitClient.text("template_use").withStyle(ChatFormatting.YELLOW));
        lines.add(UtilityToolkitClient.text("template_take").withStyle(ChatFormatting.GRAY));
        return lines;
    }

    /** An empty storage slot says what it is for. */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (!isOverStorage() || hoveredSlot.hasItem() || !menu.getCarried().isEmpty()) return;
        String text = switch (hoveredSlot.getContainerSlot()) {
            case 0 -> "template_netherite_slot";
            case 1 -> "template_upgrade_slot";
            default -> "template_free_slot";
        };
        graphics.setTooltipForNextFrame(font, font.split(UtilityToolkitClient.text(text), TOOLTIP_WIDTH), mouseX, mouseY);
    }
}
