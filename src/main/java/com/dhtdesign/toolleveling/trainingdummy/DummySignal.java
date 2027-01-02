package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * A hit on a Training Dummy goes into the ground as a redstone signal, for one second. Only comparators notice it: next to the
 * block below the dummy, or next to the one below that, where the floor hides them (see ComparatorBlockMixin).
 *
 * The signals are kept here and not on the dummy, so they also end when the dummy is picked up in the meantime. Without a hit
 * in the last second there is nothing to look through.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public final class DummySignal {

    /** How long a signal stays on, in ticks. */
    public static final int TICKS = 20;
    /** How many blocks deep it goes. */
    private static final int DEPTH = 2;
    private static final int STRONGEST = 15;
    /** The dummy can stand on a carpet or a pressure plate: then the block below that counts. */
    private static final double CARPET = 0.2;

    private record Signal(int strength, long start) {
    }

    private static final Map<ServerLevel, Map<BlockPos, Signal>> SIGNALS = new WeakHashMap<>();

    private DummySignal() {
    }

    /** 1 to 15. This much damage or more is the strongest signal. */
    static int strength(float damage, int fullSignal) {
        return Mth.clamp((int) (damage * STRONGEST / fullSignal + 0.001F), 1, STRONGEST); // 30 can be 29.99999 after armor
    }

    /** The latest hit counts, but of several hits in the same tick (a sweep, or a perk) the hardest one. */
    static void send(ServerLevel level, Vec3 feet, int strength) {
        Map<BlockPos, Signal> signals = SIGNALS.computeIfAbsent(level, key -> new HashMap<>());
        long now = level.getGameTime();
        for (BlockPos pos : below(feet)) {
            Signal running = signals.get(pos);
            if (running != null && running.start == now && running.strength >= strength) continue;
            signals.put(pos, new Signal(strength, now));
            tellComparators(level, pos);
        }
    }

    /** For a dummy that comes back into the world: a comparator could still be on if the game was closed during a signal. */
    static void refresh(ServerLevel level, Vec3 feet) {
        for (BlockPos pos : below(feet)) tellComparators(level, pos);
    }

    private static List<BlockPos> below(Vec3 feet) {
        BlockPos first = BlockPos.containing(feet.x, feet.y - CARPET, feet.z);
        List<BlockPos> blocks = new ArrayList<>(DEPTH);
        for (int i = 0; i < DEPTH; i++) blocks.add(first.below(i));
        return blocks;
    }

    private static void tellComparators(ServerLevel level, BlockPos pos) {
        level.updateNeighbourForOutputSignal(pos, level.getBlockState(pos).getBlock());
    }

    /** What a comparator reads from this block, 0 = nothing. */
    public static int at(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel) || SIGNALS.isEmpty()) return 0;
        Map<BlockPos, Signal> signals = SIGNALS.get(level);
        Signal signal = signals == null ? null : signals.get(pos);
        return signal == null ? 0 : signal.strength;
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (SIGNALS.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        Map<BlockPos, Signal> signals = SIGNALS.get(level);
        if (signals == null) return;
        long now = level.getGameTime();
        List<BlockPos> over = new ArrayList<>();
        signals.forEach((pos, signal) -> {
            if (now - signal.start >= TICKS || now < signal.start) over.add(pos); // a command can turn the clock back
        });
        if (over.isEmpty()) return;
        over.forEach(signals::remove); // first all of them, because the comparators look again right away
        if (signals.isEmpty()) SIGNALS.remove(level);
        for (BlockPos pos : over) tellComparators(level, pos);
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) SIGNALS.remove(level);
    }
}
