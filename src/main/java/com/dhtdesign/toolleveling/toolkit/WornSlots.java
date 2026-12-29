package com.dhtdesign.toolleveling.toolkit;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * The slots for the armor you wear and your offhand, in a panel left of the Toolkit's Smithing Table and Anvil.
 * What the panel looks like is in client/toolkit/WornPanel.
 */
public final class WornSlots {

    public static final int COUNT = 5;
    public static final int SLOT = 18;
    /** From the edge of a side panel to its slots, the same as in Minecraft's own windows. */
    public static final int EDGE = 7;
    /** Between the window and the panels beside it. */
    public static final int PANEL_GAP = 3;
    /** Where the slots begin, counted from the window's left edge. */
    public static final int X = -PANEL_GAP - EDGE - SLOT;

    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND};
    private static final Identifier[] ICONS = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};
    /** The helmet's place in the player's inventory. The other armor comes right before it. */
    private static final int HELMET_INDEX = 39;

    private WornSlots() {}

    /** Gives the window the five slots: helmet, chestplate, leggings, boots, offhand. */
    static void add(Inventory inventory, Consumer<Slot> window) {
        for (int i = 0; i < COUNT; i++) {
            int y = EDGE + 1 + i * SLOT;
            window.accept(WORN[i] == EquipmentSlot.OFFHAND ? new OffhandSlot(inventory, X + 1, y)
                    : new ArmorSlot(inventory, inventory.player, WORN[i], HELMET_INDEX - i, X + 1, y, ICONS[i]));
        }
    }

    /**
     * Shift-click on a finished piece: which of the five slots it goes to, or -1 for the inventory. Only armor and shields,
     * so not a renamed mob head or pumpkin, and nothing with Curse of Binding, because you couldn't take it off again.
     */
    static int slotFor(Player player, ItemStack result) {
        if (result.getCount() != 1 || !result.has(DataComponents.MAX_DAMAGE)) return -1;
        if (EnchantmentHelper.has(result, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) return -1;
        EquipmentSlot equipmentSlot = player.getEquipmentSlotForItem(result);
        for (int i = 0; i < COUNT; i++) {
            if (WORN[i] == equipmentSlot) return i;
        }
        return -1;
    }

    /** The same as in the player's own inventory window. */
    private static class OffhandSlot extends Slot {
        private final Player player;

        OffhandSlot(Inventory inventory, int x, int y) {
            super(inventory, Inventory.SLOT_OFFHAND, x, y);
            player = inventory.player;
        }

        @Override
        public void setByPlayer(ItemStack stack, ItemStack previous) {
            player.onEquipItem(EquipmentSlot.OFFHAND, previous, stack);
            super.setByPlayer(stack, previous);
        }

        @Override
        public Identifier getNoItemIcon() {
            return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
        }
    }
}
