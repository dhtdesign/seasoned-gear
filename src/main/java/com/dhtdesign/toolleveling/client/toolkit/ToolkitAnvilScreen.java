package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.toolkit.ToolkitAnvilMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;

/**
 * The window of the Utility Toolkit's Anvil: Minecraft's own, with a panel on the left for what the player wears.
 * What the slots do is in toolkit/ToolkitAnvilMenu.
 */
public class ToolkitAnvilScreen extends AnvilScreen {

    public ToolkitAnvilScreen(AnvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        WornPanel.draw(graphics, leftPos, topPos);
        WornPanel.drawSlots(graphics, menu, ToolkitAnvilMenu.FIRST_WORN_SLOT, leftPos, topPos);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        return !WornPanel.contains(mouseX, mouseY, left, top) && super.hasClickedOutside(mouseX, mouseY, left, top);
    }
}
