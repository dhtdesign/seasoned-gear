package com.dhtdesign.toolleveling.client.tome;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** The Ancient Tome's tooltip: how to use it. Minecraft adds the line with the enchantment itself. */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class AncientTomeClient {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.ANCIENT_TOME.get()) || !ToolConfig.isLoaded()) return;
        if (!ToolConfig.ANCIENT_TOME_ENABLED.get()) {
            event.getToolTip().add(Component.translatable("toolleveling.ancient_tome.turned_off").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        event.getToolTip().add(Component.translatable("toolleveling.ancient_tome.above_max").withStyle(ChatFormatting.AQUA));
        event.getToolTip().add(Component.translatable("toolleveling.ancient_tome.use", ToolConfig.ANCIENT_TOME_XP_COST.get())
                .withStyle(ChatFormatting.GRAY));
    }
}
