package com.dhtdesign.toolleveling.tools.spear;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.spear.ChargeRestartPayload;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.sword.SwordEvents;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What the four spear perks do (levels, switches and texts are in SpearPerk; XP, damage and durability in SwordEvents).
 * They build on what Minecraft's spear already does: a stab hits EVERY enemy within reach for full damage, and a charge
 * doesn't stop at a kill, but gets weaker over time.
 *
 * - Extended Reach: a longer attack range, for stabs and charges.
 * - Impale: a stab that hits drives on past the spear's reach, into enemies standing behind. Those take less damage each.
 * - Armor Piercer: the enemy's armor takes less off every hit.
 * - Relentless Charge: a kill during a charge restarts its clock, so it is at full power again, and you keep sprinting.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class SpearEvents {

    /** Minecraft doesn't allow a longer attack range than this. */
    private static final float MAX_RANGE = 64;

    /** Enemies that a player's stab hit just now, by player. Impale continues from there at the end of the player's tick. */
    private static final Map<UUID, Stab> STABS = new HashMap<>();
    /** Players who killed something with their charge just now. */
    private static final Set<UUID> CHARGE_KILLS = new HashSet<>();
    /** Charging players who were sprinting when this tick's hits started. */
    private static final Set<UUID> SPRINTING = new HashSet<>();
    /** Only used by the game client: entity IDs whose charge the server restarted. */
    private static final Set<Integer> CLIENT_RESTARTS = new HashSet<>();

    /** Damage share of the Impale hit being dealt right now, or -1 for every other hit. */
    private static double impaleShare = -1;

    private record Stab(ItemStack spear, List<Entity> hit) {
    }

    // ---------------- Extended Reach ----------------

    /**
     * Fires when a held item changes in any way: another item, a new level, a switched perk.
     * Minecraft reads the reach from the item itself, so we write the longer one there (or the normal one back).
     */
    @SubscribeEvent
    public static void onHeldItemChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSlot().getType() != EquipmentSlot.Type.HAND) return;
        ItemStack spear = player.getItemBySlot(event.getSlot());
        if (!ToolProgression.isSpear(spear) || !ToolProgression.hasProgress(spear) || !ToolConfig.isLoaded()) return;

        AttackRange normal = spear.getPrototype().get(DataComponents.ATTACK_RANGE);
        if (normal == null) return;
        double extra = SpearPerk.EXTENDED_REACH.isOn(spear) ? SpearPerk.extraReach(ToolProgression.getLevel(spear)) : 0;
        AttackRange wanted = new AttackRange(normal.minReach(), longer(normal.maxReach(), extra),
                normal.minCreativeReach(), longer(normal.maxCreativeReach(), extra), normal.hitboxMargin(), normal.mobFactor());
        if (!wanted.equals(spear.get(DataComponents.ATTACK_RANGE))) spear.set(DataComponents.ATTACK_RANGE, wanted);
    }

    private static float longer(float reach, double extra) {
        return Math.min(MAX_RANGE, reach + (float) extra);
    }

    // ---------------- Every spear hit: Armor Piercer, and the start of Impale ----------------

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHit(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof ServerPlayer player) || source.getDirectEntity() != player || !source.is(DamageTypes.SPEAR)) return;
        ItemStack spear = SwordEvents.meleeWeapon(player);
        if (!ToolProgression.isSpear(spear)) return;

        if (SpearPerk.ARMOR_PIERCER.isOn(spear) && !TrainingDummy.ignoresPerks(event.getEntity())) {
            float kept = (float) (1 - SpearPerk.armorIgnored(ToolProgression.getLevel(spear)));
            event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> {
                float damage = container.getNewDamage(); // before armor
                TrainingDummy.perk(event.getEntity(), (damage - reduction * kept) / (damage - reduction));
                return reduction * kept;
            });
        }

        if (impaleShare >= 0) {
            // The stab itself already used up the attack cooldown, so work out its full damage again and take our share.
            float full = EnchantmentHelper.modifyDamage(player.level(), spear, event.getEntity(), source,
                    (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE));
            event.setAmount((float) (full * impaleShare));
            TrainingDummy.perkHit(event.getEntity());
        } else if (!SwordEvents.isCharging(player) && SpearPerk.IMPALE.isOn(spear)) {
            STABS.computeIfAbsent(player.getUUID(), id -> new Stab(spear, new ArrayList<>())).hit().add(event.getEntity());
        }
    }

    // ---------------- Impale ----------------

    /** The end of the player's tick: all normal hits are done. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        UUID id = player.getUUID();
        Stab stab = STABS.remove(id);
        if (stab != null && player.isAlive() && player.getMainHandItem() == stab.spear()) impale(player, stab);

        // Relentless Charge: every hit stops the attacker's sprint. After a kill you run on.
        if (CHARGE_KILLS.contains(id) && SPRINTING.contains(id) && SwordEvents.isCharging(player)) player.setSprinting(true);
    }

    /** Hits the enemies standing behind the ones that the stab already hit, nearest first. */
    private static void impale(ServerPlayer player, Stab stab) {
        ItemStack spear = stab.spear();
        int position = stab.hit().size();
        int maxTargets = SpearPerk.maxTargets(ToolProgression.getLevel(spear));
        if (position >= maxTargets) return;

        // From the tip of the spear onwards. Walls stop it, like a normal stab.
        AttackRange normal = player.getAttackRangeWith(spear);
        double extra = ToolConfig.IMPALE_EXTRA_REACH.get();
        AttackRange behind = new AttackRange(normal.maxReach(), longer(normal.maxReach(), extra),
                normal.maxCreativeReach(), longer(normal.maxCreativeReach(), extra), normal.hitboxMargin(), normal.mobFactor());
        Collection<EntityHitResult> found = ProjectileUtil.getHitEntitiesAlong(player, behind,
                        entity -> PiercingWeapon.canHitEntity(player, entity), ClipContext.Block.COLLIDER)
                .map(wall -> List.of(), entities -> entities);

        Set<Entity> done = new HashSet<>(stab.hit());
        for (EntityHitResult hit : found.stream()
                .sorted(Comparator.comparingDouble(hit -> hit.getLocation().distanceToSqr(player.getEyePosition()))).toList()) {
            if (position >= maxTargets || ToolProgression.isBroken(spear)) return;
            Entity target = hit.getEntity();
            Entity whole = target instanceof PartEntity<?> part ? part.getParent() : target; // the Ender Dragon has many parts
            if (!(whole instanceof LivingEntity) || !done.add(whole)) continue;
            if (TrainingDummy.ignoresPerks(whole)) continue;
            if (whole instanceof TamableAnimal pet && pet.isOwnedBy(player)) continue;

            position++;
            impaleShare = SpearPerk.impaleDamage(position);
            try {
                player.stabAttack(EquipmentSlot.MAINHAND, target, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE), true, true, false);
            } finally {
                impaleShare = -1;
            }
        }
    }

    // ---------------- Relentless Charge ----------------

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        onDefeat(event.getSource());
    }

    /** Something died, or a Training Dummy went down (that one has no death event). */
    public static void onDefeat(DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player) || source.getDirectEntity() != player || !source.is(DamageTypes.SPEAR)) return;
        if (SwordEvents.isCharging(player) && SpearPerk.RELENTLESS_CHARGE.isOn(player.getUseItem())) CHARGE_KILLS.add(player.getUUID());
    }

    /**
     * Runs every tick of a charge, just before its hits. A charge first loses its power to dismount, then to push back
     * and then to hurt, counted from its start. After a kill we set that clock back to the start.
     * The client counts too (for the way the spear is held), so it gets told.
     */
    @SubscribeEvent
    public static void onChargeTick(LivingEntityUseItemEvent.Tick event) {
        LivingEntity user = event.getEntity();
        if (!ToolProgression.isSpear(event.getItem())) return;
        if (user.level().isClientSide()) {
            if (CLIENT_RESTARTS.remove(user.getId())) restartCharge(event);
        } else if (user instanceof ServerPlayer player) {
            UUID id = player.getUUID();
            if (CHARGE_KILLS.remove(id)) {
                restartCharge(event);
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ChargeRestartPayload(player.getId()));
            }
            if (player.isSprinting()) SPRINTING.add(id);
            else SPRINTING.remove(id);
        }
    }

    /** Back to the moment the spear was fully raised. */
    private static void restartCharge(LivingEntityUseItemEvent.Tick event) {
        KineticWeapon charge = event.getItem().get(DataComponents.KINETIC_WEAPON);
        if (charge == null) return;
        int fullPower = event.getItem().getUseDuration(event.getEntity()) - charge.delayTicks();
        if (event.getDuration() < fullPower) event.setDuration(fullPower);
    }

    /** Game client only: the server restarted this player's charge. */
    public static void onChargeRestarted(int entityId) {
        CLIENT_RESTARTS.add(entityId);
    }

    /** A new charge starts clean. */
    @SubscribeEvent
    public static void onChargeStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity().level().isClientSide()) CLIENT_RESTARTS.remove(event.getEntity().getId());
        else if (event.getEntity() instanceof Player player) forget(player.getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        STABS.remove(event.getEntity().getUUID());
        forget(event.getEntity().getUUID());
    }

    private static void forget(UUID player) {
        CHARGE_KILLS.remove(player);
        SPRINTING.remove(player);
    }
}
