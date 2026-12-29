package com.dhtdesign.toolleveling.toolkit;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.upgrade.soulbound.Soulbound;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

/**
 * The slots of the Utility Toolkit's Trash Can, on the server and in the player's game. The window itself is
 * client/toolkit/TrashCanScreen.
 * The trash only exists while the window is open and is never saved, so it can't be used as extra storage. However the
 * window closes (Escape, death, leaving the server), Minecraft calls removed(), and what is still in it is gone.
 * The button in the window protects gear: then tools, weapons, armor and so on can't be put in. The Toolkit remembers it.
 * While it is open the Toolkit can't be moved, dropped or thrown away.
 */
public class TrashCanMenu extends AbstractContainerMenu {

    public static final int SLOT = 18;
    public static final int COLUMNS = 9;
    /** What the button in the window sends to the server. */
    public static final int PROTECT_OFF = 0;
    public static final int PROTECT_ON = 1;

    private static final int LEFT = 8;
    private static final int TRASH_Y = 18;
    /** Between the trash and the inventory: the warning and the word "Inventory". */
    private static final int MIDDLE_HEIGHT = 25;

    private final Inventory inventory;
    /** Where the open Toolkit is in the player's inventory: a hotbar slot, or the offhand. */
    private final int toolkitSlot;
    /** Which Toolkit was opened. Only known on the server. */
    private final UUID toolkitId;
    private final boolean deletesOnClose;
    private final Container trash;
    /** 1 = gear is protected. A DataSlot, so Minecraft keeps the player's game up to date. */
    private final DataSlot protectGear = addDataSlot(DataSlot.standalone());

    static void open(ServerPlayer player, int toolkitSlot, UUID toolkitId) {
        int slots = ToolConfig.TOOLKIT_TRASH_CAN_SLOTS.get();
        boolean deletesOnClose = ToolConfig.TOOLKIT_TRASH_CAN_DELETE_ON_CLOSE.get();
        player.openMenu(new SimpleMenuProvider((id, inventory, opener) ->
                new TrashCanMenu(id, inventory, toolkitSlot, toolkitId, slots, deletesOnClose),
                Workstation.TRASH_CAN.windowTitle()), buffer -> {
            buffer.writeVarInt(toolkitSlot);
            buffer.writeVarInt(slots);
            buffer.writeBoolean(deletesOnClose);
        });
    }

