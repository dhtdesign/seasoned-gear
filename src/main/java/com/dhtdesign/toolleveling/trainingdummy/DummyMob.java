package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.MobType;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

/**
 * A mob that a Training Dummy can stand in for, with the numbers the game itself has for it. That works for mobs of other mods too.
 * What a mob only gets when it spawns (worn armor, more health on a harder difficulty) is not in there, and neither are rules in the
 * mob's own code. Those we know are done by hand: the sizes here, the rest in TrainingDummy.
 */
public record DummyMob(EntityType<?> type, int health, float armor, float toughness, float knockbackResistance, MobType mobType) {

    /** Null if there is no such mob, for example because its mod was removed. */
    public static DummyMob of(Identifier id) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
        return type == null || !DefaultAttributes.hasSupplier(type) ? null : read(type);
    }

    /** Every hostile mob and every animal in the game that is not on the blacklist in the config. Villagers, golems and the like are not in it. */
    public static List<DummyMob> all() {
        return BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> type.getCategory() != MobCategory.MISC && type != EntityTypes.WANDERING_TRADER && DefaultAttributes.hasSupplier(type))
                .map(DummyMob::read).filter(mob -> !mob.isBlacklisted()).toList();
    }

    @SuppressWarnings("unchecked") // only living entities have attributes
    private static DummyMob read(EntityType<?> type) {
        AttributeSupplier attributes = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type);
        double health = value(attributes, Attributes.MAX_HEALTH);
        double armor = value(attributes, Attributes.ARMOR);
        double knockbackResistance = value(attributes, Attributes.KNOCKBACK_RESISTANCE);
        // These get their numbers from their size. The biggest one that spawns.
        if (type == EntityTypes.SLIME) health = 16;
        if (type == EntityTypes.MAGMA_CUBE) {
            health = 16;
            armor = 12;
        }
        if (type == EntityTypes.SULFUR_CUBE) health = 8;
        if (type == EntityTypes.ENDER_DRAGON) knockbackResistance = 1;
        // Each one gets 15 to 30 when it spawns.
        if (type == EntityTypes.HORSE || type == EntityTypes.DONKEY || type == EntityTypes.MULE || type == EntityTypes.LLAMA || type == EntityTypes.TRADER_LLAMA) health = 30;
        return new DummyMob(type, Math.max(1, (int) Math.ceil(health)), (float) armor, (float) value(attributes, Attributes.ARMOR_TOUGHNESS),
                (float) knockbackResistance, mobType(type));
    }

    private static double value(AttributeSupplier attributes, Holder<Attribute> attribute) {
        return attributes.hasAttribute(attribute) ? attribute.value().sanitizeValue(attributes.getBaseValue(attribute)) : 0;
    }

    private static MobType mobType(EntityType<?> type) {
        if (is(type, EntityTypeTags.SENSITIVE_TO_SMITE)) return MobType.UNDEAD;
        if (is(type, EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) return MobType.ARTHROPOD;
        if (is(type, EntityTypeTags.SENSITIVE_TO_IMPALING)) return MobType.AQUATIC;
        return MobType.NORMAL;
    }

    private static boolean is(EntityType<?> type, TagKey<EntityType<?>> tag) {
        return type.builtInRegistryHolder().is(tag);
    }

    public Identifier id() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }

    /** A real player without armor. Not in the list of all mobs: you type a name for it. */
    public static DummyMob player() {
        return read(EntityTypes.PLAYER);
    }

    /** The config has IDs of mobs and of whole mods. */
    public boolean isBlacklisted() {
        List<? extends String> blacklist = ToolConfig.TRAINING_DUMMY_MOB_BLACKLIST.get();
        return blacklist.contains(id().toString()) || blacklist.contains(id().getNamespace());
    }

    public boolean is(EntityType<?> other) {
        return type == other;
    }

    public boolean is(TagKey<EntityType<?>> tag) {
        return is(type, tag);
    }

    /** An animal or a player, not a monster. Some perks only work on monsters. */
    public boolean isAnimal() {
        return type.getCategory().isFriendly();
    }

    @SuppressWarnings("unchecked") // only living entities have attributes
    private boolean flies() {
        // These fly without the attribute for it.
        if (is(EntityTypes.BAT) || is(EntityTypes.PHANTOM) || is(EntityTypes.VEX) || is(EntityTypes.BLAZE) || is(EntityTypes.ENDER_DRAGON)) return true;
        return DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type).hasAttribute(Attributes.FLYING_SPEED);
    }

    // ---------------- A dummy in its shape ----------------

    /** Its neck and its body. You hit its parts instead (DummyPart); this is for sweeps and the like. */
    private static final EntityDimensions DRAGON_SIZE = EntityDimensions.scalable(5, 3).withEyeHeight(1.5F);
    /** With its tentacles, or you could hardly reach it. Minecraft's own box is only around the body. */
    private static final EntityDimensions GHAST_SIZE = EntityDimensions.scalable(4, 7.5F).withEyeHeight(5.6F);
    /** With its wings. Only the end of the tail may stick into something. */
    private static final EntityDimensions DRAGON_ROOM = EntityDimensions.scalable(13, 7);

    /** Slimes and the like: the size they have in the game's own code. 0 for any other mob. */
    public int cubeSize() {
        if (is(EntityTypes.SLIME) || is(EntityTypes.MAGMA_CUBE)) return 4;
        return is(EntityTypes.SULFUR_CUBE) ? 2 : 0;
    }

    /** How many blocks above the ground it floats: 1 for mobs that fly, more when something hangs below them. */
    public float lift() {
        if (is(EntityTypes.HAPPY_GHAST)) return 2.75F;
        if (is(EntityTypes.SQUID) || is(EntityTypes.GLOW_SQUID)) return 1.3F; // it stands on its tentacles
        return flies() ? 1 : 0;
    }

    /** The space below it is for its tentacles, not only air. */
    public boolean hangsDown() {
        return is(EntityTypes.HAPPY_GHAST) || is(EntityTypes.SQUID) || is(EntityTypes.GLOW_SQUID);
    }

    /** How big a dummy in its shape is. Its eyes are higher when it flies. */
    public EntityDimensions size() {
        EntityDimensions size = sizeOnGround();
        return lift() == 0 ? size : size.withEyeHeight(size.eyeHeight() + lift());
    }

    private EntityDimensions sizeOnGround() {
        if (is(EntityTypes.ENDER_DRAGON)) return DRAGON_SIZE;
        if (is(EntityTypes.GHAST)) return GHAST_SIZE;
        if (is(EntityTypes.PUFFERFISH)) return type.getDimensions().scale(0.5F); // not blown up
        return cubeSize() > 0 ? type.getDimensions().scale(cubeSize()) : type.getDimensions();
    }

    /** The free space it needs. */
    public EntityDimensions room() {
        return is(EntityTypes.ENDER_DRAGON) ? DRAGON_ROOM : sizeOnGround();
    }

    public boolean deflectsProjectiles() {
        return is(type, EntityTypeTags.DEFLECTS_PROJECTILES);
    }

    /** Undead mobs ignore poison because of their mob type. */
    public boolean ignores(Holder<MobEffect> effect) {
        if (is(EntityTypes.WITHER) || is(EntityTypes.ENDER_DRAGON)) return true;
        if (effect.is(MobEffects.POISON)) return is(EntityTypes.SPIDER) || is(EntityTypes.CAVE_SPIDER) || is(EntityTypes.NAUTILUS);
        if (effect.is(MobEffects.WEAKNESS)) return is(EntityTypes.PARCHED);
        return effect.is(MobEffects.WITHER) && is(EntityTypes.WITHER_SKELETON);
    }
}
