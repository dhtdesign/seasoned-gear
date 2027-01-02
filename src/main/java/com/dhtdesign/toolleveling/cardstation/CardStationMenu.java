package com.dhtdesign.toolleveling.cardstation;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModBlocks;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.tome.MasteryTomeRecipe;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.LevelEvent;

/**
 * The slots and buttons of the Card Station, on the server and in the player's game. The window itself is client/cardstation/CardStationScreen.
 * - Cards: put in the gear, click a card and then "Take off". The card goes to the inventory and costs Mastery Fragments.
 *   The gear stays in its slot and keeps everything else.
 * - Upgrades: a permanent upgrade for a quiver, pouch, basket, vial or flask, and the restocking settings of that item.
 * - Salvage: up to 8 pieces of gear become fragments. It asks first. A piece that gives nothing stays in its slot.
 * - Mastery: makes crystals, blank tomes and tomes from what is in the inventory, or uses a tome on a piece of gear.
 * Closing the window gives back everything in the slots. A creative player pays no fragments and no levels.
 */
public class CardStationMenu extends AbstractContainerMenu {

    // Reserve the left tab strip inside the container bounds, including for recipe viewer overlays.
    public static final int BODY_X = 28;
    private static final int INVENTORY_X = BODY_X + 8;
    public static final int INVENTORY_Y = 133;

    // Where the slots of each tab are
    public static final int CARD_GEAR_X = BODY_X + 13, CARD_GEAR_Y = 24;
    public static final int UPGRADE_Y = 60;
    public static final int UPGRADE_GEAR_X = BODY_X + 15, UPGRADE_X = BODY_X + 79, TEMPLATE_X = BODY_X + 141;
    public static final int TOME_Y = 49;
    public static final int TOME_X = BODY_X + 17, TOME_GEAR_X = BODY_X + 51;
    public static final int SALVAGE_X = BODY_X + 9, SALVAGE_Y = 33;
    private static final int SALVAGE_COLUMNS = 4;

    /** Buttons in the window. Enough for every card one item can have: a pickaxe has the most, 6. */
    public static final int MAX_BUTTONS = 6;
    private static final int NOTHING = -1;

    // The gear has a slot of its own on every tab, but it is the same item in the same container.
    public static final int FIRST_SALVAGE_SLOT = 6;
    public static final int SALVAGE_SLOTS = 8;
    private static final int FIRST_INVENTORY_SLOT = FIRST_SALVAGE_SLOT + SALVAGE_SLOTS;
    private static final int INVENTORY_END = FIRST_INVENTORY_SLOT + 36;

    // What a click on a button sends. 0 to 5 = the cards.
    public static final int CARDS = 10, UPGRADES = 11, INSTALL = 12, SALVAGE = 13, MASTERY = 14, ARM = 15, CONFIRM = 16;
    public static final int PAGE_MAKE = 18, PAGE_TOME = 19;
    public static final int MAKE = 20;
    public static final int USE_TOME = 23, CANCEL = 24, TAKE_OFF = 25;
    public static final int SETTINGS_START = 100;

    /** What the Mastery tab makes: MAKE + one of these. */
    public static final int CRYSTAL = 0, BLANK_TOME = 1, TOME = 2, KINDS = 3;

    private final ContainerLevelAccess access;
    private final Player player;
    /** Which card is selected, or NOTHING. */
    private final DataSlot selected = DataSlot.standalone();
    private final DataSlot mode = DataSlot.standalone();
    private final DataSlot nearby = DataSlot.standalone();
    /** The fragments that the salvage question is about, or 0. */
    private final DataSlot armed = DataSlot.standalone();
    /** 1 = the second page of the Mastery tab, for using a tome. */
    private final DataSlot tomePage = DataSlot.standalone();
    /** The fragments for a crystal and for a blank tome, from their crafting recipes. 0 = no recipe. */
    private final DataSlot crystalCost = DataSlot.standalone();
    private final DataSlot blankCost = DataSlot.standalone();

