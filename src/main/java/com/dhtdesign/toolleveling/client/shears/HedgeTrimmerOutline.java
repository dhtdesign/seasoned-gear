package com.dhtdesign.toolleveling.client.shears;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.BlockOutline;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.shears.HedgeTrimmer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/**
 * While you hold the Vein Miner key (Sneak) and look at a leaf, vine, cobweb or small plant: outlines every block that Hedge Trimmer would cut.
 * Uses the same search as the cutting itself (HedgeTrimmer.blocksToCut) and the same lines as the Vein Miner (BlockOutline).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class HedgeTrimmerOutline {

    private static final BlockOutline OUTLINE = new BlockOutline();

    @SubscribeEvent
    public static void onBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !ToolConfig.isLoaded() || !ToolConfig.HEDGE_TRIMMER_OUTLINE.get()) return;
        boolean keyHeld = ClientEvents.veinKeyHeld();
        OUTLINE.draw(event, player.getMainHandItem(), keyHeld, ToolConfig.HEDGE_TRIMMER_OUTLINE_THROUGH_BLOCKS.get(),
                () -> HedgeTrimmer.withAllParts(player.level(),
                        HedgeTrimmer.blocksToCut(player, player.getMainHandItem(), player.level(), event.getBlockPos(), keyHeld)));
    }
}
