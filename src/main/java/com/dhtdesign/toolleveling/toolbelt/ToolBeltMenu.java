package com.dhtdesign.toolleveling.toolbelt;

import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The slots of an open Tool Belt, on the server and in the player's game. The window itself is client/toolbelt/ToolBeltScreen.
 * While it is open the belt can't be moved.
 */
public class ToolBeltMenu extends AbstractContainerMenu {

    public static final int SLOT = 18;
    public static final int TOOLS_Y = 18;
    public static final int INVENTORY_Y = 64;
    private static final int LEFT = 8;

    /** Where the belt is in the player's inventory, or -1 if it is worn in its Curios slot. */
    private final int beltSlot;
    private final int toolSlots;
    private final Container tools;

    /** Opens this belt, which must be in the player's inventory or worn. */
    public static void open(ServerPlayer player, ItemStack belt) {
        if (!ToolBeltItem.isBelt(belt) || belt.getCount() != 1 || player.isSpectator()) return;
        int beltSlot = -1;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot) == belt) beltSlot = slot;
        }
        int place = beltSlot;
        int slots = ToolBeltItem.shownSlots(belt);
        player.openMenu(new SimpleMenuProvider((id, playerInventory, opener) -> new ToolBeltMenu(id, playerInventory, place,
                slots, new BeltContainer(belt)), belt.getHoverName()), buffer -> {
            buffer.writeVarInt(place + 1);
            buffer.writeVarInt(slots);
        });
    }

    /** In the player's game: the server fills the slots. */
    public ToolBeltMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, buffer.readVarInt() - 1, buffer.readVarInt());
    }

    private ToolBeltMenu(int id, Inventory inventory, int beltSlot, int toolSlots) {
        this(id, inventory, beltSlot, toolSlots, new SimpleContainer(toolSlots));
    }

    private ToolBeltMenu(int id, Inventory inventory, int beltSlot, int toolSlots, Container tools) {
        super(ModMenus.TOOL_BELT, id);
        this.beltSlot = beltSlot;
        this.toolSlots = toolSlots;
        this.tools = tools;

        int toolsX = LEFT + (9 - toolSlots) * SLOT / 2; // centered
        for (int i = 0; i < toolSlots; i++) addSlot(new ToolSlot(tools, i, toolsX + i * SLOT, TOOLS_Y));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new InventorySlot(inventory, 9 + row * 9 + column, LEFT + column * SLOT, INVENTORY_Y + row * SLOT));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new InventorySlot(inventory, column, LEFT + column * SLOT, INVENTORY_Y + 3 * SLOT + 4));
        }
    }

    public int toolSlots() {
        return toolSlots;
    }

    public int toolCount() {
        int count = 0;
        for (int i = 0; i < toolSlots; i++) {
            if (getSlot(i).hasItem()) count++;
        }
        return count;
    }

    @Override
    public boolean stillValid(Player player) {
        if (!(tools instanceof BeltContainer container)) return true; // the server decides
        if (container.belt.isEmpty()) return false;
        if (beltSlot >= 0) return player.getInventory().getItem(beltSlot) == container.belt;
        return ToolBelts.carried(player).stream().anyMatch(belt -> belt == container.belt);
    }

    /** Number keys and the offhand key swap items without asking the slot of the belt, so stop them here. */
    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (input == ContainerInput.SWAP && button == beltSlot) return;
        super.clicked(slotIndex, button, input, player);
    }

    /** Shift-click: tools go from the inventory to the belt, and back. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (slotIndex < toolSlots) {
            moved = moveItemStackTo(stack, toolSlots, toolSlots + 36, true);
        } else {
            moved = ToolBeltItem.canStore(stack) && moveItemStackTo(stack, 0, toolSlots, false);
        }
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    // ---------------- Slots ----------------

    private static class ToolSlot extends Slot {
        ToolSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return getContainerSlot() < ToolBeltItem.openSlots() && ToolBeltItem.canStore(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    /** A normal inventory slot, except that the open belt is stuck in its own slot. */
    private class InventorySlot extends Slot {
        InventorySlot(Inventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return getContainerSlot() != beltSlot;
        }

        @Override
        public boolean mayPickup(Player player) {
            return getContainerSlot() != beltSlot;
        }
    }

    // ---------------- The belt on the server ----------------

    /**
     * The tool slots of the open belt. Every change is saved on the belt right away, so nothing is lost if the game stops.
     * The belt can also change from outside while it is open (the Repair Kit): then the slots are read again.
     */
    private static class BeltContainer implements Container {
        private final ItemStack belt;
        /** Always the most slots a belt can have, also if fewer are shown, so saving never cuts tools off. */
        private final NonNullList<ItemStack> stacks = NonNullList.withSize(ToolBeltData.MAX_SLOTS, ItemStack.EMPTY);
        /** What was on the belt when we last read or saved it. */
        private ItemContainerContents known;

        BeltContainer(ItemStack belt) {
            this.belt = belt;
        }

        private NonNullList<ItemStack> stacks() {
            ItemContainerContents onBelt = ToolBeltItem.data(belt).tools();
            if (onBelt != known) {
                onBelt.copyInto(stacks);
                known = onBelt;
            }
            return stacks;
        }

        @Override
        public void setChanged() {
            List<ItemStack> current = new ArrayList<>(stacks());
            ItemContainerContents changed = ItemContainerContents.fromItems(current);
            if (changed.equals(known)) return;
            known = changed;
            ToolBeltItem.setData(belt, new ToolBeltData(changed));
        }

        @Override
        public int getContainerSize() {
            return stacks.size();
        }

        @Override
        public boolean isEmpty() {
            return stacks().stream().allMatch(ItemStack::isEmpty);
        }

        @Override
        public ItemStack getItem(int slot) {
            return stacks().get(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack removed = amount > 0 ? stacks().get(slot).split(amount) : ItemStack.EMPTY;
            setChanged();
            return removed;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack removed = stacks().set(slot, ItemStack.EMPTY);
            setChanged();
            return removed;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            stacks().set(slot, ToolBeltItem.clean(stack));
            setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return !belt.isEmpty();
        }

        @Override
        public void clearContent() {
            stacks().clear();
            setChanged();
        }
    }
}
