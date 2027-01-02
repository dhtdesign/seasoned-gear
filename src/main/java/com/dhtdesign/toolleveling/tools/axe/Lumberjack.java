package com.dhtdesign.toolleveling.tools.axe;

import com.dhtdesign.toolleveling.tools.ExtraBlocks;
import com.dhtdesign.toolleveling.advancement.AdvancementEvents;
import com.dhtdesign.toolleveling.advancement.ModAdvancement;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Axe ability (unlocks at level 30): chopping one log of a natural tree fells the whole tree
 * and clears its leaves. Leaves drop saplings, sticks and apples at normal Minecraft chances, and Fortune on the axe helps.
 * Afterwards the Reforestation perk can replant the tree (see Reforestation).
 * Bigger trees take longer to chop: see extraTimePerLog in the config.
 */
public class Lumberjack {

    // All the numbers (max logs, leaf settings, slowdown) are in config/ToolConfig.java, section "lumberjack".

    /** The logs of a tree and the natural leaves touching them. */
    public record Tree(List<BlockPos> logs, Set<BlockPos> leaves) {}

    /** True for leaves that grew naturally. Leaves placed by a player are "persistent" and never decay. */
    public static boolean isNaturalLeaf(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT);
    }

    /** A log that grew naturally (not placed by a player). */
    public static boolean isNaturalLog(Level level, BlockPos pos, BlockState state) {
        return state.is(BlockTags.LOGS) && !PlacedLogs.isPlaced(level, pos);
    }

    /**
     * Finds the natural tree that the log at `origin` belongs to: natural logs connected to it, at or above it
     * (so we don't dig into roots or other trees below). Returns null if it doesn't look like a real tree.
     * `origin` itself is not in the list (it's the log being chopped).
     */
    public static Tree findTree(Level level, BlockPos origin) {
        List<BlockPos> logs = new ArrayList<>();
        Set<BlockPos> leaves = new HashSet<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && logs.size() < ToolConfig.MAX_LOGS.get()) {
            BlockPos current = queue.poll();
            for (BlockPos next : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                BlockPos pos = next.immutable();
                if (pos.getY() < origin.getY() || !visited.add(pos)) continue;
                BlockState state = level.getBlockState(pos);
                if (isNaturalLog(level, pos, state)) {
                    if (logs.size() < ToolConfig.MAX_LOGS.get()) {
                        logs.add(pos);
                        queue.add(pos);
                    }
                } else if (isNaturalLeaf(state)) {
                    leaves.add(pos);
                }
            }
        }
        // Only a real tree if it has natural leaves. Stops Lumberjack working on log buildings.
        return leaves.size() >= ToolConfig.MIN_NATURAL_LEAVES.get() ? new Tree(logs, leaves) : null;
    }

    // ---------------- Slower chopping for bigger trees ----------------

    /** Remembers the last tree size per player for a moment, so we don't scan the tree every tick. */
    private record CachedSize(BlockPos pos, long time, int logs) {}
    /** One map for each side, because in singleplayer the client and the server use this at the same time. */
    private static final Map<Player, CachedSize> CLIENT_SIZES = new WeakHashMap<>();
    private static final Map<Player, CachedSize> SERVER_SIZES = new WeakHashMap<>();

    /**
     * How many times slower chopping this log is (1.0 = normal). Runs on both client and server
     * (both must agree, or the block "un-breaks"), which is why placed logs are synced to the client.
     */
    public static float slowdown(Player player, Level level, BlockPos pos, BlockState state) {
        if (!isNaturalLog(level, pos, state)) return 1.0f;

        long now = level.getGameTime();
        Map<Player, CachedSize> sizes = level.isClientSide() ? CLIENT_SIZES : SERVER_SIZES;
        CachedSize cached = sizes.get(player);
        int logs;
        if (cached != null && cached.pos().equals(pos) && now - cached.time() < 20) {
            logs = cached.logs();
        } else {
            Tree tree = findTree(level, pos);
            logs = tree == null ? 0 : tree.logs().size(); // extra logs, not counting this one
            sizes.put(player, new CachedSize(pos.immutable(), now, logs));
        }
        return 1.0f + logs * ToolConfig.EXTRA_TIME_PER_LOG.get().floatValue();
    }

    // ---------------- Felling ----------------

    /** Called after the player chopped the log at `origin` with an axe that has Lumberjack switched on. */
    public static void fellTree(ServerPlayer player, ServerLevel level, BlockPos origin) {
        Tree tree = findTree(level, origin);
        if (tree == null) return;

        ItemStack axe = player.getMainHandItem().copy(); // as it was before chopping: the real one can break halfway
        Reforestation replanting = Reforestation.start(player, level, origin, tree, axe);
        try {
            chopLogs(player, tree);
            clearLeaves(player, level, tree, withoutSilkTouch(axe));
        } finally {
            Reforestation.stop();
        }
        if (replanting != null) replanting.finish(tree, axe);
    }

    private static void chopLogs(ServerPlayer player, Tree tree) {
        // Chop every log as if the player broke it: drops, XP, durability. Stops if the axe breaks.
        int[] chopped = {1}; // with the log the player chopped
        ToolEvents.runChained(() -> {
            for (BlockPos pos : tree.logs()) {
                ItemStack held = player.getMainHandItem();
                if (!ToolProgression.lumberjackActive(held) || ToolProgression.isBroken(held)) break;
                if (ExtraBlocks.mayChange(player, pos) && player.gameMode.destroyBlock(pos)) chopped[0]++;
            }
        });
        if (chopped[0] >= AdvancementEvents.TIMBER_LOGS) ModAdvancement.TIMBER.award(player);
    }

    /** Silk Touch would drop leaf blocks instead of saplings, sticks and apples. */
    private static ItemStack withoutSilkTouch(ItemStack axe) {
        ItemStack tool = axe.copy();
        EnchantmentHelper.updateEnchantments(tool, enchantments -> enchantments.removeIf(enchantment -> enchantment.is(Enchantments.SILK_TOUCH)));
        return tool;
    }

    private static void clearLeaves(ServerPlayer player, ServerLevel level, Tree tree, ItemStack tool) {
        // Spread out from the leaves touching the logs, through connected natural leaves
        // (at most leafSpread steps away, so it doesn't run through a whole forest canopy).
        ArrayDeque<BlockPos> leafQueue = new ArrayDeque<>(tree.leaves());
        Map<BlockPos, Integer> leafSteps = new HashMap<>();
        for (BlockPos leaf : tree.leaves()) leafSteps.put(leaf, 0);
        int removed = 0;
        while (!leafQueue.isEmpty() && removed < ToolConfig.MAX_LEAVES.get()) {
            BlockPos pos = leafQueue.poll();
            int steps = leafSteps.get(pos);
            BlockState leaf = level.getBlockState(pos);
            if (!isNaturalLeaf(leaf) || hasLogNearby(level, pos)) continue;
            if (!ExtraBlocks.mayBreak(player, pos)) continue; // spawn protection or someone's claim

            // Drops from the leaves' normal loot table (saplings, sticks, apples), as if broken with this axe. So Fortune counts,
            // and Seed Collector and the Void Filter and Magnet cards see the drops. It costs no durability.
            Block.dropResources(leaf, level, pos, null, player, tool);
            level.destroyBlock(pos, false, player);
            removed++;

            for (BlockPos next : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                BlockPos n = next.immutable();
                if (steps < ToolConfig.LEAF_SPREAD.get() && !leafSteps.containsKey(n) && isNaturalLeaf(level.getBlockState(n))) {
                    leafSteps.put(n, steps + 1);
                    leafQueue.add(n);
                }
            }
        }
    }

    /** Is any log still standing close to this leaf? Then it belongs to another tree: leave it alone. */
    private static boolean hasLogNearby(ServerLevel level, BlockPos leaf) {
        int r = ToolConfig.LEAF_LOG_RADIUS.get();
        for (BlockPos pos : BlockPos.betweenClosed(leaf.offset(-r, -r, -r), leaf.offset(r, r, r))) {
            if (level.getBlockState(pos).is(BlockTags.LOGS)) return true;
        }
        return false;
    }
}
