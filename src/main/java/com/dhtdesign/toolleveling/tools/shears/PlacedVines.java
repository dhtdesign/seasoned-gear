package com.dhtdesign.toolleveling.tools.shears;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.PlacedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Remembers every vine and cobweb placed by a player or other entity, saved per chunk. Like PlacedLogs, but for shears:
 * one that is NOT in this list is natural and gives XP. A vine that grew from a placed one is natural too.
 * (Leaves don't need this: Minecraft itself marks placed leaves as "persistent".)
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class PlacedVines {

    private static boolean isTracked(BlockState state) {
        return state.getBlock() instanceof VineBlock || state.is(Blocks.COBWEB);
    }

    /** True if a player (or other entity) placed the block at this position. */
    public static boolean isPlaced(Level level, BlockPos pos) {
        return PlacedBlocks.contains(ModAttachments.PLACED_VINES, level, pos);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !isTracked(event.getPlacedBlock())) return;
        // A vine on another side of a block that already has one: the old vine stays what it was.
        if (event.getEntity() instanceof Player && event.getBlockSnapshot().getState().getBlock() instanceof VineBlock) return;
        PlacedBlocks.add(ModAttachments.PLACED_VINES, level, event.getPos());
    }

    /** The block is gone: forget it. Lowest priority, so the XP check (ToolEvents) looks first. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (isTracked(event.getState())) PlacedBlocks.remove(ModAttachments.PLACED_VINES, event.getLevel(), event.getPos());
    }
}
