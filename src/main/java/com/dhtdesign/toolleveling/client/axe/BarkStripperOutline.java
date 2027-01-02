package com.dhtdesign.toolleveling.client.axe;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.BlockOutline;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.axe.BarkStripper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/**
 * While you sneak and look at a log: outlines every log that Bark Stripper would strip.
 * Uses the same search as the stripping itself (BarkStripper.logsToStrip) and the same lines as the Vein Miner (BlockOutline).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class BarkStripperOutline {

    private static final BlockOutline OUTLINE = new BlockOutline();

    @SubscribeEvent
    public static void onBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !ToolConfig.isLoaded() || !ToolConfig.BARK_STRIPPER_OUTLINE.get()) return;
        OUTLINE.draw(event, player.getMainHandItem(), player.isShiftKeyDown(), ToolConfig.BARK_STRIPPER_OUTLINE_THROUGH_BLOCKS.get(),
                () -> BarkStripper.logsToStrip(player, player.getMainHandItem(), player.level(),
                        event.getBlockPos(), event.getHitResult().getDirection()));
    }
}
