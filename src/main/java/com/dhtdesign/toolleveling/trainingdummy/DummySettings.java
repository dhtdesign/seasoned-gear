package com.dhtdesign.toolleveling.trainingdummy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.EntityTypes;

/**
 * Everything you can set on one Training Dummy, shared by all players who use it. Saved on the dummy, and on its item when you
 * pick it up. What only counts for yourself (damage numbers, DPS) is in config/ClientConfig.
 *
 * @param protection Protection levels of all armor together: 16 = four pieces with Protection IV
 * @param resistance level of the Resistance effect, 0 = none
 * @param simulated  true = Simulated Health, false = Unlimited Health
 * @param health     only for Simulated Health
 * @param perks      whether special perks work on this dummy
 * @param durability whether hitting it wears your gear
 * @param everyone   true = everyone can change it and pick it up, false = only its owner and operators
 * @param lookLikeMob it takes the shape of the mob it stands in for, if there is space
 * @param decoration it can't be hit and shows no texts
 * @param size       in percent of the normal size. Only for a decoration, so that a test is always against the real thing
 * @param mob        the mob it stands in for (see DummyMob). Empty as soon as its armor or mob type is changed, but a player can wear any armor
 * @param player     the name of the player whose skin it has. Only when the mob is a player
 * @param worn       custom armor: copies of real pieces. With any piece on, armor and toughness are only what the wearer has of its own, and protection is 0
 * @param defaultPlayer nobody chose this player: it only came with the custom armor, and goes when the armor does
 * @param posture how a player stands as a decoration, and what it holds. Any other target has the default
 * @param cape       a player shows the cape of their skin. Remembered for the next player if there is none now
 * @param fullSignal the damage of one hit that gives a comparator the strongest redstone signal (see DummySignal)
 */
