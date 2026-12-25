package com.dhtdesign.toolleveling.lunchbox;

import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The slots of an open Lunch Box, on the server and in the player's game. The window itself is client/lunchbox/LunchBoxScreen.
 * While it is open the box can't be moved, dropped or swapped, and the window closes if the box is gone anyway.
 * An Advanced Lunch Box can also be opened while it is in a Tool Belt. Then the same goes for that belt.
 */
public class LunchBoxMenu extends AbstractContainerMenu {

    public static final int SLOT = 18;
    public static final int FOOD_Y = 18;
    private static final int LEFT = 8;
    /** The Advanced Lunch Box has an extra row of controls for automatic eating. */
    private static final int INVENTORY_Y = 112;
    private static final int INVENTORY_Y_ADVANCED = 132;

    private final Inventory inventory;
    /**
     * Where the box is in the player's inventory: a hotbar slot, or the offhand.
     * For a box in a Tool Belt this is where the belt is, or -1 if the belt is worn in its Curios slot.
     */
    private final int boxSlot;
    /** The box in the Tool Belt, sent to the player's game through a hidden slot. Null if the box is a normal item. */
    private final Container boxInBelt;
    private final int foodSlots;
    private final boolean advanced;
    private final Container food;

    /** Opens the box in this hand. */
    public static void open(ServerPlayer player, InteractionHand hand) {
        int boxSlot = hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().getSelectedSlot();
        ItemStack box = player.getInventory().getItem(boxSlot);
        if (!LunchBoxItem.isLunchBox(box) || box.getCount() != 1) return;
        open(player, CarriedBox.loose(box), boxSlot);
    }

    /** Opens the Advanced Lunch Box in this Tool Belt. beltSlot: where the belt is in the inventory, or -1 if it is worn. */
    public static void openInBelt(ServerPlayer player, ItemStack belt, int beltSlot) {
        CarriedBox box = CarriedBox.inBelt(belt);
        if (LunchBoxItem.isAdvanced(box.get())) open(player, box, beltSlot);
    }

