package com.dhtdesign.toolleveling.fletching;

import com.dhtdesign.toolleveling.registry.ModMenus;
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

@EventBusSubscriber(modid = "toolleveling")
public final class FletchingMenu extends AbstractContainerMenu {
    public static final int BODY_X = 28;
    private static final int OUTPUT = 3;
    private static final int INVENTORY = 4;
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
        for (int i = 0; i < 3; i++) {
            addSlot(new Slot(inputs, i, BODY_X + 11 + i * 39, 37) {
                @Override public boolean isActive() { return getContainerSlot() != 2 || !modify(); }
                @Override public boolean mayPlace(ItemStack stack) {
                    return isActive() && (!modify() || getContainerSlot() != 0 || FletchingRecipes.ammo(stack));
                }
            });
        }
        addSlot(new Slot(output, 0, BODY_X + 147, 37) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public boolean mayPickup(Player player) {
                return player.level().isClientSide() || ready(player);
            }
            @Override public void onTake(Player player, ItemStack taken) {
                if (!player.level().isClientSide()) consume();
            }
        });
        addStandardInventorySlots(inventory, BODY_X + 8, 83);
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

    @Override public boolean clickMenuButton(Player player, int action) {
        if (!stillValid(player) || player.level().isClientSide()) return false;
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

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.isActive() || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index == OUTPUT) {
            if (!ready(player) || !fits(stack)) return ItemStack.EMPTY;
            if (!moveItemStackTo(stack, INVENTORY, slots.size(), true)) return ItemStack.EMPTY;
            slot.onTake(player, original);
        } else {
            if (index < INVENTORY) {
                if (!moveItemStackTo(stack, INVENTORY, slots.size(), true)) return ItemStack.EMPTY;
            } else {
                if (!(player.level() instanceof ServerLevel level)) return ItemStack.EMPTY;
                int target = FletchingTransfer.destination(level, inputs, modify(), stack);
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

    @Override public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) { return slot.container != output; }
    @Override public boolean stillValid(Player player) {
        return FletchingRecipes.enabled() && !player.isSpectator() && valid.test(this, player);
    }
    @Override public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide()) clearContainer(player, inputs);
    }
}
