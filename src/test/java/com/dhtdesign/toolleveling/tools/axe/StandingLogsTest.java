package com.dhtdesign.toolleveling.tools.axe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

/** The quick search must give the same answer as looking at every block around every leaf. */
class StandingLogsTest {

    private static boolean slowSearch(Set<BlockPos> logs, BlockPos leaf, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(leaf.offset(-radius, -radius, -radius), leaf.offset(radius, radius, radius))) {
            if (logs.contains(pos)) return true;
        }
        return false;
    }

    @Test
    void sameAnswerAsLookingAtEveryBlock() {
        Random random = new Random(1);
        for (int radius : new int[]{0, 1, 4, 10}) {
            int found = 0;
            Set<BlockPos> logs = new HashSet<>();
            // Around 0 in every direction, because negative positions round differently
            for (int i = 0; i < 40; i++) logs.add(new BlockPos(random.nextInt(60) - 30, random.nextInt(60) - 30, random.nextInt(60) - 30));
            StandingLogs standing = new StandingLogs(logs::contains, radius);
            for (int i = 0; i < 2000; i++) {
                BlockPos leaf = i < 40 ? logs.stream().skip(i % logs.size()).findFirst().orElseThrow()
                        : new BlockPos(random.nextInt(60) - 30, random.nextInt(60) - 30, random.nextInt(60) - 30);
                boolean expected = slowSearch(logs, leaf, radius);
                assertEquals(expected, standing.isNear(leaf), leaf + ", radius " + radius);
                if (expected) found++;
            }
            assertTrue(found > 0);
        }
    }

    @Test
    void looksAtEveryBlockOnlyOnce() {
        int[] lookups = {0};
        StandingLogs standing = new StandingLogs(pos -> {
            lookups[0]++;
            return false;
        }, 4);
        // 1,024 leaves, the most that one tree can clear with the normal config
        for (BlockPos leaf : BlockPos.betweenClosed(new BlockPos(0, 70, 0), new BlockPos(15, 73, 15))) standing.isNear(leaf);
        int cubes = 6 * 4 * 6; // the leaves and 4 blocks around them
        assertEquals(cubes * 64, lookups[0]); // it was 1,024 * 729 = 746,496
    }
}
