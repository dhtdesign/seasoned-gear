package com.dhtdesign.toolleveling.upgrade.magma;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModBlocks;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

/** The two switches are independent. Frost Walker remains installed even when ice formation is disabled. */
public final class MagmaWalker {
    private MagmaWalker() {}

    public static boolean fits(ItemStack boots) { return boots.is(ItemTags.FOOT_ARMOR); }
    public static boolean installed(ItemStack boots) { return boots.has(ModComponents.MAGMA_WALKER.get()); }
    public static int frostLevel(ItemStack boots) {
        return boots.getEnchantments().entrySet().stream()
                .filter(entry -> entry.getKey().is(Enchantments.FROST_WALKER))
                .mapToInt(entry -> entry.getIntValue()).max().orElse(0);
    }
    public static boolean frostOn(ItemStack boots) {
        return boots.getOrDefault(ModComponents.FROST_WALKER_ON.get(), true);
    }
    public static boolean isOn(ItemStack boots) {
        return installed(boots) && frostLevel(boots) > 0 && ToolConfig.MAGMA_WALKER_ENABLED.get()
                && boots.getOrDefault(ModComponents.MAGMA_WALKER.get(), false);
    }

    public static void toggle(ServerPlayer player, boolean magma) {
        ItemStack held = player.getMainHandItem();
        ItemStack boots = held.isEmpty() ? player.getItemBySlot(EquipmentSlot.FEET) : held;
        if (!fits(boots) || frostLevel(boots) <= 0 || magma && (!installed(boots) || !ToolConfig.MAGMA_WALKER_ENABLED.get())) return;
        var component = magma ? ModComponents.MAGMA_WALKER.get() : ModComponents.FROST_WALKER_ON.get();
        boolean on = !boots.getOrDefault(component, !magma);
        boots.set(component, on);
        player.sendSystemMessage(Component.literal((magma ? "Magma Walker" : "Frost Walker") + ": " + (on ? "ON" : "OFF"))
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    /** Called at the same movement/equipment hook as vanilla Frost Walker. No flowing lava is converted. */
    public static void crust(ServerLevel level, ServerPlayer player, ItemStack boots, int enchantmentLevel) {
        if (!isOn(boots) || !player.onGround() || player.isPassenger()
                || ToolProgression.isLevelingTool(boots) && ToolProgression.isBroken(boots)) return;
        int radius = Math.min(16, 2 + enchantmentLevel);
        BlockPos center = player.blockPosition().below();
        var crust = ModBlocks.CRUSTED_LAVA.get().defaultBlockState();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            if (pos.distToCenterSqr(player.getX(), pos.getY() + 0.5, player.getZ()) >= radius * radius
                    || !level.isLoaded(pos) || !level.mayInteract(player, pos)
                    || !level.getBlockState(pos).is(Blocks.LAVA) || !level.getFluidState(pos).is(Fluids.LAVA)
                    || !level.getFluidState(pos).isSource() || !level.getBlockState(pos.above()).isAir()
                    || !level.isUnobstructed(crust, pos, CollisionContext.empty())) continue;
            BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos, Block.UPDATE_ALL);
            if (!level.setBlockAndUpdate(pos, crust)) continue;
            if (EventHooks.onBlockPlace(player, snapshot, Direction.UP)) {
                snapshot.restore(Block.UPDATE_ALL);
                continue;
            }
            level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
        }
    }
}
