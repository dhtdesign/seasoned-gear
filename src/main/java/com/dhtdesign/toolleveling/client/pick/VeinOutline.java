package com.dhtdesign.toolleveling.client.pick;

import com.dhtdesign.toolleveling.client.BlockOutline;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.pick.VeinMiner;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.common.Tags;

/**
 * While you hold the Vein Miner key and look at an ore: outlines every ore that Vein Miner would mine.
 * Uses the same search as the mining itself (VeinMiner.findVein), so it stops at your pickaxe's ore limit too.
 * BlockOutline draws the lines.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class VeinOutline {

    private static final BlockOutline OUTLINE = new BlockOutline();

    /** Fires every frame while you look at a block in reach, just before Minecraft draws its own thin block outline. */
    @SubscribeEvent
    public static void onBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !ToolConfig.isLoaded() || !ClientEvents.veinKeyHeld()) return;
        OUTLINE.draw(event, player.getMainHandItem(), true, ToolConfig.VEIN_OUTLINE_THROUGH_BLOCKS.get(),
                () -> findVein(player, event.getLevel(), event.getBlockPos(), event.getBlockState()));
    }

    /** The ores that would be mined, with the one you look at. Empty if Vein Miner wouldn't run. */
    private static List<BlockPos> findVein(LocalPlayer player, Level level, BlockPos origin, BlockState state) {
        if (!wouldVeinMine(player, state)) return List.of();
        int extra = ToolProgression.veinSize(player.getMainHandItem()) - 1;
        List<BlockPos> vein = new ArrayList<>(VeinMiner.findVein(level, origin, state.getBlock(), extra));
        vein.add(origin.immutable());
        return vein;
    }

    /** The same conditions as the real thing (ToolEvents.onBlockDrops). In creative, blocks drop nothing and Vein Miner doesn't run. */
    private static boolean wouldVeinMine(LocalPlayer player, BlockState state) {
        ItemStack held = player.getMainHandItem();
        return !player.isCreative()
                && ToolProgression.veinMinerOn(held)
                && !ToolProgression.isBroken(held)
                && state.is(Tags.BlockItems.ORES.block())
                && held.isCorrectToolForDrops(state)
                && VeinMiner.hasEnoughFood(player);
    }
}
