package com.dhtdesign.toolleveling.trainingdummy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a Training Dummy that looks like one player says when you hit it. Every group can be empty.
 * Data packs can add these, see DummyLinesLoader.
 *
 * @param player   the player's name, or their account ID with dashes
 * @param hit      a normal hit
 * @param weak     less than 2 damage
 * @param strong   100 damage or more
 * @param lucky    a random critical hit, without jumping. Empty = like any other hit
 * @param defeated while it lies on the ground
 * @param self     the first line for the player it looks like. Empty = like for everyone else
 */
public record DummyLines(String player, List<String> hit, List<String> weak, List<String> strong, List<String> lucky, List<String> defeated, List<String> self) {

    /** An account ID with dashes is the longest thing a player can be called. */
    private static final int LONGEST_PLAYER = 36;
    /** More would hide the dummy. */
    private static final int LONGEST_LINE = 200;

    private static final Codec<List<String>> GROUP = Codec.string(1, LONGEST_LINE).listOf();

    public static final Codec<DummyLines> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.string(1, LONGEST_PLAYER).fieldOf("player").forGetter(DummyLines::player),
            GROUP.optionalFieldOf("hit", List.of()).forGetter(DummyLines::hit),
            GROUP.optionalFieldOf("weak", List.of()).forGetter(DummyLines::weak),
            GROUP.optionalFieldOf("strong", List.of()).forGetter(DummyLines::strong),
            GROUP.optionalFieldOf("lucky", List.of()).forGetter(DummyLines::lucky),
            GROUP.optionalFieldOf("defeated", List.of()).forGetter(DummyLines::defeated),
            GROUP.optionalFieldOf("self", List.of()).forGetter(DummyLines::self)
    ).apply(instance, DummyLines::new));

    private static final StreamCodec<ByteBuf, List<String>> GROUP_STREAM = ByteBufCodecs.stringUtf8(LONGEST_LINE).apply(ByteBufCodecs.list());

    public static final StreamCodec<ByteBuf, DummyLines> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(LONGEST_PLAYER), DummyLines::player,
            GROUP_STREAM, DummyLines::hit,
            GROUP_STREAM, DummyLines::weak,
            GROUP_STREAM, DummyLines::strong,
            GROUP_STREAM, DummyLines::lucky,
            GROUP_STREAM, DummyLines::defeated,
            GROUP_STREAM, DummyLines::self,
            DummyLines::new);

    /** @param id the account ID as text */
    public boolean isFor(String name, String id) {
        return player.equalsIgnoreCase(name) || player.equalsIgnoreCase(id);
    }
}
