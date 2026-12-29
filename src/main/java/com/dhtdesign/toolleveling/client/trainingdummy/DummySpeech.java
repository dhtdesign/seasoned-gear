package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyLines;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.util.RandomSource;

/** Chooses what one Training Dummy says to you, and when. Only you see it, like your damage numbers. */
final class DummySpeech {

    /** How long a line stays, in ticks. */
    private static final int SHOWN = 80;
    /** From the start of one line to the next, so the dummy doesn't talk all the time. */
    private static final int PAUSE = 200;
    private static final float WEAK_DAMAGE = 2;
    private static final float STRONG_DAMAGE = 100;

    private static final RandomSource RANDOM = RandomSource.create();

    private String line;
    private int start;
    /** Chosen once for each defeat. */
    private boolean down;
    private String defeatedLine;

    /**
     * A hit with a weapon, not from fire or poison.
     *
     * @param you   whether it looks like you
     * @param lucky a critical hit without jumping
     * @param now   the dummy's own tick count
     */
    void onHit(DummyLines lines, boolean you, float damage, boolean lucky, int now) {
        if (line != null && now - start < PAUSE) return;
        List<String> group;
        if (line == null && you && !lines.self().isEmpty()) group = lines.self();
        else if (lucky && !lines.lucky().isEmpty()) group = lines.lucky();
        else if (damage >= STRONG_DAMAGE) group = lines.strong();
        else if (damage < WEAK_DAMAGE) group = lines.weak();
        else group = lines.hit();
        if (group.isEmpty()) return;
        line = pick(group, line);
        start = now;
    }

    /** What it says right now, or null. */
    String current(boolean defeated, int now, Supplier<DummyLines> lines) {
        if (defeated && !down) {
            DummyLines all = lines.get();
            defeatedLine = all == null || all.defeated().isEmpty() ? null : pick(all.defeated(), defeatedLine);
        }
        down = defeated;
        if (defeated) return defeatedLine;
        return line != null && now - start < SHOWN ? line : null;
    }

    /** Never the same line twice in a row, if there is another one. */
    private static String pick(List<String> group, String last) {
        List<String> others = group.stream().filter(text -> !text.equals(last)).toList();
        return others.isEmpty() ? group.getFirst() : others.get(RANDOM.nextInt(others.size()));
    }
}
