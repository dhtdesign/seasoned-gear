package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.PlacedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Remembers every ore placed by a player or other entity, saved per chunk. Like PlacedLogs, but for pickaxes:
 * without this you could place an ore from Silk Touch (or ancient debris) and mine it again for XP, forever.
 * Prospector uses it too: it doesn't detect placed ores.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class PlacedOres {

    /** True if a player (or other entity) placed the block at this position. */
    public static boolean isPlaced(Level level, BlockPos pos) {
        return PlacedBlocks.contains(ModAttachments.PLACED_ORES, level, pos);
    }

    /** The blocks that are remembered: every ore, and what a data pack adds for Prospector. */
    public static boolean isTracked(BlockState state) {
        return state.is(Tags.BlockItems.ORES.block()) || state.is(Prospector.DETECTABLE);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !isTracked(event.getPlacedBlock())) return;
        PlacedBlocks.add(ModAttachments.PLACED_ORES, level, event.getPos());
    }

    /** The block is gone: forget it. Lowest priority, so the XP checks (ToolEvents, AutoSmelt) look first. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (isTracked(event.getState())) PlacedBlocks.remove(ModAttachments.PLACED_ORES, event.getLevel(), event.getPos());
    }
}
