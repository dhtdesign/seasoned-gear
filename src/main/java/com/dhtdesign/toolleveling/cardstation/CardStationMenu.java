package com.dhtdesign.toolleveling.cardstation;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModBlocks;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LevelEvent;

/**
 * The slots of the Card Station, on the server and in the player's game. The window itself is client/cardstation/CardStationScreen.
 * It works like a stonecutter: put the gear in the left slot, click the button of a card, and take that card out of the right slot.
 * Only that last step takes the card off the gear and costs cardRemovalCost levels (config). The gear stays in its slot and keeps
 * everything else. A creative player pays nothing.
 * The card in the right slot is only a picture of what is on the gear: it becomes real when it is taken, and closing the window
 * gives back the gear only.
 */
public class CardStationMenu extends AbstractContainerMenu {

    public static final int GEAR_X = 15;
    public static final int GEAR_Y = 57;
    public static final int CARD_X = 141;
    public static final int CARD_Y = 57;
    private static final int INVENTORY_X = 8;
    private static final int INVENTORY_Y = 110;

    /** Buttons in the window. Enough for every card one item can have: a pickaxe has the most, 6. */
    public static final int MAX_BUTTONS = 6;
    private static final int NOTHING = -1;

    private static final int GEAR_SLOT = 0;
    private static final int FIRST_INVENTORY_SLOT = 4;
    public static final int CARDS = 10, UPGRADES = 11, INSTALL = 12, SETTINGS_START = 20;
    public static final int UPGRADE_X = 79, TEMPLATE_X = 141;
    private static final int UPGRADE_SLOT = 2, TEMPLATE_SLOT = 3;