    private List<ItemStack> pending = List.of();
    private long nextScan;
    private List<UpgradeCards.Card> installed = List.of();
    private final Container materials = new SimpleContainer(2);
    private final Container tome = new SimpleContainer(1);
    private final Container gear = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            gearChanged();
        }
    };
    private final Container salvage = new SimpleContainer(SALVAGE_SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            disarm();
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
        addSlot(new GearSlot(CARDS, CARD_GEAR_X, CARD_GEAR_Y));
        addSlot(new GearSlot(UPGRADES, UPGRADE_GEAR_X, UPGRADE_Y));
        addSlot(new GearSlot(MASTERY, TOME_GEAR_X, TOME_Y));
        addSlot(new MaterialSlot(0, UPGRADE_X));
        addSlot(new MaterialSlot(1, TEMPLATE_X));
        addSlot(new TomeSlot());
        for (int i = 0; i < SALVAGE_SLOTS; i++) {
            addSlot(new SalvageSlot(i, SALVAGE_X + i % SALVAGE_COLUMNS * 18, SALVAGE_Y + i / SALVAGE_COLUMNS * 18));
        }
        addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
        addDataSlot(selected).set(NOTHING);
        addDataSlot(mode).set(CARDS);
        addDataSlot(nearby);
        addDataSlot(armed);
        addDataSlot(tomePage);
        addDataSlot(crystalCost);
        addDataSlot(blankCost);
        if (player.level() instanceof ServerLevel level) {
            crystalCost.set(recipeCost(level, CRYSTAL));
            blankCost.set(recipeCost(level, BLANK_TOME));
        }
    }

    // ---------------- Which tab ----------------

    public boolean cards() { return mode.get() == CARDS; }
    public boolean upgrades() { return mode.get() == UPGRADES; }
    public boolean salvaging() { return mode.get() == SALVAGE; }
    public boolean mastery() { return mode.get() == MASTERY; }
    public boolean usingTome() { return mastery() && tomePage.get() != 0; }
    public boolean making() { return mastery() && tomePage.get() == 0; }
    /** Changes with the tab and with the page of the Mastery tab. */
    public int page() { return mode.get() * 2 + tomePage.get(); }

    private boolean shows(int tab) {
        return tab == MASTERY ? usingTome() : mode.get() == tab;
    }

    private static boolean gearFits(int tab, ItemStack stack) {
        return switch (tab) {
            case CARDS -> !UpgradeCards.removable(stack).isEmpty();
            case UPGRADES -> UtilityUpgrades.supported(stack);
            case MASTERY -> ToolConfig.MASTERY_TOME_ENABLED.get() && ToolProgression.isLevelingTool(stack);
            default -> false;
        };
    }

    /** The server gives back what has no slot on the new page. Gear that fits there too stays in. */
    private void show(Player player, int tab, int page) {
        if (mode.get() == tab && tomePage.get() == page) return;
        mode.set(tab);
        tomePage.set(page);
        if (player instanceof ServerPlayer) {
            clearContainer(player, materials);
            clearContainer(player, tome);
            clearContainer(player, salvage);
            if (hasGear() && !(shows(tab) && gearFits(tab, gear()))) {
                clearContainer(player, gear);
                gearChanged();
            }
            disarm();
            if (making()) scan();
        }
        selected.set(NOTHING);
    }

    public boolean hasGear() {
        return !gear().isEmpty();
    }

    public ItemStack gear() {
        return gear.getItem(0);
    }

    // ---------------- Fragments and room ----------------

    public int cost() {
        return player.hasInfiniteMaterials() ? 0 : ToolConfig.CARD_REMOVAL_FRAGMENT_COST.get();
    }

    private ItemStack inInventory(int i) {
        return slots.get(FIRST_INVENTORY_SLOT + i).getItem();
    }

    public int fragments() {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            if (inInventory(i).is(ModItems.MASTERY_FRAGMENT.get())) count += inInventory(i).getCount();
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

    /** Where this item is in the inventory, or -1. */
    private int find(net.minecraft.world.item.Item item) {
        for (int i = 0; i < 36; i++) {
            if (inInventory(i).is(item)) return i;
        }
        return -1;
    }

    /** Is there room for one more item, after these fragments and one item from this place (or -1) are taken out? */
    private boolean roomAfter(ItemStack result, int fragments, int used) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inInventory(i);
            if (stack.isEmpty()) return true;
            int left = stack.getCount();
            if (i == used) left--;
            else if (fragments > 0 && stack.is(ModItems.MASTERY_FRAGMENT.get())) {
                int taken = Math.min(left, fragments);
                left -= taken;
                fragments -= taken;
            }
            if (left == 0 || left < stack.getMaxStackSize() && ItemStack.isSameItemSameComponents(stack, result)) return true;
        }
        return false;
    }

    /** Is there room for this many fragments? */
    public boolean roomFor(int count) {
        var result = StationRules.fragments(1);
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inInventory(i);
            if (stack.isEmpty()) count -= result.getMaxStackSize();
            else if (ItemStack.isSameItemSameComponents(stack, result)) count -= stack.getMaxStackSize() - stack.getCount();
            if (count <= 0) return true;
        }
        return false;
    }

    private void give(ItemStack stack) {
        player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }

    private void workSound() {
        access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_SMITHING_TABLE_USED, pos, 0));
    }

    // ---------------- Cards ----------------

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

    public boolean roomForCard() {
        UpgradeCards.Card card = selectedCard();
        return card != null && roomAfter(new ItemStack(card.card().get()), cost(), -1);
    }

    /** Other gear, or a card less on it: new buttons, and none is selected. */
    private void gearChanged() {
        List<UpgradeCards.Card> cards = UpgradeCards.removable(gear());
        cards = cards.subList(0, Math.min(cards.size(), MAX_BUTTONS));
        if (cards.equals(installed)) return;
        installed = cards;
        selected.set(NOTHING);
    }

    /** The selected card comes off the gear and goes to the inventory, and the player pays. */
    private boolean takeOff() {
        UpgradeCards.Card card = selectedCard();
        if (!cards() || card == null || !canPay() || !roomForCard()) return false;
        int cost = cost();
        if (cost > 0) pay(cost);
        card.takeOff().accept(gear());
        gear.setChanged(); // shows the cards that are left
        give(new ItemStack(card.card().get()));
        workSound();
        return true;
    }

    // ---------------- Upgrades ----------------

    public UtilityUpgrades.Upgrade requestedUpgrade() { return UtilityUpgrades.Upgrade.of(materials.getItem(0)); }

    public boolean canInstall() {
        var upgrade = requestedUpgrade();
        return upgrades() && upgrade != null && gear().getCount() == 1
                && upgrade.compatible(gear()) && upgrade.enabled() && !upgrade.installed(gear())
                && (!UtilityUpgrades.requiresTemplate() || materials.getItem(1).is(ModItems.UPGRADE_TEMPLATE.get()));
    }

    private boolean install() {
        if (!canInstall() || !UtilityUpgrades.install(gear(), requestedUpgrade())) return false;
        materials.removeItem(0, 1);
        if (UtilityUpgrades.requiresTemplate()) materials.removeItem(1, 1);
        gear.setChanged();
        workSound();
        return true;
    }

    // ---------------- Salvage ----------------

    public boolean confirming() { return salvaging() && armed.get() > 0; }

    /** The gear to salvage. Empty places are in the list too. */
    public List<ItemStack> salvageGear() {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < SALVAGE_SLOTS; i++) list.add(salvage.getItem(i));
        return list;
    }

    /** The fragments for everything in the slots. Pieces that give nothing don't count. */
    public int salvageYield() {
        int total = 0;
        if (salvaging()) {
            for (ItemStack stack : salvageGear()) total += StationRules.reward(stack).total();
        }
        return total;
    }

    /** Only the server decides this. The player's game gets the answer. */
    private void disarm() {
        pending = List.of();
        if (player instanceof ServerPlayer) armed.set(0);
    }

    private boolean askSalvage() {
        int count = salvageYield();
        if (count <= 0 || !roomFor(count)) { disarm(); return false; }
        pending = salvageGear().stream().map(ItemStack::copy).toList();
        armed.set(count);
        return true;
    }

    private boolean salvage() {
        int count = salvageYield();
        if (count <= 0 || armed.get() != count || !samePieces() || !roomFor(count)) { disarm(); return false; }
        for (int i = 0; i < SALVAGE_SLOTS; i++) {
            if (StationRules.reward(salvage.getItem(i)).total() > 0) salvage.setItem(i, ItemStack.EMPTY);
        }
        disarm();
        int maxStack = StationRules.fragments(1).getMaxStackSize();
        while (count > 0) {
            int amount = Math.min(count, maxStack);
            give(StationRules.fragments(amount));
            count -= amount;
        }
        workSound();
        return true;
    }

    private boolean samePieces() {
        if (pending.size() != SALVAGE_SLOTS) return false;
        for (int i = 0; i < SALVAGE_SLOTS; i++) {
            if (!ItemStack.matches(salvage.getItem(i), pending.get(i))) return false;
        }
        return true;
    }

    // ---------------- Mastery: make ----------------

    private void scan() {
        access.execute((level, pos) -> {
            nearby.set(StationRules.nearby(level, pos) ? 1 : 0);
            nextScan = level.getGameTime() + 40;
        });
    }

    @Override public void broadcastChanges() {
        if (making() && player instanceof ServerPlayer && player.level().getGameTime() >= nextScan) scan();
        super.broadcastChanges();
    }

    /** The grid of the crafting recipe of a crystal or a blank tome. */
    private static CraftingInput grid(int kind) {
        ItemStack fragment = StationRules.fragments(1);
        if (kind == CRYSTAL) return CraftingInput.of(2, 2, Collections.nCopies(4, fragment));
        List<ItemStack> items = new ArrayList<>(Collections.nCopies(9, fragment));
        items.set(4, new ItemStack(Items.BOOK));
        return CraftingInput.of(3, 3, items);
    }

    private static ItemStack craft(ServerLevel level, int kind) {
        var id = ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath("toolleveling",
                kind == CRYSTAL ? "mastery_crystal" : "blank_mastery_tome"));
        CraftingInput grid = grid(kind);
        return level.recipeAccess().byKey(id).map(holder -> holder.value() instanceof CraftingRecipe recipe && recipe.matches(grid, level)
                ? recipe.assemble(grid) : ItemStack.EMPTY).orElse(ItemStack.EMPTY);
    }

    /** A data pack can take a recipe away. Then the station doesn't make that item either. */
    private static int recipeCost(ServerLevel level, int kind) {
        return craft(level, kind).isEmpty() ? 0 : kind == CRYSTAL ? 4 : 8;
    }

    /** The fragments for a crystal, a blank tome or a tome. 0 = it can't be made here. */
    public int fragmentCost(int kind) {
        return switch (kind) {
            case CRYSTAL -> crystalCost.get();
            case BLANK_TOME -> blankCost.get();
            default -> ToolConfig.MASTERY_TOME_ENABLED.get() ? ToolConfig.TOME_FRAGMENT_COST.get() : 0;
        };
    }

    /** Only tomes can be turned off without a cost of 0. */
    private boolean available(int kind) {
        return kind == TOME ? ToolConfig.MASTERY_TOME_ENABLED.get() : fragmentCost(kind) > 0;
    }

    public boolean enoughFragments(int kind) { return player.hasInfiniteMaterials() || fragments() >= fragmentCost(kind); }
    public boolean enoughXp() { return player.hasInfiniteMaterials() || player.experienceLevel >= ToolConfig.MASTERY_TOME_XP_LEVELS.get(); }
    public boolean tablePresent() { return nearby.get() != 0; }
    public boolean hasBook() { return find(Items.BOOK) >= 0; }
    public boolean hasBlankTome() { return find(ModItems.BLANK_MASTERY_TOME.get()) >= 0; }

    /** What is missing to make this, as the last part of a text key, or "" if nothing is. */
    public String missing(int kind) {
        if (!available(kind)) return "off";
        if (kind == BLANK_TOME && !hasBook()) return "book";
        if (kind == TOME && !hasBlankTome()) return "blank";
        if (!enoughFragments(kind)) return "fragments";
        if (kind == TOME && !enoughXp()) return "levels";
        if (kind == TOME && !tablePresent()) return "table";
        int used = kind == CRYSTAL ? -1 : find(kind == TOME ? ModItems.BLANK_MASTERY_TOME.get() : Items.BOOK);
        return roomAfter(product(kind), player.hasInfiniteMaterials() ? 0 : fragmentCost(kind), used) ? "" : "room";
    }

    public static ItemStack product(int kind) {
        return new ItemStack(kind == CRYSTAL ? ModItems.MASTERY_CRYSTAL.get() : kind == BLANK_TOME ? ModItems.BLANK_MASTERY_TOME.get() : ModItems.MASTERY_TOME.get());
    }

    private boolean make(int kind) {
        if (!making() || !(player.level() instanceof ServerLevel level)) return false;
        if (kind == TOME) scan();
        if (!missing(kind).isEmpty()) return false;
        ItemStack result = kind == TOME ? product(TOME) : craft(level, kind);
        if (result.isEmpty()) return false;
        if (kind != CRYSTAL) slots.get(FIRST_INVENTORY_SLOT + find(kind == TOME ? ModItems.BLANK_MASTERY_TOME.get() : Items.BOOK)).remove(1);
        if (!player.hasInfiniteMaterials()) {
            pay(fragmentCost(kind));
            if (kind == TOME) player.giveExperienceLevels(-ToolConfig.MASTERY_TOME_XP_LEVELS.get());
        }
        give(result);
        if (kind == TOME) access.execute((world, pos) -> world.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1f, 1f));
        else workSound();
        return true;
    }

    // ---------------- Mastery: use a tome ----------------

    public boolean hasTome() { return tome.getItem(0).is(ModItems.MASTERY_TOME.get()); }

    public boolean canUseTome() {
        ItemStack stack = gear();
        return usingTome() && hasTome() && stack.getCount() == 1 && gearFits(MASTERY, stack)
                && ToolProgression.getLevel(stack) < ToolProgression.tierMaxLevel(stack.getItem());
    }

    /** The gear after one tome. The same as in a smithing table. */
    public static ItemStack withTome(ItemStack stack) {
        ItemStack result = stack.copy();
        ToolProgression.addLevels(result, MasteryTomeRecipe.levelsAt(ToolProgression.getLevel(result)));
        return result;
    }

    private boolean useTome() {
        if (!canUseTome()) return false;
        gear.setItem(0, withTome(gear()));
        tome.removeItem(0, 1);
        workSound();
        return true;
    }

    // ---------------- Clicks ----------------

    /** The player clicked a button. Tabs, pages and cards also change right away in the player's game. The rest is only for the server. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (player != this.player || !stillValid(player)) return false;
        switch (button) {
            case CARDS, UPGRADES, SALVAGE -> { show(player, button, 0); return true; }
            case MASTERY -> { show(player, MASTERY, tomePage.get()); return true; }
            case PAGE_MAKE, PAGE_TOME -> {
                if (!mastery()) return false;
                show(player, MASTERY, button == PAGE_TOME ? 1 : 0);
                return true;
            }
            default -> { }
        }
        if (button >= 0 && button < MAX_BUTTONS) {
            if (!cards() || button >= installed.size()) return false;
            selected.set(button);
            return true;
        }
        if (!(player instanceof ServerPlayer)) return false;
        return switch (button) {
            case TAKE_OFF -> takeOff();
            case INSTALL -> install();
            case ARM -> salvaging() && askSalvage();
            case CONFIRM -> salvaging() && salvage();
            case CANCEL -> { disarm(); yield true; }
            case MAKE + CRYSTAL, MAKE + BLANK_TOME, MAKE + TOME -> make(button - MAKE);
            case USE_TOME -> useTome();
            default -> {
                if (button < SETTINGS_START || button >= SETTINGS_START + UtilityUpgrades.ACTIONS
                        || !upgrades() || !UtilityUpgrades.change(gear(), button - SETTINGS_START)) yield false;
                gear.setChanged();
                yield true;
            }
        };
    }

    /** Shift-click: to the first slot of this tab that takes it, and from there back to the inventory. Everything else moves between the inventory and the hotbar. */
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
            moved = false;
            boolean belongsHere = false;
            for (int i = 0; i < FIRST_INVENTORY_SLOT && !moved; i++) {
                if (!slots.get(i).isActive() || !slots.get(i).mayPlace(stack)) continue;
                belongsHere = true;
                moved = moveItemStackTo(stack, i, i + 1, false);
            }
            // An item for this tab stays where it is when the slot is taken.
            if (!moved && !belongsHere) moved = slotIndex < hotbar ? moveItemStackTo(stack, hotbar, slots.size(), false)
                    : moveItemStackTo(stack, FIRST_INVENTORY_SLOT, hotbar, false);
        }
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, before);
        return before;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return target.isActive() && super.canTakeItemForPickAll(carried, target);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CARD_STATION.get());
    }

    /** The window closed: everything goes back to the player. */
    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> {
            clearContainer(player, gear);
            clearContainer(player, materials);
            clearContainer(player, tome);
            clearContainer(player, salvage);
        });
    }

    // ---------------- Slots ----------------

    /** A slot that is only there on some tabs. Nothing goes in or out on the other tabs. */
    private abstract class StationSlot extends Slot {
        StationSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override public boolean mayPickup(Player player) { return isActive(); }
        @Override public int getMaxStackSize() { return 1; }
    }

    private class GearSlot extends StationSlot {
        private final int tab;

        GearSlot(int tab, int x, int y) {
            super(gear, 0, x, y);
            this.tab = tab;
            setBackground(Identifier.withDefaultNamespace("container/slot/pickaxe"));
        }

        @Override public boolean isActive() { return shows(tab); }
        @Override public boolean mayPlace(ItemStack stack) { return isActive() && gearFits(tab, stack); }
    }

    private class MaterialSlot extends StationSlot {
        MaterialSlot(int index, int x) { super(materials, index, x, UPGRADE_Y); }
        @Override public boolean isActive() { return upgrades(); }
        @Override public boolean mayPlace(ItemStack stack) {
            return isActive() && (getContainerSlot() == 0 ? UtilityUpgrades.Upgrade.of(stack) != null : stack.is(ModItems.UPGRADE_TEMPLATE.get()));
        }
    }

    private class TomeSlot extends StationSlot {
        TomeSlot() { super(tome, 0, TOME_X, TOME_Y); }
        @Override public boolean isActive() { return usingTome(); }
        @Override public boolean mayPlace(ItemStack stack) { return isActive() && stack.is(ModItems.MASTERY_TOME.get()); }
        @Override public int getMaxStackSize() { return 64; }
    }

    private class SalvageSlot extends StationSlot {
        SalvageSlot(int index, int x, int y) { super(salvage, index, x, y); }
        @Override public boolean isActive() { return salvaging(); }
        @Override public boolean mayPlace(ItemStack stack) { return isActive() && ToolProgression.isLevelingTool(stack); }
    }

    /** The place of a slot among the salvage slots, or -1. */
    public static int salvageIndex(Slot slot) {
        int index = slot == null ? -1 : slot.index - FIRST_SALVAGE_SLOT;
        return index >= 0 && index < SALVAGE_SLOTS ? index : -1;
    }

    /** The slot with the gear on the Cards tab: it lies on a dark panel. */
    public static boolean isCardGearSlot(Slot slot) {
        return slot.index == 0;
    }
}
