package com.dhtdesign.toolleveling.trainingdummy;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Places a Training Dummy that faces you, the same way as Minecraft's armor stand. A dummy you picked up keeps its settings on the item. */
public class TrainingDummyItem extends Item {

    public TrainingDummyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() == Direction.DOWN) return InteractionResult.FAIL;
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockPos pos = new BlockPlaceContext(context).getClickedPos();
        DummySettings settings = stack.getOrDefault(ModComponents.TRAINING_DUMMY.get(), DummySettings.DEFAULT);
        EntityType<TrainingDummy> type = ModEntities.trainingDummy(settings.mobType());

        Vec3 place = Vec3.atBottomCenterOf(pos);
        AABB box = type.getDimensions().makeBoundingBox(place.x(), place.y(), place.z());
        if (!level.noCollision(null, box) || !level.getEntities(null, box).isEmpty()) return InteractionResult.FAIL;
        if (level instanceof ServerLevel serverLevel) {
            TrainingDummy dummy = type.create(serverLevel, EntityType.createDefaultStackConfig(serverLevel, stack, context.getPlayer()), pos,
                    EntitySpawnReason.SPAWN_ITEM_USE, true, true);
            if (dummy == null) return InteractionResult.FAIL;
            float facing = Mth.floor((Mth.wrapDegrees(context.getRotation() - 180.0F) + 22.5F) / 45.0F) * 45.0F;
            dummy.snapTo(dummy.getX(), dummy.getY(), dummy.getZ(), facing, 0.0F);
            if (context.getPlayer() != null) dummy.setOwner(context.getPlayer());
            dummy.setSettings(settings);
            serverLevel.addFreshEntityWithPassengers(dummy);
            level.playSound(null, dummy.getX(), dummy.getY(), dummy.getZ(), SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.75F, 0.8F);
            dummy.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
        }
        stack.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