    private final ContainerLevelAccess access;
    private final Player player;
    /** Which button is selected, or NOTHING. */
    private final DataSlot selected = DataSlot.standalone();
    private final DataSlot mode = DataSlot.standalone();
    private final Container materials = new SimpleContainer(2);
    private final Container takenCard = new SimpleContainer(1);
    private List<UpgradeCards.Card> installed = List.of();
    private final Container gear = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            gearChanged();
        }
    };

    /** In the player's game: the server fills the slots. */
    public CardStationMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    CardStationMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.CARD_STATION, id);
        this.access = access;
        this.player = inventory.player;
        addSlot(new GearSlot());
        addSlot(new CardSlot());
        addSlot(new MaterialSlot(0, UPGRADE_X));
        addSlot(new MaterialSlot(1, TEMPLATE_X));
        addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
        addDataSlot(selected).set(NOTHING);
        addDataSlot(mode).set(CARDS);
    }

    /** Levels per card. Creative players pay nothing. */
    public int cost() {
        return player.hasInfiniteMaterials() ? 0 : ToolConfig.CARD_REMOVAL_COST.get();
    }

    public boolean canPay() {
        return player.experienceLevel >= cost();
    }

    public boolean hasGear() {
        return !gear.getItem(0).isEmpty();
    }

    /** The cards on the gear, one for each button. */
    public List<UpgradeCards.Card> installedCards() {
        return installed;
    }

    public boolean isSelected(int button) {
        return selected.get() == button;
    }

    /** The card of the selected button, or null if none is selected. */
    public UpgradeCards.Card selectedCard() {
        int button = selected.get();
        return button >= 0 && button < installed.size() ? installed.get(button) : null;
    }

    public static boolean isCardSlot(Slot slot) {
        return slot instanceof CardSlot;
    }

    public boolean upgrades() { return mode.get() == UPGRADES; }
    public ItemStack gear() { return gear.getItem(0); }
    public UtilityUpgrades.Upgrade requestedUpgrade() { return UtilityUpgrades.Upgrade.of(materials.getItem(0)); }
    public boolean canInstall() {
        var upgrade = requestedUpgrade();
        return upgrades() && upgrade != null && gear().getCount() == 1
                && upgrade.compatible(gear()) && upgrade.enabled() && !upgrade.installed(gear())
                && (!UtilityUpgrades.requiresTemplate() || materials.getItem(1).is(ModItems.UPGRADE_TEMPLATE.get()));
    }

    /** The player clicked the button of a card or utility upgrade. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == CARDS || button == UPGRADES) {
            mode.set(button);
            select(NOTHING);
            return true;
        }
        if (button == INSTALL) {
            if (player.level().isClientSide() || !canInstall() || !UtilityUpgrades.install(gear(), requestedUpgrade())) return false;
            materials.removeItem(0, 1);
            if (UtilityUpgrades.requiresTemplate()) materials.removeItem(1, 1);
            gear.setChanged();
            access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_SMITHING_TABLE_USED, pos, 0));
            return true;
        }
        if (button >= SETTINGS_START && button < SETTINGS_START + 5) {
            if (player.level().isClientSide() || !upgrades() || !UtilityUpgrades.change(gear(), button - SETTINGS_START)) return false;
            gear.setChanged();
            return true;
        }
        if (upgrades() || button < 0 || button >= installed.size()) return false;
        select(button);
        return true;
    }

    private void select(int button) {
        selected.set(button);
        UpgradeCards.Card card = selectedCard();
        takenCard.setItem(0, card == null ? ItemStack.EMPTY : new ItemStack(card.card().get()));
    }

    /** Other gear, or a card less on it: new buttons, and none is selected. */
    private void gearChanged() {
        List<UpgradeCards.Card> cards = UpgradeCards.removable(gear.getItem(0));
        installed = cards.subList(0, Math.min(cards.size(), MAX_BUTTONS));
        select(NOTHING);
    }

    /** The player took this card out of its slot: it comes off the gear, and the player pays. */
    private void takeOff(Player player, ItemStack cardStack) {
        ItemStack stack = gear.getItem(0);
        for (UpgradeCards.Card card : UpgradeCards.removable(stack)) {
            if (!cardStack.is(card.card().get())) continue;
            int cost = cost();
            if (cost > 0) player.giveExperienceLevels(-cost);
            card.takeOff().accept(stack);
            access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_SMITHING_TABLE_USED, pos, 0));
            break;
        }
        gear.setChanged(); // shows the buttons that are left
    }

    /** Shift-click: gear with cards goes in, gear and the selected card go to the inventory. Everything else moves between the inventory and the hotbar. */
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.isActive() || !slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int hotbar = slots.size() - Inventory.getSelectionSize();
        boolean moved;
        if (slotIndex < FIRST_INVENTORY_SLOT) {
            moved = moveItemStackTo(stack, FIRST_INVENTORY_SLOT, slots.size(), true);
        } else {
            moved = (upgrades() && moveItemStackTo(stack, UPGRADE_SLOT, TEMPLATE_SLOT + 1, false))
                    || moveItemStackTo(stack, GEAR_SLOT, GEAR_SLOT + 1, false)
                    || (slotIndex < hotbar ? moveItemStackTo(stack, hotbar, slots.size(), false)
                    : moveItemStackTo(stack, FIRST_INVENTORY_SLOT, hotbar, false));
        }
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, before);
        return before;
    }

    /** Double-clicking a card collects the same cards from the inventory, but doesn't take more off the gear. */
    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return target.isActive() && !isCardSlot(target) && super.canTakeItemForPickAll(carried, target);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CARD_STATION.get());
    }

    /** The window closed: the gear goes back to the player. */
    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> {
            clearContainer(player, gear);
            clearContainer(player, materials);
        });
    }

    private class GearSlot extends Slot {
        GearSlot() {
            super(gear, 0, GEAR_X, GEAR_Y);
            setBackground(Identifier.withDefaultNamespace("container/slot/pickaxe"));
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return upgrades() ? UtilityUpgrades.supported(stack) : !UpgradeCards.removable(stack).isEmpty();
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    private class MaterialSlot extends Slot {
        MaterialSlot(int index, int x) { super(materials, index, x, GEAR_Y); }
        @Override public boolean isActive() { return upgrades(); }
        @Override public boolean mayPickup(Player player) { return isActive(); }
        @Override public boolean mayPlace(ItemStack stack) {
            return isActive() && (getContainerSlot() == 0 ? UtilityUpgrades.Upgrade.of(stack) != null : stack.is(ModItems.UPGRADE_TEMPLATE.get()));
        }
        @Override public int getMaxStackSize() { return 1; }
    }

    private class CardSlot extends Slot {
        CardSlot() {
            super(takenCard, 0, CARD_X, CARD_Y);
        }

        @Override public boolean isActive() { return !upgrades(); }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return isActive() && hasItem() && canPay();
        }

        @Override
        public void onTake(Player player, ItemStack card) {
            if (isActive()) takeOff(player, card);
        }
    }
}
