package com.dhtdesign.toolleveling.client.brush;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.BlockOutline;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.brush.BrushPerk;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Archaeologist's Eye: while you hold a brush with this perk, suspicious sand and gravel nearby get a glowing outline.
 *
 * Suspicious blocks are "block entities", and every chunk keeps a short list of those. So this only looks through the lists of the
 * chunks around you, not at thousands of blocks. Lines drawn during a client tick stay on the screen until the next one.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class ArchaeologistsEye {

    /** Bright teal, the color of the perk's icon. (alpha, red, green, blue) */
    private static final int COLOR = 0xFF3FE8D0;

    private static Set<BlockPos> shown = Set.of();
    private static List<BlockOutline.Line> lines = List.of();

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !ToolConfig.isLoaded()) return;
        double range = Math.max(rangeOf(player.getMainHandItem()), rangeOf(player.getOffhandItem()));
        if (range <= 0) return;

        Set<BlockPos> found = findBlocks(player, range);
        if (!found.equals(shown)) {
            shown = found;
            lines = BlockOutline.findLines(found);
        }
        BlockOutline.drawLines(lines, COLOR, ToolConfig.ARCHAEOLOGISTS_EYE_THROUGH_BLOCKS.get());
    }

    private static double rangeOf(ItemStack stack) {
        return BrushPerk.ARCHAEOLOGISTS_EYE.valueFor(stack);
    }

    /** Every suspicious block (also from other mods) whose middle is at most `range` blocks from the player's eyes. */
    private static Set<BlockPos> findBlocks(LocalPlayer player, double range) {
        Set<BlockPos> found = new HashSet<>();
        Vec3 eyes = player.getEyePosition();
        int minX = SectionPos.blockToSectionCoord(eyes.x - range), maxX = SectionPos.blockToSectionCoord(eyes.x + range);
        int minZ = SectionPos.blockToSectionCoord(eyes.z - range), maxZ = SectionPos.blockToSectionCoord(eyes.z + range);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                LevelChunk chunk = player.level().getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity block : chunk.getBlockEntities().values()) {
                    if (block instanceof BrushableBlockEntity && Vec3.atCenterOf(block.getBlockPos()).closerThan(eyes, range)) {
                        found.add(block.getBlockPos());
                    }
                }
            }
        }
        return found;
    }
}
