package com.dhtdesign.toolleveling.repair;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The open normal or Advanced Repair Kit, on the server and in the player's game. The window itself is client/repair/RepairKitScreen.
 * Slots: 9 for charging materials, then the player's inventory. Nothing is used up until the player presses Charge, and
 * what is left in the charging slots goes back to the player when the window closes.
 * The kit can be a normal item or in a Tool Belt. While the window is open, that item can't be moved.
 */
public class RepairKitMenu extends AbstractContainerMenu {

    public static final int SLOT = 18;
    public static final int CHARGE_SLOTS = 9;
    /** The charging slots are a 3x3 square to the right of the inventory. */
    public static final int CHARGE_COLUMNS = 3;
    public static final int CHARGE_X = 191;
    public static final int CHARGE_Y = 85;
    public static final int INVENTORY_Y = 85;
    private static final int LEFT = 8;

    /** What the window can ask the server to change, see change. */
    public static final int SET_AUTO = 0;
    public static final int SET_MODE = 1;
    public static final int SET_RESERVE = 2;
    public static final int SET_COUNTER = 3;
    public static final int SWITCH_CATEGORY = 4;
    public static final int SET_THRESHOLD = 5;
    public static final int MOVE_UP = 6;
    public static final int CHARGE = 7;
    public static final int SET_MESSAGES = 8;

    private final Inventory inventory;
    /**
     * Where the kit is in the player's inventory: a hotbar slot, or the offhand.
     * For a kit in a Tool Belt this is where the belt is, or -1 if the belt is worn in its Curios slot.
     */
    private final int kitSlot;
    private final boolean advanced;
    /** Only on the server. */
    private final CarriedKit carried;
    /** The kit in the Tool Belt, sent to the player's game through a hidden slot. Null if the kit is a normal item. */
    private final Container kitInBelt;
    private final Container materials = new SimpleContainer(CHARGE_SLOTS);
    /** Only used in the player's game: the slots are hidden while the settings are shown. */
    public boolean slotsShown = true;

    /** Opens the kit in this hand. */
    public static void open(ServerPlayer player, InteractionHand hand) {
        int slot = hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().getSelectedSlot();
        open(player, CarriedKit.loose(player.getInventory().getItem(slot)), slot);
    }

    /** Opens the kit in this Tool Belt. beltSlot: where the belt is in the inventory, or -1 if it is worn. */
    public static void openInBelt(ServerPlayer player, ItemStack belt, int beltSlot) {
        open(player, CarriedKit.inBelt(belt), beltSlot);
    }

