package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Pickaxe perk: while holding the Vein Miner key, mining an ore also mines connected ores of the same kind.
 * Each extra ore gives its own drops and XP, uses durability, and costs hunger.
 * The outline around those ores is drawn by client/pick/VeinOutline, with the same findVein search.
 */
@EventBusSubscriber(modid = "toolleveling")
public class VeinMiner {

    /** Players who are currently holding the Vein Miner key (sent by the client, see VeinKeyPayload). */
    private static final Set<UUID> KEY_HELD = new HashSet<>();

    public static void setKeyHeld(ServerPlayer player, boolean held) {
        if (held) KEY_HELD.add(player.getUUID());
        else KEY_HELD.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        KEY_HELD.remove(event.getEntity().getUUID());
    }

    /** Only in the player's own game: is the key held right now? Kept apart from KEY_HELD, because singleplayer runs both sides. */
    private static boolean heldHere = false;

    /** Called by ClientEvents when you press or release the key. */
    public static void setHeldHere(boolean held) {
        heldHere = held;
    }

    public static boolean isKeyHeld(Player player) {
        return player.level().isClientSide() ? heldHere : KEY_HELD.contains(player.getUUID());
    }

    /** Vein mining needs the key held, and (outside creative) more than 3 hunger shanks, like sprinting. */
    public static boolean canVeinMine(Player player) {
        return isKeyHeld(player) && hasEnoughFood(player);
    }

    public static boolean hasEnoughFood(Player player) {
        return player.isCreative() || player.getFoodData().hasEnoughFood();
    }

    /** Finds up to `extra` connected blocks of the same ore (touching sides, edges or corners), closest first. Without the origin itself. */
    public static List<BlockPos> findVein(BlockGetter level, BlockPos origin, Block ore, int extra) {
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && found.size() < extra) {
            BlockPos current = queue.poll();
            for (BlockPos next : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                if (found.size() >= extra) break;
                BlockPos pos = next.immutable();
                if (!visited.add(pos)) continue;
                if (level.getBlockState(pos).is(ore)) {
                    found.add(pos);
                    queue.add(pos);
                }
            }
        }
        return found;
    }

    /** Breaks up to `extra` ores connected to the one that was just mined. */
    public static void mineVein(ServerPlayer player, ServerLevel level, BlockPos origin, Block ore, int extra) {
        List<BlockPos> found = findVein(level, origin, ore, extra);
        ToolEvents.runChained(() -> {
            for (BlockPos pos : found) {
                ItemStack held = player.getMainHandItem();
                // Stop if the pickaxe changed, became broken, or the player got too hungry partway through.
                if (!ToolProgression.isPickaxe(held) || ToolProgression.isBroken(held)) break;
                if (!hasEnoughFood(player)) break;
                // Breaks the block as if the player mined it: drops (with Fortune), durability, XP and all events.
                if (player.gameMode.destroyBlock(pos) && !player.isCreative()) {
                    player.causeFoodExhaustion(ToolConfig.VEIN_EXHAUSTION_PER_BLOCK.get().floatValue());
                }
            }
        });
    }
}
