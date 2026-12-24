package com.dhtdesign.toolleveling.tools.hoe;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.torch.TorchPlacer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Hoe harvesting: right-click a crop with a leveling hoe to harvest the ripe crops and plant them again.
 * - The area grows with the hoe's level: 1 crop, then 3x3 (level 5), 5x5 (level 10) and 9x9 (level 15).
 * - Replanting uses one seed (or carrot, potato, nether wart ...) per crop: from that crop's own drops if there is one,
 *   otherwise from your inventory. Without any, the crop is still harvested but its spot stays empty.
 * - Every crop is broken like you broke it by hand, so Fortune, the Magnet card and the hoe's XP (see ToolEvents) all work.
 * - One right-click costs hoeHarvestDurability (1) durability, however many crops it harvests.
 * - Green Thumb (level 25): each harvested crop has a small chance (greenThumbChance, 5%) to make one nearby crop grow
 *   by one stage. At most once per crop per harvest, so a big harvest never regrows the whole field.
 * Works on wheat, carrots, potatoes, beetroots, nether wart, and crops from other mods that are built like Minecraft's.
 */
@EventBusSubscriber(modid = "toolleveling")
public class HoeEvents {

    // ---------------- Which blocks? ----------------

    /** A crop this perk handles, ripe or not. */
    private static boolean isCrop(BlockState state) {
        return state.getBlock() instanceof CropBlock || state.getBlock() instanceof NetherWartBlock;
    }

    public static boolean isRipeCrop(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
        return state.getBlock() instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
    }

    /** The same crop, freshly planted. */
    private static BlockState freshlyPlanted(BlockState ripe) {
        return ripe.getBlock() instanceof CropBlock crop ? crop.getStateForAge(0) : ripe.getBlock().defaultBlockState();
    }

