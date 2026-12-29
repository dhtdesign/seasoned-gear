package com.dhtdesign.toolleveling.mixin;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The hit boxes of all dragons in a dimension, by ID. A Training Dummy adds its own when it takes the shape of the dragon. */
@Mixin(ServerLevel.class)
public interface ServerLevelAccessor {

    @Accessor("dragonParts")
    Int2ObjectMap<PartEntity<?>> toolleveling$dragonParts();
}
