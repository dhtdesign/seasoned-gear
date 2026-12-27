package com.dhtdesign.toolleveling.toolbelt;

import com.dhtdesign.toolleveling.lunchbox.LunchBoxMenu;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.repair.RepairKitMenu;
import com.dhtdesign.toolleveling.repair.RepairKitSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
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
 * In this order: the tools, the accessories (Repair Kit, Picnic Basket, Totem of Undying), the player's inventory.
 * While it is open the belt can't be moved.
 */
public class ToolBeltMenu extends AbstractContainerMenu {

    public static final int SLOT = 18;
    public static final int TOOLS_Y = 18;
    public static final int INVENTORY_Y = 64;
    private static final int LEFT = 8;
    /** The accessory slots: in line with the last three columns, and halfway between the tools and the inventory. */
    private static final int ACCESSORIES_Y = (TOOLS_Y + INVENTORY_Y) / 2;
    private static final int ACCESSORIES_X = LEFT + (9 - ToolBeltData.ACCESSORY_SLOTS) * SLOT;

    /** Where the belt is in the player's inventory, or -1 if it is worn in its Curios slot. */
    private final int beltSlot;
    private final int toolSlots;
    /** The tools in slots 0 to 8, the accessories after them, no matter how many tool slots are shown. */
    private final Container contents;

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
        this(id, inventory, beltSlot, toolSlots, new SimpleContainer(BeltContainer.SIZE));
    }

    private ToolBeltMenu(int id, Inventory inventory, int beltSlot, int toolSlots, Container contents) {
        super(ModMenus.TOOL_BELT, id);
        this.beltSlot = beltSlot;
        this.toolSlots = toolSlots;
        this.contents = contents;

        int toolsX = LEFT + (9 - toolSlots) * SLOT / 2; // centered
        for (int i = 0; i < toolSlots; i++) addSlot(new ToolSlot(contents, i, toolsX + i * SLOT, TOOLS_Y));
        for (int i = 0; i < ToolBeltData.ACCESSORY_SLOTS; i++) {
            addSlot(new AccessorySlot(contents, i, ACCESSORIES_X + i * SLOT, ACCESSORIES_Y));
        }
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
        if (!(contents instanceof BeltContainer container)) return true; // the server decides
        return ToolBelts.isStillAt(player, container.belt, beltSlot);
    }

    /** Right-click on the Picnic Basket: opens its own window instead of this one. */
    public void openBasket(ServerPlayer player) {
        if (contents instanceof BeltContainer container && stillValid(player) && getCarried().isEmpty()) {
            LunchBoxMenu.openInBelt(player, container.belt, beltSlot);
        }
    }

    /** Right-click on the Advanced Repair Kit: opens its own window instead of this one. */
    public void openKit(ServerPlayer player) {
        if (contents instanceof BeltContainer container && stillValid(player) && getCarried().isEmpty()) {
            RepairKitMenu.openInBelt(player, container.belt, beltSlot);
        }
    }

    /** The Repair Kit in the belt, or EMPTY. */
    public ItemStack kit() {
        return contents.getItem(ToolBeltData.MAX_SLOTS + ToolBeltData.REPAIR_KIT);
    }

    /** From the side panel: the same setting as the counter switch in the window of the Advanced Repair Kit. */
    public void switchKitCounter(ServerPlayer player) {
        if (!stillValid(player) || !RepairKitItem.isAdvanced(kit())) return;
        ItemStack kit = kit().copy();
        RepairKitSettings settings = RepairKitItem.settings(kit);
        RepairKitItem.setSettings(kit, settings.withCounter(!settings.counter()));
        contents.setItem(ToolBeltData.MAX_SLOTS + ToolBeltData.REPAIR_KIT, kit);
    }

    /** Number keys and the offhand key swap items without asking the slot of the belt, so stop them here. */
    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (input == ContainerInput.SWAP && button == beltSlot) return;
        super.clicked(slotIndex, button, input, player);
    }

    /** Shift-click: tools and accessories go from the inventory to their slots in the belt, and back. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        int inventoryStart = toolSlots + ToolBeltData.ACCESSORY_SLOTS;
        int accessory = ToolBeltItem.accessorySlot(stack);
        if (slotIndex < inventoryStart) {
            moved = moveItemStackTo(stack, inventoryStart, inventoryStart + 36, true);
        } else if (accessory >= 0) {
            moved = moveItemStackTo(stack, toolSlots + accessory, toolSlots + accessory + 1, false);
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

    /** The slot of the Repair Kit, the Picnic Basket or the Totem of Undying. It takes nothing else. */
    public static class AccessorySlot extends Slot {

        /** The faded pictures of the empty slots, in the order of the accessory slots. */
        private static final List<Identifier> EMPTY_ICONS = List.of(
                Identifier.fromNamespaceAndPath("toolleveling", "slot/empty_repair_kit_slot"),
                Identifier.fromNamespaceAndPath("toolleveling", "slot/empty_picnic_basket_slot"),
                Identifier.fromNamespaceAndPath("toolleveling", "slot/empty_totem_slot"));

        /** ToolBeltData.REPAIR_KIT, PICNIC_BASKET or TOTEM. */
        public final int accessory;

        AccessorySlot(Container container, int accessory, int x, int y) {
            super(container, ToolBeltData.MAX_SLOTS + accessory, x, y);
            this.accessory = accessory;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return ToolBeltItem.accessorySlot(stack) == accessory;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        /** The faded picture in the empty slot, like the armor slots have. */
        @Override
        public Identifier getNoItemIcon() {
            return EMPTY_ICONS.get(accessory);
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
     * The tools and accessories of the open belt. Every change is saved on the belt right away, so nothing is lost if the
     * game stops. The belt can also change from outside while it is open (repairs, automatic eating, a used totem): then the slots are
     * read again.
     */
    private static class BeltContainer implements Container {
        static final int SIZE = ToolBeltData.MAX_SLOTS + ToolBeltData.ACCESSORY_SLOTS;

        private final ItemStack belt;
        /** Always the most slots a belt can have, also if fewer are shown, so saving never cuts tools off. */
        private final NonNullList<ItemStack> stacks = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        /** What was on the belt when we last read or saved it. */
        private ToolBeltData known;

        BeltContainer(ItemStack belt) {
            this.belt = belt;
        }

        private NonNullList<ItemStack> stacks() {
            ToolBeltData onBelt = ToolBeltItem.data(belt);
            if (onBelt != known) {
                for (int slot = 0; slot < SIZE; slot++) {
                    stacks.set(slot, slot < ToolBeltData.MAX_SLOTS ? onBelt.get(slot) : onBelt.accessory(slot - ToolBeltData.MAX_SLOTS));
                }
                known = onBelt;
            }
            return stacks;
        }

        @Override
        public void setChanged() {
            List<ItemStack> current = new ArrayList<>(stacks());
            ToolBeltData changed = new ToolBeltData(
                    ItemContainerContents.fromItems(current.subList(0, ToolBeltData.MAX_SLOTS)),
                    ItemContainerContents.fromItems(current.subList(ToolBeltData.MAX_SLOTS, SIZE)));
            if (changed.equals(known)) return;
            known = changed;
            ToolBeltItem.setData(belt, changed);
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
