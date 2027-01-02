package com.dhtdesign.toolleveling.tools.shovel;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.PlacedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Remembers every shovel block (dirt, sand, gravel, clay ...) placed by a player or other entity, saved per chunk.
 * Like PlacedLogs, but for shovels: a block that is NOT in this list is natural.
 * The list is also sent to players' game clients, so both sides agree on how long a column takes to dig (see PlacedBlocks).
 * Sand and gravel fall, so a placed block that falls is still remembered as placed where it lands.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class PlacedSoil {

    /** Put on a falling block that a player placed, so we know it when it lands. */
    private static final String PLACED_TAG = "toolleveling_placed";

    /** True if a player (or other entity) placed the block at this position. */
    public static boolean isPlaced(Level level, BlockPos pos) {
        return PlacedBlocks.contains(ModAttachments.PLACED_SOIL, level, pos);
    }

    private static void remember(ServerLevel level, BlockPos pos) {
        PlacedBlocks.add(ModAttachments.PLACED_SOIL, level, pos);
    }

    private static void forget(ServerLevel level, BlockPos pos) {
        PlacedBlocks.remove(ModAttachments.PLACED_SOIL, level, pos);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getPlacedBlock().is(BlockTags.MINEABLE_WITH_SHOVEL)) remember(level, event.getPos());
    }

    /** The block is gone: forget it. Lowest priority, so the shovel's XP check (ToolEvents) looks first. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (event.getState().is(BlockTags.MINEABLE_WITH_SHOVEL)) forget(event.getLevel(), event.getPos());
    }

    /** A block starts falling: if it was placed, mark the falling block and forget the old position. */
    @SubscribeEvent
    public static void onStartFalling(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof FallingBlockEntity falling)) return;
        if (!falling.getBlockState().is(BlockTags.MINEABLE_WITH_SHOVEL)) return;
        BlockPos start = falling.getStartPos();
        if (!start.equals(falling.blockPosition()) || !isPlaced(level, start)) return;
        falling.getPersistentData().putBoolean(PLACED_TAG, true);
        forget(level, start);
    }

    /** A falling block landed: a placed one stays "placed" at its new position, a natural one stays natural. */
    @SubscribeEvent
    public static void onLand(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof FallingBlockEntity falling)) return;
        if (falling.getRemovalReason() != Entity.RemovalReason.DISCARDED) return; // e.g. only unloaded with its chunk
        BlockState state = falling.getBlockState();
        BlockPos pos = falling.blockPosition();
        // Only if it became a block again (not when it broke on a torch or slab).
        if (!state.is(BlockTags.MINEABLE_WITH_SHOVEL) || !level.getBlockState(pos).is(state.getBlock())) return;
        if (falling.getPersistentData().contains(PLACED_TAG)) remember(level, pos);
        else forget(level, pos);
    }
}
