package com.dhtdesign.toolleveling.armor.chestplate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * The clocks of Guardian and Last Stand, in ticks (20 = 1 second). Saved on the player, not on the chestplate,
 * so swapping chestplates or logging out and in again doesn't reset them. They only run while the player is in the world.
 *
 * @param quiet    how long the player has worn a Guardian chestplate without taking damage
 * @param active   how much longer Last Stand works, 0 = not active
 * @param cooldown how long until Last Stand can start again, 0 = ready
 */
public record ChestplateTimers(int quiet, int active, int cooldown) {

    public static final ChestplateTimers EMPTY = new ChestplateTimers(0, 0, 0);

    public static final MapCodec<ChestplateTimers> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("quiet", 0).forGetter(ChestplateTimers::quiet),
            Codec.INT.optionalFieldOf("active", 0).forGetter(ChestplateTimers::active),
            Codec.INT.optionalFieldOf("cooldown", 0).forGetter(ChestplateTimers::cooldown)
    ).apply(instance, ChestplateTimers::new));

    public ChestplateTimers withQuiet(int ticks) {
        return new ChestplateTimers(ticks, active, cooldown);
    }
}
