package com.dhtdesign.toolleveling.client.toolbelt;

import com.dhtdesign.toolleveling.network.toolbelt.ToolBeltPayload;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The window of the Tool Belt, opened with sneak + right-click or from the middle of the radial menu.
 * From top to bottom: the tool slots, how many are used with the two accessory slots next to it, and the inventory.
 * Right-click on the Picnic Basket or the Advanced Repair Kit opens it. Same look as the Lunch Box window.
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

    /** Slot clicks count the buttons from 0 (left 0, right 1), unlike InputConstants.MOUSE_BUTTON_RIGHT. */
    private static final int RIGHT_CLICK = 1;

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

    // ---------------- The accessory slots ----------------

    /** An empty accessory slot explains what it is for. */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (getHoveredSlot() instanceof ToolBeltMenu.AccessorySlot slot && !slot.hasItem() && menu.getCarried().isEmpty()) {
            String key = slot.accessory == ToolBeltData.REPAIR_KIT ? "kit_slot" : "basket_slot";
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
}