    private static void open(ServerPlayer player, CarriedBox carried, int boxSlot) {
        ItemStack box = carried.get();
        boolean inBelt = !carried.belt().isEmpty();
        int slots = LunchBoxItem.shownSlots(box);
        boolean advanced = LunchBoxItem.isAdvanced(box);
        player.openMenu(new MenuProvider() {
            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player opener) {
                return new LunchBoxMenu(id, inventory, boxSlot, slots, advanced,
                        new BoxContainer(inventory, boxSlot, carried), inBelt ? new BoxInBelt(carried) : null);
            }

            @Override
            public Component getDisplayName() {
                return box.getHoverName();
            }

            /** Coming from the belt's window: keeps the mouse pointer where it is. */
            @Override
            public boolean shouldTriggerClientSideContainerClosingOnOpen() {
                return !inBelt;
            }
        }, buffer -> {
            buffer.writeBoolean(inBelt);
            buffer.writeVarInt(boxSlot + 1);
            buffer.writeVarInt(slots);
            buffer.writeBoolean(advanced);
        });
    }

    /** In the player's game: the server fills the slots. */
    public LunchBoxMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, buffer.readBoolean(), buffer.readVarInt() - 1, buffer.readVarInt(), buffer.readBoolean());
    }

    private LunchBoxMenu(int id, Inventory inventory, boolean inBelt, int boxSlot, int foodSlots, boolean advanced) {
        this(id, inventory, boxSlot, foodSlots, advanced, new SimpleContainer(foodSlots), inBelt ? new SimpleContainer(1) : null);
    }

    private LunchBoxMenu(int id, Inventory inventory, int boxSlot, int foodSlots, boolean advanced, Container food,
                         Container boxInBelt) {
        super(ModMenus.LUNCH_BOX, id);
        this.inventory = inventory;
        this.boxSlot = boxSlot;
        this.foodSlots = foodSlots;
        this.advanced = advanced;
        this.food = food;
        this.boxInBelt = boxInBelt;

        int foodX = LEFT + (9 - foodSlots) * SLOT / 2; // centered
        for (int i = 0; i < foodSlots; i++) addSlot(new FoodSlot(food, i, foodX + i * SLOT, FOOD_Y));

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new InventorySlot(9 + row * 9 + column, LEFT + column * SLOT, inventoryY() + row * SLOT));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new InventorySlot(column, LEFT + column * SLOT, inventoryY() + 3 * SLOT + 4));
        }
        // Not shown. They only make the game send us the changes to a box in a belt or in the offhand.
        if (boxInBelt != null) addSlot(new HiddenSlot(boxInBelt, 0));
        else if (boxSlot == Inventory.SLOT_OFFHAND) addSlot(new HiddenSlot(inventory, boxSlot));
    }

    /** The open box. A copy if it is in a Tool Belt: change it with changeSetting. */
    public ItemStack box() {
        return boxInBelt != null ? boxInBelt.getItem(0) : inventory.getItem(boxSlot);
    }

    /** On the server: changes one setting of the open box, see LunchBoxItem.change. */
    public void changeSetting(int setting, int value) {
        if (!(food instanceof BoxContainer container)) return;
        ItemStack box = container.where.get();
        if (box.isEmpty()) return;
        LunchBoxItem.change(box, setting, value);
        container.where.save(box);
    }

    public boolean advanced() {
        return advanced;
    }

    public int foodSlots() {
        return foodSlots;
    }

    public int inventoryY() {
        return advanced ? INVENTORY_Y_ADVANCED : INVENTORY_Y;
    }

    @Override
    public boolean stillValid(Player player) {
        return food.stillValid(player);
    }

    /** Number keys and the offhand key swap items without asking the slot of the box, so stop them here. */
    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (input == ContainerInput.SWAP && button == boxSlot) return;
        super.clicked(slotIndex, button, input, player);
    }

    /** Shift-click: food goes from the inventory to the box, and back. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (slotIndex < foodSlots) {
            moved = moveItemStackTo(stack, foodSlots, foodSlots + 36, true);
        } else {
            moved = FoodRules.canStore(stack) && moveItemStackTo(stack, 0, foodSlots, false);
        }
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    // ---------------- Slots ----------------

    private class FoodSlot extends Slot {
        FoodSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return getContainerSlot() < LunchBoxItem.openSlots(box()) && FoodRules.canStore(stack);
        }
    }

    /** A normal inventory slot, except that the open box (or the belt it is in) is stuck in its own slot. */
    private class InventorySlot extends Slot {
        InventorySlot(int index, int x, int y) {
            super(inventory, index, x, y);
        }

        private boolean holdsBox() {
            return getContainerSlot() == boxSlot;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !holdsBox();
        }

        @Override
        public boolean mayPickup(Player player) {
            return !holdsBox();
        }
    }

    private static class HiddenSlot extends Slot {
        HiddenSlot(Container container, int index) {
            super(container, index, 0, 0);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean isActive() {
            return false;
        }
    }

    // ---------------- The box in a belt, on the server ----------------

    /** One slot that shows the box in the belt. Nothing can be put in or taken out here. */
    private static class BoxInBelt extends SimpleContainer {
        private final CarriedBox where;

        BoxInBelt(CarriedBox where) {
            super(1);
            this.where = where;
        }

        @Override
        public ItemStack getItem(int slot) {
            return where.get();
        }
    }

    // ---------------- The food on the server ----------------

    /**
     * The food slots of the open box. Every change is saved on the box right away, so nothing is lost if the game stops.
     * The box can also change from outside while it is open (automatic eating, food right-clicked onto it):
     * then the slots are read again, so food can't be doubled or lost.
     */
    private static class BoxContainer implements Container {
        private final Inventory inventory;
        private final int boxSlot;
        private final CarriedBox where;
        /** Always the most slots a box can have, also if fewer are shown, so saving never cuts food off. */
        private final NonNullList<ItemStack> stacks = NonNullList.withSize(LunchBoxData.MAX_SLOTS, ItemStack.EMPTY);
        /** What was on the box when we last read or saved it. */
        private ItemContainerContents known;

        BoxContainer(Inventory inventory, int boxSlot, CarriedBox where) {
            this.inventory = inventory;
            this.boxSlot = boxSlot;
            this.where = where;
        }

        private NonNullList<ItemStack> stacks() {
            ItemContainerContents onBox = LunchBoxItem.data(where.get()).food();
            if (onBox != known) {
                onBox.copyInto(stacks);
                known = onBox;
            }
            return stacks;
        }

        @Override
        public void setChanged() {
            List<ItemStack> current = new ArrayList<>(stacks());
            ItemContainerContents changed = ItemContainerContents.fromItems(current);
            if (changed.equals(known)) return;
            ItemStack box = where.get();
            if (box.isEmpty()) return;
            known = changed;
            LunchBoxItem.setData(box, LunchBoxItem.data(box).withFood(changed));
            where.save(box);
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
            stacks().set(slot, stack);
            setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            if (where.get().isEmpty()) return false;
            if (!where.belt().isEmpty()) return ToolBelts.isStillAt(player, where.belt(), boxSlot);
            return inventory.getItem(boxSlot) == where.loose();
        }

        @Override
        public void clearContent() {
            stacks().clear();
            setChanged();
        }
    }
}
