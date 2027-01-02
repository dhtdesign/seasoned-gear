package com.dhtdesign.toolleveling.trainingdummy;

import java.util.ArrayDeque;
import net.minecraft.world.item.ItemStack;

/**
 * Counts what one player does to one dummy. A session starts with the first hit and ends when the player stops hitting for a while
 * (trainingDummySessionSeconds). The results stay until the next session or a reset.
 *
 * All times come from the dummy's own clock (TrainingDummy.clock), which stands still while the dummy is down.
 */
public class DummySession {

    /** The current DPS looks back this far: 5 seconds. */
    private static final int WINDOW = 100;
    /** Damage per second needs at least a second to divide by, or a single hit would look enormous. */
    private static final int SHORTEST = 20;
    /** The highest DPS only counts from here: in the first moments the current DPS is still too high. */
    private static final int WARM_UP = 60;

    private record Hit(long time, float damage) {
    }

    private final int timeout;
    private final ArrayDeque<Hit> recent = new ArrayDeque<>();
    private boolean started;
    DummyReport report() { return report; }
    private DummyReport report = new DummyReport();
    private DummyReport previous = new DummyReport();

    private long lastReport = -10;
    boolean allowReport(long tick) {
        if (tick - lastReport < 5) return false;
        lastReport = tick;
        return true;
    }

    public DummyWeapons snapshot() {
        int limit = com.dhtdesign.toolleveling.config.ToolConfig.TRAINING_DUMMY_HISTORY_LIMIT.get();
        report.trim(limit);
        previous.trim(limit);
        return new DummyWeapons(weapons.now(), weapons.before(), report, previous);
    }
    private long start;
    private long lastHitTime;
    /** The first hit since the dummy last stood up, for the time to kill. -1 = none yet. */
    private long fightStart = -1;
    private int fightHits;

    private double total;
    /** The part of total that came after the last hit, from fire, bleeding and so on. The average DPS leaves it out. */
    private double afterwards;
    private double perk;
    private float last;
    private float highest;
    private double hitDamage;
    private double highestDps;
    private int hits;
    private int crits;
    private int kills;
    private int killTicks = -1;
    private int killHits;
    private double lastDps;
    /** The session before this one. */
    private DummyStats before = DummyStats.EMPTY;
    private DummyWeapons weapons = DummyWeapons.NONE;

    /** @param timeout ticks without a hit that end a session */
    public DummySession(int timeout) {
        this.timeout = timeout;
    }

    public boolean isActive(long now) {
        return started && now - lastHitTime <= timeout;
    }

    private void reset() {
        recent.clear();
        started = false;
        fightStart = -1;
        fightHits = 0;
        total = afterwards = perk = hitDamage = highestDps = lastDps = 0;
        last = highest = 0;
        hits = crits = kills = killHits = 0;
        killTicks = -1;
    }

    /**
     * @param perkPart the part of the damage that special perks added
     * @return whether this hit started a new session
     */
    public boolean hit(long now, float damage, float perkPart, boolean crit) {
        boolean first = !isActive(now);
        if (first) {
            if (started) {
                before = result();
                previous = report;
                report = previous.nextSession();
            }
            weapons = new DummyWeapons(ItemStack.EMPTY, weapons.now());
            reset();
            started = true;
            start = now;
        }
        lastHitTime = now;
        if (fightStart < 0) fightStart = now;
        fightHits++;
        hits++;
        if (crit) crits++;
        last = damage;
        highest = Math.max(highest, damage);
        hitDamage += damage;
        perk += perkPart;
        afterwards = 0; // the fight went on, so it was in the middle of it
        add(now, damage);
        return first;
    }

    /** The last hit was with this. @return whether the player has to hear of it */
    public boolean usedWeapon(ItemStack weapon) {
        if (ItemStack.matches(weapon, weapons.now())) return false;
        weapons = new DummyWeapons(weapon.copy(), weapons.before());
        return true;
    }

    public DummyWeapons weapons() {
        return weapons;
    }

    /** The blast of a bolt that hit the dummy itself: more damage from the same hit, not another one. */
    public void blast(long now, float damage, float perkPart) {
        perk += perkPart;
        add(now, damage);
    }

    /**
     * Fire, poison, wither and bleeding: damage, but not a hit. It doesn't keep a session going either, but what still burns when the
     * session is over belongs to it.
     *
     * @return false if there is no session it can belong to
     */
    public boolean overTime(long now, float damage) {
        if (!started) return false;
        if (now >= start + Math.max(SHORTEST, foughtTicks())) afterwards += damage;
        double dps = lastDps;
        add(now, damage);
        if (!isActive(now)) lastDps = dps; // the one from the fight
        return true;
    }

    private void add(long now, float damage) {
        total += damage;
        recent.addLast(new Hit(now, damage));
        double dps = currentDps(now);
        lastDps = dps;
        highestDps = now - start < WARM_UP ? dps : Math.max(highestDps, dps);
    }

    /** This player defeated the dummy. */
    public void killed(long now) {
        kills++;
        killTicks = fightStart < 0 ? 0 : (int) (now - fightStart);
        killHits = fightHits;
    }

    /** The dummy went down, whoever did it: the next hit starts a new fight. */
    public void newFight() {
        fightStart = -1;
        fightHits = 0;
    }

    private double currentDps(long now) {
        while (!recent.isEmpty() && now - recent.peekFirst().time() >= WINDOW) recent.removeFirst();
        double sum = 0;
        for (Hit hit : recent) sum += hit.damage();
        return sum * 20 / Math.clamp(Math.max(now - start, foughtTicks()), SHORTEST, WINDOW);
    }

    /**
     * How long the hits so far took. The time from the first hit to the last one is one swing too short
     * (3 hits, 2 pauses), which would make the damage per second too high in a short fight.
     */
    private long foughtTicks() {
        long ticks = lastHitTime - start;
        return hits < 2 ? ticks : ticks * hits / (hits - 1);
    }

    public DummyStats stats(long now) {
        if (!started) return DummyStats.EMPTY;
        boolean active = isActive(now);
        return stats(active, active ? currentDps(now) : 0);
    }

    /** The session before this one, or DummyStats.EMPTY. */
    public DummyStats before() {
        return before;
    }

    /** How a session ended. Its current DPS is the one at the last damage. */
    private DummyStats result() {
        return stats(false, lastDps);
    }

    private DummyStats stats(boolean active, double currentDps) {
        int ticks = (int) (lastHitTime - start);
        return new DummyStats(active, (float) currentDps, (float) highestDps, (float) ((total - afterwards) * 20 / Math.max(SHORTEST, foughtTicks())),
                last, highest, hits == 0 ? 0 : (float) (hitDamage / hits), (float) total, (float) perk, hits, crits, ticks, killTicks, killHits, kills);
    }
}
