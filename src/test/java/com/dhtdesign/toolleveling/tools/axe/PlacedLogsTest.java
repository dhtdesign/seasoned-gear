package com.dhtdesign.toolleveling.tools.axe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Which logs count as placed by a player. Lumberjack and XP ignore those. */
@ExtendWith(EphemeralTestServerProvider.class)
class PlacedLogsTest {

    private static final BlockPos POS = new BlockPos(3, 70, 5);

    /** A player made this log appear where the old block was. Is it remembered as placed? Tree: with bone meal, so the game sends all blocks at once. */
    private static boolean remembered(Block old, Block log, boolean tree) {
        ServerLevel level = mock(ServerLevel.class);
        LevelChunk chunk = mock(LevelChunk.class);
        when(level.dimension()).thenReturn(Level.OVERWORLD);
        when(level.getChunkAt(any())).thenReturn(chunk);
        when(level.getBlockState(any())).thenReturn(old.defaultBlockState());
        BlockSnapshot snapshot = BlockSnapshot.create(Level.OVERWORLD, level, POS);
        when(level.getBlockState(any())).thenReturn(log.defaultBlockState());
        ServerPlayer player = mock(ServerPlayer.class);
        PlacedLogs.onPlace(tree ? new BlockEvent.EntityMultiPlaceEvent(List.of(snapshot), Blocks.DIRT.defaultBlockState(), player)
                : new BlockEvent.EntityPlaceEvent(snapshot, Blocks.DIRT.defaultBlockState(), player));
        return mockingDetails(chunk).getInvocations().stream().anyMatch(call -> call.getMethod().getName().equals("setData"));
    }

    @Test
    void aTreeGrownWithBoneMealIsNatural() {
        for (Block sapling : List.of(Blocks.OAK_SAPLING, Blocks.SPRUCE_SAPLING, Blocks.DARK_OAK_SAPLING, Blocks.AZALEA, Blocks.FLOWERING_AZALEA,
                Blocks.MANGROVE_PROPAGULE)) {
            assertEquals(false, remembered(sapling, Blocks.SPRUCE_LOG, true), sapling.toString());
        }
        assertEquals(false, remembered(Blocks.CRIMSON_FUNGUS, Blocks.CRIMSON_STEM, true));
        assertEquals(false, remembered(Blocks.WARPED_FUNGUS, Blocks.WARPED_STEM, true));
    }

    @Test
    void aPlacedLogIsRemembered() {
        for (Block old : List.of(Blocks.AIR, Blocks.WATER, Blocks.SHORT_GRASS, Blocks.FERN, Blocks.SNOW)) {
            assertEquals(true, remembered(old, Blocks.OAK_LOG, false), old.toString());
        }
    }

    @Test
    void strippingALogChangesNothing() {
        assertEquals(false, remembered(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG, false));
    }
}
