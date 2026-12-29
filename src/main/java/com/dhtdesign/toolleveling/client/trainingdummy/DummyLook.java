package com.dhtdesign.toolleveling.client.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyArmor;
import com.dhtdesign.toolleveling.trainingdummy.DummyMob;
import com.dhtdesign.toolleveling.trainingdummy.DummyPart;
import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings.Preset;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WitherRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.slf4j.Logger;

/**
 * Draws a Training Dummy as the mob it stands in for. Like a monster spawner, it keeps a mob that is not in the world and lets the
 * game draw it, so it works for mobs of other mods too. That mob never moves or does anything by itself.
 */
final class DummyLook {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** The mob that is drawn for each dummy. */
    private static final Map<TrainingDummy, LivingEntity> MOBS = new WeakHashMap<>();
    /** Mobs of other mods that can't be drawn this way. Their dummies keep the normal look. */
    private static final Set<EntityType<?>> BROKEN = new HashSet<>();

    /** Custom armor, or an item in the hand, that can't be drawn on a mob or a player. The dummy still has it, but you don't see it. */
    private static final Set<Item> BROKEN_ARMOR = new HashSet<>();

    private static final List<String> FLIPPED_NAMES = List.of("Dinnerbone", "Grumm");

    /** Puts its feet on the ground. */
    private static final float DRAGON_UP = 0.2F;
    /** The Ghast stands on the tips of its tentacles. In blocks of a real Ghast. */
    private static final float GHAST_UP = 3.5F;
    /** The dragon can't lie on its side because of its wings. It only leans over. */
    private static final float DRAGON_FALL = 0.35F;

    private DummyLook() {
    }

    /** What to draw in this frame, or null for the normal dummy. */
    static EntityRenderState extract(TrainingDummy dummy, EntityRenderDispatcher dispatcher, float partialTick) {
        DummyMob look = dummy.look();
        if (look == null || BROKEN.contains(drawn(look))) return null;
        try {
            LivingEntity mob = MOBS.get(dummy);
            if (mob == null || mob.getType() != drawn(look) || mob.level() != dummy.level()) {
                mob = create(dummy, look);
                MOBS.put(dummy, mob);
            }
            follow(mob, dummy);
            EntityRenderState state = dispatcher.extractEntity(mob, partialTick);
            state.nameTag = null;
            boolean flips = hasFlippedName(dummy, mob);
            if (mob instanceof DummyPlayer) {
                DummyPosture moving = TrainingDummyScreen.movingOn(dummy);
                DummyPose pose = moving == null ? dummy.pose() : moving.pose();
                DummyPoseModel.set(state, pose, moving == null ? dummy.shape() : moving.shape());
                flips &= pose.canFlip();
            }
            if (state instanceof LivingEntityRenderState living) living.isUpsideDown = flips;
            if (state instanceof AvatarRenderState player) player.showCape = dummy.showsCape();
            // The Wither turns its side heads by itself, and this one does nothing by itself: they would always look to the south.
            if (state instanceof WitherRenderState wither) Arrays.fill(wither.yHeadRots, wither.bodyRot);
            // Out of the water a fish lies on its side.
            if (state instanceof LivingEntityRenderState living && look.type().getCategory() == MobCategory.WATER_AMBIENT) living.isInWater = true;
            return state;
        } catch (RuntimeException | LinkageError problem) {
            giveUp(drawn(look), copies(dummy), problem);
            return null;
        }
    }

    /** Minecraft puts players and mobs with these names on their head. A player's name is typed in, so there it doesn't need the capital letter. */
    private static boolean hasFlippedName(TrainingDummy dummy, LivingEntity mob) {
        String tag = dummy.getCustomName() == null ? "" : dummy.getCustomName().getString();
        String player = mob instanceof DummyPlayer ? dummy.playerName() : "";
        return FLIPPED_NAMES.stream().anyMatch(name -> name.equals(tag) || name.equalsIgnoreCase(player));
    }

    private static boolean isUpsideDown(EntityRenderState state) {
        return state instanceof LivingEntityRenderState living && living.isUpsideDown;
    }

    /** The player it looks like right now, or null. */
    static DummyPlayer player(TrainingDummy dummy) {
        return dummy.look() != null && dummy.look().is(EntityTypes.PLAYER) && MOBS.get(dummy) instanceof DummyPlayer player ? player : null;
    }

