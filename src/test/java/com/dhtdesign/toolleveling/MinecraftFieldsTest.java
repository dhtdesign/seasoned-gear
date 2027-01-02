package com.dhtdesign.toolleveling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dhtdesign.toolleveling.mixin.BrushableBlockEntityAccessor;
import com.dhtdesign.toolleveling.mixin.FishingHookAccessor;
import com.dhtdesign.toolleveling.mixin.LivingEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Minecraft's hidden fields that the perks use still exist. (ClientInputAccessor is checked when the game loads that class.) */
@ExtendWith(EphemeralTestServerProvider.class)
class MinecraftFieldsTest {

    @Test
    void suspiciousBlock() {
        var block = (BrushableBlockEntityAccessor) new BrushableBlockEntity(BlockPos.ZERO, Blocks.SUSPICIOUS_SAND.defaultBlockState());
        assertNull(block.toolleveling$getLootTable());
        block.toolleveling$setCooldownEnd(25);
        assertEquals(25, block.toolleveling$getCooldownEnd());
    }

    @Test
    void bobberAndAttackCooldown() {
        assertTrue(FishingHookAccessor.class.isAssignableFrom(FishingHook.class));
        assertTrue(LivingEntityAccessor.class.isAssignableFrom(LivingEntity.class));
    }
}
