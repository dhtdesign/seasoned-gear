package com.dhtdesign.toolleveling.trainingdummy;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/** Per-session counters. Only compact item identities are retained in the history. */
public final class DummyReport {
    public static final int LIMIT = 100;
    public record Hit(ItemStack weapon, ItemStack ammo, boolean critical, boolean ranged, boolean blast,
                      float distance, float seconds, float launch, float impact, float incoming, float armor,
                      float protection, float resistance, float shield, float perk, float damage) {
        void write(RegistryFriendlyByteBuf buf) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, weapon);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, ammo);
            buf.writeBoolean(critical);
            buf.writeBoolean(ranged);
            buf.writeBoolean(blast);
            for (float v : new float[]{distance, seconds, launch, impact, incoming, armor, protection, resistance, shield, perk, damage})
                buf.writeFloat(v);
        }

        static Hit read(RegistryFriendlyByteBuf b) {
            return new Hit(ItemStack.OPTIONAL_STREAM_CODEC.decode(b), ItemStack.OPTIONAL_STREAM_CODEC.decode(b),
                    b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readFloat(), b.readFloat(), b.readFloat(),
                    b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat());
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

    public int shots, measured, eligible, activated, resisted;
    public float distanceSum, longest, direct, highest, explosion, fire, magic, wither, bleed;
    public Hit lastShot;
    public final int[] oilActivations = new int[com.dhtdesign.toolleveling.oil.OilType.values().length];

    public int size() { return history.size(); }
    public Hit hit(int index) { return index >= 0 && index < size() ? history.get(index) : null; }

    void add(Hit hit) {
        int limit = com.dhtdesign.toolleveling.config.ToolConfig.TRAINING_DUMMY_HISTORY_LIMIT.get();
        trim(limit - 1);
        for (int i = size(); i > 0; i--) boundaries.set(i, boundaries.get(i - 1));
        boundaries.set(0, firstHit || history.isEmpty());
        firstHit = false;
        history.addFirst(hit);
        if (hit.blast()) explosion += hit.damage();
        if (!hit.ranged()) return;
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
        for (int count : oilActivations) b.writeInt(count);
        b.writeByte(size());
        for (int i = 0; i < size(); i++) {
            b.writeBoolean(boundaries.get(i));
            history.get(i).write(b);
        }
        b.writeBoolean(lastShot != null);
        if (lastShot != null) lastShot.write(b);
        for (int v : new int[]{shots, measured, eligible, activated, resisted}) b.writeInt(v);
        for (float v : new float[]{distanceSum, longest, direct, highest, explosion, fire, magic, wither, bleed}) b.writeFloat(v);
    }

    public static DummyReport read(RegistryFriendlyByteBuf b) {
        DummyReport r = new DummyReport();
        for (int i = 0; i < r.oilActivations.length; i++) r.oilActivations[i] = b.readInt();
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
        r.eligible = b.readInt();
        r.activated = b.readInt();
        r.resisted = b.readInt();
        r.distanceSum = b.readFloat();
        r.longest = b.readFloat();
        r.direct = b.readFloat();
        r.highest = b.readFloat();
        r.explosion = b.readFloat();
        r.fire = b.readFloat();
        r.magic = b.readFloat();
        r.wither = b.readFloat();
        r.bleed = b.readFloat();
        return r;
    }
}
