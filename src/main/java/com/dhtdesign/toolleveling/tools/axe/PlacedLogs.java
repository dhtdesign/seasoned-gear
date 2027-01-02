package com.dhtdesign.toolleveling.tools.axe;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.PlacedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Remembers every log block placed by a player or other entity, saved per chunk.
 * A log that is NOT in this list grew naturally (from a sapling or world generation).
 * The list is also sent to players' game clients (needed for the Lumberjack slowdown). PlacedBlocks keeps and sends it.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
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
        // Only for players: for others the event doesn't know the old block.
        if (event.getEntity() instanceof Player && !wasPlacedOn(event.getBlockSnapshot().getState())) return;
        PlacedBlocks.add(ModAttachments.PLACED_LOGS, level, event.getPos());
    }

    /**
     * False when the log only took the place of another block: a log was stripped, or bone meal made a tree out of a sapling or fungus.
     * (A tree grown with bone meal counts as placed by the player, at the place of its first sapling.)
     */
    static boolean wasPlacedOn(BlockState old) {
        boolean grew = old.getBlock() instanceof BonemealableBlock && !old.canBeReplaced(); // short grass can be replaced: that log was placed
        return !grew && !old.is(BlockTags.LOGS);
    }
}
