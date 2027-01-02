package com.dhtdesign.toolleveling.trainingdummy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/** Per-session counters. Only compact item identities are retained in the history. */
public final class DummyReport {
    public static final int LIMIT = 100;

    /** What kind of attack it was. BLAST is an explosion, or the splash of a Fragmentation Bolt. */
    public enum Kind { HIT, SHOT, BLAST, LIGHTNING }

    /** What an oil or a special bolt can add to a hit. */
    public enum Bonus {
        BRITTLENESS, HOLLOW_POINT, ARMOR_PIERCING;

        boolean isOil() { return this == BRITTLENESS; }
    }

    /**
     * @param oil  the part of damage that a weapon oil added
     * @param bolt the part of damage that a special bolt added
     */
    public record Hit(ItemStack weapon, ItemStack ammo, boolean critical, Kind kind,
                      float distance, float seconds, float launch, float impact, float incoming, float armor,
                      float protection, float resistance, float shield, float perk, float oil, float bolt, float damage) {
        void write(RegistryFriendlyByteBuf buf) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, weapon);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, ammo);
            buf.writeBoolean(critical);
            buf.writeEnum(kind);
            for (float v : new float[]{distance, seconds, launch, impact, incoming, armor, protection, resistance, shield, perk, oil, bolt, damage})
                buf.writeFloat(v);
        }

        static Hit read(RegistryFriendlyByteBuf b) {
            return new Hit(ItemStack.OPTIONAL_STREAM_CODEC.decode(b), ItemStack.OPTIONAL_STREAM_CODEC.decode(b),
                    b.readBoolean(), b.readEnum(Kind.class), b.readFloat(), b.readFloat(), b.readFloat(),
                    b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat());
        }
    }

    private final List<Hit> history = new ArrayList<>();
    // Each entry marks the oldest hit of a session, in newest-first order.
    private final java.util.BitSet boundaries = new java.util.BitSet();
    private boolean firstHit = true;

    public boolean startsSession(int index) { return boundaries.get(index); }
    public boolean inCurrentSession(int index) {
        return index >= 0 && index < size() && index <= boundaries.nextSetBit(0);
    }

    DummyReport nextSession() {
        DummyReport next = new DummyReport();
        next.history.addAll(history);
        next.boundaries.or(boundaries);
        // Before keeps only its own hits, never a second copy of older sessions.
        trim(boundaries.nextSetBit(0) + 1);
        return next;
    }

    void trim(int limit) {
        if (history.size() <= limit) return;
        history.subList(limit, history.size()).clear();
        boundaries.clear(limit, LIMIT);
        if (limit > 0) boundaries.set(limit - 1);
    }

    public int shots, measured;
    public float distanceSum, longest, direct, highest, explosion, fire, magic, wither, bleed, other;
    public Hit lastShot;
    private static final int OILS = com.dhtdesign.toolleveling.oil.OilType.values().length;
    /** By the place of the oil in OilType. Resisted = it would have worked, but not on this target. */
    public final int[] oilAttempts = new int[OILS], oilActivations = new int[OILS], oilResisted = new int[OILS];
    /** All the damage that each Bonus added. */
    public final float[] bonuses = new float[Bonus.values().length];

    public int size() { return history.size(); }
    public Hit hit(int index) { return index >= 0 && index < size() ? history.get(index) : null; }

    void add(Hit hit) {
        int limit = com.dhtdesign.toolleveling.config.ToolConfig.TRAINING_DUMMY_HISTORY_LIMIT.get();
        trim(limit - 1);
        for (int i = size(); i > 0; i--) boundaries.set(i, boundaries.get(i - 1));
        boundaries.set(0, firstHit || history.isEmpty());
        firstHit = false;
        history.addFirst(hit);
        if (hit.kind() == Kind.BLAST) explosion += hit.damage();
        if (hit.kind() != Kind.SHOT) return;
        shots++;
        lastShot = hit;
        direct += hit.damage();
        highest = Math.max(highest, hit.damage());
        if (hit.distance() >= 0) {
            measured++;
            distanceSum += hit.distance();
            longest = Math.max(longest, hit.distance());
        }
    }

    public void write(RegistryFriendlyByteBuf b) {
        for (int[] counts : new int[][]{oilAttempts, oilActivations, oilResisted}) for (int count : counts) b.writeInt(count);
        for (float bonus : bonuses) b.writeFloat(bonus);
        b.writeByte(size());
        for (int i = 0; i < size(); i++) {
            b.writeBoolean(boundaries.get(i));
            history.get(i).write(b);
        }
        b.writeBoolean(lastShot != null);
        if (lastShot != null) lastShot.write(b);
        for (int v : new int[]{shots, measured}) b.writeInt(v);
        for (float v : new float[]{distanceSum, longest, direct, highest, explosion, fire, magic, wither, bleed, other}) b.writeFloat(v);
    }

    public static DummyReport read(RegistryFriendlyByteBuf b) {
        DummyReport r = new DummyReport();
        for (int[] counts : new int[][]{r.oilAttempts, r.oilActivations, r.oilResisted}) for (int i = 0; i < counts.length; i++) counts[i] = b.readInt();
        for (int i = 0; i < r.bonuses.length; i++) r.bonuses[i] = b.readFloat();
        int count = b.readUnsignedByte();
        if (count > LIMIT) throw new IllegalArgumentException("Invalid dummy history size");
        for (int i = 0; i < count; i++) {
            r.boundaries.set(i, b.readBoolean());
            r.history.add(Hit.read(b));
        }
        r.firstHit = count == 0;
        if (b.readBoolean()) r.lastShot = Hit.read(b);
        r.shots = b.readInt();
        r.measured = b.readInt();
        r.distanceSum = b.readFloat();
        r.longest = b.readFloat();
        r.direct = b.readFloat();
        r.highest = b.readFloat();
        r.explosion = b.readFloat();
        r.fire = b.readFloat();
        r.magic = b.readFloat();
        r.wither = b.readFloat();
        r.bleed = b.readFloat();
        r.other = b.readFloat();
        return r;
    }
}
