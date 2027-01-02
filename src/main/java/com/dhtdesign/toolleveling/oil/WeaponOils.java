package com.dhtdesign.toolleveling.oil;

import com.dhtdesign.toolleveling.mixin.LivingEntityAccessor;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.dhtdesign.toolleveling.trainingdummy.DummyReport;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Weapon oils are independent of Seasoned Gear's leveling and perk systems. All effects are server-authoritative. */
@EventBusSubscriber(modid = "toolleveling")
public class WeaponOils {
    private static final TagKey<Item> WEAPONS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("toolleveling", "oil_weapons"));
    private static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("toolleveling", "oil_bosses"));
    /** Hemorrhage's bleeding, see data/toolleveling/damage_type/bleed.json. Like Minecraft's indirect magic, but it never pushes the mob. */
    public static final ResourceKey<DamageType> BLEED = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("toolleveling", "bleed"));
    private static final String PREFIX = "toolleveling.oil.";
    private static final String PARALYSIS = PREFIX + "paralysis";
    private static final String DISRUPTION = PREFIX + "disruption";
    private static final String NULLIFICATION = PREFIX + "nullification";
    private static final String WEAKENING = PREFIX + "weakening";
    private static final String BRITTLE = PREFIX + "brittle";
    private static final String BLEED_END = PREFIX + "bleed_end";
    private static final String BLEED_NEXT = PREFIX + "bleed_next";
    private static final String BLEED_STACKS = PREFIX + "bleed_stacks";
    private static final String BLEED_OWNER = PREFIX + "bleed_owner";
    private static final String BRITTLE_PENDING = PREFIX + "brittle_pending";
    private static final ThreadLocal<Attack> CURRENT = new ThreadLocal<>();
    private static final float FULL_CHARGE = 0.9F;

    private static final class Attack {
        final ServerPlayer player;
        final ItemStack weapon;
        final Entity primary;
        boolean attempted;
        Attack(ServerPlayer player, ItemStack weapon, Entity primary) { this.player = player; this.weapon = weapon; this.primary = primary; }
    }

    public static int capacity() { return capacity(false); }

    public static int capacity(boolean concentrated) {
        int base = ToolConfig.isLoaded() ? ToolConfig.OIL_CHARGES.get() : 8;
        return concentrated ? base * (ToolConfig.isLoaded() ? ToolConfig.CONCENTRATED_OIL_MULTIPLIER.get() : 2) : base;
    }
    public static double chance() { return ToolConfig.isLoaded() ? ToolConfig.OIL_CHANCE.get() : 0.15; }

    private static boolean listed(List<? extends String> list, String id) {
        return list.stream().anyMatch(s -> s.equals(id) || s.equals(id.split(":", 2)[0]));
    }

    public static boolean eligible(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() != 1 || stack.getItem() instanceof ProjectileWeaponItem) return false;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (ToolConfig.isLoaded()) {
            if (listed(ToolConfig.OIL_BLACKLIST.get(), id)) return false;
            if (listed(ToolConfig.OIL_WHITELIST.get(), id)) return true;
        }
        if (stack.is(WEAPONS)) return true;
        if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)) return false;
        // Generic modded weapons with a positive hand attack-damage modifier, even if they have no shared tag.
        return stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().stream()
                .anyMatch(m -> m.attribute().equals(Attributes.ATTACK_DAMAGE) && m.slot().test(EquipmentSlot.MAINHAND) && m.modifier().amount() > 0);
    }

    /** Wrap only actual attack actions. A sword sweep or spear Impale cannot roll again after its primary hit. */
    public static void attack(LivingEntity attacker, ItemStack weapon, Entity primary, boolean charged, Runnable action) {
        Attack saved = CURRENT.get();
        if (!(attacker instanceof ServerPlayer player) || !charged || !eligible(weapon)
                || !weapon.has(ModComponents.WEAPON_OIL.get()) || player.isAutoSpinAttack()) {
            try { CURRENT.remove(); action.run(); } finally { if (saved != null) CURRENT.set(saved); }
            return;
        }
        CURRENT.set(new Attack(player, weapon, primary));
        try { action.run(); } finally { if (saved == null) CURRENT.remove(); else CURRENT.set(saved); }
    }

    public static boolean fullCharge(LivingEntity attacker) {
        return attacker instanceof Player player && player.getAttackStrengthScale(0.5F) > FULL_CHARGE;
    }

    private static boolean directMelee(DamageSource source) {
        return source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker
                && !source.is(DamageTypeTags.IS_PROJECTILE) && !source.is(DamageTypeTags.IS_EXPLOSION)
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO) || source.is(DamageTypes.SPEAR) || source.is(DamageTypes.MACE_SMASH)
                || (CURRENT.get() != null && CURRENT.get().player == attacker && !source.is(DamageTypes.INDIRECT_MAGIC) && !source.is(BLEED)));
    }

    private static boolean attackDamage(DamageSource source) {
        return directMelee(source) || source.getEntity() instanceof LivingEntity && source.is(DamageTypeTags.IS_PROJECTILE);
    }

    /** A Training Dummy that stands in for a boss counts as one. */
    private static boolean boss(LivingEntity target) {
        return target instanceof TrainingDummy dummy && dummy.mob() != null ? dummy.mob().is(BOSSES) : target.is(BOSSES);
    }
    private static long now(LivingEntity target) { return target.level().getGameTime(); }
    private static boolean active(LivingEntity target, String key) {
        return target.getPersistentData().getLongOr(key, 0) > now(target);
    }
    private static boolean mark(LivingEntity target, String key, int duration) {
        if (duration <= 0) return false;
        target.getPersistentData().putLong(key, Math.max(now(target) + duration, target.getPersistentData().getLongOr(key, 0)));
        return true;
    }
    private static int duration(LivingEntity target, int seconds) {
        return seconds * (boss(target) ? 10 : 20);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void incoming(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        LivingEntity target = event.getEntity();
        if (source.getEntity() instanceof LivingEntity attacker && attackDamage(source)) {
            if (directMelee(source) && active(attacker, PARALYSIS)) { event.setCanceled(true); return; }
            if (active(attacker, WEAKENING)) {
                double reduction = ToolConfig.OIL_WEAKEN_AMOUNT.get() * (boss(attacker) ? 0.5 : 1);
                event.setAmount(event.getAmount() * (float)(1 - reduction));
            }
        }
        // A brittle mark is spent only after a genuine positive-damage hit (not on blocked or invulnerable hits).
        if (attackDamage(source) && active(target, BRITTLE) && event.getAmount() > 0) {
            double bonus = 1 + ToolConfig.OIL_BRITTLE_AMOUNT.get() * (boss(target) ? 0.5 : 1);
            event.setAmount(event.getAmount() * (float) bonus);
            TrainingDummy.bonus(target, DummyReport.Bonus.BRITTLENESS, bonus);
            target.getPersistentData().putLong(BRITTLE_PENDING, now(target) + 1);
        }
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        LivingEntity target = event.getEntity();
        if (active(target, DISRUPTION)) {
            double reduction = ToolConfig.OIL_DISRUPTION_AMOUNT.get() * (boss(target) ? 0.5 : 1);
            event.setAmount(event.getAmount() * (float)(1 - reduction));
        }
    }

    /** Suppress newly inflicted harmful effects, not damage, existing effects or environmental effects. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffect(MobEffectEvent.Applicable event) {
        if (!(event.getEntity().level() instanceof ServerLevel)
                || event.getEffectInstance().getEffect().value().getCategory() != MobEffectCategory.HARMFUL) return;
        Entity source = event.getEffectSource();
        if (source instanceof Projectile projectile) source = projectile.getOwner();
        if (source instanceof LivingEntity attacker && attacker != event.getEntity() && active(attacker, NULLIFICATION))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHit(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0) return;
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (attackDamage(source) && active(target, BRITTLE) && active(target, BRITTLE_PENDING)) {
            target.getPersistentData().remove(BRITTLE);
            target.getPersistentData().remove(BRITTLE_PENDING);
        }
        Attack attack = CURRENT.get();
        if (attack == null || attack.attempted || source.getEntity() != attack.player || !directMelee(source)
                || attack.primary != null && target != attack.primary) return;
        attack.attempted = true; // even a failed roll or an immune target uses this attack's one opportunity
        if (!target.isAlive() || !eligible(attack.weapon)) return;
        OilData data = attack.weapon.get(ModComponents.WEAPON_OIL.get());
        if (data == null) return;
        TrainingDummy dummy = target instanceof TrainingDummy d ? d : null;
        if (dummy != null && (!dummy.settings().enabled(DummySettings.OILS)
                || !dummy.settings().enabled(DummySettings.STATUS))) return;
        boolean rolled = attack.player.getRandom().nextDouble() < chance();
        boolean applied = rolled && apply(data.type(), target, attack.player);
        if (dummy != null) dummy.oilRoll(attack.player, data.type(), rolled, applied);
        if (!applied || dummy != null && !dummy.settings().enabled(DummySettings.CONSUME)) return;
        if (data.charges() <= 1) attack.weapon.remove(ModComponents.WEAPON_OIL.get());
        else attack.weapon.set(ModComponents.WEAPON_OIL.get(), new OilData(data.type(), data.charges() - 1, data.concentrated()));
        if (target.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.WITCH,
                target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 6, 0.2, 0.3, 0.2, 0.02);
        attack.player.getInventory().setChanged();
    }

    private static boolean apply(OilType oil, LivingEntity target, ServerPlayer player) {
        return switch (oil) {
            case VENOM -> effect(target, MobEffects.POISON, ToolConfig.OIL_VENOM_SECONDS.get(), ToolConfig.OIL_VENOM_LEVEL.get(), player);
            case WITHERING -> effect(target, MobEffects.WITHER, ToolConfig.OIL_WITHER_SECONDS.get(), ToolConfig.OIL_WITHER_LEVEL.get(), player);
            case FROSTBITE -> {
                boolean applied = effect(target, MobEffects.SLOWNESS, ToolConfig.OIL_FROST_SECONDS.get(), ToolConfig.OIL_FROST_LEVEL.get(), player);
                if (!boss(target) && target.canFreeze() && ToolConfig.OIL_FROST_SECONDS.get() > 0) {
                    int old = target.getTicksFrozen();
                    target.setTicksFrozen(Math.max(old, target.getTicksRequiredToFreeze()));
                    applied |= target.getTicksFrozen() > old;
                }
                yield applied;
            }
            case PARALYTIC -> {
                if (boss(target) || ToolConfig.OIL_PARALYSIS_SECONDS.get() <= 0) yield false;
                boolean slowed = effect(target, MobEffects.SLOWNESS, ToolConfig.OIL_PARALYSIS_SECONDS.get(), 7, player);
                yield slowed && mark(target, PARALYSIS, duration(target, ToolConfig.OIL_PARALYSIS_SECONDS.get()));
            }
            case HEMORRHAGE -> bleed(target, player);
            case DISRUPTION -> ToolConfig.OIL_DISRUPTION_AMOUNT.get() > 0 && mark(target, DISRUPTION, duration(target, ToolConfig.OIL_DISRUPTION_SECONDS.get()));
            case WEAKENING -> ToolConfig.OIL_WEAKEN_AMOUNT.get() > 0 && mark(target, WEAKENING, duration(target, ToolConfig.OIL_WEAKEN_SECONDS.get()));
            case BRITTLENESS -> ToolConfig.OIL_BRITTLE_AMOUNT.get() > 0 && mark(target, BRITTLE, duration(target, ToolConfig.OIL_BRITTLE_SECONDS.get()));
            case NULLIFICATION -> !boss(target) && mark(target, NULLIFICATION, duration(target, ToolConfig.OIL_NULLIFICATION_SECONDS.get()));
        };
    }

    private static boolean effect(LivingEntity target, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                  int seconds, int level, Entity source) {
        int duration = duration(target, seconds);
        return duration > 0 && target.addEffect(new MobEffectInstance(effect, duration, level - 1), source);
    }

    public static void clearDummy(TrainingDummy dummy) {
        for (String key : new String[]{PARALYSIS, DISRUPTION, NULLIFICATION, WEAKENING, BRITTLE,
                BRITTLE_PENDING, BLEED_END, BLEED_NEXT, BLEED_STACKS, BLEED_OWNER}) dummy.getPersistentData().remove(key);
    }

    private static boolean bleed(LivingEntity target, ServerPlayer player) {
        int ticks = duration(target, ToolConfig.OIL_BLEED_SECONDS.get());
        if (ticks <= 0 || ToolConfig.OIL_BLEED_DAMAGE.get() <= 0) return false;
        var data = target.getPersistentData();
        boolean already = active(target, BLEED_END);
        int stacks = already ? data.getIntOr(BLEED_STACKS, 0) : 0;
        data.putInt(BLEED_STACKS, Math.min(ToolConfig.OIL_BLEED_STACKS.get(), stacks + 1));
        data.putLong(BLEED_END, now(target) + ticks);
        if (!already) data.putLong(BLEED_NEXT, now(target) + 20);
        data.putString(BLEED_OWNER, player.getUUID().toString());
        return true;
    }

    /** Bleeding caused by this entity. It gets the kill, but the damage is no melee hit: no Lifesteal and no XP for the weapon in the hand. */
    public static DamageSource bleedSource(Entity owner) {
        return owner.damageSources().source(BLEED, owner);
    }

    @SubscribeEvent
    public static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity target) || !(target.level() instanceof ServerLevel level)) return;
        var data = target.getPersistentData();
        if (!data.contains(BLEED_END)) return;
        long tick = now(target);
        if (!target.isAlive() || tick > data.getLongOr(BLEED_END, 0)) {
            data.remove(BLEED_END); data.remove(BLEED_NEXT); data.remove(BLEED_STACKS); data.remove(BLEED_OWNER);
            return;
        }
        if (tick < data.getLongOr(BLEED_NEXT, tick + 20)) return;
        data.putLong(BLEED_NEXT, tick + 20);
        float damage = ToolConfig.OIL_BLEED_DAMAGE.get().floatValue() * data.getIntOr(BLEED_STACKS, 0) * (boss(target) ? 0.5F : 1F);
        Entity owner = null;
        try { owner = level.getEntity(UUID.fromString(data.getStringOr(BLEED_OWNER, ""))); }
        catch (IllegalArgumentException ignored) {}
        if (damage <= 0) return;
        if (!(target instanceof TrainingDummy dummy)) {
            DamageSource source = owner == null ? target.damageSources().magic() : bleedSource(owner);
            hurtByBleeding(target, () -> target.hurtServer(level, source, damage));
        } else if (owner instanceof ServerPlayer player) {
            hurtByBleeding(target, () -> dummy.bleed(level, player, damage));
        }
    }

    /**
     * For half a second after damage, Minecraft ignores weaker damage and only counts the difference of stronger damage.
     * Bleeding stays out of that in both directions: a hit doesn't swallow it, and it doesn't weaken the next hit.
     * That half second is damageCooldownTime. Entity.invulnerableTime is something else and has nothing to do with it.
     */
    private static void hurtByBleeding(LivingEntity target, Runnable hurt) {
        LivingEntityAccessor lastHit = (LivingEntityAccessor) target;
        int cooldown = target.damageCooldownTime;
        float lastDamage = lastHit.toolleveling$getLastHurt();
        target.damageCooldownTime = 0;
        try {
            hurt.run();
        } finally {
            target.damageCooldownTime = cooldown;
            lastHit.toolleveling$setLastHurt(lastDamage);
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        OilData data = stack.get(ModComponents.WEAPON_OIL.get());
        if (data != null) {
            event.getToolTip().add(data.type().title(data.concentrated()).copy().withStyle(ChatFormatting.GREEN));
            event.getToolTip().add(Component.translatable("toolleveling.oil.activation", Math.round(chance() * 100)).withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(Component.translatable("toolleveling.oil.charges", data.charges(), Math.max(capacity(data.concentrated()), data.charges())).withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(data.type().effect().copy().withStyle(ChatFormatting.DARK_GRAY));
        } else if (stack.is(com.dhtdesign.toolleveling.registry.ModItems.BASE_WEAPON_OIL.get())) {
            event.getToolTip().add(Component.translatable("toolleveling.oil.base_info").withStyle(ChatFormatting.GRAY));
        } else if (stack.getItem() instanceof WeaponOilItem item) {
            if (item.oil() == null) event.getToolTip().add(Component.translatable("toolleveling.oil.cloth_info").withStyle(ChatFormatting.GRAY));
            else {
                event.getToolTip().add(item.oil().effect().copy().withStyle(ChatFormatting.GRAY));
                event.getToolTip().add(Component.translatable("toolleveling.oil.activation", Math.round(chance() * 100)).withStyle(ChatFormatting.GRAY));
                event.getToolTip().add(Component.translatable("toolleveling.oil.charges", capacity(item.concentrated()), capacity(item.concentrated())).withStyle(ChatFormatting.GRAY));
                event.getToolTip().add(Component.translatable("toolleveling.oil.apply_info").withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }
}
