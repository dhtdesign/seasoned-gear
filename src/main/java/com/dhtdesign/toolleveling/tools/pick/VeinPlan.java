package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.config.ToolConfig;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The blocks Vein Miner will mine, for one targeted block. Both the mining itself and the outline use this, so they agree.
 * It never looks at chunks that aren't loaded.
 *
 * origin      = the targeted block
 * mode        = ore vein, shapeless or tunnel (NONE: nothing extra)
 * block       = the kind of the targeted block
 * maxHardness = tunnels: harder blocks stay
 * diagonal    = a tunnel of which the blocks only touch with their edges (Mining and Escape Tunnel)
 * blocks      = everything that will be mined, in the order of mining, with the origin first. Every block touches an earlier one,
 *               so nothing is mined through a wall or on the other side of a cave
 */
public record VeinPlan(BlockPos origin, VeinMiner.Mode mode, Block block, float maxHardness, boolean diagonal, List<BlockPos> blocks) {

    /** `face` = the side of the block the player hit. The mining goes the other way. */
    public static VeinPlan make(Player player, Level level, BlockPos target, BlockState state, Direction face) {
        BlockPos origin = target.immutable();
        ItemStack tool = player.getMainHandItem();
        VeinMiner.Mode mode = VeinMiner.mode(tool, state);
        // The same limit as 3x3 Mining, so you don't dig out obsidian with stone.
        float maxHardness = Math.max(state.getDestroySpeed(level, origin), 0.5f) * ToolConfig.VEIN_MINER_MAX_HARDNESS_RATIO.get().floatValue();
        boolean diagonal = mode == VeinMiner.Mode.TUNNEL && VeinShape.of(tool).isDiagonal();
        VeinPlan plan = new VeinPlan(origin, mode, state.getBlock(), maxHardness, diagonal, new ArrayList<>(List.of(origin)));
        int limit = VeinMiner.limit(player, tool);
        switch (mode) {
            case ORE -> plan.addVein(player, tool, level, limit);
            case SHAPELESS -> plan.addShapeless(player, tool, level, face.getOpposite(), limit);
            case TUNNEL -> plan.addTunnel(player, tool, level, face.getOpposite(), limit);
            case NONE -> { }
        }
        return plan;
    }

    /** Would this block be mined? */
    boolean mines(Player player, ItemStack tool, Level level, BlockPos pos, BlockState state) {
        boolean wanted = mode == VeinMiner.Mode.TUNNEL ? state.getDestroySpeed(level, pos) <= maxHardness : state.is(block);
        return wanted && VeinMiner.canMine(player, tool, level, pos, state);
    }

    /** Is this position next to one of these? Ores and diagonal tunnels may also touch with an edge or corner, others only with a side. */
    boolean touches(Set<BlockPos> others, BlockPos pos) {
        for (BlockPos near : neighbors(pos)) {
            if (others.contains(near)) return true;
        }
        return false;
    }

    private List<BlockPos> neighbors(BlockPos pos) {
        List<BlockPos> near = new ArrayList<>();
        if (mode == VeinMiner.Mode.ORE || diagonal) {
            for (BlockPos next : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (!next.equals(pos)) near.add(next.immutable());
            }
        } else {
            for (Direction side : Direction.values()) near.add(pos.relative(side));
        }
        return near;
    }

    /** Connected ores of the same kind in every direction, closest first. */
    private void addVein(Player player, ItemStack tool, Level level, int limit) {
        Set<BlockPos> seen = new HashSet<>(Set.of(origin));
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(List.of(origin));
        while (!queue.isEmpty()) {
            for (BlockPos pos : neighbors(queue.poll())) {
                if (blocks.size() >= limit) return;
                if (!seen.add(pos) || !level.isLoaded(pos) || !mines(player, tool, level, pos, level.getBlockState(pos))) continue;
                blocks.add(pos);
                queue.add(pos);
            }
        }
    }

    /** Connected blocks of the same kind, the closest to the targeted one first. Never behind the side the player hit. */
    private void addShapeless(Player player, ItemStack tool, Level level, Direction digging, int limit) {
        record Found(BlockPos pos, double distance, int number) {}
        Set<BlockPos> seen = new HashSet<>(Set.of(origin));
        PriorityQueue<Found> queue = new PriorityQueue<>(Comparator.comparingDouble(Found::distance).thenComparingInt(Found::number));
        BlockPos current = origin;
        while (blocks.size() < limit) {
            for (BlockPos pos : neighbors(current)) {
                if (depth(pos, digging) < 0 || !seen.add(pos) || !level.isLoaded(pos)) continue;
                if (mines(player, tool, level, pos, level.getBlockState(pos))) queue.add(new Found(pos, pos.distSqr(origin), seen.size()));
            }
            Found closest = queue.poll();
            if (closest == null) return;
            current = closest.pos();
            blocks.add(current);
        }
    }

    /** How many blocks further than the targeted one, in the direction of mining. */
    private int depth(BlockPos pos, Direction digging) {
        BlockPos step = pos.subtract(origin);
        return step.getX() * digging.getStepX() + step.getY() * digging.getStepY() + step.getZ() * digging.getStepZ();
    }

    /** Slice by slice, away from the targeted block (see VeinShape.slice). Stops before a slice that would go over the limit, so the end of the tunnel is never uneven. */
    private void addTunnel(Player player, ItemStack tool, Level level, Direction digging, int limit) {
        VeinShape shape = VeinShape.of(tool);
        Set<BlockPos> connected = new HashSet<>(Set.of(origin));
        // Air doesn't count as a block, so a tunnel along the edge of a cave can be longer.
        int maxDepth = ToolConfig.VEIN_MINER_MAX_BLOCKS.get();
        for (int depth = 0; depth < maxDepth; depth++) {
            List<BlockPos> waiting = new ArrayList<>();
            for (BlockPos step : shape.slice(depth, digging, player.getDirection())) {
                BlockPos pos = origin.offset(step);
                if (!pos.equals(origin)) waiting.add(pos);
            }
            // Again and again, because one block can connect the one next to it.
            List<BlockPos> mined = new ArrayList<>();
            boolean foundMore = true;
            while (foundMore) {
                foundMore = false;
                for (BlockPos pos : List.copyOf(waiting)) {
                    if (!touches(connected, pos) || !level.isLoaded(pos)
                            || !mines(player, tool, level, pos, level.getBlockState(pos))) continue;
                    waiting.remove(pos);
                    mined.add(pos);
                    connected.add(pos);
                    foundMore = true;
                }
            }
            // Nothing connected here (air, or a wall that stays): the end.
            if (blocks.size() + mined.size() > limit || (mined.isEmpty() && depth > 0)) return;
            blocks.addAll(mined);
        }
    }
}
