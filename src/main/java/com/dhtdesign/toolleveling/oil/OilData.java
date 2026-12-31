package com.dhtdesign.toolleveling.oil;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record OilData(OilType type, int charges, boolean concentrated) {
    public OilData(OilType type, int charges) { this(type, charges, false); }
    public static final Codec<OilData> CODEC = RecordCodecBuilder.create(i -> i.group(
            OilType.CODEC.fieldOf("type").forGetter(OilData::type),
            Codec.intRange(1, 10000).fieldOf("charges").forGetter(OilData::charges),
            Codec.BOOL.optionalFieldOf("concentrated", false).forGetter(OilData::concentrated)
    ).apply(i, OilData::new));
    public static final StreamCodec<ByteBuf, OilData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.map(s -> OilType.valueOf(s), OilType::name), OilData::type,
            ByteBufCodecs.VAR_INT, OilData::charges,
            ByteBufCodecs.BOOL, OilData::concentrated, OilData::new);
}
