package com.dhtdesign.toolleveling.tools.axe;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * What three of the axe perks do (see AxePerk for their levels and chances):
 * - Timber Saver: a natural log sometimes costs no durability. Every log is rolled separately, also the ones Lumberjack chops.
 * - Timber Master: a natural log sometimes drops one more log. It gives no extra XP and costs no extra durability.
 * - Seed Collector: when natural leaves drop a sapling, sometimes a second one comes with it.
 * ToolEvents calls the first two, because they must happen before Lumberjack goes on with the rest of the tree.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class Forestry {

    // ---------------- Timber Saver ----------------

    /** The log that is being chopped for free right now: the axe, and its damage before Minecraft charges the durability. */
    private record FreeLog(BlockPos pos, ItemStack axe, int damageBefore) {}
    private static FreeLog freeLog;

    /** Just before a block breaks. Returns true if it's a natural log that will cost no durability. */
    public static boolean rollTimberSaver(ServerPlayer player, BlockPos pos, BlockState state, ItemStack axe) {
        freeLog = null;
        double chance = AxePerk.TIMBER_SAVER.chanceFor(axe);
        if (chance <= 0 || !axe.isDamageableItem() || !Lumberjack.isNaturalLog(player.level(), pos, state)) return false;
        if (player.getRandom().nextDouble() >= chance) return false;
        freeLog = new FreeLog(pos.immutable(), axe, axe.getDamageValue());
        return true;
    }

    /** The log is gone and the axe has paid for it (unless Unbreaking saved it): give that durability back if this one was free. */
    static void giveBackDurability(BlockPos pos) {
        FreeLog free = freeLog;
        freeLog = null;
        if (free == null || !free.pos().equals(pos) || free.axe().isEmpty()) return;
        if (free.axe().getDamageValue() > free.damageBefore()) free.axe().setDamageValue(free.damageBefore());
    }

    // ---------------- Timber Master ----------------

    /** Called for every natural log chopped with an axe, before it drops. */
    public static void onNaturalLog(ServerPlayer player, BlockDropsEvent event) {
        giveBackDurability(event.getPos());
        if (player.getRandom().nextDouble() >= AxePerk.TIMBER_MASTER.chanceFor(event.getTool())) return;
        for (ItemEntity drop : event.getDrops()) {
            // Only if the log really drops as itself: then one more of the same.
            if (drop.getItem().is(event.getState().getBlock().asItem())) {
                drop.getItem().grow(1);
                return;
            }
        }
    }

    // ---------------- Seed Collector ----------------

    /** Leaves cleared by Lumberjack, and leaves you break yourself with the axe. Not the ones a player placed. */
    @SubscribeEvent
    public static void onLeafDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player) || !Lumberjack.isNaturalLeaf(event.getState())) return;
        double chance = AxePerk.SEED_COLLECTOR.chanceFor(event.getTool());
        if (chance <= 0) return;
        for (ItemEntity drop : event.getDrops()) {
            if (!drop.getItem().is(ItemTags.SAPLINGS)) continue;
            if (player.getRandom().nextDouble() < chance) drop.getItem().grow(1);
            return; // one roll per leaf block
        }
    }
}