    /** Players can't be created by their type. Minecraft has the mannequin for that. */
    private static EntityType<?> drawn(DummyMob look) {
        return look.is(EntityTypes.PLAYER) ? EntityTypes.MANNEQUIN : look.type();
    }

    private static LivingEntity create(TrainingDummy dummy, DummyMob look) {
        if (look.is(EntityTypes.PLAYER)) return new DummyPlayer(dummy.level());
        // Without Minecraft's checks: on Peaceful it creates no hostile mobs, and this one is only drawn.
        EntitySpawnRequest request = new EntitySpawnRequest(EntitySpawnReason.SPAWNER, true);
        if (!(look.type().create(dummy.level(), request) instanceof LivingEntity mob)) throw new IllegalStateException("Not a living entity");
        mob.setId(-1); // the same as in a monster spawner
        if (mob instanceof Mob withAi) withAi.setNoAi(true); // or Piglins shake outside the Nether
        if (mob instanceof AbstractCubeMob cube && look.cubeSize() > 0) cube.setSize(look.cubeSize(), false);
        return mob;
    }

    /** It is where the dummy is, looks where it looks, and turns red when it is hit. */
    private static void follow(LivingEntity mob, TrainingDummy dummy) {
        mob.tickCount = 0; // a Shulker slides to its new place when it has been in the world for a while
        mob.setPos(dummy.position().add(dummy.seat()).add(0, dummy.lift(), 0));
        mob.xo = mob.xOld = mob.getX();
        mob.yo = mob.yOld = mob.getY();
        mob.zo = mob.zOld = mob.getZ();
        mob.tickCount = dummy.tickCount;
        mob.setOnGround(dummy.lift() == 0);
        mob.setCustomName(dummy.getCustomName()); // Minecraft's secrets, such as a sheep named jeb_
        float yaw = dummy.getYRot();
        mob.setYRot(yaw);
        mob.yRotO = mob.yBodyRot = mob.yBodyRotO = mob.yHeadRot = mob.yHeadRotO = yaw;
        List<Item> copies = copies(dummy);
        for (EquipmentSlot slot : DummyArmor.SLOTS) {
            if (dummy.wearsCopies()) wearCopy(mob, slot, copies.isEmpty() ? ItemStack.EMPTY : dummy.getItemBySlot(slot));
            else wear(mob, slot, dummy.wornSet());
        }
        if (mob instanceof DummyPlayer player) {
            player.setName(dummy.playerName());
            wearCopy(player, EquipmentSlot.MAINHAND, copies.isEmpty() ? ItemStack.EMPTY : dummy.getMainHandItem());
            wearCopy(player, EquipmentSlot.OFFHAND, copies.isEmpty() ? ItemStack.EMPTY : dummy.getOffhandItem());
        }
        mob.hurtTime = dummy.hurtTime;
        mob.hurtDuration = dummy.hurtDuration;
        if (mob instanceof EnderDragon dragon) {
            dragon.flightHistory.record(0, yaw + 180); // dragons are drawn the other way around
            for (int i = 0; i < 64 && dragon.flightHistory.get(63).yRot() != yaw + 180; i++) dragon.flightHistory.record(0, yaw + 180);
            dragon.oFlapTime = flap(dummy.tickCount);
            dragon.flapTime = flap(dummy.tickCount + 1);
        }
    }

    /** The custom armor it wears and the item it holds, if they can be drawn. */
    static List<Item> copies(TrainingDummy dummy) {
        List<Item> items = new ArrayList<>();
        if (dummy.wearsCopies()) for (EquipmentSlot slot : DummyArmor.SLOTS) items.add(dummy.getItemBySlot(slot).getItem());
        if (!dummy.getMainHandItem().isEmpty()) items.add(dummy.getMainHandItem().getItem());
        if (!dummy.getOffhandItem().isEmpty()) items.add(dummy.getOffhandItem().getItem());
        return items.stream().anyMatch(BROKEN_ARMOR::contains) ? List.of() : items;
    }

    private static void wearCopy(LivingEntity mob, EquipmentSlot slot, ItemStack piece) {
        if (mob.getItemBySlot(slot) != piece) mob.setItemSlot(slot, piece);
    }

