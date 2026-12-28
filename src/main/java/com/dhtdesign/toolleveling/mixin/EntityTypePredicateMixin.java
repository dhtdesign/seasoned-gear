package com.dhtdesign.toolleveling.mixin;

import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Enchantments such as Smite ask this what they hit. A Training Dummy that stands in for a mob answers with that mob, so enchantments of other mods work too. */
@Mixin(EntityTypePredicate.class)
public abstract class EntityTypePredicateMixin {

    @ModifyExpressionValue(method = "matches(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;typeHolder()Lnet/minecraft/core/Holder;"))
    private Holder<EntityType<?>> toolleveling$dummyAsMob(Holder<EntityType<?>> type, Entity entity, ServerLevel level, Vec3 position) {
        return entity instanceof TrainingDummy dummy && dummy.mob() != null ? dummy.mob().type().builtInRegistryHolder() : type;
    }
}
