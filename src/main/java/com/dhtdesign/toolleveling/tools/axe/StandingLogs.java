package com.dhtdesign.toolleveling.tools.axe;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;

/**
 * The logs that still stand around a felled tree. It looks at every block only once for the whole tree, in small cubes
 * and only where there are leaves, because leaves next to each other have almost the same blocks around them.
 * Make a new one for every tree: it doesn't notice logs that change later.
 */
final class StandingLogs {

    /** A cube is 4 blocks wide. */
    private static final int CUBE_BITS = 2;
    private static final int CUBE = 1 << CUBE_BITS;

    private final Predicate<BlockPos> isLog;
    private final int radius;
    private final Long2ObjectMap<List<BlockPos>> cubes = new Long2ObjectOpenHashMap<>();

    StandingLogs(Predicate<BlockPos> isLog, int radius) {
        this.isLog = isLog;
        this.radius = radius;
    }

    /** Is there a log at most `radius` blocks away in every direction? */
    boolean isNear(BlockPos leaf) {
        for (int x = leaf.getX() - radius >> CUBE_BITS; x <= leaf.getX() + radius >> CUBE_BITS; x++) {
            for (int y = leaf.getY() - radius >> CUBE_BITS; y <= leaf.getY() + radius >> CUBE_BITS; y++) {
                for (int z = leaf.getZ() - radius >> CUBE_BITS; z <= leaf.getZ() + radius >> CUBE_BITS; z++) {
                    for (BlockPos log : logsIn(x, y, z)) {
                        if (Math.abs(log.getX() - leaf.getX()) <= radius && Math.abs(log.getY() - leaf.getY()) <= radius
                                && Math.abs(log.getZ() - leaf.getZ()) <= radius) return true;
                    }
                }
            }
        }
        return false;
    }

    private List<BlockPos> logsIn(int cubeX, int cubeY, int cubeZ) {
        long key = BlockPos.asLong(cubeX, cubeY, cubeZ);
        List<BlockPos> logs = cubes.get(key);
        if (logs != null) return logs;
        logs = new ArrayList<>(0);
        BlockPos from = new BlockPos(cubeX << CUBE_BITS, cubeY << CUBE_BITS, cubeZ << CUBE_BITS);
        for (BlockPos pos : BlockPos.betweenClosed(from, from.offset(CUBE - 1, CUBE - 1, CUBE - 1))) {
            if (isLog.test(pos)) logs.add(pos.immutable());
        }
        cubes.put(key, logs);
        return logs;
    }
}
