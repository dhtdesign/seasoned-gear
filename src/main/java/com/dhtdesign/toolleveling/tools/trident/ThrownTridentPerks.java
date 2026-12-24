package com.dhtdesign.toolleveling.tools.trident;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What the perks give one thrown trident, decided at the moment of the throw and stored on the flying trident.
 * (Its level, XP, enchantments, card and switches are on its item, which flies along unchanged.)
 *
 * damageBonus = Storm Channel and Aqua Affinity together, 0.65 = +65%.
 * returnSpeed = Swift Return: how many times faster it flies back, 2 = in half the time.
 */
public record ThrownTridentPerks(float damageBonus, float returnSpeed) {

    public static final ThrownTridentPerks NONE = new ThrownTridentPerks(0, 1);

    public static final MapCodec<ThrownTridentPerks> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.fieldOf("damage_bonus").forGetter(ThrownTridentPerks::damageBonus),
            Codec.FLOAT.fieldOf("return_speed").forGetter(ThrownTridentPerks::returnSpeed)
    ).apply(instance, ThrownTridentPerks::new));

    public static final StreamCodec<ByteBuf, ThrownTridentPerks> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, ThrownTridentPerks::damageBonus,
            ByteBufCodecs.FLOAT, ThrownTridentPerks::returnSpeed,
            ThrownTridentPerks::new);
}
