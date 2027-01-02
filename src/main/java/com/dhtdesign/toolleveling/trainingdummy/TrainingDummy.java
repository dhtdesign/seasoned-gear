package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.advancement.AdvancementEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.mixin.ServerLevelAccessor;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyHitPayload;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyStatePayload;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModEntities;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tools.bow.BowPerkEvents;
import com.dhtdesign.toolleveling.tools.bow.RicochetArrow;
import com.dhtdesign.toolleveling.tools.spear.SpearEvents;
import com.dhtdesign.toolleveling.tools.sword.SwordPerkEvents;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.Preset;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBolts;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.WindCharge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * The Training Dummy: takes hits like a mob, with Minecraft's own damage calculation, and counts them for each player.
 *
 * - It never dies. At zero health a dummy with Simulated Health falls over and stands up again; Minecraft never sees a kill, so
 *   there is no XP, loot, advancement or kill statistic. Perks that need a kill are told directly (defeat).
 * - Only damage from players counts, and fire, poison and wither on a dummy that a player hit just before.
 * - Perks tell it how much of a hit came from them: perk and perkHit.
 * - It counts as hostile (Enemy), because many perks only work on hostile mobs. No mob ever attacks it.
 */
public class TrainingDummy extends LivingEntity implements Enemy {

    /** The most health Minecraft allows. Enough for any single hit on a dummy with Unlimited Health. */
    private static final double UNLIMITED_HEALTH = 1024;
    /** Fire and poison count for the last player who hit the dummy, for this many ticks after the hit. */
    private static final int OVER_TIME_TICKS = 200;
    /** Damage over time: it counts for the last attacker, but not as a hit. Modpacks can add the damage types of other mods. */
    private static final TagKey<DamageType> LASTING_DAMAGE =
            TagKey.create(Registries.DAMAGE_TYPE, ToolLeveling.id("training_dummy_lasting_damage"));
    /** While someone is hitting, this often they get new numbers (the current DPS drops when you stop). */
    private static final int UPDATE_TICKS = 10;
    /** A pushed dummy goes back to its place this long after the last push. */
    private static final int RETURN_TICKS = 100;
    /** The statistics of more players than this are not kept. */
    private static final int MOST_SESSIONS = 16;

