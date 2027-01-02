package com.dhtdesign.toolleveling.cardstation;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModBlocks;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import java.util.List;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Only that last step takes the card off the gear and costs Mastery Fragments. The gear stays in its slot and keeps
 * everything else. A creative player pays nothing.
 * The card in the right slot is only a picture of what is on the gear: it becomes real when it is taken, and closing the window
 * gives back the gear only.
 */
public class CardStationMenu extends AbstractContainerMenu {

    // Reserve the left tab strip inside the container bounds, including for recipe viewer overlays.
    public static final int BODY_X = 28;
    public static final int GEAR_X = BODY_X + 15;
    public static final int GEAR_Y = 50;
    public static final int CARD_X = BODY_X + 141;
    public static final int CARD_Y = GEAR_Y;
    private static final int INVENTORY_X = BODY_X + 8;
    private static final int INVENTORY_Y = 110;

    /** Buttons in the window. Enough for every card one item can have: a pickaxe has the most, 6. */
    public static final int MAX_BUTTONS = 6;
    private static final int NOTHING = -1;

    private static final int GEAR_SLOT = 0;
    private static final int FIRST_INVENTORY_SLOT = 4;
    public static final int CARDS = 10, UPGRADES = 11, INSTALL = 12, SETTINGS_START = 20;
    public static final int UPGRADE_X = BODY_X + 79, TEMPLATE_X = CARD_X;
    private static final int UPGRADE_SLOT = 2, TEMPLATE_SLOT = 3;

