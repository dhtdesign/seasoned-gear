package com.dhtdesign.toolleveling.client.voidfilter;

import com.dhtdesign.toolleveling.client.ToolSettingsScreen;
import com.dhtdesign.toolleveling.network.ToolSettingPayload;
import com.dhtdesign.toolleveling.network.voidfilter.VoidFilterPayload;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilterData;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Picks which items the Void Filter card destroys. Opened with the "Filter" button in Tool Settings.
 * From top to bottom: the on/off switch, the 9 filter slots and the player's inventory (green border = in the filter).
 * Click an item in the inventory to pick up a copy, then click a filter slot to put it in. Right-click a filter slot to clear it.
 * The filter slots are ghost slots: they only remember the kind of item. The real items are never moved or used up.
 * New items go in the first free slot. Clicking a full slot replaces the item in it.
 */
public class VoidFilterScreen extends Screen {

    private static final int COLUMNS = 9;
    private static final int SLOT = 18;
    private static final int INVENTORY_ROWS = 3;
    private static final int PADDING = 7;
    private static final int PANEL_WIDTH = COLUMNS * SLOT + 2 * PADDING;
    private static final int PANEL_HEIGHT = 193;
    /** Space between the inventory and the hotbar, like in the normal inventory. */
    private static final int HOTBAR_GAP = 4;
    private static final int SWITCH_WIDTH = 52;
    private static final int SWITCH_HEIGHT = 14;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private static final Identifier HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_back");
    private static final Identifier HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_front");

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    /** The top edge with the rounded corners. */
    private static final int EDGE_TOP = 4;
    /** A part below it with only the side borders and the plain background: repeated to fill the height. */
    private static final int MIDDLE_HEIGHT = 12;
    /** The bottom edge of the picture. */
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;

    private static final int BAR_COLOR = 0xFFA5A5A5;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int WARNING_COLOR = 0xFF9C1C1C;
    private static final int GREEN = 0xFF1E9E3A;
    private static final int GRAY = 0xFF707070;

    /** The kind of item on the mouse pointer, or null. Only a picture: the real item stays in the inventory. */
    private Identifier carried;

    private int left;
    private int panelTop;
    private int barTop;
    private int filterTop;
    private int inventoryTop;
    private int hotbarTop;

    public VoidFilterScreen() {
        super(Component.literal("Void Filter"));
    }

    private ItemStack held() {
        return Minecraft.getInstance().player == null ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
    }

    private List<Identifier> selected() {
        return VoidFilter.data(held()).items();
    }

    @Override
    protected void init() {
        left = (width - COLUMNS * SLOT) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
        barTop = panelTop + 20;
        filterTop = panelTop + 57;
        inventoryTop = panelTop + 110;
        hotbarTop = inventoryTop + INVENTORY_ROWS * SLOT + HOTBAR_GAP;
    }

    private int switchX() {
        return left + COLUMNS * SLOT - SWITCH_WIDTH - 2;
    }

    private boolean isOnSwitch(double mouseX, double mouseY) {
        return mouseX >= switchX() && mouseX < switchX() + SWITCH_WIDTH
                && mouseY >= barTop + 2 && mouseY < barTop + 2 + SWITCH_HEIGHT;
    }

    /** Which square of a grid the mouse is on, counted from the top left, or -1. */
    private int slotAt(double mouseX, double mouseY, int top, int rows) {
        if (mouseX < left || mouseY < top) return -1;
        int column = (int) (mouseX - left) / SLOT;
        int row = (int) (mouseY - top) / SLOT;
        return column < COLUMNS && row < rows ? row * COLUMNS + column : -1;
    }

    /** Which slot of the player's inventory the mouse is on, or -1. Minecraft counts the hotbar first: 0-8, then 9-35. */
    private int inventorySlotAt(double mouseX, double mouseY) {
        int square = slotAt(mouseX, mouseY, inventoryTop, INVENTORY_ROWS);
        return square >= 0 ? square + COLUMNS : slotAt(mouseX, mouseY, hotbarTop, 1);
    }