    private static final EntityDataAccessor<Boolean> SIMULATED = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.BOOLEAN);
    /** The world time at which it stands up again. 0 = it's standing. */
    private static final EntityDataAccessor<Long> DOWN_UNTIL = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.LONG);
    /** How long the last defeat took, in ticks. */
    private static final EntityDataAccessor<Integer> DEFEAT_TICKS = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.INT);
    /** The last hit's damage, for how much it wobbles. */
    private static final EntityDataAccessor<Float> LAST_DAMAGE = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.FLOAT);

    /** The ID of the mob it looks like, or empty when it looks like a dummy. */
    private static final EntityDataAccessor<String> LOOK = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.STRING);
    /** The armor button whose set the mob it looks like wears, or one of the two below. */
    private static final EntityDataAccessor<Integer> WORN = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.INT);
    private static final int NOTHING = -1;
    /** Custom armor: what is in the dummy's own armor slots. */
    private static final int COPIES = -2;
    /** The name of the player whose skin it has when it looks like one. */
    private static final EntityDataAccessor<Boolean> CAPE = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> PLAYER = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.STRING);
    /** The place in DummyPose of the pose you see. What it holds is in the dummy's own hand. */
    private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.INT);
    /** The numbers of the custom pose, while it has that one. */
    private static final EntityDataAccessor<DummyShape> SHAPE = SynchedEntityData.defineId(TrainingDummy.class, DummyShape.SERIALIZER);
    /** It can't be hit and shows no texts. */
    private static final EntityDataAccessor<Boolean> DECORATION = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.BOOLEAN);
    /** From its own place to where it sits: forwards on the lower half of stairs, or up on a cushion. */
    private static final EntityDataAccessor<Vector3fc> SEAT = SynchedEntityData.defineId(TrainingDummy.class, EntityDataSerializers.VECTOR3);
    private static final float MIN_CLICK_SIZE = 0.4F;
    /** How often it looks whether there is space for the shape of its mob. */
    private static final int LOOK_TICKS = 20;
    /** The same for a decoration. There can be hundreds of them, and the blocks around one don't change much. */
    private static final int DECORATION_LOOK_TICKS = 60;
    /** How often a decoration that stands still does everything that Minecraft does for a mob. */
    private static final int REST_TICKS = 20;

    /** From the ground to the bottom of the head. */
    private static final double NECK = 1.5;
    /** Longer than any weapon reaches, and the farthest that the space of one dummy can touch another. */
    private static final double REACH = 16;
    /** Minecraft lets arrows hit this far beside a mob. */
    private static final double ARROW_MARGIN = 0.3;

    /** Closer together than this, the texts of two dummies could cover each other. */
    private static final double CROWD_DISTANCE = 3.5;

    /** Stairs are a seat when it looks away from their high half, up to this far to the side. */
    private static final float SEAT_ANGLE = 50;
    /** From the high half of stairs to the back of whoever sits there, and from the back to the middle of the body. */
    private static final double BEHIND_BACK = 0.12;
    private static final double HALF_BODY = 0.13;

    private static final PartEntity<?>[] NO_PARTS = {};

    /** The mob it looks like right now, on both sides. Null = a dummy. */
    private DummyMob look;
    /** The same as SEAT, or null in its own place. Minecraft asks for the box in its own constructor, before there is anything here. */
    private Vec3 seat;
    /** Only in the world while it looks like the dragon and is no decoration. */
    private final DummyPart[] parts;
    /** On the client the dummy gets its ID after it is made, and the one in the window's preview never does. */
    private boolean hasId;
    /** The part that is being hit right now. */
    private DummyPart hitPart;
    /** While it moves, its box is on the ground. */
    private boolean moving;
    /** Until this tick a decoration doesn't rest: something about it is new. */
    private int busyUntil = 3;

    // Server
    private DummySettings settings = DummySettings.DEFAULT;
    private DummyMob mob;
    private UUID owner;
    private String ownerName = "";
    private Map<UUID, DummySession> sessions = new LinkedHashMap<>();
    private long downTime;
    private long downSince;
    private Vec3 home;
    private long lastPush;
    private UUID lastAttacker;
    private long lastAttack;
    private UUID criticalBy;
    private boolean luckyCritical;
    private long criticalTime;
    /** Custom armor can give health, but only from the next tick on. Then a dummy with new settings gets full health again. */
    private boolean refill;
    /** Wears the custom armor too when the target is a player, from the first hit of a session until its end. */
    private DummyStandIn standIn;

    // The hit that is being worked out right now
    private ServerPlayer hitter;
    private boolean overTime;
    private double perkFactor;
    /** Like perkFactor, for each DummyReport.Bonus. */
    private final double[] bonusFactors = new double[DummyReport.Bonus.values().length];
    private boolean wholeHitFromPerk;
    /** What an energy shield of another mod took of it. */
    private float shieldDamage;
    private float incoming, armorLoss, protectionLoss, resistanceLoss;
    private boolean bleeding;
    /** Whose lightning bolt is striking it. Minecraft's damage doesn't say. */
    private ServerPlayer lightningBy;
    /** The last projectile that hit the dummy itself, and when: its blast belongs to the same hit. */
    private UUID lastProjectile;
    private long lastProjectileTime;

    public void bleed(ServerLevel level, ServerPlayer player, float amount) {
        if (!settings.enabled(DummySettings.OILS) || !settings.enabled(DummySettings.STATUS)) return;
        bleeding = true;
        try {
            hurtServer(level, com.dhtdesign.toolleveling.oil.WeaponOils.bleedSource(player), amount);
        } finally {
            bleeding = false;
        }
    }

    public void oilRoll(ServerPlayer player, com.dhtdesign.toolleveling.oil.OilType oil, boolean rolled, boolean applied) {
        DummySession session = sessions.get(player.getUUID());
        if (session == null) return;
        DummyReport report = session.report();
        report.oilAttempts[oil.ordinal()]++;
        if (applied) report.oilActivations[oil.ordinal()]++;
        else if (rolled) report.oilResisted[oil.ordinal()]++;
    }

    private void recordAttack(DummyReport report, DamageSource source, float damage, float shield, float perk, boolean crit) {
        boolean blast = isBlast(source);
        Projectile shot = !blast && source.getDirectEntity() instanceof Projectile p ? p : null;
        DummyReport.Kind kind = blast ? DummyReport.Kind.BLAST : shot != null ? DummyReport.Kind.SHOT
                : source.is(DamageTypeTags.IS_LIGHTNING) ? DummyReport.Kind.LIGHTNING : DummyReport.Kind.HIT;
        float oil = 0;
        float bolt = 0;
        for (DummyReport.Bonus bonus : DummyReport.Bonus.values()) {
            // A bounce has its own fixed damage, whatever was added before
            float part = source.getDirectEntity() instanceof RicochetArrow ? 0 : (float) ((damage - shield) * (1 - 1 / bonusFactors[bonus.ordinal()]));
            report.bonuses[bonus.ordinal()] += part;
            if (bonus.isOil()) oil += part;
            else bolt += part;
        }
        DummyFlight flight = shot == null ? null : DummyFlight.of(shot);
        ItemStack ammo = source.getDirectEntity() instanceof AbstractArrow arrow ? arrow.getPickupItemStackOrigin()
                : shot instanceof ItemSupplier item ? item.getItem() : ItemStack.EMPTY;
        ItemStack weapon = weaponOf(source);
        // Keep history bounded even for modded gear with large inventories.
        report.add(new DummyReport.Hit(weapon.isEmpty() ? ItemStack.EMPTY : new ItemStack(weapon.getItem()),
                ammo.isEmpty() ? ItemStack.EMPTY : new ItemStack(ammo.getItem()), crit, kind,
                flight != null ? (float) flight.origin().distanceTo(position()) : shot == null ? hitter.distanceTo(this) : -1,
                flight == null ? -1 : (level().getGameTime() - flight.tick()) / 20f,
                flight == null ? -1 : flight.speed(), shot == null ? -1 : (float) shot.getDeltaMovement().length() * 20,
                incoming, armorLoss, protectionLoss, resistanceLoss, shield, perk, oil, bolt, damage));
    }

    /** Any explosion, and the splash of a Fragmentation Bolt. */
    private static boolean isBlast(DamageSource source) {
        return source.is(DamageTypeTags.IS_EXPLOSION) || SpecialBolts.isAreaDamage(source);
    }

    /** Lightning that a player called, such as with Channeling, counts for that player. */
    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {
        lightningBy = bolt.getCause();
        try {
            super.thunderHit(level, bolt);
        } finally {
            lightningBy = null;
        }
    }

    // Client: the animation
    private int wobbleTick = -1000;
    private float wobbleX;
    private float wobbleZ = 1;
    private float fall;
    private float fallBefore;
    private boolean crowded;

    public TrainingDummy(EntityType<? extends TrainingDummy> type, Level level) {
        super(type, level);
        parts = DummyPart.all(this);
        if (!level.isClientSide()) setId(getId()); // for the parts. The client doesn't have an ID yet: it calls setId itself
    }

    public static AttributeSupplier attributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, UNLIMITED_HEALTH).build();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SIMULATED, false).define(DOWN_UNTIL, 0L).define(DEFEAT_TICKS, 0).define(LAST_DAMAGE, 0F).define(LOOK, "").define(WORN, NOTHING).define(DECORATION, false).define(PLAYER, "").define(POSE, 0).define(SEAT, new Vector3f()).define(SHAPE, DummyShape.DEFAULT).define(CAPE, false);
    }

    // ---------------- Settings and owner ----------------

    public DummySettings settings() {
        return settings;
    }

    public void setOwner(Player player) {
        owner = player.getUUID();
        ownerName = player.getScoreboardName();
    }

    /** The owner and operators, or everyone when the owner chose that. A dummy from a command has no owner. */
    public boolean canChange(ServerPlayer player) {
        return settings.everyone() || isOwner(player);
    }

    private boolean isOwner(ServerPlayer player) {
        return owner == null || owner.equals(player.getUUID()) || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    /** From the window, where the armor itself and the pose aren't sent along. */
    public void change(ServerPlayer player, DummySettings wanted, boolean keepsArmor) {
        if (keepsArmor) wanted = wanted.withWorn(settings.worn(), settings.defaultPlayer() && settings.player().equals(wanted.player()));
        change(player, wanted.withPosture(settings.posture()));
    }

    /** A player changed something in the window. Another mob type needs another entity: then this one is replaced. */
    public void change(ServerPlayer player, DummySettings wanted) {
        if (!canChange(player)) return;
        if (!isOwner(player)) wanted = wanted.withEveryone(settings.everyone());
        DummyMob newMob = wanted.mob().map(DummyMob::of).orElse(null);
        if (newMob != null && newMob.isBlacklisted()) {
            sendState(player, getId(), false); // the window goes back to what it really is
            return;
        }
        if (newMob != null && wanted.player().isEmpty()) {
            // The numbers of a mob come from the server's own game: another mod can change them there. Only its health can be changed.
            DummySettings real = wanted.withMob(newMob);
            wanted = newMob.equals(mob) ? real.withHealth(wanted.simulated(), wanted.health()) : real;
        }
        if (wanted.equals(settings)) return;
        TrainingDummy dummy = this;
        if (wanted.mobType() != settings.mobType()) {
            dummy = replacement(wanted.mobType());
            if (dummy == null) return;
        }
        dummy.setSettings(wanted);
        dummy.sendToViewers(getId());
    }

    /** Everything that hits depend on is set the way Minecraft expects it on a mob, so its own calculation does the rest. */
    public void setSettings(DummySettings settings) {
        boolean clearStatuses = this.settings.enabled(DummySettings.STATUS) && !settings.enabled(DummySettings.STATUS)
                || this.settings.enabled(DummySettings.OILS) && !settings.enabled(DummySettings.OILS);
        this.settings = settings;
        busyUntil = tickCount + 3; // the game looks for new armor and items while it ticks
        mob = settings.mob().map(DummyMob::of).orElse(null);
        if (!(level() instanceof ServerLevel level)) return;
        entityData.set(SIMULATED, settings.simulated());
        entityData.set(DECORATION, settings.decoration());
        setBase(Attributes.MAX_HEALTH, settings.simulated() ? settings.health() : UNLIMITED_HEALTH);
        setBase(Attributes.ARMOR, settings.armor());
        setBase(Attributes.ARMOR_TOUGHNESS, settings.toughness());
        Preset preset = settings.preset();
        setBase(Attributes.KNOCKBACK_RESISTANCE, mob != null && settings.player().isEmpty() ? mob.knockbackResistance() : preset != null ? preset.knockbackResistance : 0);
        if (clearStatuses) removeAllEffects();
        if (!settings.enabled(DummySettings.FIRE)) clearFire();
        if (mob != null || settings.decoration()) {
            clearFire();
            removeAllEffects();
        }

        dress(level);
        applyResistance();

        if (settings.decoration() || !settings.enabled(DummySettings.OILS) || !settings.enabled(DummySettings.STATUS))
            com.dhtdesign.toolleveling.oil.WeaponOils.clearDummy(this);
        if (isDown()) standUp();
        else setHealth(getMaxHealth());
        refill = !settings.worn().isEmpty();
        updateLook();
    }

    /** Puts on fresh copies of the custom armor. Minecraft counts them like armor on any mob. */
    private void dress(ServerLevel level) {
        standIn = null; // it would still wear the old ones
        for (EquipmentSlot slot : DummyArmor.SLOTS) setItemSlot(slot, settings.worn().piece(slot).copy());
        setItemSlot(EquipmentSlot.MAINHAND, settings.shownPosture().shownRight().copy());
        setItemSlot(EquipmentSlot.OFFHAND, settings.shownPosture().shownLeft().copy());
        if (settings.protection() == 0) return;
        // The slider: Protection only works from something that is worn. Paper has no armor of its own, and the renderer doesn't show it.
        ItemStack paper = new ItemStack(Items.PAPER);
        paper.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION), settings.protection());
        setItemSlot(EquipmentSlot.CHEST, paper);
    }

    /** Real armor from a dispenser would be lost. */
    @Override
    protected boolean canDispenserEquipIntoSlot(EquipmentSlot slot) {
        return false;
    }

    private void setBase(Holder<Attribute> attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    private void applyResistance() {
        removeEffect(MobEffects.RESISTANCE);
        if (settings.resistance() > 0) {
            addEffect(new MobEffectInstance(MobEffects.RESISTANCE, MobEffectInstance.INFINITE_DURATION, settings.resistance() - 1, false, false));
        }
    }

    /** The same dummy as another entity type, at the same place with the same statistics. */
    private TrainingDummy replacement(DummySettings.MobType mobType) {
        TrainingDummy dummy = new TrainingDummy(ModEntities.trainingDummy(mobType), level());
        dummy.snapTo(getX(), getY(), getZ(), getYRot(), 0);
        dummy.setCustomName(getCustomName());
        dummy.owner = owner;
        dummy.ownerName = ownerName;
        dummy.sessions = sessions;
        dummy.downTime = isDown() ? downTime + level().getGameTime() - downSince : downTime;
        dummy.home = home;
        dummy.lastPush = lastPush;
        if (!level().addFreshEntity(dummy)) return null;
        discard();
        return dummy;
    }

    /** The item with this dummy's settings and name. */
    public ItemStack asItem() {
        ItemStack stack = new ItemStack(ModItems.TRAINING_DUMMY.get());
        if (!settings.equals(DummySettings.DEFAULT)) stack.set(ModComponents.TRAINING_DUMMY.get(), settings);
        if (hasCustomName()) stack.set(DataComponents.CUSTOM_NAME, getCustomName());
        return stack;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("settings", DummySettings.CODEC, settings);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
        output.putString("owner_name", ownerName);
        output.storeNullable("home", Vec3.CODEC, home);
    }

    /** Statistics are not saved. A dummy that was down is standing again. */
    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        ownerName = input.getStringOr("owner_name", "");
        home = input.read("home", Vec3.CODEC).orElse(null);
        DummySettings saved = input.read("settings", DummySettings.CODEC).orElse(DummySettings.DEFAULT);
        setSettings(saved.mobType() == mobTypeOf(getType()) ? saved : saved.withMobType(mobTypeOf(getType())));
    }

    private static DummySettings.MobType mobTypeOf(EntityType<?> type) {
        for (DummySettings.MobType mobType : DummySettings.MobType.values()) {
            if (ModEntities.trainingDummy(mobType) == type) return mobType;
        }
        return DummySettings.MobType.NORMAL;
    }

    // ---------------- Taking a hit ----------------

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) { // the /kill command, or it fell out of the world
            discard();
            return true;
        }
        if (isDown() || settings.decoration()) return false;
        if (source.is(DamageTypeTags.IS_FIRE) && !settings.enabled(DummySettings.FIRE)) return false;
        if (!settings.enabled(DummySettings.STATUS) && source.is(LASTING_DAMAGE) && !source.is(DamageTypeTags.IS_FIRE)) return false;
        if (!settings.enabled(DummySettings.AMMO) && source.is(DamageTypeTags.IS_EXPLOSION)
                && source.getDirectEntity() instanceof AbstractArrow arrow
                && com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem.isBolt(arrow.getPickupItemStackOrigin())) return false;
        incoming = damage;
        armorLoss = protectionLoss = resistanceLoss = 0;
        hitter = source.getEntity() instanceof ServerPlayer player ? player : lightningBy;
        if (hitter == null) {
            overTime = true;
            hitter = lastAttackerFor(level, source);
            if (hitter == null) return false;
        } else {
            // Other mods can name the player for every tick of it. Without a hit before, the first one counts as the hit.
            overTime = bleeding || source.is(LASTING_DAMAGE) && hitter.getUUID().equals(lastAttacker) && level.getGameTime() - lastAttack <= OVER_TIME_TICKS;
        }
        // A new session is a new test: without the damage of the last one, unless somebody else is still fighting it.
        if (!overTime && settings.simulated() && !isFighting()) setHealth(getMaxHealth());
        if (blocksArrows(source)) {
            hitter.sendSystemMessage(Component.translatable("toolleveling.training_dummy.no_arrows" + (isLike(EntityTypes.WITHER) ? "_wither" : ""), mob.type().getDescription()), true);
            hitter = null;
            return false;
        }
        if (isLike(EntityTypes.ENDER_DRAGON) && source.is(DamageTypeTags.IS_LIGHTNING)) { // the real one ignores it
            hitter = null;
            return false;
        }
        if (isLike(EntityTypes.ENDER_DRAGON) && !(isDragon() ? hitPart != null && hitPart.takesFullDamage() : hitsHead(source))) damage = damage / 4 + Math.min(damage, 1); // Minecraft's own rule
        perkFactor = 1;
        Arrays.fill(bonusFactors, 1);
        wholeHitFromPerk = false;
        // Every test starts with fresh copies: an energy shield of another mod, for example, is full again.
        if (!settings.worn().isEmpty() && !isFighting()) dress(level);
        try {
            float left = throughShield(level, source, damage);
            boolean hurt = left >= 0 && super.hurtServer(level, source, left);
            if (hurt && left < damage) lastHurt = Math.max(lastHurt, damage); // quick hits after this one are compared with all of it
            if (shieldDamage > 0) countHit(source, 0); // nothing got through
            if (settings.simulated() && getHealth() <= 0) defeat(level, source);
            else if (!settings.simulated()) setHealth(getMaxHealth());
            return hurt;
        } finally {
            hitter = null;
            shieldDamage = 0;
        }
    }

    /** Mobs don't get the shields that other mods make for players, so only a player as the target does. Returns what is left of the hit, negative = nothing. */
    private float throughShield(ServerLevel level, DamageSource source, float damage) {
        shieldDamage = 0;
        if (settings.worn().isEmpty() || settings.player().isEmpty()) return damage;
        if (standIn == null) standIn = new DummyStandIn(level, this);
        DummyStandIn.Result result = standIn.take(level, source, damage);
        shieldDamage = result.taken();
        if (shieldDamage > 0 && result.passed() < 0) playSound(SoundEvents.SHIELD_BLOCK.value(), 0.5F, 1.4F);
        return result.passed();
    }

    /** Whose fire, poison, wither or other lasting damage this is. Null for anything else that hurts the dummy: that doesn't count. */
    private ServerPlayer lastAttackerFor(ServerLevel level, DamageSource source) {
        if (lastAttacker == null || level.getGameTime() - lastAttack > OVER_TIME_TICKS) return null;
        if (!source.is(LASTING_DAMAGE)) return null;
        return level.getServer().getPlayerList().getPlayer(lastAttacker);
    }

    /** Minecraft is done with this hit: this much damage is left after armor, enchantments and effects. */
    @Override
    public void onDamageTaken(DamageContainer container) {
        super.onDamageTaken(container);
        armorLoss = container.getReduction(DamageContainer.Reduction.ARMOR);
        protectionLoss = container.getReduction(DamageContainer.Reduction.ENCHANTMENTS);
        resistanceLoss = container.getReduction(DamageContainer.Reduction.MOB_EFFECTS);
        countHit(container.getSource(), container.getInflictedDamage());
    }

    /** Into the statistics, and to the player as a number. What a shield took counts too. */
    private void countHit(DamageSource source, float healthDamage) {
        float shield = shieldDamage;
        float damage = healthDamage + shield;
        shieldDamage = 0;
        if (hitter == null || damage <= 0) return;
        long now = clock();
        DummySession session = sessions.computeIfAbsent(hitter.getUUID(), id -> new DummySession((int) Math.round(ToolConfig.TRAINING_DUMMY_SESSION_SECONDS.get() * 20)));
        float perkPart = 0;
        boolean critical = false;
        boolean newSession = false;
        boolean newWeapon = false;
        if (overTime) {
            if (session.overTime(now, damage)) {
                DummyReport report = session.report();
                if (bleeding) report.bleed += damage;
                else if (source.is(DamageTypeTags.IS_FIRE)) report.fire += damage;
                else if (source.is(DamageTypes.WITHER)) report.wither += damage;
                else if (source.is(DamageTypes.MAGIC)) report.magic += damage;
                else report.other += damage;
            }
        } else {
            perkPart = wholeHitFromPerk ? healthDamage : (float) (healthDamage * (1 - 1 / perkFactor));
            boolean blast = isBlast(source);
            Entity direct = source.getDirectEntity();
            long time = level().getGameTime();
            // A bolt that hit the dummy and then exploded is one hit
            boolean sameHit = blast && direct != null && direct.getUUID().equals(lastProjectile) && time == lastProjectileTime && session.isActive(now);
            if (!blast && direct instanceof Projectile) {
                lastProjectile = direct.getUUID();
                lastProjectileTime = time;
            }
            critical = !wholeHitFromPerk && !blast && isCritical(source);
            if (sameHit) session.blast(now, damage, perkPart);
            else newSession = session.hit(now, damage, perkPart, critical);
            recordAttack(session.report(), source, damage, shield, perkPart, critical);
            if (newSession || !wholeHitFromPerk && !source.is(DamageTypeTags.IS_LIGHTNING)) newWeapon = session.usedWeapon(weaponOf(source));
            if (!sameHit && level() instanceof ServerLevel level) DummySignal.send(level, home == null ? position() : home, DummySignal.strength(damage, settings.fullSignal()));
            lastAttacker = hitter.getUUID();
            lastAttack = level().getGameTime();
            entityData.set(LAST_DAMAGE, damage);
            AdvancementEvents.onDummyHit(hitter, this, damage);
        }
        if (sessions.size() > MOST_SESSIONS) sessions.remove(sessions.keySet().iterator().next());
        PacketDistributor.sendToPlayer(hitter, new DummyHitPayload(getId(), damage, perkPart, shield, critical, critical && luckyCritical && source.getDirectEntity() == hitter, session.stats(now), newSession ? Optional.of(session.before()) : Optional.empty(),
                newSession || newWeapon ? Optional.of(session.weapons()) : Optional.empty()));
    }

    /** The sword, the bow behind an arrow, or the potion itself. Empty for a fist. */
    private static ItemStack weaponOf(DamageSource source) {
        ItemStack weapon = source.getWeaponItem();
        if (weapon == null && source.getDirectEntity() instanceof ItemSupplier thrown) weapon = thrown.getItem();
        return weapon == null ? ItemStack.EMPTY : weapon;
    }

    private boolean isCritical(DamageSource source) {
        if (source.getDirectEntity() instanceof AbstractArrow arrow) return arrow.isCritArrow();
        return source.getDirectEntity() == hitter && hitter.getUUID().equals(criticalBy) && criticalTime == level().getGameTime();
    }

    /**
     * Whether this player's hit, right now, is a critical one.
     *
     * @param lucky a random critical hit, without jumping
     */
    public void markCritical(Player player, boolean critical, boolean lucky) {
        luckyCritical = lucky;
        criticalBy = critical ? player.getUUID() : null;
        criticalTime = level().getGameTime();
    }

    // ---------------- Like a real mob ----------------

    /** The mob it stands in for, or null. */
    public DummyMob mob() {
        return mob;
    }

    public boolean isLike(EntityType<?> type) {
        return mob != null && mob.is(type);
    }

    /** An Enderman teleports away from everything that flies. The Wither has a shield at half health or less. A thrown trident is an arrow too. */
    private boolean blocksArrows(DamageSource source) {
        if (isLike(EntityTypes.ENDERMAN)) return source.is(DamageTypeTags.IS_PROJECTILE);
        return isLike(EntityTypes.WITHER) && settings.simulated() && getHealth() <= getMaxHealth() / 2
                && (source.getDirectEntity() instanceof AbstractArrow || source.getDirectEntity() instanceof WindCharge);
    }

    /** The Breeze sends arrows back. */
    @Override
    public ProjectileDeflection deflection(Projectile projectile) {
        return mob != null && mob.deflectsProjectiles() && !(projectile instanceof AbstractWindCharge) ? ProjectileDeflection.REVERSE : super.deflection(projectile);
    }

    // ---------------- The shape of the mob ----------------

    /** The mob it looks like right now, or null when it looks like a dummy. */
    public DummyMob look() {
        return look;
    }

    /** Takes the shape of its mob or player, or of a zombie in armor, or becomes a dummy again when a block or another dummy is in the way. */
    private void updateLook() {
        if (!isAddedToLevel()) return; // still loading: the blocks around it may not be there yet
        if (mob != null && mob.isBlacklisted()) { // the config was changed, or it came from an item or an older world
            setSettings(settings.withoutMob());
            sendToViewers(getId());
            return;
        }
        DummyMob wanted = wantedLook(settings);
        float size = settings.decoration() ? settings.size() / 100F : 1;
        boolean change = wanted != null && hasSpace(wanted, size);
        if (!change && !hasSpace(null, size)) size = 1;
        setBase(Attributes.SCALE, size);
        setLook(change ? wanted : null, settings);
        updateSeat();
    }

    /** A player as a decoration sits on what is there: a cushion, or the lower half of stairs. On stairs it also turns to look straight ahead. */
    private void updateSeat() {
        Vec3 found = Vec3.ZERO;
        if (isDecoration() && look != null && look.is(EntityTypes.PLAYER)) {
            double cushion = cushionAt(position());
            Direction ahead = cushion == 0 && (pose().needsSeat() || pose() == DummyPose.CUSTOM && shape().sits()) ? stairsAhead() : null;
            if (ahead == null) {
                found = new Vec3(0, cushion, 0);
            } else {
                found = Vec3.ZERO.relative(ahead, BEHIND_BACK + HALF_BODY * getScale()).add(0, -0.5, 0);
                found = found.add(0, cushionAt(position().add(found)), 0);
                if (getYRot() != ahead.toYRot()) setYRot(ahead.toYRot());
            }
        }
        entityData.set(SEAT, found.toVector3f());
    }

    /** How high the cushion at this place is, or 0 without one. */
    private double cushionAt(Vec3 place) {
        AABB area = AABB.ofSize(place, 0.1, 0.1, 0.1);
        return level().getEntitiesOfClass(Cushion.class, area, cushion -> Math.abs(cushion.getY() - place.y) < 0.05).stream().mapToDouble(Cushion::getBbHeight).max().orElse(0);
    }

    /** Where someone who sits on the stairs below it looks, or null if there are none or it looks another way. */
    private Direction stairsAhead() {
        BlockPos pos = BlockPos.containing(getX(), getY() - 0.1, getZ());
        BlockState state = level().getBlockState(pos);
        if (!(state.getBlock() instanceof StairBlock) || state.getValue(StairBlock.HALF) != Half.BOTTOM || Math.abs(getY() - pos.getY() - 1) > 0.01) return null;
        StairsShape shape = state.getValue(StairBlock.SHAPE);
        if (shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT) return null; // too narrow
        Direction ahead = state.getValue(StairBlock.FACING).getOpposite();
        return Mth.degreesDifferenceAbs(getYRot(), ahead.toYRot()) <= SEAT_ANGLE ? ahead : null;
    }

    /** What it should look like, or null for the normal dummy. With one of the armor buttons or custom armor it is a zombie that wears the set. */
    private static DummyMob wantedLook(DummySettings settings) {
        if (!settings.lookLikeMob()) return null;
        return wearsSet(settings) && settings.player().isEmpty() ? DummyMob.of(EntityType.getKey(EntityTypes.ZOMBIE)) : settings.mob().map(DummyMob::of).orElse(null);
    }

    private static boolean wearsSet(DummySettings settings) {
        return !settings.worn().isEmpty() || settings.preset() != null && settings.preset().isSet();
    }

    private void setLook(DummyMob mob, DummySettings settings) {
        entityData.set(WORN, mob == null || !wearsSet(settings) ? NOTHING : settings.worn().isEmpty() ? settings.preset().ordinal() : COPIES);
        entityData.set(PLAYER, settings.player().orElse(""));
        entityData.set(CAPE, settings.cape());
        DummyPose pose = mob != null && mob.is(EntityTypes.PLAYER) ? settings.shownPose() : DummyPose.STANDING;
        entityData.set(SHAPE, pose == DummyPose.CUSTOM ? settings.posture().shape() : DummyShape.DEFAULT);
        entityData.set(POSE, pose.ordinal());
        entityData.set(LOOK, mob == null ? "" : mob.id().toString());
    }

    /** Only for the picture in the window, which is a dummy that isn't in the world. */
    public void showAs(DummySettings settings) {
        setLook(wantedLook(settings), settings);
        for (EquipmentSlot slot : DummyArmor.SLOTS) {
            if (getItemBySlot(slot) != settings.worn().piece(slot)) setItemSlot(slot, settings.worn().piece(slot));
        }
        ItemStack right = settings.shownPosture().shownRight();
        if (getMainHandItem() != right) setItemSlot(EquipmentSlot.MAINHAND, right);
        ItemStack left = settings.shownPosture().shownLeft();
        if (getOffhandItem() != left) setItemSlot(EquipmentSlot.OFFHAND, left);
    }

    /** The name of the player whose skin it has. Empty if it isn't a player. */
    public String playerName() {
        return entityData.get(PLAYER);
    }

    /** How the player that it looks like stands. */
    public DummyPose pose() {
        int pose = entityData.get(POSE);
        return pose < 0 || pose >= DummyPose.values().length ? DummyPose.STANDING : DummyPose.values()[pose];
    }

    /** Whether the player it looks like shows a cape. */
    public boolean showsCape() {
        return entityData.get(CAPE);
    }

    /** The numbers of its custom pose. */
    public DummyShape shape() {
        return entityData.get(SHAPE);
    }

    /** Whether the mob it looks like wears what is in this dummy's armor slots. */
    public boolean wearsCopies() {
        return entityData.get(WORN) == COPIES;
    }

    /** The armor button whose set the mob it looks like wears, or null. */
    public Preset wornSet() {
        int worn = entityData.get(WORN);
        return worn < 0 || worn >= Preset.values().length ? null : Preset.values()[worn];
    }

    /** @param mob null = the dummy's own look */
    private boolean hasSpace(DummyMob mob, float size) {
        EntityDimensions normal = getType().getDimensions();
        EntityDimensions room = (mob == null ? normal : mob.room()).scale(size);
        float lift = mob == null ? 0 : mob.lift() * size;
        if (room.width() <= normal.width() && room.height() + lift <= normal.height()) return true;
        // A bit smaller, because the ground it stands on isn't in the way.
        AABB box = room.makeBoundingBox(position().add(0, lift, 0)).deflate(0.01);
        return level().noCollision(this, box)
                && level().getEntitiesOfClass(TrainingDummy.class, box.inflate(REACH), other -> other != this && other.space().intersects(box)).isEmpty();
    }

    /** Everything that another big dummy must leave free. */
    private AABB space() {
        return look == null ? getBoundingBox() : look.room().scale(getScale()).makeBoundingBox(position().add(0, lift(), 0));
    }

    /** Whether it has the shape of the dragon right now. */
    public boolean isDragon() {
        return look != null && look.is(EntityTypes.ENDER_DRAGON);
    }

    /** A dragon has a box for each of its parts. For a decoration the one around its body is enough: you only click on it. */
    boolean hasParts() {
        return isDragon() && !isDecoration();
    }

    /** How far above the ground it floats. Its own place stays on the ground. */
    public float lift() {
        return look == null ? 0 : look.lift() * getScale();
    }

    /** From its own place to where it sits. */
    public Vec3 seat() {
        return seat == null ? Vec3.ZERO : seat;
    }

    @Override
    protected AABB makeBoundingBox(Vec3 position) {
        return moving ? getType().getDimensions().makeBoundingBox(position) : super.makeBoundingBox(position.add(seat()).add(aside()).add(0, lift(), 0));
    }

    /** How far its custom pose moves it to the front and to the side. The dummy itself stays where it is. */
    public Vec3 aside() {
        return look == null ? Vec3.ZERO : shape().aside(getYRot(), getScale());
    }

    /** What is in front of it changes when it turns. */
    @Override
    public void setYRot(float yaw) {
        super.setYRot(yaw);
        if (!aside().equals(Vec3.ZERO)) setBoundingBox(makeBoundingBox());
    }

    /** Also for a dummy that floats or sits somewhere else, the ground and the walls count where a normal dummy would stand. */
    @Override
    public void move(MoverType type, Vec3 delta) {
        if (lift() == 0 && seat == null && aside().equals(Vec3.ZERO)) {
            super.move(type, delta);
            return;
        }
        moving = true;
        try {
            setBoundingBox(makeBoundingBox(position()));
            super.move(type, delta);
        } finally {
            moving = false;
            setBoundingBox(makeBoundingBox(position()));
        }
    }

    /** For particles and the like. */
    @Override
    public double getY(double progress) {
        return super.getY(progress) + lift();
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return hasParts() ? parts : NO_PARTS;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        hasId = true;
        for (int i = 0; i < parts.length; i++) parts[i].setId(DummyPart.id(id, i));
    }

    private void placeParts() {
        for (DummyPart part : parts) part.place();
    }

    /**
     * The game only asks for the parts when an entity comes into the world, but a dummy can become a dragon later.
     * It must not have them all the time: whenever any mob looks around, the game goes through every part in the dimension.
     */
    @SuppressWarnings("unchecked")
    private void updateParts() {
        if (hasParts()) placeParts();
        if (!hasId || level().getEntity(getId()) != this) return; // not in the world yet: the game will ask
        var inWorld = (Collection<PartEntity<?>>) level().dragonParts();
        inWorld.removeIf(part -> part.getParent() == this);
        if (!hasParts()) return;
        if (level() instanceof ServerLevelAccessor server) for (DummyPart part : parts) server.toolleveling$dragonParts().put(part.getId(), part);
        else inWorld.addAll(List.of(parts));
    }

    /** Only for looking at: it can't be hit, but you can still open its window and pick it up. */
    public boolean isDecoration() {
        return entityData.get(DECORATION);
    }

    /** Arrows fly through a decoration. */
    @Override
    public boolean canBeHitByProjectile() {
        return !isDecoration() && super.canBeHitByProjectile();
    }

    @Override
    public boolean isAttackable() {
        return !isDecoration();
    }

    /** A tiny decoration is easy to click: the area for the crosshair is never smaller than this. */
    @Override
    public float getPickRadius() {
        return isDecoration() ? Math.max(0, (MIN_CLICK_SIZE - Math.min(getBbWidth(), getBbHeight())) / 2) : super.getPickRadius();
    }

    /** You hit the parts of the dragon, not the box around its middle. */
    @Override
    public boolean isPickable() {
        return !hasParts() && super.isPickable();
    }

    /** An arrow, a spear or an explosion hits one part. */
    boolean hurtPart(ServerLevel level, DummyPart part, DamageSource source, float damage) {
        hitPart = part;
        try {
            return hurtServer(level, source, damage);
        } finally {
            hitPart = null;
        }
    }

    /** A melee hit on one part becomes a hit on the whole dummy, so everything that works on a mob works on it too. */
    void attackPart(Player player, DummyPart part) {
        hitPart = part;
        try {
            player.attack(this);
        } finally {
            hitPart = null;
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> changed) {
        super.onSyncedDataUpdated(changed);
        if (DECORATION.equals(changed) && isDragon()) updateParts();
        if (POSE.equals(changed) || SHAPE.equals(changed)) {
            refreshDimensions();
            setBoundingBox(makeBoundingBox()); // it can move without another size
        }
        if (SEAT.equals(changed)) {
            Vec3 place = new Vec3(entityData.get(SEAT));
            seat = place.equals(Vec3.ZERO) ? null : place;
            setBoundingBox(makeBoundingBox());
        }
        if (!LOOK.equals(changed)) return;
        boolean wasDragon = isDragon();
        Identifier id = Identifier.tryParse(entityData.get(LOOK));
        look = id == null || id.getPath().isEmpty() ? null : DummyMob.of(id);
        refreshDimensions();
        setBoundingBox(makeBoundingBox()); // one mob can be as big as the other, but higher
        if (wasDragon || isDragon()) updateParts();
    }

    /** Minecraft asks this in its own constructor too, when there is no look yet. */
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        if (look == null) return super.getDefaultDimensions(pose);
        return switch (pose()) {
            case STANDING -> look.size();
            case CUSTOM -> shape().box();
            default -> pose().stance.box;
        };
    }

    /** Minecraft moves a mob that grows to a better place. A dummy stays: we already know that there is space. */
    @Override
    public boolean fudgePositionAfterSizeChange(EntityDimensions before) {
        return false;
    }

    /** Magic, such as Harming, does only 15% to a Witch. */
    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float damage) {
        damage = super.getDamageAfterMagicAbsorb(source, damage);
        if (!isLike(EntityTypes.WITCH) || !source.is(DamageTypeTags.WITCH_RESISTANT_TO)) return damage;
        damageContainers.peek().setReduction(DamageContainer.Reduction.INNATE_RESISTANCE, damage * 0.85F);
        return damage * 0.15F;
    }

    /** For a dragon that still looks like a dummy: only the head takes full damage. For arrows their path counts, for other hits where the player looks. */
    private boolean hitsHead(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct == null) return false;
        Vec3 from;
        Vec3 to;
        AABB box = getBoundingBox();
        if (direct == source.getEntity()) {
            from = direct.getEyePosition();
            to = from.add(direct.getLookAngle().scale(REACH));
        } else {
            from = direct.position();
            to = from.add(direct.getDeltaMovement());
            box = box.inflate(ARROW_MARGIN);
        }
        // An arrow that already moved to the dummy is inside the box. Without any point on it, the player looks past it (a sweep).
        double height = box.contains(from) ? from.y : box.clip(from, to).map(Vec3::y).orElse(direct == source.getEntity() ? getY() : from.y);
        return height >= getY() + NECK;
    }

    @Override
    public boolean fireImmune() {
        if (settings != null && settings.decoration()) return true; // Minecraft asks this in its own constructor too
        return mob == null ? super.fireImmune() : mob.type().fireImmune();
    }

    @Override
    public boolean addEffect(MobEffectInstance effect, Entity source) {
        if (!settings.enabled(DummySettings.STATUS)
                && effect.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) return false;
        return !settings.decoration() && (mob == null || !mob.ignores(effect.getEffect())) && super.addEffect(effect, source);
    }

    // ---------------- What the perks tell it ----------------

    /** The dummy that a part belongs to, or the entity itself. */
    private static Entity of(Entity target) {
        return target instanceof DummyPart part ? part.getParent() : target;
    }

    /** True if this is a dummy with "Simulate Combat Perks" switched off: then special perks must leave the hit alone. */
    public static boolean ignoresPerks(Entity target) {
        return of(target) instanceof TrainingDummy dummy && !dummy.settings.perks();
    }

    /** A perk just made the hit on this target `factor` times as strong. Does nothing for anything but a dummy. */
    public static void perk(Entity target, double factor) {
        if (of(target) instanceof TrainingDummy dummy && factor > 1 && Double.isFinite(factor)) dummy.perkFactor *= factor;
    }

    /** An oil or a special bolt just made the hit on this target `factor` times as strong. Does nothing for anything but a dummy. */
    public static void bonus(Entity target, DummyReport.Bonus bonus, double factor) {
        if (of(target) instanceof TrainingDummy dummy && factor > 1 && Double.isFinite(factor)) dummy.bonusFactors[bonus.ordinal()] *= factor;
    }

    /** This whole hit exists only because of a perk. */
    public static void perkHit(Entity target) {
        if (of(target) instanceof TrainingDummy dummy) dummy.wholeHitFromPerk = true;
    }

    /** True if this is a dummy on which gear must not wear. */
    public static boolean keepsDurability(Entity target) {
        return of(target) instanceof TrainingDummy dummy && !dummy.settings.durability();
    }

    // ---------------- Defeated, and standing up ----------------

    /** Down = defeated: it lies on the ground and can't be hit. */
    public boolean isDown() {
        return entityData.get(DOWN_UNTIL) > 0;
    }

    private void defeat(ServerLevel level, DamageSource source) {
        long now = clock();
        DummySession session = sessions.get(hitter.getUUID());
        if (session != null) {
            session.killed(now);
            entityData.set(DEFEAT_TICKS, session.stats(now).killTicks());
        }
        sessions.values().forEach(DummySession::newFight);
        downSince = level.getGameTime();
        entityData.set(DOWN_UNTIL, downSince + Math.max(1, Math.round(ToolConfig.TRAINING_DUMMY_DOWN_SECONDS.get() * 20)));
        setHealth(0);
        clearFire();
        playSound(SoundEvents.ARMOR_STAND_FALL, 1, 0.8F);
        if (session != null) sendStats(hitter, session);

        if (!settings.perks() || overTime) return;
        SwordPerkEvents.onDefeat(source, this);
        SpearEvents.onDefeat(source);
        BowPerkEvents.onDefeat(source, this);
    }

    private void standUp() {
        downTime += level().getGameTime() - downSince;
        entityData.set(DOWN_UNTIL, 0L);
        clearFire();
        com.dhtdesign.toolleveling.oil.WeaponOils.clearDummy(this);
        removeAllEffects(); // poison from before the defeat doesn't count for the next fight
        applyResistance();
        if (!settings.worn().isEmpty() && level() instanceof ServerLevel level) dress(level);
        setHealth(getMaxHealth());
        playSound(SoundEvents.ARMOR_STAND_PLACE, 0.75F, 0.9F);
    }

    /** The time that sessions count with. It stands still while the dummy is down. */
    private long clock() {
        return (isDown() ? downSince : level().getGameTime()) - downTime;
    }

    /** Minecraft's own death never happens. */
    @Override
    public boolean isDeadOrDying() {
        return false;
    }

    @Override
    public void die(DamageSource source) {
    }

    // ---------------- Every tick ----------------

    @Override
    public void tick() {
        if (!rests()) super.tick();
        if (hasParts()) placeParts();
        if (level().isClientSide()) {
            fallBefore = fall;
            fall = isDown() ? Math.min(1, fall + 0.12F) : Math.max(0, fall - 0.1F);
            if (tickCount % 10 == 1 && !isDecoration()) crowded = !level().getEntitiesOfClass(TrainingDummy.class, getBoundingBox().inflate(CROWD_DISTANCE), other -> other != this && !other.isDecoration()).isEmpty();
            return;
        }
        if (refill && !isDown()) setHealth(getMaxHealth());
        refill = false;
        if (tickCount == 1 && level() instanceof ServerLevel level) DummySignal.refresh(level, position());
        tickShield();
        long time = level().getGameTime();
        if (isDown() && time >= entityData.get(DOWN_UNTIL)) standUp();
        // Not all of them in the same tick. A new one looks at once.
        if (tickCount == 1 || (tickCount + getId()) % (settings.decoration() ? DECORATION_LOOK_TICKS : LOOK_TICKS) == 0) updateLook();
        else if (settings.decoration() && (tickCount + getId()) % REST_TICKS == 0) updateSeat();
        if (isLike(EntityTypes.WITHER) && settings.simulated() && !isDown() && time % 20 == 0) heal(1);
        if (home != null && !isDown() && time - Math.max(lastPush, lastAttack) > RETURN_TICKS) {
            teleportTo(home.x, home.y, home.z);
            setDeltaMovement(Vec3.ZERO);
            home = null;
        }
        if (!sessions.isEmpty() && !isDown() && time % UPDATE_TICKS == 0) updateSessions();
    }

    /**
     * A decoration that just stands there does almost nothing in most ticks, on both sides: no looking for the ground, fluids or effects.
     * If the block below it is gone, it falls within a second.
     */
    private boolean rests() {
        return isDecoration() && tickCount > busyUntil && (tickCount + getId()) % REST_TICKS != 0
                && onGround() && !isPassenger() && !isInterpolating()
                && getX() == xo && getY() == yo && getZ() == zo && getYRot() == yRotO && getDeltaMovement().horizontalDistanceSqr() == 0 && getDeltaMovement().y <= 0
                && hurtTime == 0 && getRemainingFireTicks() <= 0 && fall == 0 && fallBefore == 0 && getAttributes().getAttributesToUpdate().isEmpty();
    }

    /** A shield recharges between hits. After the session the next hit gets a new one anyway. */
    private void tickShield() {
        if (standIn == null || isDown()) return;
        if (isFighting()) standIn.tickArmor();
        else standIn = null;
    }

    /** Whether anybody's session is still going on. */
    private boolean isFighting() {
        return sessions.values().stream().anyMatch(session -> session.isActive(clock()));
    }

    /** Once more after a session has ended, so its player sees that it's over. */
    private void updateSessions() {
        long now = clock();
        sessions.forEach((id, session) -> {
            if (!session.isActive(now) && !session.isActive(now - UPDATE_TICKS)) return;
            ServerPlayer player = level().getServer().getPlayerList().getPlayer(id);
            if (player != null && player.level() == level()) sendStats(player, session);
        });
    }

    /** Client: another dummy is so close that this one should keep its texts small. */
    public boolean isCrowded() {
        return crowded;
    }

    // ---------------- Messages to players ----------------

    private void sendStats(ServerPlayer player, DummySession session) {
        PacketDistributor.sendToPlayer(player, new DummyHitPayload(getId(), 0, 0, 0, false, false, session.stats(clock()), Optional.empty(), Optional.empty()));
    }

    /** @param oldId the ID it had before this change, so that an open window follows it */
    private void sendState(ServerPlayer player, int oldId, boolean open) {
        DummySession session = sessions.get(player.getUUID());
        PacketDistributor.sendToPlayer(player, new DummyStatePayload(getId(), oldId, open, settings, canChange(player), isOwner(player), ownerName,
                session == null ? DummyStats.EMPTY : session.stats(clock()), session == null ? DummyStats.EMPTY : session.before(), session == null ? DummyWeapons.NONE : session.snapshot()));
    }

    private void sendToViewers(int oldId) {
        if (!(level() instanceof ServerLevel level)) return;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(this) < 32 * 32) sendState(player, oldId, false);
        }
    }

    public void sendReport(ServerPlayer player) {
        DummySession session = sessions.get(player.getUUID());
        if (session == null || !session.allowReport(level().getGameTime())) return;
        PacketDistributor.sendToPlayer(player, new DummyHitPayload(getId(), 0, 0, 0, false, false,
                session.stats(clock()), Optional.of(session.before()), Optional.of(session.snapshot())));
    }

    public void resetStatistics(ServerPlayer player) {
        sessions.remove(player.getUUID());
        sendState(player, getId(), false);
    }

    // ---------------- Right-click ----------------

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getMainHandItem();
        if (player.isSecondaryUseActive()) {
            if (!held.isEmpty()) return InteractionResult.PASS;
            if (player instanceof ServerPlayer serverPlayer) pickUp(serverPlayer);
            return InteractionResult.SUCCESS;
        }
        if (held.has(ModComponents.DUMMY_POSE.get())) {
            if (player instanceof ServerPlayer serverPlayer) copyPose(serverPlayer, held);
            return InteractionResult.SUCCESS;
        }
        if (needsRightClick(player, held)) return InteractionResult.PASS;
        if (player instanceof ServerPlayer serverPlayer) sendState(serverPlayer, getId(), true);
        return InteractionResult.SUCCESS;
    }

    /** Bows, spears, tridents, potions and the like are used with right-click, so you can test them up close too. */
    private static boolean needsRightClick(Player player, ItemStack held) {
        return held.getUseDuration(player) > 0 || held.getItem() instanceof ProjectileItem || held.getItem() instanceof ProjectileWeaponItem
                || held.is(Items.NAME_TAG)
                || player.getOffhandItem().getItem() instanceof ProjectileWeaponItem || player.getOffhandItem().getItem() instanceof TridentItem;
    }

    /** From a paper: the pose and what is in its hands. */
    private void copyPose(ServerPlayer player, ItemStack paper) {
        if (!canChange(player)) {
            player.sendSystemMessage(Component.translatable("toolleveling.training_dummy.not_yours", ownerName), true);
            return;
        }
        if (!settings.decoration() || settings.player().isEmpty() || !settings.lookLikeMob()) {
            player.sendSystemMessage(Component.translatable("toolleveling.training_dummy.paper.only_players"), true);
            return;
        }
        change(player, settings.withPosture(paper.get(ModComponents.DUMMY_POSE.get())));
        player.sendSystemMessage(paper.getHoverName(), true);
        playSound(SoundEvents.BOOK_PAGE_TURN, 1, 1);
    }

    private void pickUp(ServerPlayer player) {
        if (isRemoved()) return;
        if (!canChange(player)) {
            player.sendSystemMessage(Component.translatable("toolleveling.training_dummy.not_yours", ownerName), true);
            return;
        }
        ItemStack stack = asItem();
        if (!player.getInventory().add(stack)) spawnAtLocation(player.level(), stack);
        playSound(SoundEvents.ARMOR_STAND_BREAK, 0.75F, 1);
        discard();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.TRAINING_DUMMY.get());
    }

    // ---------------- It stays where it is ----------------

    @Override
    public void knockback(double power, double x, double z, DamageSource source, float damage, boolean comesFromEffect) {
        if (!canBePushed()) return;
        super.knockback(power, x, z, source, damage, comesFromEffect);
    }

    /** Explosions, wind charges and perks. */
    @Override
    public void push(double x, double y, double z) {
        if (canBePushed()) super.push(x, y, z);
    }

    /** With knockback on: remembers its place first, to go back to it later. */
    private boolean canBePushed() {
        if (level().isClientSide() || !settings.knockback() || settings.decoration() || isDown()) return false;
        if (home == null) home = position();
        lastPush = level().getGameTime();
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    /** Wolves and other mobs leave it alone. */
    @Override
    public boolean canBeSeenAsEnemy() {
        return false;
    }

    @Override
    protected void tickHeadTurn(float yBodyRotT) {
        yBodyRotO = yRotO;
        yBodyRot = getYRot();
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ARMOR_STAND_HIT;
    }

    // ---------------- For the client: animation and labels ----------------

    /** Someone hit it: wobble away from where the hit came from. */
    @Override
    public void handleDamageEvent(DamageSource source) {
        super.handleDamageEvent(source);
        wobbleTick = tickCount;
        Vec3 from = source.getSourcePosition();
        if (from == null) return;
        double x = getX() - from.x;
        double z = getZ() - from.z;
        double length = Math.sqrt(x * x + z * z);
        if (length < 0.01) return;
        wobbleX = (float) (x / length);
        wobbleZ = (float) (z / length);
    }

    /** How far it leans away from the last hit right now, in degrees. Swings back and forth and dies out in about a second. */
    public float wobble(float partialTick) {
        float ticks = tickCount - wobbleTick + partialTick;
        if (ticks < 0 || ticks > 30) return 0;
        float strength = Mth.clamp(4 + entityData.get(LAST_DAMAGE) * 0.8F, 4, 24);
        return strength * Mth.sin(ticks * 0.75F) * (float) Math.exp(-ticks / 7);
    }

    /** The direction it leans and falls in, on the map. */
    public float leanX() {
        return wobbleX;
    }

    public float leanZ() {
        return wobbleZ;
    }

    /** 0 = standing, 1 = lying on the ground. */
    public float fall(float partialTick) {
        return Mth.lerp(partialTick, fallBefore, fall);
    }

    public boolean isSimulated() {
        return entityData.get(SIMULATED);
    }

    public int defeatTicks() {
        return entityData.get(DEFEAT_TICKS);
    }

    /** Ticks until it stands up again. */
    public int ticksDown() {
        return (int) Math.max(0, entityData.get(DOWN_UNTIL) - level().getGameTime());
    }
}
