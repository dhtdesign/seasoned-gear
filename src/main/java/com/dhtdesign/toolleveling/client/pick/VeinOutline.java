package com.dhtdesign.toolleveling.client.pick;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.BlockOutline;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.pick.VeinMiner;
import com.dhtdesign.toolleveling.tools.pick.VeinPlan;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/**
 * While you hold the Vein Miner key: outlines every block that Vein Miner would mine with the one you look at.
 * Uses the same plan as the mining itself (VeinPlan), so your level, durability and food count too. Land protected by other mods
 * isn't known here. Ore veins can be seen through stone (veinOutlineThroughBlocks), of other blocks only the visible parts.
 * BlockOutline draws the lines.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class VeinOutline {

    private static final BlockOutline OUTLINE = new BlockOutline();

    /** Fires every frame while you look at a block in reach, just before Minecraft draws its own thin block outline. */
    @SubscribeEvent
    public static void onBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !ToolConfig.isLoaded() || !ClientEvents.veinKeyHeld() || !ToolConfig.VEIN_MINER_OUTLINE_ENABLED.get()) return;
        ItemStack held = player.getMainHandItem();
        boolean throughBlocks = ToolConfig.VEIN_OUTLINE_THROUGH_BLOCKS.get()
                && VeinMiner.mode(held, event.getBlockState()) == VeinMiner.Mode.ORE;
        OUTLINE.draw(event, held, true, throughBlocks,
                () -> findBlocks(player, event.getBlockPos(), event.getBlockState(), event.getHitResult().getDirection()));
    }

    /** Empty if Vein Miner wouldn't run. In creative, blocks drop nothing and Vein Miner doesn't run. */
    private static List<BlockPos> findBlocks(LocalPlayer player, BlockPos pos, BlockState state, Direction face) {
        if (player.isCreative() || !VeinMiner.hasEnoughFood(player)) return List.of();
        if (VeinMiner.mode(player.getMainHandItem(), state) == VeinMiner.Mode.NONE) return List.of();
        return VeinPlan.make(player, player.level(), pos, state, face).blocks();
    }
}
