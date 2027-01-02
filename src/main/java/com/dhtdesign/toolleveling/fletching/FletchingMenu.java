package com.dhtdesign.toolleveling.fletching;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

@EventBusSubscriber(modid = ToolLeveling.MODID)
public final class FletchingMenu extends AbstractContainerMenu {
    public static final int BODY_X = 28;
    // Each tab has its own places for the slots, but they are the same items.
    public static final int CRAFT_SLOTS = 0, CRAFT_OUTPUT = 3;
    public static final int MODIFY_SLOTS = 4, MODIFY_OUTPUT = 6;
    private static final int INVENTORY = 7;
    public static final int INVENTORY_Y = 112;
    /** Buttons: 0 and 1 = the tabs, 2 and up = the modifiers, and the Send to quiver switch. */
    public static final int QUIVER_OFF = 50, QUIVER_ON = 51;
    /** The player's choice for the Send to quiver switch, on both sides. */
    private boolean toQuiver;
    private final DataSlot mode = DataSlot.standalone();
    private final SimpleContainer inputs = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            FletchingMenu.this.refresh();
        }
    };
    private final ResultContainer output = new ResultContainer();
    private final Inventory inventory;
    private final BiPredicate<AbstractContainerMenu, Player> valid;
    private FletchingRecipes.Batch batch;
    private boolean updating;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void interact(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.BLOCK) return;
        Player player = event.getPlayer();
        if (player == null) return;
        var level = player.level();
        var pos = event.getUseOnContext().getClickedPos();
        if (!FletchingRecipes.enabled()
                || player.isSpectator() || player.isSecondaryUseActive()
                || !level.getBlockState(pos).is(Blocks.FLETCHING_TABLE) || !level.mayInteract(player, pos)) return;
        if (player instanceof ServerPlayer server) {
            var access = ContainerLevelAccess.create(level, pos);
            server.openMenu(new SimpleMenuProvider((id, inv, who) -> new FletchingMenu(id, inv,
                    (menu, user) -> stillValid(access, user, Blocks.FLETCHING_TABLE)),
                    Component.translatable("block.minecraft.fletching_table")));
        }
        event.cancelWithResult(net.minecraft.world.InteractionResult.SUCCESS);
    }

    public FletchingMenu(int id, Inventory inventory) {
        this(id, inventory, (menu, player) -> true);
    }

    public FletchingMenu(int id, Inventory inventory, BiPredicate<AbstractContainerMenu, Player> valid) {
        super(ModMenus.FLETCHING, id);
        this.inventory = inventory;
        this.valid = valid;
        addDataSlot(mode);
        for (int i = 0; i < 3; i++) addSlot(new InputSlot(false, i, BODY_X + 11 + i * 39, 39));
        addSlot(new OutputSlot(false, BODY_X + 143, 39));
        for (int i = 0; i < 2; i++) addSlot(new InputSlot(true, i, BODY_X + 9 + i * 30, 25));
        addSlot(new OutputSlot(true, BODY_X + 91, 25));
        addStandardInventorySlots(inventory, BODY_X + 8, INVENTORY_Y);
    }

    private class InputSlot extends Slot {
        private final boolean forModify;

        InputSlot(boolean forModify, int index, int x, int y) {
            super(inputs, index, x, y);
            this.forModify = forModify;
        }

        @Override public boolean isActive() { return modify() == forModify; }
        @Override public boolean mayPickup(Player player) { return isActive(); }
        @Override public boolean mayPlace(ItemStack stack) {
            if (!isActive()) return false;
            return forModify ? getContainerSlot() != 0 || FletchingRecipes.ammo(stack) : fitsCraft(getContainerSlot(), stack);
        }
    }

    /** The player's game only knows the mod's own examples. For recipes of other mods it waits for the server. */
    private boolean fitsCraft(int slot, ItemStack stack) {
        return inventory.player.level() instanceof ServerLevel level ? FletchingTransfer.accepts(level, slot, stack)
                : FletchingOptions.craftPart(slot, stack);
    }

    private class OutputSlot extends Slot {
        private final boolean forModify;

        OutputSlot(boolean forModify, int x, int y) {
            super(output, 0, x, y);
            this.forModify = forModify;
        }

        @Override public boolean isActive() { return modify() == forModify; }
        @Override public boolean mayPlace(ItemStack stack) { return false; }
        @Override public boolean mayPickup(Player player) {
            return isActive() && (player.level().isClientSide() || ready(player));
        }
        @Override public void onTake(Player player, ItemStack taken) {
            if (!player.level().isClientSide()) consume();
        }
    }

    public boolean modify() { return mode.get() == 1; }

    private FletchingRecipes.Batch resolve(ServerLevel level) {
        return FletchingRecipes.find(level, modify(), inputs.getItem(0), inputs.getItem(1), inputs.getItem(2));
    }

    private void refresh() {
        if (updating || !(inventory.player.level() instanceof ServerLevel level)) return;
        batch = resolve(level);
        output.setItem(0, batch == null ? ItemStack.EMPTY : batch.result().copy());
    }

    private boolean ready(Player player) {
        if (!stillValid(player) || !(player.level() instanceof ServerLevel level) || batch == null) return false;
        var current = resolve(level);
        if (current == null || !ItemStack.matches(current.result(), output.getItem(0))) {
            refresh();
            return false;
        }
        batch = current;
        return true;
    }

    private void consume() {
        updating = true;
        try {
            inputs.removeItem(0, batch.first());
            inputs.removeItem(1, batch.second());
            if (batch.third() > 0) inputs.removeItem(2, batch.third());
            for (ItemStack rest : batch.returns()) {
                if (!rest.isEmpty()) inventory.placeItemBackInInventory(rest, Prediction.SERVER_ONLY);
            }
        } finally {
            updating = false;
            refresh();
        }
    }

    /** Crafts one batch straight into the player's quivers. Only if all of it fits. */
    private boolean craftIntoQuiver(Player player) {
        if (!toQuiver || modify() || !ready(player)) return false;
        ItemStack result = output.getItem(0).copy();
        if (!QuiverItem.isArrow(result)) return false;
        ItemStack left = result.copy();
        for (ItemStack quiver : QuiverEvents.findQuivers(player)) {
            if (!left.isEmpty()) QuiverItem.insert(quiver.copy(), left);
        }
        if (!left.isEmpty()) return false;
        QuiverEvents.store(player, result);
        consume();
        player.getInventory().setChanged();
        return true;
    }

    /** With the switch on, a normal click on the result also goes into the quiver. The player's game doesn't know if it fits, so it waits for the server. */
    @Override public void clicked(int slot, int button, ContainerInput input, Player player) {
        if (slot == CRAFT_OUTPUT && input == ContainerInput.PICKUP && getCarried().isEmpty() && !modify()) {
            if (player.level().isClientSide() ? toQuiver && !QuiverEvents.findQuivers(player).isEmpty() : craftIntoQuiver(player)) return;
        }
        super.clicked(slot, button, input, player);
    }

    /** The player's game remembers the switch and tells the server when the window opens. */
    public void setToQuiver(boolean on) { toQuiver = on; }

    @Override public boolean clickMenuButton(Player player, int action) {
        if (!stillValid(player) || player.level().isClientSide()) return false;
        if (action == QUIVER_OFF || action == QUIVER_ON) {
            toQuiver = action == QUIVER_ON;
            return true;
        }
        if (action == 0 || action == 1) {
            if (mode.get() != action) {
                clearContainer(player, inputs);
                mode.set(action);
                refresh();
            }
            return true;
        }
        if (!modify()) return false;
        int index = action - 2;
        var options = FletchingOptions.forAmmo(inputs.getItem(0));
        if (index < 0 || index >= options.size()) return false;
        int source = options.get(index).source(inventory);
        if (source < 0) return false;
        // The selected stack frees exactly one inventory slot, even in a full inventory.
        ItemStack replacement = inventory.getItem(source);
        inventory.setItem(source, inputs.getItem(1));
        inventory.setChanged();
        inputs.setItem(1, replacement);
        return true;
    }

    /** Everything the "+" button of JEI and EMI can use: the slots and the inventory. */
    public List<ItemStack> fillSources() {
        List<ItemStack> sources = new ArrayList<>(inputs.getItems());
        sources.addAll(inventory.getNonEquipmentItems());
        return sources;
    }

    /** What the "+" button of JEI and EMI would do now. Nothing moves, so the player's game can ask this too. */
    public FletchingFill.Plan planFill(FletchingEntry entry, boolean max) {
        return FletchingFill.plan(entry, inputs.getItems(), inventory.getNonEquipmentItems(), max);
    }

    /**
     * The "+" button: puts the ingredients of this recipe in the slots, on the right tab, and everything else that was
     * there in the inventory. All of it or nothing. Only on the server, which has made the entry itself.
     */
    public boolean fill(Player player, FletchingEntry entry, boolean max) {
        if (!(player.level() instanceof ServerLevel level) || !stillValid(player)) return false;
        var plan = planFill(entry, max);
        if (!plan.possible()) return false;
        var made = FletchingRecipes.find(level, entry.modify(), plan.inputs().get(0), plan.inputs().get(1), plan.inputs().get(2));
        if (made == null || !ItemStack.isSameItemSameComponents(made.result(), entry.result())) return false;
        updating = true;
        try {
            for (int i = 0; i < plan.inputs().size(); i++) inputs.setItem(i, plan.inputs().get(i));
            for (int i = 0; i < plan.inventory().size(); i++) inventory.setItem(i, plan.inventory().get(i));
        } finally {
            updating = false;
        }
        mode.set(entry.modify() ? 1 : 0);
        inventory.setChanged();
        refresh();
        broadcastChanges();
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.isActive() || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == CRAFT_OUTPUT || index == MODIFY_OUTPUT) {
            if (index == CRAFT_OUTPUT && craftIntoQuiver(player)) return original;
            if (!ready(player) || !fits(stack)) return ItemStack.EMPTY;
            if (!moveItemStackTo(stack, INVENTORY, slots.size(), true)) return ItemStack.EMPTY;
            slot.onTake(player, original);
        } else {
            if (index < INVENTORY) {
                if (!moveItemStackTo(stack, INVENTORY, slots.size(), true)) return ItemStack.EMPTY;
            } else {
                if (!(player.level() instanceof ServerLevel level)) return ItemStack.EMPTY;
                int target = FletchingTransfer.destination(level, inputs, modify(), stack);
                if (target >= 0 && modify()) target += MODIFY_SLOTS;
                if (target < 0 || !moveItemStackTo(stack, target, target + 1, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return original;
    }

    private boolean fits(ItemStack stack) {
        int needed = stack.getCount();
        for (int i = INVENTORY; i < slots.size(); i++) {
            ItemStack other = slots.get(i).getItem();
            if (other.isEmpty()) return true;
            if (ItemStack.isSameItemSameComponents(other, stack)) needed -= stack.getMaxStackSize() - other.getCount();
        }
        return needed <= 0;
    }

    @Override public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) { return slot.isActive() && slot.container != output; }
    @Override public boolean stillValid(Player player) {
        return FletchingRecipes.enabled() && !player.isSpectator() && valid.test(this, player);
    }
    @Override public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, inputs);
    }
}
