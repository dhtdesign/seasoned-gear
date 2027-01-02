package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.CraftingLoss;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * The red "You will lose: Level 30, Magnet Card" on the result of a recipe, when the items in the crafting grid have levels or
 * upgrade cards that the result doesn't get. Works in every window with a normal crafting grid and result slot: the crafting table,
 * the inventory, the Utility Toolkit, the Crafter, and windows of other mods that use Minecraft's own grid.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class CraftingWarning {

    /** With more than this, the rest goes on the next line, so the tooltip doesn't get too wide. */
    private static final int PER_LINE = 3;

    // Lowest: the last line, under everything else.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        if (!(Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> screen)) return;
        Slot hovered = screen.getHoveredSlot();
        if (hovered == null || !(hovered.container instanceof ResultContainer) || hovered.getItem() != event.getItemStack()) return;
        List<ItemStack> grid = new ArrayList<>();
        for (Slot slot : screen.getMenu().slots) {
            if (slot.container instanceof CraftingContainer) grid.add(slot.getItem());
        }
        event.getToolTip().addAll(lines(CraftingLoss.of(grid, event.getItemStack())));
    }

    static List<Component> lines(List<Component> lost) {
        List<Component> lines = new ArrayList<>();
        for (int from = 0; from < lost.size(); from += PER_LINE) {
            int to = Math.min(from + PER_LINE, lost.size());
            MutableComponent names = Component.empty();
            for (int i = from; i < to; i++) {
                if (i > from) names.append(", ");
                names.append(lost.get(i));
            }
            if (to < lost.size()) names.append(",");
            lines.add((from == 0 ? Component.empty().append(CraftingLoss.text("warning", names)) : Component.literal("  ").append(names)).withStyle(ChatFormatting.RED));
        }
        return lines;
    }
}
