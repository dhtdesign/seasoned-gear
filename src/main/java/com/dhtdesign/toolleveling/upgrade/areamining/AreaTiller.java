package com.dhtdesign.toolleveling.upgrade.areamining;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/**
 * The 3x3 Mining card on a hoe: tilling one block also tills the 8 blocks around it, on the same height.
 * With the 5x5 Mining card and its 5x5 pattern: the 24 blocks around it, centered.
 * Minecraft's own tilling does the work, so the same blocks count (dirt, grass, coarse dirt, rooted dirt ...) and the
 * space above each block must be empty. Every extra block costs as much durability as with mining.
 * Uses the pattern chosen for mining, in Tool Settings (see AreaMiner).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class AreaTiller {

    // Low priority: the broken-tool check in ToolEvents and other mods go first.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onUseOnBlock(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getPlayer();
        ItemStack hoe = event.getItemStack();
        if (player == null || !hoe.is(ItemTags.HOES)) return;
        AreaMiningMode mode = AreaMiningMode.of(hoe);
        if (mode == AreaMiningMode.ONE) return;

        Level level = event.getLevel();
        BlockPos center = event.getPos();
        if (!player.mayUseItemAt(center, event.getUseOnContext().getClickedFace(), hoe)) return; // adventure mode

        // The block you clicked: normal tilling (calling the item itself, so this event doesn't start again).
        InteractionResult result = hoe.getItem().useOn(event.getUseOnContext());
        if (!result.consumesAction()) return; // not something a hoe can till

        // The others only on the server: your game then plays one tilling sound instead of 9 or 25 at once.
        if (player instanceof ServerPlayer serverPlayer) tillAround(serverPlayer, hoe, center, mode);
        event.cancelWithResult(result);
    }

    private static void tillAround(ServerPlayer player, ItemStack hoe, BlockPos center, AreaMiningMode mode) {
        int radius = mode.radius();
        Level level = player.level();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            if (pos.equals(center)) continue;
            if (hoe.isEmpty() || isWornOut(hoe)) return;
            if (!level.isEmptyBlock(pos.above())) continue;
            if (!level.mayInteract(player, pos)) continue; // spawn protection

            BlockPos target = pos.immutable();
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target).add(0, 0.5, 0), Direction.UP, target, false);
            int damageBefore = hoe.getDamageValue();
            InteractionResult result = hoe.getItem()
                    .useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, hoe, hit));
            if (result.consumesAction() && !player.hasInfiniteMaterials() && hoe.isDamageableItem()) {
                AreaMiner.chargeDurability(hoe, hoe.getDamageValue() - damageBefore, mode.durabilityPerBlock());
            }
        }
    }

    /** Leveling hoes stop at their broken point, others (wood, stone, gold) keep their last use. */
    private static boolean isWornOut(ItemStack hoe) {
        if (!hoe.isDamageableItem()) return false;
        return ToolProgression.isLevelingTool(hoe) ? ToolProgression.isBroken(hoe) : ToolProgression.usesLeft(hoe) <= 1;
    }
}
