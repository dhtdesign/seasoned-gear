package com.dhtdesign.toolleveling.upgrade.magnet;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * The pull of the Magnet card on one item or experience orb. It's stored on that item or orb (ModAttachments.MAGNET_PULL),
 * so each one has its own time limit. Magnet decides what gets pulled; this file moves it:
 * - it flies to the player, a bit faster every tick (magnetAcceleration) up to magnetMaxSpeed, straight through walls;
 * - close enough to be picked up it's let go, and Minecraft picks it up, or it lies at the player's feet when nothing fits;
 * - when the player walks away from it, it follows.
 * The pull ends for good after magnetAttractionDuration, when the item is out of range, and when the player puts the tool away,
 * switches Magnet off, breaks the tool, dies or leaves. Then it's a normal item again.
 *
 * While it's pulled only this player can pick the item up, and it only merges with other items on their way to the same player.
 * So it never takes along items that were already lying there.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class MagnetPull {

    /** Saved with the world only to clean up afterwards: an item that is loaded again has no tool any more, so its pull ends. */
    public static final MapCodec<MagnetPull> MAP_CODEC =
            UUIDUtil.CODEC.fieldOf("player").xmap(MagnetPull::new, pull -> pull.player);
    /** Players' games only need to know who it flies to. */
    public static final StreamCodec<ByteBuf, MagnetPull> STREAM_CODEC =
            UUIDUtil.STREAM_CODEC.map(MagnetPull::new, pull -> pull.player);

    /** A drop from farther away than the range may lag this many blocks behind a player who walks away while it gets up to speed. */
    private static final double SLACK = 4;
    /** The speed (blocks per tick) that is left when an item arrives, or is let go. */
    private static final double ARRIVAL_SPEED = 0.1;

    private final UUID player;
    /** The tool itself, not a copy: the pull ends when it's no longer in the player's hand. */
    private ItemStack tool = ItemStack.EMPTY;
    private int ticksLeft = 0;
    /** How far from the player it may be. Shrinks to magnetRange while a drop from farther away comes closer. */
    private double reach = 0;
    /** Blocks per tick. 0 = lying still, or arrived. */
    private double speed = 0;

    /** Only during one tick: where it was at the start and how it moves in this tick. null = Minecraft moves it. */
    private Vec3 start;
    private Vec3 step;

    public MagnetPull(UUID player) {
        this.player = player;
    }

    // ---------------- Start and end ----------------

    /** Items that were pulled before. Only used with magnetOwnDropsOnly = false, or they would be pulled again and again. */
    private static final Map<Entity, Boolean> DONE = new WeakHashMap<>();

    /**
     * Starts pulling an item or orb. `fromAnywhere` = also from outside the range, for blocks: Vein Miner tunnels and tall trees
     * reach farther than 16 blocks, and every block should come to the player.
     */
    static void start(Entity entity, Player player, ItemStack tool, boolean fromAnywhere) {
        if (entity.hasData(ModAttachments.MAGNET_PULL)) return;
        MagnetPull pull = new MagnetPull(player.getUUID());
        pull.tool = tool;
        pull.ticksLeft = ToolConfig.MAGNET_DURATION.get();
        pull.reach = ToolConfig.MAGNET_RANGE.get();
        if (fromAnywhere) pull.reach = Math.max(pull.reach, distance(entity, player) + SLACK);
        entity.setData(ModAttachments.MAGNET_PULL, pull);
        if (entity instanceof ItemEntity item && item.getTarget() == null) item.setTarget(player.getUUID());
    }

    static boolean wasPulled(Entity entity) {
        return entity.hasData(ModAttachments.MAGNET_PULL) || DONE.containsKey(entity);
    }

    private void end(Entity entity) {
        entity.removeData(ModAttachments.MAGNET_PULL);
        if (entity instanceof ItemEntity item && player.equals(item.getTarget())) item.setTarget(null);
        if (speed > 0) slowDown(entity);
        if (!ToolConfig.MAGNET_OWN_DROPS_ONLY.get()) DONE.put(entity, true);
    }

    // ---------------- Every tick ----------------

    private static MagnetPull of(Entity entity) {
        if (!(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrb)) return null;
        return entity.getExistingDataOrNull(ModAttachments.MAGNET_PULL);
    }

    /** Before Minecraft moves the item: decide how it moves in this tick. */
    @SubscribeEvent
    public static void onTickStart(EntityTickEvent.Pre event) {
        MagnetPull pull = of(event.getEntity());
        if (pull == null) return;
        if (event.getEntity().level().isClientSide()) pull.planOnClient(event.getEntity());
        else pull.plan(event.getEntity());
    }

    private void plan(Entity entity) {
        step = null;
        Player to = entity.level().getPlayerByUUID(player); // null = left, or in another dimension
        if (ticksLeft-- <= 0 || to == null || !to.isAlive() || to.isSpectator() || !Magnet.canPull(to, tool)
                || (entity instanceof ItemEntity item && !ToolConfig.MAGNET_ATTRACT_WHEN_FULL.get() && !Magnet.hasRoom(to, item.getItem()))) {
            end(entity);
            return;
        }
        double distance = distance(entity, to);
        if (distance > reach) {
            end(entity);
            return;
        }
        reach = Math.max(ToolConfig.MAGNET_RANGE.get(), Math.min(reach, distance + SLACK));

        if (hasArrived(entity, to)) {
            if (speed > 0) slowDown(entity);
            speed = 0;
            return;
        }
        speed = Math.min(ToolConfig.MAGNET_MAX_SPEED.get(), speed + ToolConfig.MAGNET_ACCELERATION.get());
        Vec3 way = target(to).subtract(entity.position());
        double length = way.length();
        moveBy(entity, length <= speed ? way : way.scale(speed / length));
        entity.needsSync = true; // tell the players' games every tick, so it looks smooth
    }

    /** A player's own game doesn't aim: it goes on with the speed the server sent, but through walls and without falling. */
    private void planOnClient(Entity entity) {
        step = null;
        // Minecraft already moves orbs smoothly from one position of the server to the next.
        if (entity instanceof ExperienceOrb) return;
        Player to = entity.level().getPlayerByUUID(player);
        if (to != null && hasArrived(entity, to)) slowDown(entity);
        else moveBy(entity, entity.getDeltaMovement());
    }

    private void moveBy(Entity entity, Vec3 movement) {
        if (!ToolConfig.MAGNET_THROUGH_WALLS.get()) {
            entity.setDeltaMovement(movement); // Minecraft moves it, and stops it at walls
            return;
        }
        start = entity.position();
        step = movement;
        entity.setDeltaMovement(Vec3.ZERO);
    }

    /** After Minecraft's own tick (despawning, merging, pickup delay ...): put it where it should be. Minecraft itself would stop it at walls. */
    @SubscribeEvent
    public static void onTickEnd(EntityTickEvent.Post event) {
        MagnetPull pull = of(event.getEntity());
        if (pull == null || pull.step == null || event.getEntity().isRemoved()) return;
        event.getEntity().setPos(pull.start.add(pull.step));
        event.getEntity().setDeltaMovement(pull.step);
        pull.step = null;
    }

    // ---------------- Where to ----------------

    /** Just above the feet. */
    private static Vec3 target(Player player) {
        return player.position().add(0, 0.25, 0);
    }

    private static double distance(Entity entity, Player player) {
        return entity.position().distanceTo(target(player));
    }

    /** Close enough for Minecraft to pick it up (the same area as in Player.aiStep), and not inside a wall or the floor. */
    private static boolean hasArrived(Entity entity, Player player) {
        AABB pickupArea = player.getBoundingBox().inflate(1.0, 0.5, 1.0);
        return pickupArea.intersects(entity.getBoundingBox())
                && (!ToolConfig.MAGNET_THROUGH_WALLS.get() || entity.level().noCollision(entity, entity.getBoundingBox().deflate(1.0E-7)));
    }

    /** Without this it would shoot past the player. */
    private static void slowDown(Entity entity) {
        Vec3 movement = entity.getDeltaMovement();
        double length = movement.length();
        if (length > ARRIVAL_SPEED) entity.setDeltaMovement(movement.scale(ARRIVAL_SPEED / length));
        entity.needsSync = true;
    }
}
