package com.dhtdesign.toolleveling.toolkit;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;

/**
 * The slots of the Utility Toolkit's Smithing Table, on the server and in the player's game: Minecraft's own smithing table,
 * and next to it what the player wears (left, see WornSlots) and a storage for smithing templates (right).
 * What it looks like is in client/toolkit/ToolkitSmithingScreen.
 *
 * The storage has one slot for each kind of template, up to one stack, and always shows one free slot. The first two
 * slots are only for the upgrade templates, so those are always at the top. The storage is saved on the Toolkit after every change,
 * so nothing gets lost or doubled when the window closes, however that happens.
 * - Click on a stored template: 1 goes into the template slot. If it isn't used, it goes back when the window closes.
 * - Right-click: take the stack. Shift-click: move it to the inventory, and from there back to the storage.
 */
public class ToolkitSmithingMenu extends SmithingMenu {

    private static final int SLOT = WornSlots.SLOT;
    private static final int EDGE = WornSlots.EDGE;
    public static final int WINDOW_WIDTH = 176;
    /** How many storage slots fit below each other without getting taller than the window. */
    public static final int STORAGE_ROWS = 8;
    /** Four columns. Minecraft's templates and ours need three. */
    public static final int STORAGE_SLOTS = 4 * STORAGE_ROWS;
    /** The first storage slots are only for the Netherite Upgrade and our Upgrade Smithing Template, also while they are empty. */
    public static final int RESERVED_SLOTS = 2;
    /** Where the storage slots begin, counted from the window's left edge. */
    public static final int STORAGE_X = WINDOW_WIDTH + WornSlots.PANEL_GAP + EDGE;

    /** The numbers of the slots: 0 to 3 are the smithing table, then the inventory, then ours. */
    public static final int FIRST_INVENTORY_SLOT = RESULT_SLOT + 1;
    public static final int FIRST_WORN_SLOT = FIRST_INVENTORY_SLOT + 36;
    public static final int FIRST_STORAGE_SLOT = FIRST_WORN_SLOT + WornSlots.COUNT;

    private static final int MAX_STACK = 64;
    private static final Identifier[] RESERVED_ICONS = {Identifier.withDefaultNamespace("container/slot/smithing_template_netherite_upgrade"),
            ToolLeveling.id("slot/empty_upgrade_template_slot")};
    private static final Identifier FREE_SLOT_ICON = Identifier.withDefaultNamespace("container/slot/smithing_template_armor_trim");

