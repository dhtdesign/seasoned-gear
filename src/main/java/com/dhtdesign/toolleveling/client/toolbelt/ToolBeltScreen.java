package com.dhtdesign.toolleveling.client.toolbelt;

import com.dhtdesign.toolleveling.client.IronSwitch;
import com.dhtdesign.toolleveling.client.lunchbox.LunchBoxClient;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.mixin.ContainerScreenAccessor;
import com.dhtdesign.toolleveling.network.toolbelt.ToolBeltPayload;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The window of the Tool Belt, opened with sneak + right-click or from the middle of the radial menu.
 * From top to bottom: the tool slots, how many are used with the three accessory slots next to it, and the inventory.
 * The button in the top right corner opens the side panel, which chooses what is shown next to the hotbar.
 * Right-click on the Picnic Basket or the Advanced Repair Kit opens it. Same look as the Lunch Box window.
 */
public class ToolBeltScreen extends AbstractContainerScreen<ToolBeltMenu> {

    private static final int PANEL_WIDTH = 176;
    private static final int LEFT = 8;
    private static final int COUNT_Y = 40;
    private static final int PANEL_BUTTON_X = 155;
    private static final int PANEL_BUTTON_Y = 3;
    private static final int PANEL_BUTTON_SIZE = 14;

    // The side panel. Its positions are counted from its own top left corner.
    private static final int SIDE_X = PANEL_WIDTH + 2;
    private static final int SIDE_WIDTH = 113;
    private static final int SIDE_LEFT = 7;
    private static final int ROWS_Y = 17;
    private static final int ROW_WIDTH = SIDE_WIDTH - 2 * SIDE_LEFT;
    private static final int ROW_HEIGHT = 20;
    private static final int SIDE_HEIGHT = ROWS_Y + 4 * ROW_HEIGHT + 7;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int EDGE_TOP = 4;
    private static final int EDGE_RIGHT = 4;
    private static final int MIDDLE_HEIGHT = 12;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private static final Identifier OPTIONS_SPRITE = Identifier.fromNamespaceAndPath("toolleveling", "tool_belt/options");

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int GRAY = 0xFF707070;
    private static final int ROW_COLOR = 0xFFA5A5A5;
    private static final int ROW_HOVERED_COLOR = 0xFFBEBEBE;

    /** Slot clicks count the buttons from 0 (left 0, right 1), unlike InputConstants.MOUSE_BUTTON_RIGHT. */
    private static final int RIGHT_CLICK = 1;