    /** In the player's game: the server fills the slots. */
    public TrashCanMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, buffer.readVarInt(), null, buffer.readVarInt(), buffer.readBoolean());
    }

    private TrashCanMenu(int id, Inventory inventory, int toolkitSlot, UUID toolkitId, int trashSlots, boolean deletesOnClose) {
        super(ModMenus.TRASH_CAN, id);
        this.inventory = inventory;
        this.toolkitSlot = toolkitSlot;
        this.toolkitId = toolkitId;
        this.deletesOnClose = deletesOnClose;
        this.trash = new SimpleContainer(trashSlots);
        // The player's game gets the real value right after opening. Until then: protected.
        protectGear.set(toolkitId == null || UtilityToolkitItem.data(inventory.getItem(toolkitSlot)).protectGear() ? PROTECT_ON : PROTECT_OFF);

        for (int i = 0; i < trashSlots; i++) {
            addSlot(new TrashSlot(trash, i, LEFT + i % COLUMNS * SLOT, TRASH_Y + i / COLUMNS * SLOT));
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                addSlot(new InventorySlot(9 + row * COLUMNS + column, LEFT + column * SLOT, inventoryY() + row * SLOT));
            }
        }
        for (int column = 0; column < COLUMNS; column++) {
            addSlot(new InventorySlot(column, LEFT + column * SLOT, inventoryY() + 3 * SLOT + 4));
        }
    }

    public boolean deletesOnClose() {
        return deletesOnClose;
    }

    public boolean protectsGear() {
        return protectGear.get() == PROTECT_ON;
    }

    /** The button was clicked. Minecraft calls this on the server, and the window calls it in the player's game. */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId != PROTECT_ON && buttonId != PROTECT_OFF) return false;
        protectGear.set(buttonId);
        if (player.level().isClientSide()) return true;
        ItemStack toolkit = inventory.getItem(toolkitSlot);
        UtilityToolkitItem.setData(toolkit, UtilityToolkitItem.data(toolkit).withProtectGear(protectsGear()));
        if (protectsGear()) giveBackGear(player);
        return true;
    }

    /** Gear that was already in the trash goes back to the inventory, or on the ground if that is full. */
    private void giveBackGear(Player player) {
        for (int i = 0; i < trash.getContainerSize(); i++) {
            if (isGear(trash.getItem(i))) {
                player.getInventory().placeItemBackInInventory(trash.removeItemNoUpdate(i), Prediction.SERVER_ONLY);
            }
        }
    }

    /** The first line under the trash slots. */
    public int trashBottom() {
        int rows = (trash.getContainerSize() + COLUMNS - 1) / COLUMNS;
        return TRASH_Y + rows * SLOT;
    }

    public int inventoryY() {
        return trashBottom() + MIDDLE_HEIGHT;
    }

    /** Asked every tick and before every click. When the answer is no, Minecraft closes the window. */
    @Override
    public boolean stillValid(Player player) {
        ItemStack toolkit = inventory.getItem(toolkitSlot);
        return player.isAlive() && UtilityToolkitItem.canUse(toolkit, Workstation.TRASH_CAN)
                && UtilityToolkitItem.data(toolkit).id().filter(id -> id.equals(toolkitId)).isPresent();
    }

    /** The window closed, for whatever reason. super gives back the item on the mouse pointer, like every window does. */
    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.level().isClientSide()) return;
        if (deletesOnClose) trash.clearContent();
        else clearContainer(player, trash); // Minecraft's own way to give items back
    }

    /** Number keys and the offhand key swap items without asking the slot of the Toolkit, so stop them here. */
    @Override
    public void clicked(int slotIndex, int button, ContainerInput input, Player player) {
        if (input == ContainerInput.SWAP && button == toolkitSlot) return;
        super.clicked(slotIndex, button, input, player);
    }

    /** Shift-click: from the inventory to the trash, and back. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int trashSlots = trash.getContainerSize();
        boolean moved = slotIndex < trashSlots
                ? moveItemStackTo(stack, trashSlots, slots.size(), true)
                : canThrowAway(stack) && moveItemStackTo(stack, 0, trashSlots, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return before;
    }

    // ---------------- What may be thrown away ----------------

    /** Tools, weapons, armor, anything with durability, Curios items, Tool Belts and Toolkits: the same items the Soulbound Card fits on. */
    public static boolean isGear(ItemStack stack) {
        return Soulbound.fits(stack);
    }

    /** Everything, unless the button or the config protects it. (The open Toolkit is stuck in its slot, so it never gets here.) */
    private boolean canThrowAway(ItemStack stack) {
        if (protectsGear() && isGear(stack)) return false;
        if (!ToolConfig.TOOLKIT_TRASH_CAN_ALLOW_ENCHANTED.get() && stack.isEnchanted()) return false;
        if (!ToolConfig.TOOLKIT_TRASH_CAN_ALLOW_RENAMED.get() && stack.has(DataComponents.CUSTOM_NAME)) return false;
        return ToolConfig.TOOLKIT_TRASH_CAN_ALLOW_FILLED.get() || !hasItemsInside(stack);
    }

    /** Shulker boxes, bundles, quivers, Lunch Bags, Tool Belts, Toolkits with templates, and items of other mods that let the game see their contents. */
    private static boolean hasItemsInside(ItemStack stack) {
        if (stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems().iterator().hasNext()) return true;
        if (stack.has(DataComponents.CONTAINER_LOOT)) return true; // a chest whose loot isn't made yet
        if (!stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).isEmpty()) return true;
        if (stack.has(ModComponents.LUNCH_BOX.get()) && !stack.get(ModComponents.LUNCH_BOX.get()).isEmpty()) return true;
        if (stack.has(ModComponents.TOOL_BELT.get()) && !stack.get(ModComponents.TOOL_BELT.get()).isEmpty()) return true;
        if (!UtilityToolkitItem.data(stack).templates().isEmpty()) return true; // stored smithing templates

        ResourceHandler<ItemResource> inside = ItemAccess.forStack(stack).getCapability(Capabilities.Item.ITEM);
        if (inside == null) return false;
        for (int i = 0; i < inside.size(); i++) {
            if (inside.getAmountAsLong(i) > 0) return true;
        }
        return false;
    }

    // ---------------- Slots ----------------

    private class TrashSlot extends Slot {
        TrashSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return canThrowAway(stack);
        }
    }

    /** A normal inventory slot, except that the open Toolkit is stuck in its own slot. */
    private class InventorySlot extends Slot {
        InventorySlot(int index, int x, int y) {
            super(inventory, index, x, y);
        }

        private boolean holdsToolkit() {
            return getContainerSlot() == toolkitSlot;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !holdsToolkit();
        }

        @Override
        public boolean mayPickup(Player player) {
            return !holdsToolkit();
        }
    }
}