    private final ContainerLevelAccess access;
    private final Player player;
    /** Which button is selected, or NOTHING. */
    private final DataSlot selected = DataSlot.standalone();
    private final DataSlot mode = DataSlot.standalone();
    public static final int SALVAGE = 13, MASTERY = 14, ARM = 15, CONFIRM = 16, ENCHANT = 17;
    private final DataSlot nearby = DataSlot.standalone();
    private final DataSlot armed = DataSlot.standalone();
    private ItemStack pending = ItemStack.EMPTY;
    private long nextScan;
    private static final int INVENTORY_END = FIRST_INVENTORY_SLOT + 36;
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
        addDataSlot(nearby);
        addDataSlot(armed);
    }

    public int cost() {
        return player.hasInfiniteMaterials() ? 0 : ToolConfig.CARD_REMOVAL_FRAGMENT_COST.get();
    }

    public int fragments() {
        int count = 0;
        for (int i = FIRST_INVENTORY_SLOT; i < INVENTORY_END; i++) {
            var stack = slots.get(i).getItem();
            if (stack.is(ModItems.MASTERY_FRAGMENT.get())) count += stack.getCount();
        }
        return count;
    }

    public boolean canPay() { return fragments() >= cost(); }

    // Only the inventory and hotbar count. Never spend the cursor or another station slot.
    private void pay(int amount) {
        for (int i = FIRST_INVENTORY_SLOT; i < INVENTORY_END && amount > 0; i++) {
            Slot slot = slots.get(i);
            if (slot.getItem().is(ModItems.MASTERY_FRAGMENT.get())) amount -= slot.remove(amount).getCount();
        }
    }

    public boolean cards() { return mode.get() == CARDS; }
    public boolean salvaging() { return mode.get() == SALVAGE; }
    public boolean mastery() { return mode.get() == MASTERY; }
    public boolean tablePresent() { return nearby.get() != 0; }
    public boolean confirming() { return armed.get() > 0; }
    public boolean blank() { return gear().is(ModItems.BLANK_MASTERY_TOME.get()) && gear().getCount() == 1; }
    public boolean enoughXp() { return player.hasInfiniteMaterials() || player.experienceLevel >= ToolConfig.MASTERY_TOME_XP_LEVELS.get(); }
    public boolean enoughFragments() { return player.hasInfiniteMaterials() || fragments() >= ToolConfig.TOME_FRAGMENT_COST.get(); }
    public boolean canEnchant() {
        return mastery() && blank() && ToolConfig.MASTERY_TOME_ENABLED.get() && enoughXp() && enoughFragments() && tablePresent();
    }

    private void scan() {
        access.execute((level, pos) -> {
            nearby.set(StationRules.nearby(level, pos) ? 1 : 0);
            nextScan = level.getGameTime() + 40;
        });
    }

    @Override public void broadcastChanges() {
        if (mastery() && player instanceof ServerPlayer && player.level().getGameTime() >= nextScan) scan();
        super.broadcastChanges();
    }

    public int salvageYield() {
        return salvaging() ? StationRules.reward(gear()).total() : 0;
    }

    public boolean roomFor(int count) {
        var result = StationRules.fragments(1);
        for (int i = FIRST_INVENTORY_SLOT; i < INVENTORY_END; i++) {
            ItemStack stack = slots.get(i).getItem();
            if (stack.isEmpty()) count -= result.getMaxStackSize();
            else if (ItemStack.isSameItemSameComponents(stack, result)) count -= stack.getMaxStackSize() - stack.getCount();
            if (count <= 0) return true;
        }
        return false;
    }

    private void disarm() {
        pending = ItemStack.EMPTY;
        armed.set(0);
    }

    private boolean salvage(boolean confirm) {
        int count = salvageYield();
        if (count <= 0 || !roomFor(count)) { disarm(); return false; }
        if (!confirm) {
            pending = gear().copy();
            armed.set(count);
            return true;
        }
        if (armed.get() != count || !ItemStack.matches(gear(), pending)) { disarm(); return false; }
        // Custom yields can exceed a stack. Require space for the entire payout before consuming the gear.
        int maxStack = StationRules.fragments(1).getMaxStackSize();
        gear.setItem(0, ItemStack.EMPTY);
        while (count > 0) {
            int amount = Math.min(count, maxStack);
            player.getInventory().placeItemBackInInventory(StationRules.fragments(amount), net.minecraft.util.Prediction.SERVER_ONLY);
            count -= amount;
        }
        access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_SMITHING_TABLE_USED, pos, 0));
        return true;
    }

    private boolean enchant() {
        if (!mastery() || !blank()) return false;
        scan();
        if (!canEnchant()) return false;
        if (!player.hasInfiniteMaterials()) {
            pay(ToolConfig.TOME_FRAGMENT_COST.get());
            player.giveExperienceLevels(-ToolConfig.MASTERY_TOME_XP_LEVELS.get());
        }
        // Replace the single input in place, including when every inventory slot is full.
        gear.setItem(0, new ItemStack(ModItems.MASTERY_TOME.get()));
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1f, 1f));
        return true;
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
        if (player != this.player || !stillValid(player)) return false;
        if (button == CARDS || button == UPGRADES || button == SALVAGE || button == MASTERY) {
            if (mode.get() == button) return true;
            if (player instanceof ServerPlayer) {
                if (upgrades()) clearContainer(player, materials);
                if (mastery() || button == MASTERY) { clearContainer(player, gear); gearChanged(); }
            }
            mode.set(button);
            disarm();
            if (mastery()) scan();
            select(NOTHING);
            return true;
        }
        if (button == ARM || button == CONFIRM) return player instanceof ServerPlayer && salvaging() && salvage(button == CONFIRM);
        if (button == ENCHANT) return player instanceof ServerPlayer && enchant();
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
        if (!cards() || button < 0 || button >= installed.size()) return false;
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
        disarm();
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
            if (cost > 0) pay(cost);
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
            if (salvaging()) return ToolProgression.isLevelingTool(stack);
            if (mastery()) return stack.is(ModItems.BLANK_MASTERY_TOME.get());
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

        @Override public boolean isActive() { return cards(); }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return isActive() && hasItem() && selectedCard() != null && canPay();
        }

        @Override
        public void onTake(Player player, ItemStack card) {
            if (isActive()) takeOff(player, card);
        }
    }
}
