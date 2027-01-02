package com.dhtdesign.toolleveling.tools;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The data we store on every item that levels up.
 *
 * xp              = XP collected toward the next level
 * level           = the item's level (never resets)
 * durabilityPerks = durability perks earned (levels 5, 15, 25 ...)
 * milestones      = how many levels ending in 0 it reached (10, 20, 30 ...). Each one gives speed, damage, armor or luck, depending on the item
 * abilityOff      = true when the player switched the tool's ability off in the Tool Settings screen
 *                   (axe: Lumberjack, pickaxe: Vein Miner), or with its own key (helmet: Night Vision)
 */
public record ToolProgress(int xp, int level, int durabilityPerks, int milestones, boolean abilityOff) {

    public static final ToolProgress EMPTY = new ToolProgress(0, 0, 0, 0, false);

    // How the data is saved to disk. "speed_perks" is the old name of the milestones. It has to stay, or existing items lose their bonuses.
    // optionalFieldOf = older tools without these fields still load.
    public static final Codec<ToolProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("xp").forGetter(ToolProgress::xp),
            Codec.INT.fieldOf("level").forGetter(ToolProgress::level),
            Codec.INT.optionalFieldOf("durability_perks", 0).forGetter(ToolProgress::durabilityPerks),
            Codec.INT.optionalFieldOf("speed_perks", 0).forGetter(ToolProgress::milestones),
            Codec.BOOL.optionalFieldOf("ability_off", false).forGetter(ToolProgress::abilityOff)
    ).apply(instance, ToolProgress::new));

    // How the data is sent from the server to the client (so tooltips and mining speed match)
    public static final StreamCodec<ByteBuf, ToolProgress> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ToolProgress::xp,
            ByteBufCodecs.VAR_INT, ToolProgress::level,
            ByteBufCodecs.VAR_INT, ToolProgress::durabilityPerks,
            ByteBufCodecs.VAR_INT, ToolProgress::milestones,
            ByteBufCodecs.BOOL, ToolProgress::abilityOff,
            ToolProgress::new
    );

    public ToolProgress withXpAndLevel(int newXp, int newLevel) {
        return new ToolProgress(newXp, newLevel, durabilityPerks, milestones, abilityOff);
    }

    public ToolProgress withAbilityOff(boolean off) {
        return new ToolProgress(xp, level, durabilityPerks, milestones, off);
    }
}