    /** Which Toolkit this window belongs to. Null in the player's game: only the server saves. */
    private final ToolkitMenus.Session session;
    private final SimpleContainer storage = new SimpleContainer(STORAGE_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            save();
        }
    };
    /** True while several storage slots change at once: then they are saved together at the end. */
    private boolean busy;
    /** True if the template in the smithing table came out of the storage with a click. */
    private boolean fromStorage;

    /** In the player's game: the server fills the slots. */
    public ToolkitSmithingMenu(int id, Inventory inventory) {
        this(null, id, inventory, ContainerLevelAccess.NULL);
    }

    ToolkitSmithingMenu(ToolkitMenus.Session session, int id, Inventory inventory, ContainerLevelAccess place) {
        super(id, inventory, place);
        this.session = session;
        WornSlots.add(inventory, this::addSlot);
        for (int i = 0; i < STORAGE_SLOTS; i++) {
            addSlot(new StorageSlot(i, STORAGE_X + 1 + i / STORAGE_ROWS * SLOT, EDGE + 1 + i % STORAGE_ROWS * SLOT));
        }
        if (session == null) return;
        List<ItemStackTemplate> saved = UtilityToolkitItem.data(session.find(this, player)).templates();
        busy = true;
        for (int i = 0; i < saved.size(); i++) {
            ItemStack stack = saved.get(i).create();
            int slot = emptySlotFor(stack);
            if (slot >= 0) storage.setItem(slot, stack);
        }
        busy = false;
    }

    /**
     * The server says it is our window, so the player's game opens the one with the panels. In the player's game it says it is
     * a smithing table: that is what recipe viewers ask before they fill in a recipe.
     */
    @Override
    public MenuType<?> getType() {
        return session == null ? super.getType() : ModMenus.TOOLKIT_SMITHING;
    }

    @Override
    public boolean stillValid(Player player) {
        return session == null || session.stillValid(this, player);
    }

    // ---------------- The storage ----------------

    public static boolean isStorage(int slotIndex) {
        return slotIndex >= FIRST_STORAGE_SLOT && slotIndex < FIRST_STORAGE_SLOT + STORAGE_SLOTS;
    }

    /** How many storage slots the window shows: the two reserved ones, the used ones and a free one. */
    public int shownStorageSlots() {
        int shown = RESERVED_SLOTS + 1;
        for (int i = RESERVED_SLOTS; i < STORAGE_SLOTS; i++) {
            if (!storage.getItem(i).isEmpty()) shown++;
        }
        return Math.min(shown, STORAGE_SLOTS);
    }

    /** The storage slot that is reserved for this template, or -1 if it has none. */
    private static int reservedSlot(ItemStack stack) {
        if (stack.is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)) return 0;
        return stack.is(ModItems.UPGRADE_TEMPLATE.get()) ? 1 : -1;
    }

    /** The empty storage slot where a new kind of template goes, or -1 if the storage is full. */
    private int emptySlotFor(ItemStack stack) {
        int reserved = reservedSlot(stack);
        if (reserved >= 0) return storage.getItem(reserved).isEmpty() ? reserved : -1;
        for (int i = RESERVED_SLOTS; i < STORAGE_SLOTS; i++) {
            if (storage.getItem(i).isEmpty()) return i;
        }
        return -1;
    }

    /** Puts as much of the stack as possible into the storage and takes it off the stack. False if nothing fits. */
    private boolean store(ItemStack stack) {
        if (stack.isEmpty() || !getSlot(TEMPLATE_SLOT).mayPlace(stack)) return false;
        int limit = Math.min(MAX_STACK, stack.getMaxStackSize());
        for (int i = 0; i < STORAGE_SLOTS; i++) {
            ItemStack stored = storage.getItem(i);
            if (!stored.is(stack.getItem())) continue;
            int amount = Math.min(limit - stored.getCount(), stack.getCount());
            // One slot for each kind, so a renamed one can't get a second slot.
            if (amount <= 0 || !ItemStack.isSameItemSameComponents(stored, stack)) return false;
            stored.grow(amount);
            stack.shrink(amount);
            save();
            return true;
        }
        int free = emptySlotFor(stack);
        if (free < 0) return false;
        storage.setItem(free, stack.split(limit));
        return true;
    }

    /** Closes the gaps below the reserved slots, so the free slot is always the last one. Then saves. */
    private void tidy() {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = RESERVED_SLOTS; i < STORAGE_SLOTS; i++) {
            if (!storage.getItem(i).isEmpty()) stacks.add(storage.getItem(i));
        }
        busy = true;
        for (int i = RESERVED_SLOTS; i < STORAGE_SLOTS; i++) {
            int place = i - RESERVED_SLOTS;
            storage.setItem(i, place < stacks.size() ? stacks.get(place) : ItemStack.EMPTY);
        }
        busy = false;
        save();
    }

    /** Writes the storage on the Toolkit. */
    private void save() {
        if (session == null || busy) return;
        ItemStack toolkit = session.find(this, player);
        if (toolkit.isEmpty()) return; // it's gone, and the window closes before the next click
        List<ItemStackTemplate> templates = new ArrayList<>();
        for (int i = 0; i < STORAGE_SLOTS; i++) {
            if (!storage.getItem(i).isEmpty()) templates.add(ItemStackTemplate.fromNonEmptyStack(storage.getItem(i)));
        }
        ToolkitData data = UtilityToolkitItem.data(toolkit);
        if (data.templates().equals(templates)) return;
        UtilityToolkitItem.setData(toolkit, data.withTemplates(templates));
        // The Toolkit itself is being upgraded: the result is a copy of it, so it needs the new contents too.
        if (toolkit == inputSlots.getItem(BASE_SLOT)) slotsChanged(inputSlots);
    }

    /** Moves 1 stored template into the smithing table. Another one that is in the way goes to the storage, or the inventory. */
    private void use(ItemStack stored) {
        ItemStack current = inputSlots.getItem(TEMPLATE_SLOT);
        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, stored)) {
            store(current);
            if (!current.isEmpty()) moveItemStackTo(current, FIRST_INVENTORY_SLOT, FIRST_WORN_SLOT, false);
            inputSlots.setItem(TEMPLATE_SLOT, current.isEmpty() ? ItemStack.EMPTY : current);
            if (!current.isEmpty()) return; // no room for it anywhere
        }
        if (current.getCount() >= stored.getMaxStackSize()) return;
        ItemStack one = stored.copyWithCount(current.getCount() + 1);
        stored.shrink(1);
        tidy();
        inputSlots.setItem(TEMPLATE_SLOT, one);
        fromStorage = true;
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == inputSlots && inputSlots.getItem(TEMPLATE_SLOT).isEmpty()) fromStorage = false;
    }

    /** The window closed, for whatever reason. An unused template goes back to the storage, everything else to the player as always. */
    @Override
    public void removed(Player player) {
        if (session != null && fromStorage && !isLeaving(player) && !session.find(this, player).isEmpty()) {
            ItemStack template = inputSlots.getItem(TEMPLATE_SLOT);
            store(template);
            if (template.isEmpty()) inputSlots.setItem(TEMPLATE_SLOT, ItemStack.EMPTY);
        }
        super.removed(player);
    }

    /** Leaving the server: the inventory is already saved, so a change to the Toolkit would be lost. Minecraft drops the items instead. */
    private static boolean isLeaving(Player player) {
        return player instanceof ServerPlayer serverPlayer && (serverPlayer.hasDisconnected()
                || serverPlayer.isRemoved() && serverPlayer.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION);
    }

    // ---------------- Clicks ----------------

    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (!isStorage(slotIndex)) {
            super.clicked(slotIndex, button, input, player);
            return;
        }
        // Number keys would swap a stored template with something else. Dragging is stopped by canDragTo.
        if (input == ContainerInput.SWAP) return;
        if (input != ContainerInput.PICKUP) {
            super.clicked(slotIndex, button, input, player);
            tidy();
            return;
        }
        ItemStack carried = getCarried();
        ItemStack stored = getSlot(slotIndex).getItem();
        boolean rightClick = button == CONTAINER_CLICK_SECONDARY;
        if (!carried.isEmpty()) {
            // It doesn't matter which storage slot you click: each kind has its own place.
            ItemStack part = carried.copyWithCount(rightClick ? 1 : carried.getCount());
            int before = part.getCount();
            store(part);
            carried.shrink(before - part.getCount());
            if (carried.isEmpty()) setCarried(ItemStack.EMPTY);
        } else if (stored.isEmpty()) {
            return;
        } else if (rightClick) {
            setCarried(stored.copy());
            getSlot(slotIndex).set(ItemStack.EMPTY);
            tidy();
        } else {
            use(stored);
        }
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return !isStorage(slot.index) && super.canDragTo(slot);
    }

    /** Double-click collects the same items from every slot, but not from the storage. */
    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return !isStorage(target.index) && super.canTakeItemForPickAll(carried, target);
    }

    /**
     * Shift-click. Worn gear goes into the smithing table, and a finished piece is put on if you don't wear anything there.
     * Templates go into the storage. Everything else works like in the real smithing table.
     */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved;
        if (slotIndex == RESULT_SLOT) {
            int worn = WornSlots.slotFor(player, stack);
            moved = worn >= 0 && moveItemStackTo(stack, FIRST_WORN_SLOT + worn, FIRST_WORN_SLOT + worn + 1, false);
            if (moved) slot.onQuickCraft(stack, before);
        } else if (slotIndex >= FIRST_STORAGE_SLOT) {
            moved = moveItemStackTo(stack, FIRST_INVENTORY_SLOT, FIRST_WORN_SLOT, false);
            if (!moved) return ItemStack.EMPTY;
        } else if (slotIndex >= FIRST_WORN_SLOT) {
            moved = moveItemStackTo(stack, BASE_SLOT, BASE_SLOT + 1, false)
                    || moveItemStackTo(stack, FIRST_INVENTORY_SLOT, FIRST_WORN_SLOT, false);
            if (!moved) return ItemStack.EMPTY;
        } else {
            moved = (slotIndex == TEMPLATE_SLOT || slotIndex >= FIRST_INVENTORY_SLOT) && store(stack);
        }
        if (!moved) return super.quickMoveStack(player, slotIndex);

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY, before);
        else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }

    // ---------------- Slots ----------------

    private class StorageSlot extends Slot {
        StorageSlot(int index, int x, int y) {
            super(storage, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return ToolkitSmithingMenu.this.getSlot(TEMPLATE_SLOT).mayPlace(stack);
        }

        /** Slots that aren't active are not drawn and can't be clicked. */
        @Override
        public boolean isActive() {
            return getContainerSlot() < shownStorageSlots();
        }

        @Override
        public Identifier getNoItemIcon() {
            return getContainerSlot() < RESERVED_SLOTS ? RESERVED_ICONS[getContainerSlot()] : FREE_SLOT_ICON;
        }
    }
}
