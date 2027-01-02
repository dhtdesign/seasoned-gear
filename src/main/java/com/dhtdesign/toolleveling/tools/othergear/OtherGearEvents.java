package com.dhtdesign.toolleveling.tools.othergear;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.hoe.HoeEvents;
import com.dhtdesign.toolleveling.tools.pick.PlacedOres;
import com.dhtdesign.toolleveling.tools.pick.StoneMining;
import com.dhtdesign.toolleveling.tools.shears.ShearsEvents;
import com.dhtdesign.toolleveling.tools.shovel.PlacedSoil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Tools and weapons that level as other gear (see OtherGear): XP from blocks, and what a broken one can't do.
 * - The block decides the XP, not the kind of tool, so a hammer or a pickaxe, axe and shovel in one works too. The amounts are the
 *   same as for the leveling pickaxe, axe, shovel, hoe and shears, and placed blocks give nothing.
 * - XP from kills is in SwordEvents. Mining and hitting with a broken tool is stopped in ToolEvents, with all the other tools.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class OtherGearEvents {

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        OtherGear.forgetKinds();
    }

    /** What items are made of (durability, slot ...) is loaded just after the tags. */
    @SubscribeEvent
    public static void onComponentsBound(DefaultDataComponentsBoundEvent event) {
        OtherGear.forgetKinds();
    }

    /** The player broke a block with other gear in the main hand. Called by ToolEvents.onBlockDrops. */
    public static void onMined(ServerPlayer player, ItemStack tool, BlockDropsEvent event, boolean naturalLog) {
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = event.getState();

        // Crops break at once with anything, so only a hoe counts.
        if (HoeEvents.isRipeCrop(state)) {
            if (OtherGear.isHoe(tool)) addXp(player, tool, ToolConfig.HOE_XP_PER_CROP.get());
            return;
        }
        if (tool.getDestroySpeed(state) <= 1.0f) return; // not made for this block

        if (state.is(Tags.BlockItems.ORES.block())) {
            if (!tool.isCorrectToolForDrops(state) || PlacedOres.isPlaced(level, pos)) return;
            int dropped = 0;
            for (ItemEntity drop : event.getDrops()) {
                dropped += drop.getItem().getCount();
            }
            addXp(player, tool, dropped * ToolConfig.ORE_XP_PER_DROP.get());
        } else if (state.is(StoneMining.STONE)) {
            if (tool.isCorrectToolForDrops(state)) StoneMining.onMined(player, tool, level, pos, state);
        } else if (state.is(BlockTags.LOGS)) {
            if (naturalLog) ToolProgression.addXp(player, tool, 1);
        } else if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            if (!state.is(Blocks.SNOW) && !PlacedSoil.isPlaced(level, pos)) addXp(player, tool, ToolConfig.SHOVEL_XP_PER_BLOCK.get());
        } else if (OtherGear.isShears(tool) && ShearsEvents.isNaturalCutting(level, pos, state)) {
            addXp(player, tool, ToolConfig.SHEARS_XP_PER_BLOCK.get());
        }
    }

    /** Parts are rounded by chance: 0.5 = 1 XP half of the time. */
    private static void addXp(ServerPlayer player, ItemStack tool, double xp) {
        int amount = (int) xp + (player.getRandom().nextDouble() < xp - (int) xp ? 1 : 0);
        if (amount > 0) ToolProgression.addXp(player, tool, amount);
    }

    // ---------------- Broken state ----------------

    private static boolean isBroken(ItemStack stack) {
        return OtherGear.isTool(stack) && ToolProgression.isBroken(stack);
    }

    /** A broken tool does nothing on right-click. The item in the other hand still gets its turn. */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!isBroken(event.getItemStack())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.PASS);
        if (event.getHand() == InteractionHand.MAIN_HAND) sayBroken(event.getEntity());
    }

    /** Broken shears can't shear. (With other tools you can still trade, ride and so on.) */
    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!OtherGear.isShears(event.getItemStack()) || !isBroken(event.getItemStack())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.PASS);
        sayBroken(event.getEntity());
    }

    /** A broken spear can't start a charge, and neither can anything else you use by holding right-click. */
    @SubscribeEvent
    public static void onStartUsing(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player && isBroken(event.getItem())) event.setCanceled(true);
    }

    /** One that breaks in the middle of it stops. */
    @SubscribeEvent
    public static void onUseTick(LivingEntityUseItemEvent.Tick event) {
        if (event.getEntity() instanceof Player && isBroken(event.getItem())) event.setCanceled(true);
    }

    private static void sayBroken(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal("Your tool is broken. Repair it first.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }
}
