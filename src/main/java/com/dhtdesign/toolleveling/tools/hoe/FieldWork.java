package com.dhtdesign.toolleveling.tools.hoe;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Three hoe perks that take care of the field (see HoePerk for their levels and numbers):
 * - Mass Planting: sneak + right-click farmland with seeds in the offhand plants a whole square. Uses one seed per crop,
 *   from the offhand first, then the same seeds from the inventory.
 * - Cultivator: sneak + right-click a growing crop with bone meal in the offhand fertilizes a whole square. Uses one bone meal per crop.
 * - Soil Keeper: with the hoe in either hand, you often don't trample the farmland you land on.
 * Mass Planting and Cultivator start in HoeEvents.onUseOnBlock, cost 1 durability per click and give no XP.
 * They work from the middle outward, so with too few seeds or bone meal the crops you clicked next to come first.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class FieldWork {

    /** Every position of the square around this one, on the same height, nearest first. */
    private static List<BlockPos> squareAround(Level level, BlockPos center, int size) {
        int radius = size / 2;
        List<BlockPos> square = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, 0, radius))) {
            if (level.isLoaded(pos)) square.add(pos.immutable());
        }
        square.sort(Comparator.comparingDouble(center::distSqr));
        return square;
    }

    // ---------------- Mass Planting ----------------

    /** Tries to plant around the clicked soil. Returns false if this click isn't for Mass Planting. Runs on your own game too. */
    static boolean plant(Player player, Level level, ItemStack hoe, BlockPos clicked, Direction face) {
        int size = (int) HoePerk.MASS_PLANTING.valueFor(hoe);
        ItemStack seeds = player.getOffhandItem();
        if (size <= 0 || face == Direction.DOWN || !(seeds.getItem() instanceof BlockItem seedItem)) return false;
        BlockState crop = seedItem.getBlock().defaultBlockState();
        if (!HoeEvents.isCrop(crop) || !crop.canSurvive(level, clicked.above())) return false;

        List<BlockPos> soils = squareAround(level, clicked, size);
        soils.removeIf(soil -> !level.isEmptyBlock(soil.above()) || !crop.canSurvive(level, soil.above()));
        if (soils.isEmpty()) return false;
        if (!(player instanceof ServerPlayer serverPlayer)) return true;

        BlockPos first = null;
        for (BlockPos soil : soils) {
            ItemStack next = nextSeeds(player, seedItem);
            if (next.isEmpty()) break; // out of seeds
            if (!plantOne(serverPlayer, soil, next, crop)) continue;
            if (first == null) first = soil.above();
        }
        if (first == null) return true; // not allowed here (protected area)
        // Minecraft expects your own game to play the planting sound, but your game doesn't know which crops were planted.
        level.playSound(null, first, crop.getSoundType(level, first, player).getPlaceSound(), SoundSource.BLOCKS, 1.0f, 0.8f);
        HoeEvents.payDurability(serverPlayer, hoe, ToolConfig.MASS_PLANTING_DURABILITY.get());
        return true;
    }

    /** The seed item does the planting itself, so all the normal rules count and claim mods can say no. It also uses up the seed. */
    private static boolean plantOne(ServerPlayer player, BlockPos soil, ItemStack seeds, BlockState crop) {
        Level level = player.level();
        if (!level.mayInteract(player, soil)) return false; // spawn protection
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(soil).add(0, 0.5, 0), Direction.UP, soil, false);
        seeds.useOn(new UseOnContext(level, player, InteractionHand.OFF_HAND, seeds, hit));
        return level.getBlockState(soil.above()).is(crop.getBlock());
    }

    private static ItemStack nextSeeds(Player player, BlockItem seedItem) {
        if (player.getOffhandItem().is(seedItem)) return player.getOffhandItem();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(seedItem)) return inventory.getItem(slot);
        }
        return ItemStack.EMPTY;
    }

    // ---------------- Cultivator ----------------

    /** Tries to fertilize around the clicked crop. Returns false if this click isn't for Cultivator. Runs on your own game too. */
    static boolean fertilize(Player player, Level level, ItemStack hoe, BlockPos clicked) {
        int size = (int) HoePerk.CULTIVATOR.valueFor(hoe);
        if (size <= 0 || !(player.getOffhandItem().getItem() instanceof BoneMealItem)) return false;
        BlockState state = level.getBlockState(clicked);
        if (!HoeEvents.isCrop(state) || HoeEvents.isRipeCrop(state)) return false;

        List<BlockPos> crops = squareAround(level, clicked, size);
        crops.removeIf(pos -> !takesBoneMeal(level, pos));
        if (crops.isEmpty()) return false;
        if (!(player instanceof ServerPlayer serverPlayer)) return true;

        ServerLevel serverLevel = serverPlayer.level();
        BlockPos first = null;
        for (BlockPos pos : crops) {
            ItemStack boneMeal = player.getOffhandItem();
            if (boneMeal.isEmpty()) break; // out of bone meal
            if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, boneMeal)) continue;
            // Minecraft's own bone meal: the crop grows like normal, and one bone meal is used up (not in creative).
            if (!BoneMealItem.applyBonemeal(player.hasInfiniteMaterials() ? boneMeal.copy() : boneMeal, level, pos, player)) continue;
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5,
                    8, 0.3, 0.25, 0.3, 0.0);
            if (first == null) first = pos;
        }
        if (first == null) return true; // not allowed here (protected area)
        // One sound for all of them, instead of up to 49 at once.
        level.playSound(null, first, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
        HoeEvents.payDurability(serverPlayer, hoe, ToolConfig.CULTIVATOR_DURABILITY.get());
        return true;
    }

    /** A growing crop that bone meal works on. (Nether wart never takes it.) */
    private static boolean takesBoneMeal(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return HoeEvents.isCrop(state) && !HoeEvents.isRipeCrop(state)
                && state.getBlock() instanceof BonemealableBlock block
                && block.isValidBonemealTarget(level, pos, state, BonemealSource.INTERACTION);
    }

    // ---------------- Soil Keeper ----------------

    /** Fires when someone is about to trample farmland. Only the player who holds the hoe is stopped from doing it. */
    @SubscribeEvent
    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        double chance = Math.max(HoePerk.SOIL_KEEPER.valueFor(player.getMainHandItem()),
                HoePerk.SOIL_KEEPER.valueFor(player.getOffhandItem()));
        if (player.getRandom().nextDouble() < chance) event.setCanceled(true);
    }
}
