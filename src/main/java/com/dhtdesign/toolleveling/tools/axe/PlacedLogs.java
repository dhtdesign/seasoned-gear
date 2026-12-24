package com.dhtdesign.toolleveling.tools.axe;

import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.PlacedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Remembers every log block placed by a player or other entity, saved per chunk.
 * A log that is NOT in this list grew naturally (from a sapling or world generation).
 * The list is also sent to players' game clients (needed for the Lumberjack slowdown). PlacedBlocks keeps and sends it.
 */
@EventBusSubscriber(modid = "toolleveling")
public class PlacedLogs {

    /** True if a player (or other entity) placed the block at this position. */
    public static boolean isPlaced(Level level, BlockPos pos) {
        return PlacedBlocks.contains(ModAttachments.PLACED_LOGS, level, pos);
    }

    /** Forget a position (call when the block there is broken). */
    public static void forget(ServerLevel level, BlockPos pos) {
        PlacedBlocks.remove(ModAttachments.PLACED_LOGS, level, pos);
    }

    /**
     * When a log is placed, remember its position. Stripping a log counts as placing one for the game, but the log was already
     * there: then nothing changes, so a stripped natural log stays natural (and a stripped placed log stays placed).
     */
    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!event.getPlacedBlock().is(BlockTags.LOGS)) return;
        // There was a log here already: stripped, not placed. (Only for players: for others the event doesn't know the old block.)
        if (event.getEntity() instanceof Player && event.getBlockSnapshot().getState().is(BlockTags.LOGS)) return;

        PlacedBlocks.add(ModAttachments.PLACED_LOGS, level, event.getPos());
    }
}
