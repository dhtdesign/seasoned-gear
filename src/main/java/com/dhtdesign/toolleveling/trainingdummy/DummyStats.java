package com.dhtdesign.toolleveling.trainingdummy;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * One player's statistics on one dummy, as sent to that player. DummySession works them out.
 *
 * @param active       whether the session is still running
 * @param sessionTicks from the first to the last hit, 20 = 1 second
 * @param perkDamage   the part of totalDamage that special perks added
 * @param killTicks    how long the last kill took, -1 = no kill yet
 */
public record DummyStats(boolean active, float currentDps, float highestDps, float averageDps, float lastHit, float highestHit, float averageHit,
                         float totalDamage, float perkDamage, int hits, int crits, int sessionTicks, int killTicks, int killHits, int kills) {

    public static final DummyStats EMPTY = new DummyStats(false, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, -1, 0, 0);

    public static final StreamCodec<ByteBuf, DummyStats> STREAM_CODEC = StreamCodec.of((buffer, stats) -> stats.write(buffer), DummyStats::read);

    private void write(ByteBuf buffer) {
        buffer.writeBoolean(active);
        for (float number : new float[]{currentDps, highestDps, averageDps, lastHit, highestHit, averageHit, totalDamage, perkDamage}) buffer.writeFloat(number);
        for (int number : new int[]{hits, crits, sessionTicks, killTicks, killHits, kills}) ByteBufCodecs.VAR_INT.encode(buffer, number);
    }

    /** In the same order as write. */
    private static DummyStats read(ByteBuf buffer) {
        return new DummyStats(buffer.readBoolean(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), ByteBufCodecs.VAR_INT.decode(buffer), ByteBufCodecs.VAR_INT.decode(buffer),
                ByteBufCodecs.VAR_INT.decode(buffer), ByteBufCodecs.VAR_INT.decode(buffer), ByteBufCodecs.VAR_INT.decode(buffer), ByteBufCodecs.VAR_INT.decode(buffer));
    }
}
