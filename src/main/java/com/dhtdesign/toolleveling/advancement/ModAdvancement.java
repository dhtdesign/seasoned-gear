package com.dhtdesign.toolleveling.advancement;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import java.util.Locale;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * The mod's own advancements (the Seasoned Gear tab). Each one has a file with the same name in data/toolleveling/advancement/
 * with its icon, frame, place in the tree and reward. The texts are in en_us.json.
 * When a player gets one is decided in AdvancementEvents, and in the few places in the code that call award.
 * To add one: the file, its two texts, a name here, and a call to award.
 */
public enum ModAdvancement {
    ROOT, MOVING_UP, OLD_RELIABLE, FULLY_SEASONED, DRESSED_TO_IMPRESS, JACK_OF_ALL_TRADES, TIMBER,
    HOUSE_RULES, NEVER_LETTING_GO, FULL_HAND, CLEAR_WATERS, NO_ELYTRA_NEEDED,
    BALANCED_DIET, TOOL_TIME, WORKSHOP_IN_A_POCKET,
    TRADE_SECRETS, LOST_KNOWLEDGE, STOP_HITTING_YOURSELF, ONE_PUNCH, BUTTERFINGERS, MET_THE_MAKER;

    /** The criterion of an advancement with only one. */
    private static final String DONE = "done";

    private final Identifier id = ToolLeveling.id(name().toLowerCase(Locale.ROOT));

    public Identifier id() {
        return id;
    }

    /** Null if a data pack removed it. */
    private AdvancementHolder find(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        return server == null ? null : server.getAdvancements().get(id);
    }

    /** Also true if a data pack removed it: then there is nothing left to check. */
    public boolean isDone(ServerPlayer player) {
        AdvancementHolder advancement = find(player);
        return advancement == null || player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    /** Gives it to the player, if they don't have it yet. */
    public void award(ServerPlayer player) {
        award(player, DONE);
    }

    /** For an advancement that counts, like 3/5: the criteria are called 1, 2, 3 ... This gives the first `count`. */
    public void awardCount(ServerPlayer player, int count) {
        for (int i = 1; i <= count; i++) award(player, String.valueOf(i));
    }

    /** One criterion of an advancement. It is complete when the player has all of them. */
    public void award(ServerPlayer player, String criterion) {
        AdvancementHolder advancement = find(player);
        if (advancement == null) return;
        PlayerAdvancements advancements = player.getAdvancements();
        if (advancements.award(advancement, criterion) && advancements.getOrStartProgress(advancement).isDone()) {
            announce(player, advancement);
        }
    }

    /** The chat message. The files have Minecraft's own message off, so that the config can switch this one. */
    private static void announce(ServerPlayer player, AdvancementHolder advancement) {
        DisplayInfo display = advancement.value().display().orElse(null);
        if (display == null || !ToolConfig.ADVANCEMENTS_IN_CHAT.get()) return;
        if (!player.level().getGameRules().get(GameRules.SHOW_ADVANCEMENT_MESSAGES)) return;
        player.level().getServer().getPlayerList().broadcastSystemMessage(display.type().createAnnouncement(advancement, player), false);
    }
}
