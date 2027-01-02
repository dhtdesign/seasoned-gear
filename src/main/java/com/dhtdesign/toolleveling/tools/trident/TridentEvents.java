package com.dhtdesign.toolleveling.tools.trident;

import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Trident behaviour (levels and texts of the perks are in TridentPerk):
 * - XP for kills in melee, with a thrown trident and with a Riptide attack. Same amounts as swords and spears.
 * - At every level ending in 0: more damage, for all three kinds of attack. The extra damage of Impaling isn't raised.
 * - Tidal Thrust: faster swimming with the trident in the main hand.
 * - Storm Channel and Aqua Affinity: more damage in the rain and underwater, and faster attacks underwater.
 * - Swift Return: a trident with Loyalty flies back faster.
 * - Riptide Mastery: a stronger Riptide launch that often costs no durability.
 * - A broken trident can't attack (see ToolEvents too), be thrown or launch you.
 *
 * A thrown trident carries its own item, so XP for its kills goes to that item and comes back with it.
 */
@EventBusSubscriber(modid = "toolleveling")
public class TridentEvents {

    private static final Identifier SWIM_SPEED_ID = Identifier.fromNamespaceAndPath("toolleveling", "tidal_thrust");
    private static final Identifier ATTACK_SPEED_ID = Identifier.fromNamespaceAndPath("toolleveling", "trident_aqua_affinity");

    /** Same as Minecraft: hold right-click this many ticks, or letting go does nothing. */
    private static final int MIN_HOLD_TICKS = TridentItem.THROW_THRESHOLD_TIME;

    /** Riptide launches that must cost no durability, by player. Corrected at the start of the player's next tick. */
    private static final Map<UUID, FreeLaunch> FREE_LAUNCHES = new HashMap<>();

    private record FreeLaunch(ItemStack trident, int damageBefore) {
    }

    /** The mob that was just killed with a trident, and that trident. Its XP orbs drop right after its death. */
    private static LivingEntity killedMob;
    private static ItemStack killedWith = ItemStack.EMPTY;

    // ---------------- Which trident did it? ----------------

    /** The trident a player hits with: the one of a Riptide attack (it can be in either hand), otherwise the main hand. Empty = not a trident. */
    private static ItemStack meleeTrident(Player player) {
        ItemStack weapon = player.getWeaponItem();
        return ToolProgression.isTrident(weapon) ? weapon : ItemStack.EMPTY;
    }

    /** The leveling trident behind this damage, thrown or in the hand, or an empty stack. */
    private static ItemStack tridentOf(DamageSource source) {
        if (source.getDirectEntity() instanceof ThrownTrident thrown) {
            ItemStack trident = thrown.getPickupItemStackOrigin(); // the item itself, not a copy
            return ToolProgression.isTrident(trident) ? trident : ItemStack.EMPTY;
        }
        if (source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() instanceof ServerPlayer player) return meleeTrident(player);
        return ItemStack.EMPTY;
    }

    // ---------------- Damage ----------------

    /** 1.2 at level 10, 1.4 at level 20 ... Swords and spears use the same config value. */
    private static double levelDamage(ItemStack trident) {
        return 1.0 + ToolConfig.SWORD_DAMAGE_BONUS.get() * ToolProgression.getProgress(trident).speedPerks(); // one per level ending in 0
    }

