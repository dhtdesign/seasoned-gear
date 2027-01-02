package com.dhtdesign.toolleveling.mixin;

import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The bite timers of a fishing bobber, and whether it is in open water. See FishingBobber. */
@Mixin(FishingHook.class)
public interface FishingHookAccessor {

    /** Ticks until a fish shows up. */
    @Accessor("timeUntilLured")
    int toolleveling$getWait();

    @Accessor("timeUntilLured")
    void toolleveling$setWait(int ticks);

    /** Ticks until the fish that showed up bites. */
    @Accessor("timeUntilHooked")
    int toolleveling$getApproach();

    @Accessor("timeUntilHooked")
    void toolleveling$setApproach(int ticks);

    @Accessor("biting")
    boolean toolleveling$isBiting();

    /** Treasure is only possible while this is true. */
    @Accessor("openWater")
    void toolleveling$setOpenWater(boolean openWater);
}
