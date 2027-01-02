package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.author.AuthorLines;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyHitPayload;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyLinesPayload;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyStatePayload;
import com.dhtdesign.toolleveling.trainingdummy.DummyLines;
import com.dhtdesign.toolleveling.trainingdummy.DummyStats;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/** What your own game knows about the Training Dummies you hit: your statistics, and the damage numbers in the air. */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class DummyClient {

    static final int NORMAL = 0xFFFFFF;
    static final int CRITICAL = 0xFFAA00;
    static final int PERK = 0xD58BFF;
    static final int SHIELD = 0x55C8FF;

    /** How long a damage number floats, in ticks. */
    static final int NUMBER_TICKS = 26;
    /** After this many ticks a number has moved up far enough for the next one under it. */
    private static final int LANE_TICKS = 10;
    private static final int LANES = 3;
    /** Fast weapons and sweeps: more numbers than this at once can't be read anyway. */
    private static final int MOST_NUMBERS = 12;
    /** After a session your average DPS stays above the dummy for this long. */
    static final int RESULT_TICKS = 300;

    /** @param start the dummy's own tick count when this number appeared
     *  @param right right of the dummy (what perks did) or left of it (your hits)
     *  @param lane  0 = next to the dummy. Quick hits go further out, so they don't cover each other */
    record FloatingNumber(String text, int color, int start, boolean right, int lane, boolean big) {
    }

    static class View {
        DummyStats stats = DummyStats.EMPTY;
        /** The dummy's tick count when the statistics last changed. */
        int updated;
        final List<FloatingNumber> numbers = new ArrayList<>();
        DummySpeech speech = new DummySpeech();
    }

    /** By entity ID. */
    private static final Map<Integer, View> VIEWS = new HashMap<>();

    /** From the data packs of the server. */
    private static List<DummyLines> serverLines = List.of();

    static View view(int entityId) {
        return VIEWS.get(entityId);
    }

    public static void onHit(DummyHitPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity dummy = minecraft.level == null ? null : minecraft.level.getEntity(payload.entityId());
        if (dummy == null) return;
        View view = VIEWS.computeIfAbsent(payload.entityId(), id -> new View());
        // Fire and poison do damage too, but they aren't hits.
        boolean hit = payload.damage() > 0 && (payload.before().isPresent() || payload.stats().hits() > view.stats.hits());
        view.stats = payload.stats();
        view.updated = dummy.tickCount;
        if (hit && dummy instanceof TrainingDummy target) speak(view, target, payload);
        if (payload.damage() > 0 && ClientConfig.DUMMY_NUMBERS.get()) addNumbers(view, payload, dummy.tickCount);
        TrainingDummyScreen screen = openWindow();
        if (screen != null) screen.onStats(payload.entityId(), payload.stats(), payload.before(), payload.weapons());
    }

    private static void speak(View view, TrainingDummy dummy, DummyHitPayload payload) {
        DummyLines lines = linesOf(dummy);
        if (lines == null) return;
        GameProfile account = DummyLook.player(dummy).account();
        boolean you = Minecraft.getInstance().player != null && account.id().equals(Minecraft.getInstance().player.getUUID());
        view.speech.onHit(lines, you, payload.damage(), payload.lucky(), dummy.tickCount);
    }

    /** What the player it looks like can say, or null. */
    static DummyLines linesOf(TrainingDummy dummy) {
        DummyPlayer player = DummyLook.player(dummy);
        GameProfile account = player == null ? null : player.account();
        if (account == null) return null;
        if (player.isAuthor()) return ToolConfig.TRAINING_DUMMY_AUTHOR_LINES.get() ? AuthorLines.lines() : null;
        String id = account.id().toString();
        for (DummyLines lines : serverLines) {
            if (lines.isFor(account.name(), id)) return lines;
        }
        return null;
    }

    public static void onLines(DummyLinesPayload payload) {
        serverLines = payload.lines();
    }

    /** The whole hit in white or gold, and in purple what the perks added to it. A hit that only exists because of a perk is purple. What an energy shield took is blue, the rest of that hit has its own number. */
    private static void addNumbers(View view, DummyHitPayload payload, int tick) {
        float damage = payload.damage() - payload.shieldDamage();
        boolean onlyPerk = payload.perkDamage() >= damage;
        if ((payload.critical() ? ClientConfig.DUMMY_CRITICAL_NUMBERS : ClientConfig.DUMMY_NORMAL_NUMBERS).get()) {
            if (payload.shieldDamage() > 0) add(view, number(payload.shieldDamage()), SHIELD, tick, false, payload.critical());
            if (!onlyPerk) add(view, number(damage), payload.critical() ? CRITICAL : NORMAL, tick, false, payload.critical());
        }
        if (payload.perkDamage() >= 0.05F && ClientConfig.DUMMY_PERK_NUMBERS.get()) {
            add(view, (onlyPerk ? "" : "+") + number(payload.perkDamage()), PERK, tick, true, false);
        }
    }

    private static void add(View view, String text, int color, int tick, boolean right, boolean big) {
        view.numbers.add(new FloatingNumber(text, color, tick, right, freeLane(view, tick, right), big));
        if (view.numbers.size() > MOST_NUMBERS) view.numbers.removeFirst();
    }

    /** The lane closest to the dummy without a number that would be in the way, or else the one that was used the longest ago. */
    private static int freeLane(View view, int tick, boolean right) {
        int best = 0;
        int oldest = Integer.MAX_VALUE;
        for (int lane = 0; lane < LANES; lane++) {
            int last = Integer.MIN_VALUE;
            for (FloatingNumber number : view.numbers) {
                if (number.right() == right && number.lane() == lane) last = Math.max(last, number.start());
            }
            if (last == Integer.MIN_VALUE || tick - last >= LANE_TICKS) return lane;
            if (last < oldest) {
                oldest = last;
                best = lane;
            }
        }
        return best;
    }

    public static void onState(DummyStatePayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        View view = VIEWS.remove(payload.oldId());
        if (view == null) view = new View();
        view.stats = payload.stats();
        view.numbers.clear(); // another entity has another tick count
        view.speech = new DummySpeech();
        Entity dummy = minecraft.level == null ? null : minecraft.level.getEntity(payload.entityId());
        view.updated = dummy == null ? 0 : dummy.tickCount;
        VIEWS.put(payload.entityId(), view);
        TrainingDummyScreen screen = openWindow();
        if (payload.open()) minecraft.gui.setScreen(new TrainingDummyScreen(payload));
        else if (screen != null) screen.onState(payload);
    }

    /** Also while its list of mobs is open. */
    private static TrainingDummyScreen openWindow() {
        if (Minecraft.getInstance().gui.screen() instanceof DummyMobScreen list) return list.parent();
        return Minecraft.getInstance().gui.screen() instanceof TrainingDummyScreen screen ? screen : null;
    }

    /** Entity IDs start over in another world. */
    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        VIEWS.clear();
        serverLines = List.of();
    }

    /** One digit behind the point, whatever language the computer uses. */
    static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
