package com.dhtdesign.toolleveling.client.areamining;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Pickaxes with 3x3 or 5x5 Mining: the breaking cracks also show on the extra blocks, just as far along as on the block you mine.
 * Only a picture in your own game: other players see the cracks on the block you hit, as always.
 * Minecraft keeps one crack per "breaker" (normally a player's id), so every extra block gets a made-up id of its own.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class AreaMiningCracks {

    /** Real ids count up from 0, so these are never in use. */
    private static final int FIRST_ID = Integer.MIN_VALUE;

    /** How many extra blocks have cracks now. */
    private static int shown = 0;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            shown = 0; // the cracks went away together with the world
            return;
        }
        List<BlockPos> blocks = crackingBlocks(mc);
        int stage = blocks.isEmpty() ? -1 : mc.gameMode.getDestroyStage(); // 0 to 9, or -1 = no cracks yet
        for (int i = 0; i < blocks.size(); i++) mc.level.destroyBlockProgress(FIRST_ID + i, blocks.get(i), stage);
        // -1 takes away what is left over from the tick before.
        for (int i = blocks.size(); i < shown; i++) mc.level.destroyBlockProgress(FIRST_ID + i, BlockPos.ZERO, -1);
        shown = blocks.size();
    }

    /** The extra blocks that break together with the one being mined now. Without that one: Minecraft draws its cracks itself. */
    private static List<BlockPos> crackingBlocks(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null || !mc.gameMode.isDestroying() || !ToolConfig.isLoaded()) return List.of();
        if (!mc.player.getMainHandItem().is(ItemTags.PICKAXES)) return List.of();
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return List.of();
        List<BlockPos> blocks = AreaMiner.preview(mc.player, hit.getBlockPos(), hit.getDirection());
        return blocks.isEmpty() ? blocks : blocks.subList(0, blocks.size() - 1);
    }
}
