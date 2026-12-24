package com.dhtdesign.toolleveling.tools;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The data we store on each leveling tool (pickaxe or axe).
 *
 * xp              = XP collected toward the next level
 * level           = the tool's level (never resets)
 * durabilityPerks = durability perks earned (levels 5, 15, 25 ...)
 * speedPerks      = speed perks earned (levels 10, 20, 30 ...)
 * veinPerks       = pickaxe only: vein miner perks earned on diamond (0 to 4: 4, 8, 16, 32 ores)
 * abilityOff      = true when the player switched the tool's ability off in the Tool Settings screen
 *                   (axe: Lumberjack, pickaxe: Vein Miner), or with its own key (helmet: Night Vision)
 */
public record ToolProgress(int xp, int level, int durabilityPerks, int speedPerks, int veinPerks, boolean abilityOff) {

    public static final ToolProgress EMPTY = new ToolProgress(0, 0, 0, 0, 0, false);

    // How the data is saved to disk. optionalFieldOf = older tools without these fields still load.
    public static final Codec<ToolProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("xp").forGetter(ToolProgress::xp),
            Codec.INT.fieldOf("level").forGetter(ToolProgress::level),
            Codec.INT.optionalFieldOf("durability_perks", 0).forGetter(ToolProgress::durabilityPerks),
            Codec.INT.optionalFieldOf("speed_perks", 0).forGetter(ToolProgress::speedPerks),
            Codec.INT.optionalFieldOf("vein_perks", 0).forGetter(ToolProgress::veinPerks),
            Codec.BOOL.optionalFieldOf("ability_off", false).forGetter(ToolProgress::abilityOff)
    ).apply(instance, ToolProgress::new));

    // How the data is sent from the server to the client (so tooltips and mining speed match)
    public static final StreamCodec<ByteBuf, ToolProgress> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ToolProgress::xp,
            ByteBufCodecs.VAR_INT, ToolProgress::level,
            ByteBufCodecs.VAR_INT, ToolProgress::durabilityPerks,
            ByteBufCodecs.VAR_INT, ToolProgress::speedPerks,
            ByteBufCodecs.VAR_INT, ToolProgress::veinPerks,
            ByteBufCodecs.BOOL, ToolProgress::abilityOff,
            ToolProgress::new
    );

    public ToolProgress withXpAndLevel(int newXp, int newLevel) {
        return new ToolProgress(newXp, newLevel, durabilityPerks, speedPerks, veinPerks, abilityOff);
    }

    public ToolProgress withAbilityOff(boolean off) {
        return new ToolProgress(xp, level, durabilityPerks, speedPerks, veinPerks, off);
    }
}
