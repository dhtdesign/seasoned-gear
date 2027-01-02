package com.dhtdesign.toolleveling.client.areamining;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.BlockOutline;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/**
 * While 5x5 Mining is chosen: outlines every block that would break with the one you look at.
 * Uses the same search as the mining itself (AreaMiner.preview), so blocks that stay are left out, and there is no outline while
 * Vein Miner or Hedge Trimmer takes over. BlockOutline draws the lines.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class AreaMiningOutline {

    private static final BlockOutline OUTLINE = new BlockOutline();

    @SubscribeEvent
    public static void onBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !ToolConfig.isLoaded() || !ToolConfig.AREA_MINING_5X5_OUTLINE_ENABLED.get()) return;
        if (AreaMiningMode.of(player.getMainHandItem()) != AreaMiningMode.FIVE) return;
        OUTLINE.draw(event, player.getMainHandItem(), ClientEvents.veinKeyHeld(), false,
                () -> AreaMiner.preview(player, event.getBlockPos(), event.getHitResult().getDirection()));
    }
}
