package com.dhtdesign.toolleveling.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The direction the movement keys give. Minecraft works it out again every tick. Used by Mobile Archer and by the dummy's custom pose. */
@Mixin(ClientInput.class)
public interface ClientInputAccessor {

    @Accessor("moveVector")
    void toolleveling$setMoveVector(Vec2 direction);
}