    /** All ripe crops in the square around the clicked one, on the same height. */
    private static List<BlockPos> ripeCropsAround(Level level, BlockPos center, int size) {
        int radius = size / 2;
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            if (level.isLoaded(pos) && isRipeCrop(level.getBlockState(pos))) found.add(pos.immutable());
        }
        return found;
    }

    // ---------------- Right-click ----------------

    /** Runs after the block itself had its turn, on your own game too (so your arm swings right away). */
    @SubscribeEvent
    public static void onUseOnBlock(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getPlayer();
        ItemStack hoe = event.getItemStack();
        if (player == null || !ToolProgression.canHarvest(hoe) || ToolProgression.isBroken(hoe)) return;

        Level level = event.getLevel();
        BlockPos clicked = event.getPos();
        if (!isCrop(level.getBlockState(clicked))) return;
        if (TorchPlacer.isUpgrading(player, hoe, player.getOffhandItem())) return; // that click is for upgrading
        List<BlockPos> crops = ripeCropsAround(level, clicked, ToolProgression.harvestSize(hoe));
        if (crops.isEmpty()) return;

        if (player instanceof ServerPlayer serverPlayer) harvest(serverPlayer, serverPlayer.level(), hoe, crops);
        event.cancelWithResult(InteractionResult.SUCCESS);
    }

    private static void harvest(ServerPlayer player, ServerLevel level, ItemStack hoe, List<BlockPos> crops) {
        BlockState first = level.getBlockState(crops.getFirst());
        List<BlockPos> harvested = new ArrayList<>();
        ToolEvents.runChained(() -> {
            for (BlockPos pos : crops) {
                if (harvestAndReplant(player, level, pos)) harvested.add(pos);
            }
        });
        if (harvested.isEmpty()) return; // not allowed here (protected area)

        // Minecraft expects your own game to play the breaking sound, but that only happens for left-clicks.
        level.playSound(null, crops.getFirst(), first.getSoundType(level, crops.getFirst(), player).getBreakSound(),
                SoundSource.BLOCKS, 1.0f, 1.0f);

        greenThumb(level, hoe, harvested); // after replanting, so the new plants can grow too

        // Never past the broken point, so the hoe can't disappear.
        int cost = Math.min(ToolConfig.HOE_HARVEST_DURABILITY.get(), ToolProgression.usesLeft(hoe) - ToolProgression.brokenAt());
        if (cost > 0 && !player.hasInfiniteMaterials()) {
            ToolProgression.checkDurabilityWarnings(player, hoe, cost);
            hoe.hurtAndBreak(cost, player, EquipmentSlot.MAINHAND);
        }
    }

    // ---------------- Green Thumb (level 25) ----------------

    /** Rolls the chance once for each harvested crop. A hit makes one random growing crop near it grow. */
    public static void greenThumb(ServerLevel level, ItemStack hoe, List<BlockPos> harvested) {
        if (!ToolProgression.hasGreenThumb(hoe)) return;
        RandomSource random = level.getRandom();
        double chance = ToolConfig.GREEN_THUMB_CHANCE.get();
        Set<BlockPos> grown = new HashSet<>(); // each crop grows at most once per harvest
        for (BlockPos pos : harvested) {
            if (random.nextDouble() >= chance) continue;
            List<BlockPos> growing = growingCropsAround(level, pos);
            growing.removeAll(grown);
            if (growing.isEmpty()) continue;
            BlockPos lucky = growing.get(random.nextInt(growing.size()));
            grow(level, lucky);
            grown.add(lucky);
        }
        if (!grown.isEmpty()) {
            level.playSound(null, grown.iterator().next(), SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }

    private static List<BlockPos> growingCropsAround(ServerLevel level, BlockPos center) {
        int radius = ToolConfig.GREEN_THUMB_RADIUS.get();
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            if (!level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (isCrop(state) && !isRipeCrop(state)) found.add(pos.immutable());
        }
        return found;
    }

    /** Adds greenThumbStages growth stages (never past ripe), with the green bone meal sparkles. */
    private static void grow(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        int stages = ToolConfig.GREEN_THUMB_STAGES.get();
        BlockState bigger = state.getBlock() instanceof CropBlock crop
                ? crop.getStateForAge(Math.min(crop.getMaxAge(), crop.getAge(state) + stages))
                : state.setValue(NetherWartBlock.AGE, Math.min(NetherWartBlock.MAX_AGE, state.getValue(NetherWartBlock.AGE) + stages));
        level.setBlock(pos, bigger, Block.UPDATE_CLIENTS);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                10, 0.3, 0.25, 0.3, 0.0);
    }

    // ---------------- Harvest and replant ----------------

    /** The seed we want to keep from the drops of the crop that is being harvested right now (EMPTY = none). */
    private static ItemStack wantedSeed = ItemStack.EMPTY;
    private static boolean seedFromDrops = false;

    /** Returns true if the crop was harvested. */
    private static boolean harvestAndReplant(ServerPlayer player, ServerLevel level, BlockPos pos) {
        BlockState ripe = level.getBlockState(pos);
        if (!isRipeCrop(ripe)) return false;
        BlockState planted = freshlyPlanted(ripe);
        // The same item as creative pick-block gives: wheat seeds, carrot, potato ...
        ItemStack seed = ripe.getCloneItemStack(pos, level, false, player);
        boolean canReplant = !seed.isEmpty() && planted.canSurvive(level, pos);

        seedFromDrops = false;
        wantedSeed = canReplant ? seed : ItemStack.EMPTY;
        boolean broken;
        try {
            broken = player.gameMode.destroyBlock(pos); // as if broken by hand: drops, XP and all events
        } finally {
            wantedSeed = ItemStack.EMPTY;
        }
        if (!broken) return false;

        if (canReplant && level.getBlockState(pos).isAir()
                && (player.hasInfiniteMaterials() || seedFromDrops || takeFromInventory(player, seed))) {
            level.setBlock(pos, planted, Block.UPDATE_ALL);
        }
        return true;
    }

    /** Keeps one seed back from the drops. Low priority: after other mods changed the drops, before the Magnet card takes them. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onCropDrops(BlockDropsEvent event) {
        if (wantedSeed.isEmpty() || event.isCanceled()) return;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (!stack.is(wantedSeed.getItem())) continue;
            stack.shrink(1);
            if (stack.isEmpty()) event.getDrops().remove(drop);
            seedFromDrops = true;
            return;
        }
    }

    private static boolean takeFromInventory(ServerPlayer player, ItemStack seed) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(seed.getItem())) {
                inventory.removeItem(slot, 1);
                return true;
            }
        }
        return false;
    }
}
