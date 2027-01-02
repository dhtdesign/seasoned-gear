package com.dhtdesign.toolleveling.toolbelt;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** A dropped Tool Belt with something in it never disappears after 5 minutes. */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ToolBeltEvents {

    @SubscribeEvent
    public static void onDropped(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ItemEntity entity)) return;
        ItemStack stack = entity.getItem();
        if (ToolBeltItem.isBelt(stack) && !ToolBeltItem.data(stack).isEmpty()) entity.setUnlimitedLifetime();
    }
}
