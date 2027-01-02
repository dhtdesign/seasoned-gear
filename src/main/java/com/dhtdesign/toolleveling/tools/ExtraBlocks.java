package com.dhtdesign.toolleveling.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.CommonHooks;

/**
 * Asks whether a perk may change a block that the player didn't click or mine.
 * Minecraft checks spawn protection only for the block the player uses, so perks have to ask for every extra one.
 * Before a block that is broken with player.gameMode.destroyBlock, use mayChange: that method already asks land-claim mods.
 * Before level.destroyBlock, which asks nobody, use mayBreak.
 */
public final class ExtraBlocks {

    private static boolean asking = false;

    private ExtraBlocks() {}

    /** Spawn protection and the world border. */
    public static boolean mayChange(ServerPlayer player, BlockPos pos) {
        return player.level().mayInteract(player, pos);
    }

    /** The same, and land-claim mods too, as if the player breaks the block by hand. */
    public static boolean mayBreak(ServerPlayer player, BlockPos pos) {
        if (!mayChange(player, pos)) return false;
        ServerLevel level = player.level();
        boolean[] allowed = {false};
        asking = true;
        try {
            // Chained, so Vein Miner and the other perks don't start from this block.
            ToolEvents.runChained(() -> allowed[0] = !CommonHooks.fireBlockBreak(level, player.gameMode.getGameModeForPlayer(),
                    player, pos, level.getBlockState(pos)).isCanceled());
        } finally {
            asking = false;
        }
        return allowed[0];
    }

    /** True while mayBreak asks other mods. The tool isn't used then, so it doesn't matter if it is broken. */
    static boolean isAsking() {
        return asking;
    }
}
