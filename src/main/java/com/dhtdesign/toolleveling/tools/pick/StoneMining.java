package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.dhtdesign.toolleveling.tools.PlacedBlocks;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Pickaxe XP for natural stone: 1 XP for every 20 blocks (config stoneBlocksPerXp).
 * Which blocks count is in data/toolleveling/tags/block/pickaxe_xp_stone.json. Stone placed by a player or other entity is
 * remembered per chunk, like PlacedOres, and gives nothing.
 * The blocks are counted on the player, not on the pickaxe: changing the pickaxe after every block would make the game start over
 * with the block you are digging next.
 * The stone perks (see MiningPerks) use the same lists.
 */
@EventBusSubscriber(modid = "toolleveling")
public class StoneMining {

    /** The blocks that count as stone. */
    public static final TagKey<Block> STONE =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("toolleveling", "pickaxe_xp_stone"));

    /** The blocks that can hold a Motherlode treasure. */
    public static final TagKey<Block> MOTHERLODE_BLOCKS =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("toolleveling", "motherlode_blocks"));

    /** The blocks that are remembered when something places them. */
    public static boolean isTracked(BlockState state) {
        return state.is(STONE) || state.is(MOTHERLODE_BLOCKS);
    }

    /** True if a player (or other entity) placed the block at this position. */
    public static boolean isPlaced(Level level, BlockPos pos) {
        return PlacedBlocks.contains(ModAttachments.PLACED_STONE, level, pos);
    }

    /** True if lava and water made the block at this position. It counts as natural stone, but holds no minerals or treasure. */
    public static boolean isGenerated(Level level, BlockPos pos) {
        return PlacedBlocks.contains(ModAttachments.GENERATED_STONE, level, pos);
    }

    /** The player mined this block with a pickaxe: count it if it is natural stone, and give the XP when there are enough. */
    public static void onMined(ServerPlayer player, ItemStack pickaxe, ServerLevel level, BlockPos pos, BlockState state) {
        int needed = ToolConfig.STONE_BLOCKS_PER_XP.get();
        if (needed <= 0 || !state.is(STONE) || isPlaced(level, pos)) return;

        int mined = player.getData(ModAttachments.STONE_MINED.get()) + 1;
        if (mined >= needed) {
            ToolProgression.addXp(player, pickaxe, 1);
            mined = 0;
        }
        player.setData(ModAttachments.STONE_MINED.get(), mined);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !isTracked(event.getPlacedBlock())) return;
        PlacedBlocks.add(ModAttachments.PLACED_STONE, level, event.getPos());
    }

    /** Lava and water are about to make stone or basalt. Without this list, a stone generator would give minerals forever. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGenerated(BlockEvent.FluidPlaceBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !isTracked(event.getNewState())) return;
        PlacedBlocks.add(ModAttachments.GENERATED_STONE, level, event.getPos());
    }

    /** The block is gone: forget it. Lowest priority, so the XP check (ToolEvents) looks first. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!isTracked(event.getState())) return;
        PlacedBlocks.remove(ModAttachments.PLACED_STONE, event.getLevel(), event.getPos());
        PlacedBlocks.remove(ModAttachments.GENERATED_STONE, event.getLevel(), event.getPos());
    }
}
