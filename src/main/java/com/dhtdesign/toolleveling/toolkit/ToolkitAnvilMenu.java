package com.dhtdesign.toolleveling.toolkit;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The slots of the Utility Toolkit's Anvil, on the server and in the player's game: Minecraft's own anvil, and left of it what
 * the player wears (WornSlots). What it looks like is in client/toolkit/ToolkitAnvilScreen.
 */
public class ToolkitAnvilMenu extends AnvilMenu {

    /** The numbers of the slots: 0 to 2 are the anvil, then the inventory, then what you wear. */
    public static final int FIRST_INVENTORY_SLOT = RESULT_SLOT + 1;
    public static final int FIRST_WORN_SLOT = FIRST_INVENTORY_SLOT + 36;

    /** The chance that using an Anvil wears it down, the same as the real block. */
    private static final float WEAR_CHANCE = 0.12f;
    /** Minecraft's own effect for a breaking anvil: only the sound. */
    private static final int BREAK_EFFECT = 1029;

    /** Which Toolkit this window belongs to. Null in the player's game. */
    private final ToolkitMenus.Session session;

    /** In the player's game: the server fills the slots. */
    public ToolkitAnvilMenu(int id, Inventory inventory) {
        this(null, id, inventory, ContainerLevelAccess.NULL);
    }

    ToolkitAnvilMenu(ToolkitMenus.Session session, int id, Inventory inventory, ContainerLevelAccess place) {
        super(id, inventory, place);
        this.session = session;
        WornSlots.add(inventory, this::addSlot);
    }

    /** The server says it is our window. In the player's game it says it is an anvil, for recipe viewers (see ToolkitSmithingMenu). */
    @Override
    public MenuType<?> getType() {
        return session == null ? super.getType() : ModMenus.TOOLKIT_ANVIL;
    }

    @Override
    public boolean stillValid(Player player) {
        return session == null || session.stillValid(this, player);
    }

    /**
     * Shift-click. Worn gear goes into the anvil, and a finished piece is put on if you don't wear anything there.
     * Everything else works like in the real anvil.
     */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (slotIndex == RESULT_SLOT) {
            int worn = WornSlots.slotFor(player, stack);
            if (worn < 0 || !moveItemStackTo(stack, FIRST_WORN_SLOT + worn, FIRST_WORN_SLOT + worn + 1, false)) {
                return super.quickMoveStack(player, slotIndex);
            }
            slot.onQuickCraft(stack, before);
        } else if (slotIndex >= FIRST_WORN_SLOT) {
            if (!moveItemStackTo(stack, INPUT_SLOT, RESULT_SLOT, false)
                    && !moveItemStackTo(stack, FIRST_INVENTORY_SLOT, FIRST_WORN_SLOT, false)) return ItemStack.EMPTY;
        } else {
            return super.quickMoveStack(player, slotIndex);
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY, before);
        else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }

    /** The result was taken. Minecraft finds no anvil block to wear down, so we wear down the one in the Toolkit. */
    @Override
    protected void onTake(Player player, ItemStack taken) {
        super.onTake(player, taken);
        boolean used = inputSlots.getItem(0).isEmpty(); // not if another mod stopped it
        if (session == null || !used || player.hasInfiniteMaterials() || !ToolConfig.TOOLKIT_ANVIL_DEGRADATION.get()) return;
        if (player.getRandom().nextFloat() >= WEAR_CHANCE) return;

        ItemStack toolkit = session.find(this, player);
        if (toolkit.isEmpty() && session.matches(taken)) toolkit = taken; // the Toolkit itself was just renamed
        if (toolkit.isEmpty()) return;
        UtilityToolkitItem.setData(toolkit, UtilityToolkitItem.data(toolkit).withWornAnvil());
        if (UtilityToolkitItem.data(toolkit).has(Workstation.ANVIL)) return;

        // It broke. The window closes by itself, because the Toolkit no longer has an Anvil.
        player.level().levelEvent(BREAK_EFFECT, player.blockPosition(), 0);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.translatable("toolleveling.utility_toolkit.anvil_broke")
                    .withStyle(ChatFormatting.YELLOW), true);
        }
    }
}
