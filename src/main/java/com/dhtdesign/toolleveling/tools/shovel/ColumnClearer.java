package com.dhtdesign.toolleveling.tools.shovel;

import com.dhtdesign.toolleveling.tools.ExtraBlocks;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shovel ability (unlocks at level 30): breaking the bottom block of natural sand or gravel breaks the whole
 * column above it at once, before any of it can fall. Every block gives its normal drops, XP and wear.
 * Sand, red sand and gravel only, and only blocks that no player placed (see PlacedSoil). The column stops at
 * anything else, also at suspicious sand and gravel.
 * Taller columns take longer to dig: see columnClearerTimePerBlock in the config.
 */
public class ColumnClearer {

    private static boolean isColumnBlock(BlockState state) {
        return state.is(Blocks.SAND) || state.is(Blocks.RED_SAND) || state.is(Blocks.GRAVEL);
    }

    /**
     * The natural sand and gravel standing on the block at `bottom`, from low to high (without `bottom` itself).
     * `bottomState` is what that block is, or was if it was just broken. Empty if there is nothing to clear.
     */
    public static List<BlockPos> columnAbove(Level level, BlockPos bottom, BlockState bottomState) {
        List<BlockPos> column = new ArrayList<>();
        if (!isColumnBlock(bottomState) || PlacedSoil.isPlaced(level, bottom)) return column;
        if (ToolConfig.COLUMN_CLEARER_BOTTOM_ONLY.get() && isColumnBlock(level.getBlockState(bottom.below()))) return column;

        BlockPos pos = bottom.above();
        while (column.size() < ToolConfig.COLUMN_CLEARER_MAX_BLOCKS.get()
                && isColumnBlock(level.getBlockState(pos)) && !PlacedSoil.isPlaced(level, pos)) {
            column.add(pos);
            pos = pos.above();
        }
        return column;
    }

    /**
     * How many times longer digging this block takes (1.0 = normal), because of the column that comes down with it.
     * Runs on both client and server (both must agree, or the block "un-breaks").
     */
    public static float slowdown(Level level, BlockPos pos, BlockState state) {
        return 1.0f + columnAbove(level, pos, state).size() * ToolConfig.COLUMN_CLEARER_TIME_PER_BLOCK.get().floatValue();
    }

    /** Called after the player dug the block at `origin` with a shovel that has Column Clearer switched on. */
    public static void clearColumn(ServerPlayer player, ServerLevel level, BlockPos origin, BlockState originState) {
        List<BlockPos> column = columnAbove(level, origin, originState);
        if (!column.isEmpty()) ToolEvents.runChained(() -> breakAll(player, column));
    }

    /** Breaks the blocks as if dug by hand: drops, XP, durability. Stops if the shovel changed or broke. */
    public static void breakAll(ServerPlayer player, List<BlockPos> column) {
        for (BlockPos pos : column) {
            ItemStack held = player.getMainHandItem();
            if (!ToolProgression.columnClearerActive(held) || ToolProgression.isBroken(held)) break;
            if (!ExtraBlocks.mayChange(player, pos)) continue; // spawn protection
            player.gameMode.destroyBlock(pos);
        }
    }
}