    private static void open(ServerPlayer player, CarriedKit carried, int kitSlot) {
        ItemStack kit = carried.get();
        if (!RepairKitItem.canOpenWindow(kit) || kit.getCount() != 1) return;
        boolean advanced = RepairKitItem.isAdvanced(kit);
        player.openMenu(new MenuProvider() {
            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player opener) {
                return new RepairKitMenu(id, inventory, kitSlot, carried, carried.isInBelt() ? new KitInBelt(carried) : null, advanced);
            }

            @Override
            public Component getDisplayName() {
                return kit.getHoverName();
            }

            /** Coming from the belt's window: keeps the mouse pointer where it is. */
            @Override
            public boolean shouldTriggerClientSideContainerClosingOnOpen() {
                return !carried.isInBelt();
            }
        }, buffer -> {
            buffer.writeBoolean(carried.isInBelt());
            buffer.writeVarInt(kitSlot + 1);
            buffer.writeBoolean(advanced);
        });
    }

    /** In the player's game: the server fills the slots. */
    public RepairKitMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, buffer.readBoolean() ? new SimpleContainer(1) : null, buffer.readVarInt() - 1, buffer.readBoolean());
    }

    private RepairKitMenu(int id, Inventory inventory, Container kitInBelt, int kitSlot, boolean advanced) {
        this(id, inventory, kitSlot, null, kitInBelt, advanced);
    }

    private RepairKitMenu(int id, Inventory inventory, int kitSlot, CarriedKit carried, Container kitInBelt, boolean advanced) {
        super(ModMenus.REPAIR_KIT, id);
        this.inventory = inventory;
        this.kitSlot = kitSlot;
        this.advanced = advanced;
        this.carried = carried;
        this.kitInBelt = kitInBelt;

        for (int i = 0; i < CHARGE_SLOTS; i++) {
            addSlot(new MaterialSlot(i, CHARGE_X + i % CHARGE_COLUMNS * SLOT, CHARGE_Y + i / CHARGE_COLUMNS * SLOT));
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new InventorySlot(9 + row * 9 + column, LEFT + column * SLOT, INVENTORY_Y + row * SLOT));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new InventorySlot(column, LEFT + column * SLOT, INVENTORY_Y + 3 * SLOT + 4));
        }
        // Not shown. They only make the game send us the changes to a kit in a belt or in the offhand.
        if (kitInBelt != null) addSlot(new HiddenSlot(kitInBelt, 0));
        else if (kitSlot == Inventory.SLOT_OFFHAND) addSlot(new HiddenSlot(inventory, kitSlot));
    }

    /** The open kit, to look at. On the server, change it with change. */
    public ItemStack kit() {
        return kitInBelt != null ? kitInBelt.getItem(0) : inventory.getItem(kitSlot);
    }

    public boolean isInBelt() {
        return kitInBelt != null;
    }

    public boolean isAdvanced() { return advanced; }

    public boolean chargingAllowed() {
        return !ToolConfig.isLoaded() || (advanced ? ToolConfig.ADVANCED_REPAIR_KIT_CHARGING_GUI.get() : ToolConfig.REPAIR_KIT_CHARGING_GUI.get());
    }

    @Override
    public boolean stillValid(Player player) {
        if (carried == null) return true; // the server decides
        if (!RepairKitItem.canOpenWindow(carried.get()) || RepairKitItem.isAdvanced(carried.get()) != advanced) return false;
        if (carried.isInBelt()) return ToolBelts.isStillAt(player, carried.belt(), kitSlot);
        return inventory.getItem(kitSlot) == carried.loose();
    }

    // ---------------- What the buttons do, on the server ----------------

    /**
     * Changes one setting, or charges the kit. Values that make no sense are ignored: they come from the player's game.
     *
     * @param place the place of a category in the list, 0 = the top one. Only for the settings of a category
     */
    public void change(ServerPlayer player, int setting, int place, int value) {
        if (carried == null || !stillValid(player)) return;
        if (setting == CHARGE) {
            charge(player);
            return;
        }
        if (!advanced) return; // forged settings packets cannot modify a normal kit
        ItemStack kit = carried.get();
        RepairKitSettings settings = RepairKitItem.settings(kit);
        boolean isPlace = place >= 0 && place < settings.rules().size();
        RepairKitSettings changed = switch (setting) {
            case SET_AUTO -> settings.withAuto(value != 0);
            case SET_MODE -> settings.withMode(RepairKitSettings.Mode.byNumber(value));
            case SET_RESERVE -> RepairKitSettings.RESERVES.contains(value) ? settings.withReserve(value) : settings;
            case SET_COUNTER -> settings.withCounter(value != 0);
            case SET_MESSAGES -> settings.withMessages(RepairKitSettings.Messages.byNumber(value));
            case SWITCH_CATEGORY -> isPlace ? settings.withSwitched(place) : settings;
            case SET_THRESHOLD -> isPlace ? settings.withThreshold(place, value) : settings;
            case MOVE_UP -> isPlace && place > 0 ? settings.withMovedUp(place) : settings;
            default -> settings;
        };
        if (changed.equals(settings)) return;
        RepairKitItem.setSettings(kit, changed);
        carried.save(kit);
    }

    /** Uses up as many whole materials as fit, the most valuable ones first. The rest stays in its slot. */
    private void charge(ServerPlayer player) {
        if (!chargingAllowed()) return;
        ItemStack kit = carried.get();
        int[] used = materialsThatFit();
        int added = 0;
        for (int slot = 0; slot < CHARGE_SLOTS; slot++) {
            if (used[slot] <= 0) continue;
            added += used[slot] * RepairKitItem.durabilityFor(materials.getItem(slot));
            materials.removeItem(slot, used[slot]);
        }
        if (added <= 0) return;
        RepairKitItem.setStored(kit, RepairKitItem.getStored(kit) + added);
        carried.save(kit);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.4f, 1.6f);
    }

    /** How many items of each charging slot fit in the kit now. */
    private int[] materialsThatFit() {
        int[] used = new int[CHARGE_SLOTS];
        int room = RepairKitItem.capacity(kit()) - RepairKitItem.getStored(kit());
        List<Integer> order = new ArrayList<>();
        for (int slot = 0; slot < CHARGE_SLOTS; slot++) order.add(slot);
        order.sort(Comparator.comparingInt((Integer slot) -> RepairKitItem.durabilityFor(materials.getItem(slot))).reversed());
        for (int slot : order) {
            int each = RepairKitItem.durabilityFor(materials.getItem(slot));
            if (each <= 0 || room < each) continue;
            used[slot] = Math.min(materials.getItem(slot).getCount(), room / each);
            room -= used[slot] * each;
        }
        return used;
    }

    /** The durability the Charge button would add now. */
    public int durabilityToAdd() {
        int[] used = materialsThatFit();
        int added = 0;
        for (int slot = 0; slot < CHARGE_SLOTS; slot++) added += used[slot] * RepairKitItem.durabilityFor(materials.getItem(slot));
        return added;
    }

    /** The window closes: materials that weren't used go back to the player. */
    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, materials);
    }

    // ---------------- Slots ----------------

    /** Number keys and the offhand key swap items without asking the slot of the kit, so stop them here. */
    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (input == ContainerInput.SWAP && button == kitSlot) return;
        super.clicked(slotIndex, button, input, player);
    }

    /** Shift-click: materials go from the inventory to the charging slots, and back. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved = slotIndex < CHARGE_SLOTS
                ? moveItemStackTo(stack, CHARGE_SLOTS, CHARGE_SLOTS + 36, true)
                : canCharge(stack) && moveItemStackTo(stack, 0, CHARGE_SLOTS, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    private boolean canCharge(ItemStack stack) {
        return chargingAllowed() && RepairKitItem.durabilityFor(stack) > 0;
    }

    private class MaterialSlot extends Slot {
        MaterialSlot(int index, int x, int y) {
            super(materials, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return canCharge(stack);
        }

        @Override
        public boolean isActive() {
            return slotsShown;
        }
    }

    /** A normal inventory slot, except that the open kit (or the belt it is in) is stuck in its own slot. */
    private class InventorySlot extends Slot {
        InventorySlot(int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return getContainerSlot() != kitSlot;
        }

        @Override
        public boolean mayPickup(Player player) {
            return getContainerSlot() != kitSlot;
        }

        @Override
        public boolean isActive() {
            return slotsShown;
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

    /** One slot that shows the kit in the belt. Nothing can be put in or taken out here. */
    private static class KitInBelt extends SimpleContainer {
        private final CarriedKit where;

        KitInBelt(CarriedKit where) {
            super(1);
            this.where = where;
        }

        @Override
        public ItemStack getItem(int slot) {
            return where.get();
        }
    }
}
