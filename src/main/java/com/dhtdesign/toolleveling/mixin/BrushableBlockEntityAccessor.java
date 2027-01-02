package com.dhtdesign.toolleveling.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** What a suspicious block will give, and when it can be brushed again. See BrushEvents.beforeStroke. */
@Mixin(BrushableBlockEntity.class)
public interface BrushableBlockEntityAccessor {

    /** Null after the first stroke. */
    @Accessor("lootTable")
    ResourceKey<LootTable> toolleveling$getLootTable();

    @Accessor("coolDownEndsAtTick")
    long toolleveling$getCooldownEnd();

    @Accessor("coolDownEndsAtTick")
    void toolleveling$setCooldownEnd(long gameTime);
}