    /** Puts the level bonus into the trident's own melee damage, so the tooltip shows one combined number. */
    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!ToolProgression.isTrident(stack) || !ToolConfig.isLoaded()) return;
        double bonus = levelDamage(stack) - 1.0;
        if (bonus <= 0) return;
        for (ItemAttributeModifiers.Entry entry : event.getDefaultModifiers().modifiers()) {
            AttributeModifier modifier = entry.modifier();
            if (!modifier.id().equals(Item.BASE_ATTACK_DAMAGE_ID)) continue;
            // 1 = the player's own damage, which the tooltip counts too ("9 Attack Damage").
            event.replaceModifier(entry.attribute(), new AttributeModifier(modifier.id(),
                    modifier.amount() + (1.0 + modifier.amount()) * bonus, modifier.operation()), entry.slot());
        }
    }

    /**
     * A trident is about to hurt something. Raises the trident's own damage and leaves the part from enchantments (Impaling) alone.
     * The level bonus is only added here for throws and Riptide: in melee it's already in the attack damage.
     * Highest priority: before other mods and our other perks change the hit.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHit(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        ItemStack trident = tridentOf(source);
        if (trident.isEmpty() || !(event.getEntity().level() instanceof ServerLevel level)) return;

        double multiplier; // from levels and perks
        double perkMultiplier; // the perks only
        boolean noPerks = TrainingDummy.ignoresPerks(event.getEntity());
        float base = TridentItem.BASE_DAMAGE;
        float enchantShare = 1;
        if (source.getDirectEntity() instanceof ThrownTrident thrown) {
            ThrownTridentPerks perks = thrown.getExistingDataOrNull(ModAttachments.THROWN_TRIDENT);
            if (perks == null) return; // not thrown by a player
            perkMultiplier = noPerks ? 1 : 1.0 + perks.damageBonus();
            multiplier = levelDamage(trident) * perkMultiplier;
        } else {
            Player player = (Player) source.getDirectEntity();
            perkMultiplier = noPerks ? 1 : 1.0 + weatherAndWaterBonus(player, trident);
            multiplier = perkMultiplier;
            if (player.isAutoSpinAttack()) multiplier *= levelDamage(trident);
            else base = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
            // Minecraft gives a hit before the cooldown is over only a part of the enchantment damage.
            enchantShare = player.getAttackStrengthScale(0.5f);
        }
        if (multiplier == 1.0) return;

        float enchantDamage = enchantShare * (EnchantmentHelper.modifyDamage(level, trident, event.getEntity(), source, base) - base);
        float own = Math.max(0, event.getAmount() - enchantDamage);
        double withoutPerks = event.getAmount() + own * (multiplier / perkMultiplier - 1.0);
        event.setAmount((float) (event.getAmount() + own * (multiplier - 1.0)));
        TrainingDummy.perk(event.getEntity(), event.getAmount() / withoutPerks);
    }

    /** Storm Channel and Aqua Affinity for this player right now, added up. 0.65 = +65%. */
    private static double weatherAndWaterBonus(Player player, ItemStack trident) {
        double bonus = 0;
        double storm = TridentPerk.STORM_CHANNEL.valueFor(trident);
        if (storm > 0 && isInRain(player)) bonus += storm;
        if (player.isEyeInFluid(FluidTags.WATER)) bonus += TridentPerk.AQUA_AFFINITY.valueFor(trident);
        return bonus;
    }

    /**
     * Does rain fall on this player? Under open water it's enough that rain falls on the surface right above:
     * Minecraft itself says it never rains underwater, and then Storm Channel and Aqua Affinity could never work together.
     */
    private static boolean isInRain(Player player) {
        Level level = player.level();
        if (!level.isRaining()) return false;
        BlockPos feet = player.blockPosition();
        BlockPos head = BlockPos.containing(player.getX(), player.getBoundingBox().maxY, player.getZ());
        if (level.isRainingAt(feet) || level.isRainingAt(head)) return true;
        if (!player.isEyeInFluid(FluidTags.WATER)) return false;

        BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, feet); // the first free block above everything
        BlockPos.MutableBlockPos pos = BlockPos.containing(player.getEyePosition()).mutable();
        for (; pos.getY() < surface.getY(); pos.move(0, 1, 0)) {
            if (!level.getFluidState(pos).is(FluidTags.WATER)) return false; // a roof, or ice
        }
        return level.isRainingAt(surface);
    }

    // ---------------- Tidal Thrust, and Aqua Affinity's attack speed ----------------

    /**
     * Before every tick of a player: the bonuses for what they are doing now. Runs on the server and in the player's own game
     * (which works out the swimming), so both start and stop at once when you switch items.
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() && !player.isLocalPlayer()) return;
        if (player instanceof ServerPlayer) refundLaunch(player);

        ItemStack held = player.getMainHandItem();
        double swimming = 0;
        double attacking = 0;
        if (ToolProgression.isTrident(held) && player.isInWater() && !ToolProgression.isBroken(held)) {
            if (player.isSwimming() && !player.isAutoSpinAttack()) swimming = TridentPerk.TIDAL_THRUST.valueFor(held);
            if (player.isEyeInFluid(FluidTags.WATER) && TridentPerk.AQUA_AFFINITY.isUnlocked(held)) attacking = ToolConfig.AQUA_AFFINITY_ATTACK_SPEED.get();
        }
        setBonus(player, NeoForgeMod.SWIM_SPEED, SWIM_SPEED_ID, swimming);
        setBonus(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, attacking);
    }

    /** Sets, changes or removes (0) a bonus on the player, as a share of the total. Not saved with the player. */
    private static void setBonus(Player player, Holder<Attribute> attribute, Identifier id, double share) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (share <= 0) {
            if (current != null) instance.removeModifier(id);
        } else if (current == null || current.amount() != share) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, share, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    // ---------------- Thrown tridents, and Swift Return ----------------

    /** A player just threw a trident: work out what the perks give it. */
    @SubscribeEvent
    public static void onThrown(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk() || !(event.getEntity() instanceof ThrownTrident thrown)) return;
        if (!(thrown.getOwner() instanceof ServerPlayer player) || thrown.hasData(ModAttachments.THROWN_TRIDENT)) return; // has it = came through a portal
        ItemStack trident = thrown.getPickupItemStackOrigin();
        if (!ToolProgression.isTrident(trident) || !ToolConfig.isLoaded()) return;
        thrown.setData(ModAttachments.THROWN_TRIDENT, new ThrownTridentPerks((float) weatherAndWaterBonus(player, trident),
                (float) (1.0 / (1.0 - TridentPerk.SWIFT_RETURN.valueFor(trident)))));
    }

    /**
     * Swift Return: a trident on its way back gets extra ticks, so it makes the same flight in less time (twice as many ticks = half
     * the time), whatever its Loyalty level or distance. Runs on the server and in the players' games, so it looks smooth.
     */
    @SubscribeEvent
    public static void onReturning(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ThrownTrident thrown) || !thrown.isNoPhysics()) return; // no physics = flying back
        ThrownTridentPerks perks = thrown.getExistingDataOrNull(ModAttachments.THROWN_TRIDENT);
        if (perks == null || perks.returnSpeed() <= 1) return;

        // 1.25 times as fast = one extra tick every 4 ticks.
        double extra = perks.returnSpeed() - 1;
        int ticks = (int) (Math.floor(thrown.tickCount * extra) - Math.floor((thrown.tickCount - 1) * extra));
        for (int i = 0; i < ticks && !thrown.isRemoved(); i++) {
            // Players pick things up once per tick. Look in between too, or a fast trident flies past its owner.
            if (thrown.getOwner() instanceof ServerPlayer owner && owner.isAlive() && !owner.isSpectator()
                    && owner.getBoundingBox().inflate(1.0, 0.5, 1.0).intersects(thrown.getBoundingBox())) {
                thrown.playerTouch(owner);
                if (thrown.isRemoved()) return;
            }
            thrown.tick();
        }
    }

    // ---------------- Throwing and Riptide: Riptide Mastery, warnings, broken state ----------------

    /** A broken trident can't be raised, so it can't be thrown or used for Riptide. */
    @SubscribeEvent
    public static void onRaise(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof Player) || !ToolProgression.isTrident(event.getItem()) || !ToolProgression.isBroken(event.getItem())) return;
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player) {
            player.sendSystemMessage(Component.literal("Your trident is broken. Repair it first.").withStyle(ChatFormatting.RED), true);
        }
    }

    /**
     * The player lets go of right-click, just before Minecraft throws the trident or launches the player.
     * Lowest priority: another mod may still cancel it.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRelease(LivingEntityUseItemEvent.Stop event) {
        ItemStack trident = event.getItem();
        if (!(event.getEntity() instanceof Player player) || !ToolProgression.isTrident(trident)) return;
        if (trident.getUseDuration(player) - event.getDuration() < MIN_HOLD_TICKS) return;

        // The same checks as Minecraft: with Riptide it only works in water or rain, and not while riding.
        float riptide = EnchantmentHelper.getTridentSpinAttackStrength(trident, player);
        if (riptide > 0 && (!player.isInWaterOrRain() || player.isPassenger())) return;

        boolean mastery = riptide > 0 && TridentPerk.RIPTIDE_MASTERY.isUnlocked(trident);
        if (mastery) {
            // On top of Minecraft's own push, in the same direction. Your own game moves you, so this runs on both sides.
            Vec3 push = player.getLookAngle().scale(riptide * TridentPerk.RIPTIDE_MASTERY.valueFor(trident));
            player.push(push.x, push.y, push.z);
        }
        if (!(player instanceof ServerPlayer serverPlayer) || player.hasInfiniteMaterials()) return;
        if (mastery && player.getRandom().nextDouble() < ToolConfig.RIPTIDE_MASTERY_DURABILITY_SAVING.get()) {
            FREE_LAUNCHES.put(player.getUUID(), new FreeLaunch(trident, trident.getDamageValue()));
        } else {
            ToolProgression.checkDurabilityWarnings(serverPlayer, trident);
        }
    }

    /**
     * Minecraft takes the durability during the launch, with no way to stop it, so a free launch gets it back here.
     * This runs before the first Riptide hit, which costs durability as normal.
     */
    private static void refundLaunch(Player player) {
        if (FREE_LAUNCHES.isEmpty()) return;
        FreeLaunch launch = FREE_LAUNCHES.remove(player.getUUID());
        // Unbreaking may have saved it already. Then there is nothing to give back.
        if (launch != null && launch.trident().getDamageValue() == launch.damageBefore() + 1) {
            launch.trident().setDamageValue(launch.damageBefore());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        refundLaunch(event.getEntity());
    }

    /** Low durability warning for melee and Riptide hits. (ToolEvents stops hits with a broken trident in the main hand.) */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack trident = meleeTrident(player);
        if (trident.isEmpty()) return;
        if (ToolProgression.isBroken(trident)) {
            event.setCanceled(true); // a Riptide attack from the offhand
        } else if (!player.hasInfiniteMaterials()) {
            ToolProgression.checkDurabilityWarnings(player, trident);
        }
    }

    // ---------------- XP ----------------

    /** XP comes only from kills, like swords and spears: a share of the mob's max health. */
    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        killedMob = null; // forget the last one, whatever killed this mob
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() instanceof Player) return;
        ItemStack trident = tridentOf(event.getSource());
        if (trident.isEmpty()) return;
        killedMob = event.getEntity();
        killedWith = trident;
        int xp = chanceRound(player, ToolProgression.killXp(event.getEntity(), ToolConfig.SWORD_XP_PER_KILL_HEALTH.get()));
        if (xp > 0) ToolProgression.addXp(player, trident, xp);
    }

    /** The world is closed: don't keep parts of it in memory. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        killedMob = null;
        killedWith = ItemStack.EMPTY;
    }

    /** Was this mob, whose XP orbs are dropping right now, killed with a trident? Then the weapon in the hand gets none of them. */
    public static boolean isTridentKill(LivingEntity mob) {
        return mob == killedMob;
    }

    /** The trident absorbs part of the mob's experience orbs, and the player gets the rest. */
    @SubscribeEvent(priority = EventPriority.LOW) // after SwordEvents, which asks isTridentKill
    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!isTridentKill(event.getEntity())) return;
        ItemStack trident = killedWith;
        killedMob = null;
        killedWith = ItemStack.EMPTY;
        if (!(event.getAttackingPlayer() instanceof ServerPlayer player)) return;
        if (ToolProgression.getLevel(trident) >= ToolProgression.tierMaxLevel(trident.getItem())) return;

        int dropped = event.getDroppedExperience();
        int taken = Math.min(chanceRound(player, dropped * ToolConfig.SWORD_ORB_XP_SHARE.get()), dropped);
        if (taken <= 0) return;
        event.setDroppedExperience(dropped - taken);
        ToolProgression.addXp(player, trident, taken);
    }

    /** Rounds by chance: 0.25 gives 1 a quarter of the time, 2.6 gives 3 sixty percent of the time. */
    private static int chanceRound(ServerPlayer player, double amount) {
        int whole = (int) amount;
        return player.getRandom().nextDouble() < amount - whole ? whole + 1 : whole;
    }
}
