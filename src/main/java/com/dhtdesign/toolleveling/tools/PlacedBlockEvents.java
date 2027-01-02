package com.dhtdesign.toolleveling.tools;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.pick.PlacedOres;
import com.dhtdesign.toolleveling.tools.pick.StoneMining;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.PistonEvent;

/**
 * Keeps the lists of placed blocks (PlacedLogs, PlacedSoil, PlacedOres, StoneMining) right when blocks change without a player:
 * - A piston moves a placed block: it stays "placed" at its new position.
 * - A tree grows where a placed log once burned or blew up: those old positions are forgotten, so the new tree is natural.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class PlacedBlockEvents {

    /** A piston moves at most 12 blocks in a row, and slime or honey can hold them sideways. */
    private static final int PISTON_RANGE = 14;
    /** Even the biggest tree stays within this many blocks of its sapling. */
    private static final int TREE_RANGE = 32;

    /** A piston just started moving its blocks: every one of them is a "moving piston" block at its new position now. */
    @SubscribeEvent
    public static void onPistonMoved(PistonEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Direction direction = event.getPistonMoveType().isExtend ? event.getDirection() : event.getDirection().getOpposite();
        moveAlong(ModAttachments.PLACED_LOGS, state -> state.is(BlockTags.LOGS), level, event.getPos(), direction);
        moveAlong(ModAttachments.PLACED_SOIL, state -> state.is(BlockTags.MINEABLE_WITH_SHOVEL), level, event.getPos(), direction);
        moveAlong(ModAttachments.PLACED_ORES, PlacedOres::isTracked, level, event.getPos(), direction);
        moveAlong(ModAttachments.PLACED_STONE, StoneMining::isTracked, level, event.getPos(), direction);
        moveAlong(ModAttachments.GENERATED_STONE, StoneMining::isTracked, level, event.getPos(), direction);
    }

    private static void moveAlong(Supplier<AttachmentType<PlacedBlocks>> type, Predicate<BlockState> belongs,
                                  ServerLevel level, BlockPos piston, Direction direction) {
        List<BlockPos> moved = new ArrayList<>();
        for (BlockPos pos : PlacedBlocks.near(type, level, piston, PISTON_RANGE)) {
            // The block that is on its way to the next position came from here.
            if (level.getBlockEntity(pos.relative(direction)) instanceof PistonMovingBlockEntity moving && !moving.isSourcePiston()
                    && moving.getMovementDirection() == direction && moving.getProgress(0) == 0
                    && belongs.test(moving.getMovedState())) moved.add(pos);
        }
        // First forget all, then remember all: in a row of blocks, one moves to the old position of the next.
        for (BlockPos pos : moved) PlacedBlocks.remove(type, level, pos);
        for (BlockPos pos : moved) PlacedBlocks.add(type, level, pos.relative(direction));
    }

    /** A sapling is about to grow: forget placed logs around it that are gone (burned, blown up, broken in Creative). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTreeGrows(BlockGrowFeatureEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) return;
        for (BlockPos pos : PlacedBlocks.near(ModAttachments.PLACED_LOGS, level, event.getPos(), TREE_RANGE)) {
            BlockState state = level.getBlockState(pos);
            if (!state.is(BlockTags.LOGS) && !state.is(Blocks.MOVING_PISTON)) PlacedBlocks.remove(ModAttachments.PLACED_LOGS, level, pos);
        }
    }
}
