package com.dhtdesign.toolleveling.tools.axe;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.upgrade.magnet.Magnet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Axe perk: a tree felled with Lumberjack is replanted where its trunk stood, one sapling or a 2x2 square of four.
 * Lumberjack calls start() before it chops the tree and finish() when the leaves are gone. In between, saplings that drop
 * are kept back here, as many as the tree needs. What is missing comes from the player's inventory.
 * It's all or nothing: with too few saplings, bad soil or no space, nothing is planted and the saplings drop after all.
 * It never makes saplings and costs no durability.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class Reforestation {

    /** The tree that is being felled right now, or null. Only used on the server. */
    private static Reforestation current;

    private final ServerPlayer player;
    private final ServerLevel level;
    /** Where the saplings go: one position, or the four of a 2x2 trunk. */
    private final List<BlockPos> spots;
    /** The kind of leaves most of the tree has. */
    private final Block leaves;
    /** The sapling that belongs to those leaves. Null = not known yet: then the first one they drop decides. */
    private Item sapling;
    /** How many saplings were kept back from the drops. */
    private int kept = 0;

    private Reforestation(ServerPlayer player, ServerLevel level, List<BlockPos> spots, Block leaves) {
        this.player = player;
        this.level = level;
        this.spots = spots;
        this.leaves = leaves;
        this.sapling = saplingOf(leaves);
    }

    // ---------------- Before the tree falls ----------------

    /** Starts keeping saplings back for this tree. Returns null if the perk is off, or the trunk doesn't stand on good soil. */
    static Reforestation start(ServerPlayer player, ServerLevel level, BlockPos origin, Lumberjack.Tree tree, ItemStack axe) {
        current = null;
        if (!AxePerk.REFORESTATION.isOn(axe) || !player.getAbilities().mayBuild) return null;
        Block leaves = mostCommonLeaves(level, tree);
        if (leaves == null) return null;
        Reforestation plan = new Reforestation(player, level, trunkSpots(origin, tree), leaves);
        if (plan.sapling != null && !plan.hasGoodSoil()) return null;
        current = plan;
        return plan;
    }

    private static Block mostCommonLeaves(ServerLevel level, Lumberjack.Tree tree) {
        Map<Block, Integer> counts = new HashMap<>();
        for (BlockPos pos : tree.leaves()) counts.merge(level.getBlockState(pos).getBlock(), 1, Integer::sum);
        return counts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
    }

    /** The log you chopped, or the 2x2 square of logs it's part of. */
    private static List<BlockPos> trunkSpots(BlockPos origin, Lumberjack.Tree tree) {
        Set<BlockPos> logs = new HashSet<>(tree.logs());
        logs.add(origin);
        for (int x = -1; x <= 0; x++) {
            for (int z = -1; z <= 0; z++) {
                BlockPos corner = origin.offset(x, 0, z);
                List<BlockPos> square = List.of(corner, corner.east(), corner.south(), corner.east().south());
                if (logs.containsAll(square)) return square;
            }
        }
        return List.of(origin.immutable());
    }

    /**
     * The sapling of these leaves: from the list reforestationSaplings in the config, or else by name (birch_leaves -> birch_sapling),
     * which also works for most mods. Null if there is none.
     */
    private static Item saplingOf(Block leaves) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(leaves);
        for (Object entry : (List<?>) ToolConfig.REFORESTATION_SAPLINGS.get()) {
            String[] parts = entry.toString().split("=", 2);
            if (parts.length == 2 && parts[0].trim().equals(id.toString())) return saplingItem(Identifier.tryParse(parts[1].trim()));
        }
        if (!id.getPath().endsWith("_leaves")) return null;
        return saplingItem(id.withPath(id.getPath().substring(0, id.getPath().length() - "leaves".length()) + "sapling"));
    }

    private static Item saplingItem(Identifier id) {
        if (id == null) return null;
        return BuiltInRegistries.ITEM.getOptional(id).filter(item -> item instanceof BlockItem).orElse(null);
    }

    private boolean hasGoodSoil() {
        BlockState state = ((BlockItem) sapling).getBlock().defaultBlockState();
        return spots.stream().allMatch(spot -> state.canSurvive(level, spot));
    }

    // ---------------- While the tree falls ----------------

    /**
     * Keeps saplings back from everything that drops while the tree comes down (a mangrove's propagules fall by themselves).
     * Low priority: after Seed Collector and other mods, but before the Void Filter and Magnet cards take the drops.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDrops(BlockDropsEvent event) {
        if (current != null && current.level == event.getLevel()) current.keepSaplings(event);
    }

    private void keepSaplings(BlockDropsEvent event) {
        Iterator<ItemEntity> drops = event.getDrops().iterator();
        while (drops.hasNext() && kept < spots.size()) {
            ItemStack stack = drops.next().getItem();
            if (sapling == null && event.getState().is(leaves) && stack.is(ItemTags.SAPLINGS) && stack.getItem() instanceof BlockItem) {
                sapling = stack.getItem();
            }
            // Only plain ones: a sapling with a custom name or other data stays an item.
            if (sapling == null || !stack.is(sapling) || !stack.isComponentsPatchEmpty()) continue;
            int taken = Math.min(stack.getCount(), spots.size() - kept);
            kept += taken;
            stack.shrink(taken);
            if (stack.isEmpty()) drops.remove();
        }
    }

    /** Stops keeping saplings back. Lumberjack always calls this, also when something went wrong. */
    static void stop() {
        current = null;
    }

    // ---------------- After the tree has fallen ----------------

    /** Plants the saplings, or drops the ones that were kept back. */
    void finish(Lumberjack.Tree tree, ItemStack axe) {
        stop();
        // The axe broke halfway, or a log is protected: the tree isn't gone yet.
        boolean felled = tree.logs().stream().noneMatch(pos -> level.getBlockState(pos).is(BlockTags.LOGS));
        if (felled && sapling != null && canPlant() && countInInventory() >= spots.size() - kept && plantAll()) {
            takeFromInventory(spots.size() - kept);
            return;
        }
        if (kept == 0) return;
        // Not used after all: these drop like the others, so the Void Filter and Magnet cards still count.
        Magnet.dropItems(player, axe, List.of(new ItemStack(sapling, kept)), drop -> Block.popResource(level, spots.getFirst(), drop));
    }

    /** Soil, space and spawn protection. */
    private boolean canPlant() {
        if (!hasGoodSoil()) return false;
        for (BlockPos spot : spots) {
            if (!level.getBlockState(spot).canBeReplaced() || !level.mayInteract(player, spot)) return false;
        }
        if (spots.size() > 1) return true;
        // Dark oak and pale oak never grow from one sapling: don't waste it.
        Block block = ((BlockItem) sapling).getBlock();
        return !(block instanceof BonemealableBlock plant)
                || plant.isValidBonemealTarget(level, spots.getFirst(), block.defaultBlockState(), BonemealSource.INTERACTION);
    }

    /** Plants every spot, or none: if a claim mod refuses one, the ones before it are taken away again. */
    private boolean plantAll() {
        List<BlockSnapshot> planted = new ArrayList<>();
        for (BlockPos spot : spots) {
            BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, spot);
            BlockState state = plantState(spot);
            boolean placed = state != null && state.canSurvive(level, spot) && level.setBlock(spot, state, Block.UPDATE_ALL);
            if (placed) planted.add(before);
            // Tells other mods that the player places a block here. True = one of them doesn't allow it.
            if (!placed || EventHooks.onBlockPlace(player, before, Direction.UP)) {
                undo(planted);
                return false;
            }
        }
        BlockPos first = spots.getFirst();
        SoundType sound = level.getBlockState(first).getSoundType(level, first, player);
        level.playSound(null, first, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0f) / 2.0f, sound.getPitch() * 0.8f);
        return true;
    }

    /** The sapling as a block, exactly as when the player would place it there by hand. */
    private BlockState plantState(BlockPos spot) {
        BlockHitResult hit = new BlockHitResult(Vec3.atBottomCenterOf(spot), Direction.UP, spot, false);
        BlockPlaceContext context = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, new ItemStack(sapling), hit);
        return ((BlockItem) sapling).getBlock().getStateForPlacement(context);
    }

    private void undo(List<BlockSnapshot> planted) {
        level.restoringBlockSnapshots = true; // no drops while putting the old blocks back
        try {
            for (BlockSnapshot before : planted.reversed()) before.restore();
        } finally {
            level.restoringBlockSnapshots = false;
        }
    }

    // ---------------- The player's own saplings ----------------

    private boolean isPlainSapling(ItemStack stack) {
        return stack.is(sapling) && stack.isComponentsPatchEmpty();
    }

    private int countInInventory() {
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (isPlainSapling(inventory.getItem(slot))) count += inventory.getItem(slot).getCount();
        }
        return count;
    }

    private void takeFromInventory(int amount) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize() && amount > 0; slot++) {
            if (isPlainSapling(inventory.getItem(slot))) amount -= inventory.removeItem(slot, amount).getCount();
        }
    }
}