    public ToolBeltScreen(ToolBeltMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_WIDTH, ToolBeltMenu.INVENTORY_Y + 83);
        inventoryLabelY = ToolBeltMenu.INVENTORY_Y - 11;
    }

    // ---------------- The side panel ----------------

    private static boolean panelOpen() {
        return ClientConfig.TOOL_BELT_PANEL_OPEN.get();
    }

    @Override
    protected void init() {
        // The side panel counts as a part of the window, so clicks on it are not "outside" and item lists stay next to it.
        ((ContainerScreenAccessor) this).toolleveling$setImageWidth(panelOpen() ? SIDE_X + SIDE_WIDTH : PANEL_WIDTH);
        super.init();
        // The main window stays centered. Only on a very narrow screen it moves left, or the panel would not fit.
        leftPos = Math.min((width - PANEL_WIDTH) / 2, width - imageWidth);
        addRenderableWidget(new OptionsButton());
        if (!panelOpen()) return;
        addRenderableWidget(new KitRow());
        addRenderableWidget(new ClientRow(1, "show_food", new ItemStack(ModItems.ADVANCED_LUNCH_BOX.get()),
                ClientConfig.TOOL_BELT_SHOW_FOOD, ToolConfig.LUNCH_BOX_SHOW_HUD.get()));
        addRenderableWidget(new ClientRow(2, "show_totem", new ItemStack(Items.TOTEM_OF_UNDYING), ClientConfig.TOOL_BELT_SHOW_TOTEM, true));
        addRenderableWidget(new ClientRow(3, "show_arrows", new ItemStack(ModItems.QUIVER.get()), ClientConfig.TOOL_BELT_SHOW_ARROWS, true));
    }

    @Override
    protected void containerTick() {
        for (GuiEventListener control : children()) {
            if (control instanceof KitRow row) row.update();
        }
    }

    private static void change(ModConfigSpec.BooleanValue setting) {
        setting.set(!setting.get());
        ClientConfig.SPEC.save();
    }

    /** The normal Minecraft window with the item slots on it, and the side panel. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawPanel(graphics, leftPos, PANEL_WIDTH, imageHeight);
        if (panelOpen()) drawPanel(graphics, leftPos + SIDE_X, SIDE_WIDTH, SIDE_HEIGHT);
        for (Slot slot : menu.slots) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1,
                    ToolBeltMenu.SLOT, ToolBeltMenu.SLOT);
        }
    }

    private void drawPanel(GuiGraphicsExtractor graphics, int x, int width, int height) {
        int bottomEdge = topPos + height - EDGE_BOTTOM;
        drawPanelPart(graphics, x, topPos, width, 0, EDGE_TOP);
        for (int y = topPos + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, x, y, width, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, x, bottomEdge, width, EDGE_BOTTOM_Y, EDGE_BOTTOM);
    }

    /** A strip of the chest screen: its left side, as wide as we need, and then its right edge. */
    private void drawPanelPart(GuiGraphicsExtractor graphics, int x, int y, int width, int textureY, int partHeight) {
        int main = width - EDGE_RIGHT;
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, 0, textureY,
                main, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x + main, y, PANEL_WIDTH - EDGE_RIGHT, textureY,
                EDGE_RIGHT, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** A sunken field with the same edges as an item slot. */
    private static void drawInset(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + width, y + height, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color);
    }

    /** Drawn from the window's top left corner. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, font.plainSubstrByWidth(title.getString(), PANEL_BUTTON_X - LEFT - 3), LEFT, 6, TEXT_COLOR, false);
        graphics.text(font, playerInventoryTitle, LEFT, inventoryLabelY, TEXT_COLOR, false);
        graphics.text(font, ToolBeltClient.text("occupied", menu.toolCount(), menu.toolSlots()), LEFT, COUNT_Y, GRAY, false);
        if (panelOpen()) graphics.text(font, ToolBeltClient.text("panel"), SIDE_X + SIDE_LEFT, 6, TEXT_COLOR, false);
    }

    // ---------------- The accessory slots ----------------

    /** An empty accessory slot explains what it is for. */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (getHoveredSlot() instanceof ToolBeltMenu.AccessorySlot slot && !slot.hasItem() && menu.getCarried().isEmpty()) {
            String key = switch (slot.accessory) {
                case ToolBeltData.REPAIR_KIT -> "kit_slot";
                case ToolBeltData.PICNIC_BASKET -> "basket_slot";
                default -> "totem_slot";
            };
            graphics.setTooltipForNextFrame(font, List.of(ToolBeltClient.text(key),
                    ToolBeltClient.text(key + "_1").withStyle(ChatFormatting.GRAY),
                    ToolBeltClient.text(key + "_2").withStyle(ChatFormatting.GRAY)), Optional.empty(), mouseX, mouseY);
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        boolean kit = isAdvancedKit(getHoveredSlot());
        if (!kit && !isBasket(getHoveredSlot())) return lines;
        lines = new ArrayList<>(lines);
        lines.add(ToolBeltClient.text(kit ? "hint_kit" : "hint_basket").withStyle(ChatFormatting.YELLOW));
        return lines;
    }

    /** True while the mouse is on this kit in the belt's Repair Kit slot. Its tooltip then shows the belt's repair interval. */
    public static boolean isHoveredKit(ItemStack kit) {
        return Minecraft.getInstance().gui.screen() instanceof ToolBeltScreen screen
                && screen.getHoveredSlot() instanceof ToolBeltMenu.AccessorySlot slot
                && slot.accessory == ToolBeltData.REPAIR_KIT && slot.getItem() == kit;
    }

    private static boolean isBasket(Slot slot) {
        return slot instanceof ToolBeltMenu.AccessorySlot accessory && accessory.accessory == ToolBeltData.PICNIC_BASKET && slot.hasItem();
    }

    private static boolean isAdvancedKit(Slot slot) {
        return slot instanceof ToolBeltMenu.AccessorySlot && RepairKitItem.isAdvanced(slot.getItem());
    }

    /** Right-click on the basket or the Advanced Repair Kit with nothing on the cursor: the server opens its window. */
    @Override
    protected void slotClicked(Slot slot, int slotId, int button, ContainerInput input) {
        boolean kit = isAdvancedKit(slot);
        if (input == ContainerInput.PICKUP && button == RIGHT_CLICK && (kit || isBasket(slot)) && menu.getCarried().isEmpty()) {
            ClientPacketDistributor.sendToServer(new ToolBeltPayload(kit ? ToolBeltPayload.OPEN_KIT : ToolBeltPayload.OPEN_BASKET));
            return;
        }
        super.slotClicked(slot, slotId, button, input);
    }

    // ---------------- Our own controls ----------------

    /** Opens and closes the side panel. */
    private class OptionsButton extends AbstractButton {

        OptionsButton() {
            super(leftPos + PANEL_BUTTON_X, topPos + PANEL_BUTTON_Y, PANEL_BUTTON_SIZE, PANEL_BUTTON_SIZE,
                    ToolBeltClient.text(panelOpen() ? "panel_hide" : "panel_show"));
            setTooltip(Tooltip.create(getMessage()));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            change(ClientConfig.TOOL_BELT_PANEL_OPEN);
            rebuildWidgets();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, OPTIONS_SPRITE, getX() + 1, getY() + 1, 12, 12);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** A row in the side panel: an icon, a name and a switch. Click anywhere on it. */
    private abstract class InfoRow extends AbstractButton {

        private final ItemStack icon;
        private final Component label;

        InfoRow(int row, String key, ItemStack icon) {
            super(leftPos + SIDE_X + SIDE_LEFT, topPos + ROWS_Y + row * ROW_HEIGHT, ROW_WIDTH, ROW_HEIGHT, ToolBeltClient.text(key));
            this.icon = icon;
            this.label = getMessage();
        }

        abstract boolean isOn();

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            drawInset(graphics, getX(), getY(), getWidth(), getHeight(), active && isHoveredOrFocused() ? ROW_HOVERED_COLOR : ROW_COLOR);
            graphics.item(icon, getX() + 2, getY() + 2);
            graphics.text(font, label, getX() + 21, getY() + 6, active ? TEXT_COLOR : GRAY, false);

            IronSwitch.draw(graphics, getRight() - IronSwitch.WIDTH - 2, getY() + 4, isOn(), active, isHoveredOrFocused());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** The basket, the totem and the arrows: remembered on the player's own computer. */
    private class ClientRow extends InfoRow {

        private final ModConfigSpec.BooleanValue setting;

        ClientRow(int row, String key, ItemStack icon, ModConfigSpec.BooleanValue setting, boolean allowed) {
            super(row, key, icon);
            this.setting = setting;
            active = allowed;
            setTooltip(Tooltip.create(ToolBeltClient.text(allowed ? key + ".description" : "show_disabled")));
        }

        @Override
        boolean isOn() {
            return setting.get();
        }

        @Override
        public void onPress(InputWithModifiers input) {
            change(setting);
        }
    }

    /** The Advanced Repair Kit: its counter is a setting of the kit itself, so the server changes it. */
    private class KitRow extends InfoRow {

        private String shownHint;

        KitRow() {
            super(0, "show_kit", new ItemStack(ModItems.ADVANCED_REPAIR_KIT.get()));
            update();
        }

        /** The kit can be taken out or put in while the window is open. */
        private void update() {
            boolean allowed = ToolConfig.ADVANCED_REPAIR_KIT_SHOW_HUD.get();
            active = allowed && RepairKitItem.isAdvanced(menu.kit());
            String key = !allowed ? "show_disabled" : active ? "show_kit.description" : "show_kit.none";
            if (key.equals(shownHint)) return;
            shownHint = key;
            setTooltip(Tooltip.create(ToolBeltClient.text(key)));
        }

        @Override
        boolean isOn() {
            return RepairKitItem.settings(menu.kit()).counter();
        }

        @Override
        public void onPress(InputWithModifiers input) {
            ClientPacketDistributor.sendToServer(new ToolBeltPayload(ToolBeltPayload.SWITCH_KIT_COUNTER));
        }
    }
}
