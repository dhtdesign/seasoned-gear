package com.dhtdesign.toolleveling.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets a window change its width while it is open. Minecraft sets it only once.
 * Used by the Lunch Box window: with its side panel open it is wider, and item lists like EMI and JEI must stay next to it.
 */
@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {

    @Mutable
    @Accessor("imageWidth")
    void toolleveling$setImageWidth(int width);
}