    private ItemStack inventoryItem(int slot) {
        if (Minecraft.getInstance().player == null) return ItemStack.EMPTY;
        return Minecraft.getInstance().player.getInventory().getItem(slot);
    }

    private static Identifier id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    /** The item to show for a selected name. Empty if its mod is gone. */
    private static ItemStack stackOf(Identifier item) {
        return BuiltInRegistries.ITEM.getOptional(item).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (isOnSwitch(event.x(), event.y())) {
            ClientPacketDistributor.sendToServer(new ToolSettingPayload(ToolSettingPayload.VOID_FILTER));
            return true;
        }
        int filterSquare = slotAt(event.x(), event.y(), filterTop, 1);
        if (filterSquare >= 0) {
            clickFilterSlot(filterSquare, event.button());
            return true;
        }
        int inventorySlot = inventorySlotAt(event.x(), event.y());
        if (inventorySlot >= 0) {
            ItemStack stack = inventoryItem(inventorySlot);
            // Clicking the same kind again, or an empty slot, puts the copy down.
            carried = stack.isEmpty() || id(stack).equals(carried) ? null : id(stack);
            return true;
        }
        carried = null; // clicked somewhere else: put the copy down
        return super.mouseClicked(event, doubleClick);
    }

    private void clickFilterSlot(int square, int button) {
        List<Identifier> selected = selected();
        Identifier inSlot = square < selected.size() ? selected.get(square) : null;
        if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
            if (inSlot != null) send(inSlot, false);
        } else if (button == InputConstants.MOUSE_BUTTON_LEFT && carried != null) {
            if (!selected.contains(carried)) {
                if (inSlot != null) send(inSlot, false); // replace it
                send(carried, true);
            }
            carried = null;
        }
    }

    /** The server changes the filter. The screen updates when it sends the tool back. */
    private static void send(Identifier item, boolean add) {
        ClientPacketDistributor.sendToServer(new VoidFilterPayload(item, add));
    }

    @Override
    public void tick() {
        // Closed when the player no longer holds a tool with the card.
        if (!VoidFilter.hasUpgrade(held())) Minecraft.getInstance().gui.setScreen(null);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        List<Identifier> selected = selected();
        int right = left + COLUMNS * SLOT;

        // Panel, with the tool's name in the top right corner
        drawPanel(graphics);
        graphics.text(font, "Tool Settings", left, panelTop + 7, TEXT_COLOR, false);
        int roomForName = COLUMNS * SLOT - font.width("Tool Settings") - 6;
        String toolName = font.plainSubstrByWidth(held().getHoverName().getString(), roomForName);
        graphics.text(font, toolName, right - font.width(toolName), panelTop + 7, GRAY, false);

        // Void Filter bar with the on/off switch
        graphics.fill(left, barTop, right, barTop + SWITCH_HEIGHT + 4, BAR_COLOR);
        graphics.text(font, title, left + 5, barTop + 5, TEXT_COLOR, false);
        boolean on = VoidFilter.isOn(held());
        graphics.fill(switchX(), barTop + 2, switchX() + SWITCH_WIDTH, barTop + 2 + SWITCH_HEIGHT, on ? GREEN : GRAY);
        if (isOnSwitch(mouseX, mouseY)) graphics.outline(switchX(), barTop + 2, SWITCH_WIDTH, SWITCH_HEIGHT, 0xFFFFFFFF);
        graphics.centeredText(font, on ? "Enabled" : "Disabled", switchX() + SWITCH_WIDTH / 2, barTop + 5, 0xFFFFFFFF);

        // The filter
        graphics.text(font, "Filtered items (" + selected.size() + "/" + VoidFilterData.MAX_ITEMS + ")",
                left, filterTop - 11, TEXT_COLOR, false);
        for (int square = 0; square < COLUMNS; square++) {
            ItemStack stack = square < selected.size() ? stackOf(selected.get(square)) : ItemStack.EMPTY;
            drawSlot(graphics, square, filterTop, stack, false, mouseX, mouseY);
        }
        graphics.text(font, "Matching drops are destroyed.", left, filterTop + SLOT + 4, WARNING_COLOR, false);
        graphics.fill(left, filterTop + SLOT + 16, right, filterTop + SLOT + 18, GRAY);

        // The inventory
        graphics.text(font, "Player inventory", left, inventoryTop - 11, TEXT_COLOR, false);
        for (int slot = 0; slot < (INVENTORY_ROWS + 1) * COLUMNS; slot++) {
            ItemStack stack = inventoryItem(slot);
            boolean inFilter = !stack.isEmpty() && selected.contains(id(stack));
            if (slot < COLUMNS) drawSlot(graphics, slot, hotbarTop, stack, inFilter, mouseX, mouseY);
            else drawSlot(graphics, slot - COLUMNS, inventoryTop, stack, inFilter, mouseX, mouseY);
        }
        if (carried == null) {
            drawTooltip(graphics, selected, mouseX, mouseY);
        } else {
            graphics.nextStratum(); // on top of everything else
            graphics.item(stackOf(carried), mouseX - 8, mouseY - 8);
        }
    }

    /** The normal Minecraft window: rounded corners, light edge at the top left, dark edge at the bottom right. */
    private void drawPanel(GuiGraphicsExtractor graphics) {
        int y = panelTop;
        int bottomEdge = panelTop + PANEL_HEIGHT - EDGE_BOTTOM;
        drawPanelPart(graphics, y, 0, EDGE_TOP);
        for (y += EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE_BOTTOM);
    }

    private void drawPanelPart(GuiGraphicsExtractor graphics, int y, int textureY, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, left - PADDING, y, 0, textureY,
                PANEL_WIDTH, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    private void drawSlot(GuiGraphicsExtractor graphics, int square, int top, ItemStack stack, boolean inFilter,
                          int mouseX, int mouseY) {
        int x = left + square % COLUMNS * SLOT;
        int y = top + square / COLUMNS * SLOT;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, x, y, SLOT, SLOT);
        boolean hovered = mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT;
        if (hovered) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HIGHLIGHT_BACK_SPRITE, x - 3, y - 3, 24, 24);
        if (!stack.isEmpty()) graphics.item(stack, x + 1, y + 1);
        if (hovered) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HIGHLIGHT_FRONT_SPRITE, x - 3, y - 3, 24, 24);
        if (inFilter) graphics.outline(x, y, SLOT, SLOT, GREEN);
    }

    private void drawTooltip(GuiGraphicsExtractor graphics, List<Identifier> selected, int mouseX, int mouseY) {
        int filterSquare = slotAt(mouseX, mouseY, filterTop, 1);
        if (filterSquare >= 0 && filterSquare < selected.size()) {
            Identifier item = selected.get(filterSquare);
            ItemStack stack = stackOf(item);
            Component name = stack.isEmpty() ? Component.literal(item.toString()) : stack.getHoverName();
            graphics.setComponentTooltipForNextFrame(font, List.of(name,
                    Component.literal("Right-click to clear").withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
            return;
        }
        int inventorySlot = inventorySlotAt(mouseX, mouseY);
        if (inventorySlot < 0) return;
        ItemStack stack = inventoryItem(inventorySlot);
        if (stack.isEmpty()) return;
        Component hint;
        if (selected.contains(id(stack))) hint = Component.literal("Already in the filter").withStyle(ChatFormatting.GREEN);
        else hint = Component.literal("Click, then click a filter slot").withStyle(ChatFormatting.GRAY);
        // The plain item name: the filter works on the kind of item, not on this one stack.
        graphics.setComponentTooltipForNextFrame(font, List.of(stackOf(id(stack)).getHoverName(), hint), mouseX, mouseY);
    }

    /** Esc returns to Tool Settings. */
    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(new ToolSettingsScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
