package com.dhtdesign.toolleveling.tools.fishingrod;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.mixin.FishingHookAccessor;
import com.dhtdesign.toolleveling.tools.ToolProgression;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * What the rod's perks do to the bobber:
 * - Faster bites (levels ending in 0): shortens the wait that Lure leaves.
 * - Quick Cast: the bobber flies the same path in less time.
 * - Deep Angler: the bobber sinks below the surface and stays there.
 * The movement runs on both the server and the client, like Minecraft's own bobber code, so it looks smooth.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class FishingBobber {

    /**
     * FLYING, HOOKED_IN_ENTITY or BOBBING. Still found by name, because this type is private in Minecraft: FishingBobberTest checks
     * the names. (The bobber's other fields are in FishingHookAccessor.)
     */
    private static final Field STATE = ObfuscationReflectionHelper.findField(FishingHook.class, "currentState");
    static final String FLYING = "FLYING";
    static final String BOBBING = "BOBBING";

    /** How high the bobber floats in the top water block. */
    private static final double FLOAT_HEIGHT = 0.888;
    private static final double SINK_PER_TICK = 0.15;
    /** How far the bobber is pulled down during a bite, and how fast. */
    private static final double BITE_DIP = 0.5;
    private static final double DIP_PER_TICK = 0.4;
    /** How often the water around the bobber is checked again, in ticks. */
    private static final int CHECK_INTERVAL = 10;

    /** The bite timer of each bobber as we last saw it, to notice when Minecraft picks a new waiting time. (Server only.) */
    private static final Map<FishingHook, Integer> LAST_WAIT = new WeakHashMap<>();

    /** How deep a bobber can go: `blocks` below the top water block at height topY. openWater = open water at the surface. */
    private record Dive(int topY, int blocks, boolean openWater, int checkedAt) {
    }

    // Two maps: in singleplayer the server's and the client's bobber have the same id and would count as the same key.
    private static final Map<FishingHook, Dive> SERVER_DIVES = new WeakHashMap<>();
    private static final Map<FishingHook, Dive> CLIENT_DIVES = new WeakHashMap<>();

    @SubscribeEvent
    public static void onBobberTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof FishingHook hook) || hook.isRemoved()) return;
        Player player = hook.getPlayerOwner();
        if (player == null) return;
        ItemStack rod = FishingEvents.heldRod(player);
        if (rod.isEmpty()) return;
        if (!hook.level().isClientSide()) speedUpBites(hook, rod);
        flyFaster(hook, rod);
        if (!hook.isRemoved()) stayDeep(hook, rod);
    }

    // ---------------- Faster bites ----------------

    /**
     * The timer only counts down, so if it went up, Minecraft just picked a new waiting time (Lure already taken off).
     * Shorten it once: 20% faster = divided by 1.2.
     */
    private static void speedUpBites(FishingHook hook, ItemStack rod) {
        float multiplier = ToolProgression.biteSpeedMultiplier(rod);
        if (multiplier <= 1.0f) return;
        FishingHookAccessor timers = (FishingHookAccessor) hook;
        int wait = timers.toolleveling$getWait();
        if (wait > LAST_WAIT.getOrDefault(hook, 0)) {
            wait = Math.max(1, Math.round(wait / multiplier));
            timers.toolleveling$setWait(wait);
        }
        LAST_WAIT.put(hook, wait);
    }

    // ---------------- Quick Cast ----------------

    /**
     * Gives the flying bobber extra ticks: same path and same landing spot, only sooner.
     * 25% less time = 1.33 ticks per tick, so one extra tick every third tick.
     */
    private static void flyFaster(FishingHook hook, ItemStack rod) {
        double reduction = Math.min(0.9, FishingPerk.QUICK_CAST.valueFor(rod));
        if (reduction <= 0) return;
        double extraPerTick = 1 / (1 - reduction) - 1;
        int extra = (int) (Math.floor(hook.tickCount * extraPerTick) - Math.floor((hook.tickCount - 1) * extraPerTick));
        for (int i = 0; i < extra && isInState(hook, FLYING) && !hook.isRemoved(); i++) {
            hook.tick();
        }
    }

    private static boolean isInState(FishingHook hook, String state) {
        try {
            return ((Enum<?>) STATE.get(hook)).name().equals(state);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Can't read the state of the fishing bobber", e);
        }
    }

    // ---------------- Deep Angler ----------------

    /** Minecraft makes the bobber float up. This puts it at its depth again, after Minecraft moved it. */
    private static void stayDeep(FishingHook hook, ItemStack rod) {
        int maxDepth = (int) FishingPerk.DEEP_ANGLER.valueFor(rod);
        if (maxDepth <= 0 || !isInState(hook, BOBBING)) return;
        Level level = hook.level();
        BlockPos pos = hook.blockPosition();
        if (!isWater(level, pos)) return;

        // Look for the surface. Too far down (cast under water): let the bobber float up first.
        BlockPos top = pos;
        while (isWater(level, top.above())) {
            top = top.above();
            if (top.getY() - pos.getY() > maxDepth) return;
        }

        Map<FishingHook, Dive> dives = level.isClientSide() ? CLIENT_DIVES : SERVER_DIVES;
        Dive dive = dives.get(hook);
        if (dive == null || dive.topY() != top.getY() || hook.tickCount - dive.checkedAt() >= CHECK_INTERVAL) {
            dive = findDepth(level, top, maxDepth, hook.tickCount);
            dives.put(hook, dive);
        }
        if (dive.blocks() == 0) return; // too shallow: normal fishing

        boolean biting = ((FishingHookAccessor) hook).toolleveling$isBiting();
        double target = top.getY() + FLOAT_HEIGHT - dive.blocks() - (biting ? BITE_DIP : 0);
        double speed = biting ? DIP_PER_TICK : SINK_PER_TICK;
        double y = hook.yo + Mth.clamp(target - hook.yo, -speed, speed); // yo = the height before this tick
        hook.setPos(hook.getX(), y, hook.getZ());
        hook.setDeltaMovement(hook.getDeltaMovement().multiply(1, 0, 1));

        if (level instanceof ServerLevel serverLevel && pos.getY() < top.getY()) {
            // Under water Minecraft can't see a roof or land above the surface, so the check at the surface counts too.
            if (!dive.openWater()) ((FishingHookAccessor) hook).toolleveling$setOpenWater(false);
            keepSurfaceSpeed(hook, serverLevel, pos, top);
            if (biting) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, hook.getX(), top.getY() + 1.0, hook.getZ(), 3, 0.15, 0, 0.15, 0);
            }
        }
    }

    /** Goes down block by block. In open water it stops where the water would no longer be open (5x5 blocks around and below). */
    private static Dive findDepth(Level level, BlockPos top, int maxDepth, int now) {
        boolean open = isLayer(level, top.below(), true) && isLayer(level, top, true)
                && isLayer(level, top.above(), false) && isLayer(level, top.above(2), false);
        int blocks = 0;
        while (blocks < maxDepth) {
            BlockPos next = top.below(blocks + 1);
            if (!isStillWater(level, next) || (open && !isLayer(level, next.below(), true))) break;
            blocks++;
        }
        return new Dive(top.getY(), blocks, open, now);
    }

    /** The same spot, but at the surface of the water it is in. */
    static Vec3 surfaceAbove(Level level, Vec3 spot) {
        BlockPos pos = BlockPos.containing(spot);
        int up = 0;
        while (up <= FishingPerk.MAX_DEPTH && isWater(level, pos.above(up + 1))) up++;
        return up == 0 ? spot : new Vec3(spot.x, pos.getY() + up + FLOAT_HEIGHT, spot.z);
    }

    private static boolean isWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    /** The same rule as Minecraft's open water check: a water source without anything solid in it. */
    private static boolean isStillWater(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getFluidState().is(FluidTags.WATER) && state.getFluidState().isSource()
                && state.getCollisionShape(level, pos).isEmpty();
    }

    /** True if the 5x5 blocks around pos are all water, or all air and lily pads. */
    private static boolean isLayer(Level level, BlockPos center, boolean water) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
            BlockState state = level.getBlockState(pos);
            boolean matches = water ? isStillWater(level, pos) : state.isAir() || state.is(Blocks.LILY_PAD);
            if (!matches) return false;
        }
        return true;
    }

    /**
     * Fish come slower without a view of the sky, and faster in rain. Under water Minecraft always sees "no sky".
     * This gives back what the bobber would have had at the surface, so depth never makes fishing slower.
     */
    private static void keepSurfaceSpeed(FishingHook hook, ServerLevel level, BlockPos pos, BlockPos top) {
        BlockPos aboveWater = top.above();
        if (!level.canSeeSky(aboveWater) || level.canSeeSky(pos.above())) return;
        int extra = 0;
        if (level.getRandom().nextFloat() < 0.5f) extra++;
        if (level.getRandom().nextFloat() < 0.25f && level.isRainingAt(aboveWater)) extra++;
        // Never below 1: Minecraft itself has to do the last step.
        FishingHookAccessor timers = (FishingHookAccessor) hook;
        boolean approaching = timers.toolleveling$getApproach() > 0;
        int left = approaching ? timers.toolleveling$getApproach() : timers.toolleveling$getWait();
        if (extra <= 0 || left <= 1) return;
        int shorter = Math.max(1, left - extra);
        if (approaching) timers.toolleveling$setApproach(shorter);
        else timers.toolleveling$setWait(shorter);
    }
}
