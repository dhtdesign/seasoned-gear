package com.dhtdesign.toolleveling.enchanting;

import com.dhtdesign.toolleveling.config.ToolConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * Minecraft's enchanting window, with one difference: the lapis slot shows
 * the lapis stored in the table (StoredLapis), and closing the window leaves it there.
 *
 * The stored lapis is the real one and the slot is a copy of it: "load" copies table to slot, "save" copies slot to table.
 * We load before anything happens and save after every change. So two players at one table share the same lapis, and it
 * can't be lost or doubled when the table breaks or the game stops while the window is open.
 */
class LapisEnchantmentMenu extends EnchantmentMenu {

    private static final int LAPIS_SLOT = 1;

    private final ServerLevel level;
    private final BlockPos pos;
    /** True while we change the slot ourselves: that change must not be saved. */
    private boolean loading;

    LapisEnchantmentMenu(int id, Inventory inventory, ServerLevel level, BlockPos pos) {
        super(id, inventory, ContainerLevelAccess.create(level, pos));
        this.level = level;
        this.pos = pos;
        load();
    }

    private Slot lapisSlot() {
        return slots.get(LAPIS_SLOT);
    }

    private boolean tableExists() {
        return level.isLoaded(pos) && level.getBlockState(pos).is(Blocks.ENCHANTING_TABLE);
    }

    /** Table to slot. If the table is gone the slot becomes empty: its lapis was already dropped. */
    private void load() {
        if (loading) return;
        ItemStack stored = tableExists() ? StoredLapis.get(level, pos) : ItemStack.EMPTY;
        if (!ItemStack.matches(stored, lapisSlot().getItem())) show(stored.copy());
    }

    private void show(ItemStack lapis) {
        loading = true;
        try {
            lapisSlot().set(lapis);
        } finally {
            loading = false;
        }
    }

    /** Slot to table. */
    private void save() {
        if (loading || !tableExists()) return;
        ItemStack lapis = lapisSlot().getItem();
        if (!ItemStack.matches(lapis, StoredLapis.get(level, pos))) StoredLapis.set(level, pos, lapis);
    }

    /** Minecraft calls this after every change to the two slots. */
    @Override
    public void slotsChanged(Container container) {
        if (loading) return; // only the lapis changed, and that doesn't affect the offered enchantments
        if (container == lapisSlot().container) save();
        super.slotsChanged(container);
    }

    /** Every tick: also shows what another player at this table did. */
    @Override
    public void broadcastChanges() {
        load();
        super.broadcastChanges();
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        load();
        super.clicked(slot, button, input, player);
        save();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        load();
        boolean enchanted = super.clickMenuButton(player, button);
        save();
        return enchanted;
    }

    /** The window closes. Minecraft gives back what is in the slots, so the lapis has to be out of its slot by then. */
    @Override
    public void removed(Player player) {
        load();
        if (ToolConfig.ENCHANTING_TABLE_KEEPS_LAPIS.get()) {
            show(ItemStack.EMPTY); // stays in the table
        } else if (tableExists()) {
            StoredLapis.set(level, pos, ItemStack.EMPTY); // turned off: the player gets it, so the table no longer has it
        }
        super.removed(player);
    }
}
