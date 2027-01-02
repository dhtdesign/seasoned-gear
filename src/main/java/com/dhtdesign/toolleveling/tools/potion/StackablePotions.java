package com.dhtdesign.toolleveling.tools.potion;

import com.dhtdesign.toolleveling.ToolLeveling;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * Lets identical potions stack: drinkable (water bottles too), splash and lingering.
 *
 * Minecraft handles the rest: drinking one from a stack uses one potion and gives one empty bottle,
 * into the inventory or on the ground if it is full. Brewing stands still hold one potion per slot.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class StackablePotions {

    /**
     * Most potions in one stack, 1 to 99. Minecraft's normal value is 1.
     * It can't be in ToolConfig: stack sizes are set while the game starts, before a world's config is loaded.
     */
    public static final int MAX_BOTTLE_STACK = 3;

    @SubscribeEvent
    public static void onModifyComponents(ModifyDefaultComponentsEvent event) {
        event.modify(Items.POTION, (components, context, item) -> components.set(DataComponents.MAX_STACK_SIZE, MAX_BOTTLE_STACK));
        event.modify(Items.SPLASH_POTION, (components, context, item) -> components.set(DataComponents.MAX_STACK_SIZE, MAX_BOTTLE_STACK));
        event.modify(Items.LINGERING_POTION, (components, context, item) -> components.set(DataComponents.MAX_STACK_SIZE, MAX_BOTTLE_STACK));
    }
}