    private static void wear(LivingEntity mob, EquipmentSlot slot, Preset set) {
        Item item = set == null ? Items.AIR : armor(set, slot);
        // Seasoned is netherite too, so that one shines.
        boolean shines = set == Preset.SEASONED;
        ItemStack worn = mob.getItemBySlot(slot);
        if (worn.is(item) && worn.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE) == shines) return;
        ItemStack stack = new ItemStack(item);
        if (shines) stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        mob.setItemSlot(slot, stack);
    }

    private static Item armor(Preset set, EquipmentSlot slot) {
        return switch (set) {
            case STANDARD -> Items.AIR;
            case IRON -> pick(slot, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
            case DIAMOND -> pick(slot, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
            case NETHERITE, SEASONED -> pick(slot, Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS);
        };
    }

    private static Item pick(EquipmentSlot slot, Item head, Item chest, Item legs, Item feet) {
        return switch (slot) {
            case HEAD -> head;
            case CHEST -> chest;
            case LEGS -> legs;
            default -> feet;
        };
    }

    /** Its wings move slowly while they stay up. The rest of a flap would put them in the ground. */
    private static float flap(int tick) {
        return (1.2F + 0.5F * Mth.sin(tick * 0.08F)) / Mth.TWO_PI;
    }

    /** If it can't be drawn, the normal dummy is drawn from the next frame on. */
    static void submit(TrainingDummyRenderState state, EntityRenderDispatcher dispatcher, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        PoseStack own = new PoseStack(); // if a mob breaks off halfway, the rest of the world still stands straight
        own.last().set(poseStack.last());

        boolean dragon = state.mob.entityType == EntityTypes.ENDER_DRAGON;
        own.translate(state.seat.x, state.seat.y, state.seat.z);
        own.translate(0, state.lift * (1 - Math.min(1, state.mapFall / Mth.HALF_PI)), 0); // a defeated one drops to the ground
        if (state.mapFall > 0) {
            // Like every mob it falls on its side: the side that is away from you. It rests on that side, not half in the ground.
            float yaw = state.bodyRot * Mth.DEG_TO_RAD;
            float side = state.mapX * Mth.cos(yaw) + state.mapZ * Mth.sin(yaw) < 0 ? -1 : 1;
            float angle = dragon ? state.mapFall * DRAGON_FALL : state.mapFall;
            if (!dragon) own.translate(0, Mth.sin(Math.min(Mth.HALF_PI, angle)) * state.boundingBoxWidth / 2, 0);
            own.rotate(new Quaternionf().rotationAxis(angle, side * Mth.sin(yaw), 0, -side * Mth.cos(yaw)));
        }
        own.rotate(new Quaternionf().rotationAxis(state.mapWobble, state.mapZ, 0, -state.mapX));
        own.scale(state.mobScale, state.mobScale, state.mobScale);
        DummyPoseModel.move(state.mob, state.bodyRot, own);
        if (dragon) {
            float yaw = state.bodyRot * Mth.DEG_TO_RAD;
            own.translate(Mth.sin(yaw) * DummyPart.DRAGON_BACK, DRAGON_UP, -Mth.cos(yaw) * DummyPart.DRAGON_BACK);
        }
        if (state.mob.entityType == EntityTypes.GHAST && !isUpsideDown(state.mob)) own.translate(0, GHAST_UP, 0);
        if (state.mobScale != 1) state.mob.shadowPieces.clear(); // they are only right at the real size
        if (state.mapFall > 0 || DummyPoseModel.hasPose(state.mob)) state.mob.shadowPieces.clear(); // they would turn with the body
        try {
            dispatcher.submit(state.mob, camera, 0, 0, 0, own, collector);
        } catch (RuntimeException | LinkageError problem) {
            giveUp(state.mob.entityType, state.copies, problem);
        }
    }

    /** With custom armor on or an item in its hand, that is probably the problem: first it is tried without. */
    private static void giveUp(EntityType<?> type, List<Item> copies, Throwable problem) {
        if (!copies.isEmpty()) {
            for (Item item : copies) {
                if (item != Items.AIR) BROKEN_ARMOR.add(item);
            }
            LOGGER.warn("A Training Dummy can't show {}, so they are invisible", copies, problem);
            return;
        }
        if (BROKEN.add(type)) LOGGER.warn("A Training Dummy can't look like {}, so it keeps its normal look", EntityType.getKey(type), problem);
    }
}
