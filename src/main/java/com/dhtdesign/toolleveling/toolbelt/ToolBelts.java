package com.dhtdesign.toolleveling.toolbelt;

import com.dhtdesign.toolleveling.compat.CuriosCompat;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Finding the player's Tool Belt, and swapping a tool in it with the hotbar slot the player is holding.
 *
 * A tool is always in exactly one place: in the belt, or in the inventory. Switching checks everything first and then
 * moves the tools in one go, on the server, so nothing can be doubled or lost halfway.
 * A tool that is out of the belt is a normal item. It only remembers which belt slot it came from
 * (toolleveling:tool_belt_slot), so it goes back to its own place.
 */
public class ToolBelts {

    /** The value for "Empty Hand" in the radial menu. */
    public static final int EMPTY_HAND = -1;

    // ---------------- Finding belts ----------------

    /** True if the belt must be worn in its Curios slot. */
    public static boolean needsCurios() {
        return ModCompat.curiosLoaded() && (!ToolConfig.isLoaded() || ToolConfig.TOOL_BELT_CURIOS_SUPPORT.get());
    }

    private static List<ItemStack> inInventory(Player player) {
        List<ItemStack> belts = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (ToolBeltItem.isBelt(inventory.getItem(slot))) belts.add(inventory.getItem(slot));
        }
        return belts;
    }

    /** Every belt the player has with them, also ones that don't work there. */
    public static List<ItemStack> carried(Player player) {
        List<ItemStack> belts = new ArrayList<>(inInventory(player));
        if (ModCompat.curiosLoaded()) belts.addAll(CuriosCompat.findToolBelts(player));
        return belts;
    }

    /** The belt the radial menu, the Repair Kit and the Picnic Basket use, or EMPTY. Only the first belt in the right place is active. */
    public static ItemStack active(Player player) {
        List<ItemStack> belts = needsCurios() ? CuriosCompat.findToolBelts(player) : inInventory(player);
        return belts.isEmpty() ? ItemStack.EMPTY : belts.getFirst();
    }

    /** True if this belt is still where it was: in that inventory slot, or worn in its Curios slot if slot is -1. */
    public static boolean isStillAt(Player player, ItemStack belt, int slot) {
        if (belt.isEmpty()) return false;
        if (slot >= 0) return player.getInventory().getItem(slot) == belt;
        return carried(player).stream().anyMatch(carried -> carried == belt);
    }

    /** The belt slot this tool came from, if that slot is still empty. Otherwise -1. */
    public static int emptyHome(ToolBeltData data, ItemStack tool) {
        int home = tool.getOrDefault(ModComponents.TOOL_BELT_SLOT.get(), -1);
        return home >= 0 && home < ToolBeltData.MAX_SLOTS && data.get(home).isEmpty() ? home : -1;
    }

    // ---------------- Switching ----------------

    /**
     * The player picked something in the radial menu: a belt slot, or EMPTY_HAND. It swaps with the held item.
     * The number comes from the player's game, so everything is checked again here.
     */
    public static void select(ServerPlayer player, int choice) {
        // Not while another window is open: items could be on the cursor.
        if (!player.isAlive() || player.isSpectator() || player.containerMenu != player.inventoryMenu) return;
        ItemStack belt = active(player);
        if (belt.isEmpty() || belt.getCount() != 1) return;

        ToolBeltData data = ToolBeltItem.data(belt);
        ItemStack held = player.getMainHandItem();
        ItemStack wanted = data.get(choice);
        if (wanted.isEmpty() && (choice != EMPTY_HAND || held.isEmpty())) return; // nothing to do
        if (ToolProgression.isBroken(wanted) && !ToolConfig.TOOL_BELT_ALLOW_BROKEN.get()) {
            fail(player, "broken", wanted.getHoverName());
            return;
        }
        if (!held.isEmpty() && !ToolBeltItem.canStore(held)) {
            fail(player, "does_not_fit", held.getHoverName());
            return;
        }

        // Work out the new contents of the belt first. Nothing has moved until all of it fits.
        ToolBeltData after = wanted.isEmpty() ? data : data.withTool(choice, ItemStack.EMPTY);
        if (!held.isEmpty()) {
            int to = emptyHome(after, held);
            if (to < 0) to = wanted.isEmpty() ? ToolBeltItem.freeSlot(belt) : choice; // trade places
            if (to < 0) {
                fail(player, "full", held.getHoverName());
                return;
            }
            after = after.withTool(to, ToolBeltItem.clean(held.copy()));
        }

        // Now move both in one go.
        if (!wanted.isEmpty()) wanted.set(ModComponents.TOOL_BELT_SLOT.get(), choice);
        ToolBeltItem.setData(belt, after);
        player.getInventory().setItem(player.getInventory().getSelectedSlot(), wanted);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.5f, 1.2f);
    }

    private static void fail(ServerPlayer player, String key, Component item) {
        player.sendSystemMessage(Component.translatable("toolleveling.tool_belt.message." + key, item)
                .withStyle(ChatFormatting.YELLOW), true);
    }
}