public record DummySettings(float armor, float toughness, int protection, int resistance, MobType mobType, boolean simulated, int health,
                            boolean knockback, boolean perks, boolean durability, boolean everyone, boolean lookLikeMob,
                            boolean decoration, int size,
                            Optional<Identifier> mob, Optional<String> player, DummyArmor worn, boolean defaultPlayer, DummyPosture posture, boolean cape,
                            int fullSignal, int simulation) {

    public static final int OILS = 1, AMMO = 2, FIRE = 4, STATUS = 8, CONSUME = 16;
    public static final int DEFAULT_SIMULATION = OILS | AMMO | FIRE | STATUS;

    public boolean enabled(int option) { return (simulation & option) != 0; }

    public static final float MAX_ARMOR = 30;
    public static final float MAX_TOUGHNESS = 20;
    /** Minecraft doesn't count more Protection than this. */
    public static final int MAX_PROTECTION = 20;
    public static final int MAX_RESISTANCE = 4;
    public static final int MIN_HEALTH = 10;
    public static final int MAX_HEALTH = 1000;
    public static final int MIN_SIZE = 20;
    public static final int MAX_SIZE = 200;
    public static final int MIN_SIGNAL = 5;
    public static final int NORMAL_SIGNAL = 30;
    public static final int MAX_SIGNAL = 200;

    public static final DummySettings DEFAULT = new DummySettings(0, 0, 0, 0, MobType.NORMAL, false, 100, false, true, false, false, true, false, 100, Optional.empty(), Optional.empty(), DummyArmor.EMPTY);

    public DummySettings(float armor, float toughness, int protection, int resistance, MobType mobType, boolean simulated, int health,
                         boolean knockback, boolean perks, boolean durability, boolean everyone, boolean lookLikeMob, boolean decoration, int size,
                         Optional<Identifier> mob, Optional<String> player, DummyArmor worn) {
        this(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, false, DummyPosture.DEFAULT, false, NORMAL_SIGNAL, DEFAULT_SIMULATION);
    }

    /** Minecraft decides by the kind of mob what Smite, Bane of Arthropods and Impaling hurt more, so each of these is an entity type of its own. */
    public enum MobType implements StringRepresentable {
        NORMAL("normal"), UNDEAD("undead"), ARTHROPOD("arthropod"), AQUATIC("aquatic");

        public static final Codec<MobType> CODEC = StringRepresentable.fromEnum(MobType::values);
        private final String name;

        MobType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** The buttons for armor. All but the first are a whole set, worn by a real zombie or by the chosen player. Any other combination is "Custom". */
    public enum Preset {
        STANDARD("standard", 0, 0, 0),
        IRON("iron", 15, 0, 0),
        DIAMOND("diamond", 20, 8, 0),
        NETHERITE("netherite", 20, 12, 0.4F),
        /** A full netherite set at level 50. */
        SEASONED("seasoned", 25, 13.2F, 0.4F);

        private static final float ZOMBIE_ARMOR = 2;
        private static final int ZOMBIE_HEALTH = 20;

        public final String key;
        private final float armor;
        public final float toughness;
        /** Netherite holds you in place a bit. */
        public final float knockbackResistance;

        Preset(String key, float set, float toughness, float knockbackResistance) {
            this.key = key;
            this.armor = set;
            this.toughness = toughness;
            this.knockbackResistance = knockbackResistance;
        }

        public boolean isSet() {
            return this != STANDARD;
        }

        /** What the one who wears it has. A zombie has some armor of its own. */
        public float armor(boolean player) {
            return isSet() && !player ? armor + ZOMBIE_ARMOR : armor;
        }
    }

    /** Everything but the custom armor and the pose: Minecraft's record codecs can't have more fields than these. */
    private static final MapCodec<DummySettings> NUMBERS = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.optionalFieldOf("armor", DEFAULT.armor).forGetter(DummySettings::armor),
            Codec.FLOAT.optionalFieldOf("toughness", DEFAULT.toughness).forGetter(DummySettings::toughness),
            Codec.INT.optionalFieldOf("protection", DEFAULT.protection).forGetter(DummySettings::protection),
            Codec.INT.optionalFieldOf("resistance", DEFAULT.resistance).forGetter(DummySettings::resistance),
            MobType.CODEC.optionalFieldOf("mob_type", DEFAULT.mobType).forGetter(DummySettings::mobType),
            Codec.BOOL.optionalFieldOf("simulated_health", DEFAULT.simulated).forGetter(DummySettings::simulated),
            Codec.INT.optionalFieldOf("health", DEFAULT.health).forGetter(DummySettings::health),
            Codec.BOOL.optionalFieldOf("knockback", DEFAULT.knockback).forGetter(DummySettings::knockback),
            Codec.BOOL.optionalFieldOf("perks", DEFAULT.perks).forGetter(DummySettings::perks),
            Codec.BOOL.optionalFieldOf("durability", DEFAULT.durability).forGetter(DummySettings::durability),
            Codec.BOOL.optionalFieldOf("everyone", DEFAULT.everyone).forGetter(DummySettings::everyone),
            Codec.BOOL.optionalFieldOf("look_like_mob", DEFAULT.lookLikeMob).forGetter(DummySettings::lookLikeMob),
            Codec.BOOL.optionalFieldOf("decoration", DEFAULT.decoration).forGetter(DummySettings::decoration),
            Codec.INT.optionalFieldOf("size", DEFAULT.size).forGetter(DummySettings::size),
            Identifier.CODEC.optionalFieldOf("mob").forGetter(DummySettings::mob),
            Codec.STRING.optionalFieldOf("player").forGetter(DummySettings::player)
    ).apply(instance, (armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player) ->
            new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, DummyArmor.EMPTY)));

    public static final Codec<DummySettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            NUMBERS.forGetter(settings -> settings),
            DummyArmor.CODEC.lenientOptionalFieldOf("custom_armor", DummyArmor.EMPTY).forGetter(DummySettings::worn),
            Codec.BOOL.lenientOptionalFieldOf("default_player", false).forGetter(DummySettings::defaultPlayer),
            DummyPosture.CODEC.lenientOptionalFieldOf("posture", DummyPosture.DEFAULT).forGetter(DummySettings::posture),
            Codec.BOOL.lenientOptionalFieldOf("cape", false).forGetter(DummySettings::cape),
            Codec.INT.lenientOptionalFieldOf("full_signal", NORMAL_SIGNAL).forGetter(DummySettings::fullSignal),
            Codec.INT.lenientOptionalFieldOf("simulation", DEFAULT_SIMULATION).forGetter(DummySettings::simulation)
    ).apply(instance, (numbers, worn, defaultPlayer, posture, cape, fullSignal, simulation) -> numbers.withWorn(worn, defaultPlayer).withPosture(posture).withCape(cape).withFullSignal(fullSignal).withSimulation(simulation)));

    /** From a player's window to the server, without armor and pose: the server never takes items from a player's computer. */
    public static final StreamCodec<ByteBuf, DummySettings> NUMBERS_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodec(NUMBERS.codec()), settings -> settings,
            ByteBufCodecs.BOOL, DummySettings::cape,
            ByteBufCodecs.VAR_INT, DummySettings::fullSignal,
            ByteBufCodecs.VAR_INT, DummySettings::simulation,
            (numbers, cape, fullSignal, simulation) -> numbers.withCape(cape).withFullSignal(fullSignal).withSimulation(simulation));

    public static final StreamCodec<RegistryFriendlyByteBuf, DummySettings> STREAM_CODEC = StreamCodec.composite(
            NUMBERS_STREAM_CODEC, settings -> settings,
            DummyArmor.STREAM_CODEC, DummySettings::worn,
            ByteBufCodecs.BOOL, DummySettings::defaultPlayer,
            DummyPosture.STREAM_CODEC, DummySettings::posture,
            (numbers, worn, defaultPlayer, posture) -> numbers.withWorn(worn, defaultPlayer).withPosture(posture));

    /** Keeps every number within its limits: settings can come from another computer or from a command. */
    public DummySettings {
        DummyMob like = mob.map(DummyMob::of).orElse(null);
        boolean isPlayer = like != null && like.is(EntityTypes.PLAYER);
        if (!isPlayer || mobType != like.mobType() || !player.filter(DummySettings::isPlayerName).isPresent()) player = Optional.empty();
        if (isPlayer && player.isEmpty()) like = null;
        if (like == null) mob = Optional.empty(); // its mod may be gone
        if (!worn.isEmpty()) { // the rest comes from the pieces
            armor = isPlayer ? 0 : Preset.ZOMBIE_ARMOR;
            toughness = 0;
            protection = 0;
        }
        defaultPlayer &= !worn.isEmpty() && player.isPresent();
        if (player.isEmpty()) posture = DummyPosture.DEFAULT;
        // A mob can have less or more than the sliders go to, such as a boss of another mod.
        armor = limit(armor, like == null ? MAX_ARMOR : Math.max(MAX_ARMOR, like.armor()));
        toughness = limit(toughness, like == null ? MAX_TOUGHNESS : Math.max(MAX_TOUGHNESS, like.toughness()));
        protection = Mth.clamp(protection, 0, MAX_PROTECTION);
        resistance = Mth.clamp(resistance, 0, MAX_RESISTANCE);
        size = Mth.clamp(size, MIN_SIZE, MAX_SIZE);
        simulation &= DEFAULT_SIMULATION | CONSUME;
        fullSignal = Mth.clamp(fullSignal, MIN_SIGNAL, MAX_SIGNAL);
        health = like == null ? Mth.clamp(health, MIN_HEALTH, MAX_HEALTH) : Mth.clamp(health, Math.min(MIN_HEALTH, like.health()), Math.max(MAX_HEALTH, like.health()));
    }

    public static boolean isPlayerName(String name) {
        return !name.isEmpty() && StringUtil.isValidPlayerName(name);
    }

    private static float limit(float value, float most) {
        return Float.isFinite(value) ? Mth.clamp(value, 0, most) : 0;
    }

    /** The preset with these numbers, or null for Custom or a mob. */
    public Preset preset() {
        if (!worn.isEmpty()) return null;
        boolean isPlayer = player.isPresent();
        if (mob.isPresent() && !isPlayer) return null;
        for (Preset preset : Preset.values()) {
            if (preset.armor(isPlayer) == armor && preset.toughness == toughness && (isPlayer || !preset.isSet() || mobType == MobType.UNDEAD)) return preset;
        }
        return null;
    }

    /** The pose you see: only a decoration has one, and only while it looks like a player. */
    public DummyPose shownPose() {
        return decoration && lookLikeMob ? posture.pose() : DummyPose.STANDING;
    }

    /** The same with what it holds. */
    public DummyPosture shownPosture() {
        return posture.withPose(shownPose());
    }

    // ---------------- A copy with one thing changed ----------------

    /** A player puts it on. Otherwise it's a zombie with its real health, or the normal dummy. Protection and Resistance stay, so you can add them to a set. */
    public DummySettings withPreset(Preset preset) {
        if (!worn.isEmpty()) return (defaultPlayer ? withoutMob() : this).withWorn(DummyArmor.EMPTY).withPreset(preset);
        if (player.isPresent()) return withArmor(preset.armor(true), preset.toughness);
        DummySettings from = preset.isSet() ? withMobType(MobType.UNDEAD).withHealth(true, Preset.ZOMBIE_HEALTH)
                : withMobType(DEFAULT.mobType).withHealth(DEFAULT.simulated, DEFAULT.health);
        return from.withArmor(preset.armor(false), preset.toughness);
    }

    /** Everything about the target becomes like this mob, with its real health. */
    public DummySettings withMob(DummyMob mob) {
        return new DummySettings(mob.armor(), mob.toughness(), 0, 0, mob.mobType(), true, mob.health(), knockback, perks, durability, everyone, lookLikeMob, decoration, size, Optional.of(mob.id()), Optional.empty(), DummyArmor.EMPTY).withCape(cape).withFullSignal(fullSignal).withSimulation(simulation);
    }

    /** A real player with this name's skin. If it is a player already, only the skin changes. */
    public DummySettings withPlayer(String name) {
        DummyMob like = DummyMob.player();
        DummySettings from = player.isPresent() ? this : withMob(like).withWorn(worn);
        return new DummySettings(from.armor, from.toughness, from.protection, from.resistance, from.mobType, from.simulated, from.health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, Optional.of(like.id()), Optional.of(name), from.worn, false, from.posture, cape, fullSignal, simulation);
    }

    /** The same numbers, but it doesn't stand in for a mob or a player any more. */
    public DummySettings withoutMob() {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, Optional.empty(), Optional.empty(), worn).withCape(cape).withFullSignal(fullSignal).withSimulation(simulation);
    }

    public DummySettings withArmor(float armor, float toughness) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, player.isPresent() ? mob : Optional.empty(), player, DummyArmor.EMPTY, false, posture, cape, fullSignal, simulation);
    }

    public DummySettings withProtection(int protection) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, player.isPresent() ? mob : Optional.empty(), player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withResistance(int resistance) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, player.isPresent() ? mob : Optional.empty(), player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withMobType(MobType mobType) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, player.isPresent() ? mob : Optional.empty(), player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withHealth(boolean simulated, int health) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withKnockback(boolean knockback) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withPerks(boolean perks) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withDurability(boolean durability) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withEveryone(boolean everyone) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withLookLikeMob(boolean lookLikeMob) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withDecoration(boolean decoration) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withSize(int size) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    /** How it stands, and what is in its hand. */
    public DummySettings withPosture(DummyPosture posture) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withCape(boolean cape) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withSimulation(int simulation) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks,
                durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    public DummySettings withFullSignal(int fullSignal) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    /** Only the pieces themselves change. To put on custom armor or take it off, use withCustomArmor. */
    DummySettings withWorn(DummyArmor worn) {
        return withWorn(worn, defaultPlayer);
    }

    DummySettings withWorn(DummyArmor worn, boolean defaultPlayer) {
        return new DummySettings(armor, toughness, protection, resistance, mobType, simulated, health, knockback, perks, durability, everyone, lookLikeMob, decoration, size, mob, player, worn, defaultPlayer, posture, cape, fullSignal, simulation);
    }

    /** Copies of real armor. Like the armor buttons: the player puts them on, or else it becomes a zombie. Without any piece it is Standard again. */
    public DummySettings withCustomArmor(DummyArmor armor) {
        if (armor.isEmpty()) return worn.isEmpty() ? this : withPreset(Preset.STANDARD);
        DummySettings from = !worn.isEmpty() || player.isPresent() ? this : withPreset(Preset.IRON);
        return from.withWorn(armor);
    }

    /** The custom armor goes from the zombie to this player. Only energy shields that need a player see a difference in the armor itself. */
    public DummySettings withDefaultPlayer(String name) {
        return worn.isEmpty() || player.isPresent() ? this : withPlayer(name).withResistance(resistance).withWorn(worn, true);
    }

    /** The custom armor goes from the player to a zombie. */
    public DummySettings withZombie() {
        return worn.isEmpty() ? this : withoutMob().withPreset(Preset.IRON).withWorn(worn);
    }
}
