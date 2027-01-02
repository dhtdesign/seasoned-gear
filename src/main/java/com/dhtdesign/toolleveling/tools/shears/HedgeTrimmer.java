package com.dhtdesign.toolleveling.tools.shears;

import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import com.dhtdesign.toolleveling.tools.ExtraBlocks;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.tools.pick.VeinMiner;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.KelpPlantBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * Shears perk: while holding the Vein Miner key (Sneak), cutting a leaf, vine or cobweb also cuts connected blocks of the
 * same kind: 8 at level 10 up to 128 at level 50. Placed blocks are cut too, but only natural ones give XP (see ShearsEvents).
 * It also works on small plants (grass, ferns, flowers, leaf litter, seagrass, kelp ...). Those count as one kind, so a mixed meadow is cut
 * in one go (hedgeTrimmerMixPlants), and they give no XP. A tall plant counts as one block: both halves
 * of tall grass, or a whole kelp from the bottom to the top.
 * Every block costs 1 durability. Unlike Vein Miner it costs no hunger, except on Void.
 * A button in Tool Settings chooses what happens to the drops (see Mode):
 *   Shear: every block drops what shears get from it, usually itself.
 *   Break: every block drops what it gives without shears: seeds from grass, saplings and sticks from leaves.
 *   Void (only with the Void Filter card): everything it cuts is destroyed. Then it cuts at most 64 blocks, and has
 *   Vein Miner's hunger rules: extra blocks cost hunger and need more than 3 shanks.
 * The outline around those blocks is drawn by client/shears/HedgeTrimmerOutline, with the same blocksToCut search.
 */
@EventBusSubscriber(modid = "toolleveling")
public class HedgeTrimmer {

    /** The small plants: data/toolleveling/tags/block/hedge_trimmer_plants.json. Add a plant there to make it work too. */
    private static final TagKey<Block> PLANTS =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("toolleveling", "hedge_trimmer_plants"));

    /** Leaves, vines and cobwebs: these give XP when they are natural. */
    public static boolean isLeafVineOrCobweb(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.getBlock() instanceof VineBlock || state.is(Blocks.COBWEB);
    }

    /** Everything Hedge Trimmer cuts. */
    private static boolean isTrimmable(BlockState state) {
        return isLeafVineOrCobweb(state) || state.is(PLANTS);
    }

    /** Kelp is made of two blocks: KELP is only the top, KELP_PLANT is everything below it. */
    private static boolean isKelp(BlockState state) {
        return state.getBlock() instanceof KelpBlock || state.getBlock() instanceof KelpPlantBlock;
    }

    /** Does cutting `first` also cut a connected `other`? Only the same block, but small plants go together. */
    private static boolean isSameKind(BlockState first, BlockState other) {
        if (other.is(first.getBlock()) || (isKelp(first) && isKelp(other))) return true;
        return first.is(PLANTS) && other.is(PLANTS) && ToolConfig.HEDGE_TRIMMER_MIX_PLANTS.get();
    }

    /** Everything shears are made to cut: also wool and glow lichen, and whatever other mods add. Used by the 3x3 Mining card. */
    public static boolean isCuttable(ItemStack shears, BlockState state) {
        return shears.getDestroySpeed(state) > 1.0f;
    }

    /** Would Hedge Trimmer work on this block? `keyHeld` = the player holds the Vein Miner key. */
    private static boolean canTrim(ItemStack shears, BlockState state, boolean keyHeld) {
        return keyHeld && isTrimmable(state) && ShearsPerk.HEDGE_TRIMMER.isOn(shears) && !ToolProgression.isBroken(shears);
    }

    /** True if Hedge Trimmer handles this cut, so the 3x3 Mining card has to wait. */
    public static boolean takesOver(Player player, ItemStack shears, BlockState state) {
        return canTrim(shears, state, VeinMiner.isKeyHeld(player));
    }

    /**
     * The blocks that cutting `origin` cuts, closest first and starting with `origin`. Empty = Hedge Trimmer doesn't work here.
     * Of a tall plant only the lowest block is in the list, also when `origin` is higher up: cutting it takes the whole
     * plant, for 1 durability. See withAllParts for the rest of it.
     * Never more than the shears have durability for. The outline and the cutting both use this, so they always pick the same blocks.
     */
    public static List<BlockPos> blocksToCut(Player player, ItemStack shears, Level level, BlockPos origin, boolean keyHeld) {
        List<BlockPos> found = new ArrayList<>();
        BlockState state = level.getBlockState(origin);
        if (!canTrim(shears, state, keyHeld)) return found;
        int max = ShearsPerk.maxBlocks(shears);
        if (voidsDrops(shears) && !VeinMiner.hasEnoughFood(player)) max = 1; // too hungry: only the block itself
        if (!player.hasInfiniteMaterials() && shears.isDamageableItem()) {
            max = Math.min(max, ToolProgression.usesLeft(shears) - ToolProgression.brokenAt());
        }

        // Always takes the closest block next (touching sides, edges or corners), so the cut is a round shape around the first one.
        BlockPos start = base(level, origin.immutable(), state);
        PriorityQueue<BlockPos> queue = new PriorityQueue<>(
                Comparator.<BlockPos>comparingDouble(pos -> pos.distSqr(start)).thenComparing(Comparator.naturalOrder()));
        Set<BlockPos> visited = new HashSet<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty() && found.size() < max) {
            BlockPos current = queue.poll();
            found.add(current);
            for (BlockPos next : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                BlockPos pos = next.immutable();
                if (!visited.add(pos) || !level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
                BlockState nextState = level.getBlockState(pos);
                if (!isSameKind(state, nextState)) continue;
                BlockPos lower = base(level, pos, nextState);
                if (lower.equals(pos) || visited.add(lower)) queue.add(lower);
            }
        }
        return found;
    }

    /** The lowest block of a kelp or a plant of two blocks high. For anything else: `pos` itself. */
    private static BlockPos base(Level level, BlockPos pos, BlockState state) {
        if (isKelp(state)) {
            while (isKelp(level.getBlockState(pos.below()))) pos = pos.below();
            return pos;
        }
        if (!(state.getBlock() instanceof DoublePlantBlock) || state.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.UPPER) return pos;
        BlockState below = level.getBlockState(pos.below());
        boolean complete = below.is(state.getBlock()) && below.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER;
        return complete ? pos.below() : pos;
    }

    /** The kelp above this position, from the bottom up. */
    private static List<BlockPos> kelpAbove(Level level, BlockPos pos) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos next = pos.above(); isKelp(level.getBlockState(next)); next = next.above()) found.add(next);
        return found;
    }

    /** The same blocks plus the upper parts of tall plants: everything that will be gone. For the outline. */
    public static List<BlockPos> withAllParts(Level level, List<BlockPos> blocks) {
        List<BlockPos> all = new ArrayList<>(blocks);
        for (BlockPos pos : blocks) {
            BlockState state = level.getBlockState(pos);
            if (isKelp(state)) all.addAll(kelpAbove(level, pos));
            if (state.getBlock() instanceof DoublePlantBlock && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER
                    && level.getBlockState(pos.above()).is(state.getBlock())) all.add(pos.above());
        }
        return all;
    }

    // ---------------- Cutting ----------------

    /** Just before the first block is cut. Lowest priority, so we only run if nothing cancelled that. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreakBlock(BreakBlockEvent event) {
        if (event.isCanceled() || ToolEvents.isChaining()) return;
        currentCut = null;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack shears = player.getMainHandItem();
        List<BlockPos> blocks = blocksToCut(player, shears, player.level(), event.getPos(), VeinMiner.isKeyHeld(player));
        if (!blocks.isEmpty() && mode(shears) != Mode.SHEAR) {
            currentCut = new Cut(player.level(), player.level().getGameTime(), mode(shears),
                    new HashSet<>(withAllParts(player.level(), blocks)));
        }
        if (!blocks.isEmpty() && isKelp(event.getState())) {
            // The game breaks the block the player hit. The rest of that kelp, also below it, is up to us.
            List<BlockPos> rest = withAllParts(player.level(), blocks.subList(0, 1));
            rest.remove(event.getPos());
            ToolEvents.runChained(() -> cutKelp(player, shears, rest));
        }
        if (blocks.size() < 2) return;

        cutAround(player, event.getPos(), event.getState(), blocks.subList(1, blocks.size()),
                () -> player.getMainHandItem() == shears && canCutMore(player, shears), pos -> cutExtra(player, shears, pos));
    }

    /** Cuts an extra block as if by hand: drops, XP and all events. Of a kelp, everything above it too. */
    private static void cutExtra(ServerPlayer player, ItemStack shears, BlockPos pos) {
        if (!ExtraBlocks.mayChange(player, pos)) return; // spawn protection
        List<BlockPos> rest = isKelp(player.level().getBlockState(pos)) ? kelpAbove(player.level(), pos) : List.of();
        if (!player.gameMode.destroyBlock(pos)) return;
        cutKelp(player, shears, rest);
        if (voidsDrops(shears) && !player.isCreative()) {
            player.causeFoodExhaustion(ToolConfig.VEIN_EXHAUSTION_PER_BLOCK.get().floatValue());
        }
    }

    /**
     * Cuts the rest of a kelp, for no extra durability. The game would do that too, but one block per tick and without
     * remembering the player, so Magnet and Void Filter would miss it. The drops become one stack instead of up to 25 loose items.
     */
    private static void cutKelp(ServerPlayer player, ItemStack shears, List<BlockPos> blocks) {
        if (blocks.isEmpty()) return;
        ServerLevel level = player.level();
        BlockPos first = blocks.get(0);
        BlockState firstState = level.getBlockState(first);
        boolean dropsItems = !player.preventsBlockDrops() && level.getGameRules().get(GameRules.BLOCK_DROPS);
        List<ItemStack> stacks = new ArrayList<>();
        for (BlockPos pos : blocks) {
            BlockState state = level.getBlockState(pos);
            if (!isKelp(state) || !ExtraBlocks.mayBreak(player, pos)) continue;
            if (dropsItems) Block.getDrops(state, level, pos, null, player, shears).forEach(drop -> addTo(stacks, drop));
            level.destroyBlock(pos, false, player); // leaves water behind
        }
        if (stacks.isEmpty()) return;

        List<ItemEntity> drops = new ArrayList<>();
        for (ItemStack stack : stacks) {
            ItemEntity drop = new ItemEntity(level, first.getX() + 0.5, first.getY() + 0.5, first.getZ() + 0.5, stack);
            drop.setDefaultPickUpDelay();
            drops.add(drop);
        }
        CommonHooks.handleBlockDrops(level, first, firstState, null, drops, player, shears);
    }

    /** Adds the drop to a stack of the same item that still has room, or as a new stack. */
    private static void addTo(List<ItemStack> stacks, ItemStack drop) {
        for (ItemStack stack : stacks) {
            if (ItemStack.isSameItemSameComponents(stack, drop) && stack.getCount() + drop.getCount() <= stack.getMaxStackSize()) {
                stack.grow(drop.getCount());
                return;
            }
        }
        if (!drop.isEmpty()) stacks.add(drop.copy());
    }

    /** blocksToCut already counted the durability. This only stops us if something else wore the shears down meanwhile. */
    private static boolean canCutMore(ServerPlayer player, ItemStack shears) {
        return player.hasInfiniteMaterials() || !shears.isDamageableItem()
                || ToolProgression.usesLeft(shears) > ToolProgression.brokenAt();
    }

    // ---------------- What happens to the drops ----------------

    /** What Hedge Trimmer does with the blocks it cuts. The button in Tool Settings goes through them in this order. */
    public enum Mode { SHEAR, BREAK, VOID }

    /** The mode of these shears. SHEAR until the player chooses another one. */
    public static Mode mode(ItemStack shears) {
        if (canVoidDrops(shears) && shears.getOrDefault(ModComponents.HEDGE_TRIMMER_VOID.get(), false)) return Mode.VOID;
        return shears.getOrDefault(ModComponents.HEDGE_TRIMMER_BREAK.get(), false) ? Mode.BREAK : Mode.SHEAR;
    }

    /** Can the player choose Void? Needs the Void Filter card. The card's own switch and item list don't matter. */
    public static boolean canVoidDrops(ItemStack shears) {
        return ShearsPerk.HEDGE_TRIMMER.isUnlocked(shears) && VoidFilter.hasUpgrade(shears) && ToolConfig.VOID_FILTER_ENABLED.get();
    }

    /** True = everything Hedge Trimmer cuts is destroyed. */
    public static boolean voidsDrops(ItemStack shears) {
        return mode(shears) == Mode.VOID;
    }

    /** Called from the Tool Settings screen (see ToolSettingPayload): Shear, Break, Void (with the card), and Shear again. */
    public static void nextMode(ServerPlayer player) {
        ItemStack shears = player.getMainHandItem();
        if (!ShearsPerk.HEDGE_TRIMMER.isUnlocked(shears)) return;
        Mode next = switch (mode(shears)) {
            case SHEAR -> Mode.BREAK;
            case BREAK -> canVoidDrops(shears) ? Mode.VOID : Mode.SHEAR;
            case VOID -> Mode.SHEAR;
        };
        shears.set(ModComponents.HEDGE_TRIMMER_BREAK.get(), next == Mode.BREAK);
        shears.set(ModComponents.HEDGE_TRIMMER_VOID.get(), next == Mode.VOID);
        player.sendSystemMessage(switch (next) {
            case SHEAR -> Component.literal("Hedge Trimmer: SHEAR").withStyle(ChatFormatting.GREEN);
            case BREAK -> Component.literal("Hedge Trimmer: BREAK (seeds and saplings)").withStyle(ChatFormatting.YELLOW);
            case VOID -> Component.literal("Hedge Trimmer: VOID (drops are destroyed)").withStyle(ChatFormatting.RED);
        }, true);
    }

    /**
     * The blocks of the cut that is going on now, if it's not a normal Shear cut. By position, because the lower half of
     * a tall flower drops by itself, without a player or tool, when you cut the upper half.
     */
    private record Cut(Level level, long time, Mode mode, Set<BlockPos> blocks) {}
    private static Cut currentCut = null;

    /** Before Magnet (LOWEST) picks anything up. A whole cut happens within one tick, so later drops there are not ours. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onCutDrops(BlockDropsEvent event) {
        if (currentCut == null || event.getLevel() != currentCut.level() || event.getLevel().getGameTime() != currentCut.time()) return;
        if (!currentCut.blocks().contains(event.getPos())) return;
        if (currentCut.mode() == Mode.VOID) event.getDrops().clear();
        else dropAsIfByHand(event);
    }

    /** Break: swaps what the shears got for what the block gives without a tool. That can also be nothing. */
    private static void dropAsIfByHand(BlockDropsEvent event) {
        // Without shears in the event it already dropped as if by hand. Kelp is the same either way, and comes as one stack (see cutKelp).
        if (!ToolProgression.isShears(event.getTool()) || isKelp(event.getState())) return;
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        event.getDrops().clear();
        for (ItemStack stack : Block.getDrops(event.getState(), level, pos, event.getBlockEntity(), event.getBreaker(), ItemStack.EMPTY)) {
            if (stack.isEmpty()) continue;
            ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, stack);
            drop.setDefaultPickUpDelay();
            event.getDrops().add(drop);
        }
    }

    // ---------------- Vines ----------------

    /** Vines above the block that is being cut. They wait until it's gone: see cutAround. */
    private record Waiting(ServerPlayer player, BlockPos origin, Runnable cut) {}
    private static Waiting waiting = null;

    /**
     * Cuts extra blocks around `origin`, which the player is about to break. A vine can hang from the vine above it, and falls
     * apart without drops or XP when that one is cut first. So: from the bottom up, and vines above `origin` only after `origin`.
     * (Also used by the 3x3 Mining card.)
     */
    public static void cutAround(ServerPlayer player, BlockPos origin, BlockState state, List<BlockPos> blocks,
                                 BooleanSupplier canGoOn, Consumer<BlockPos> cut) {
        List<BlockPos> now = new ArrayList<>();
        List<BlockPos> later = new ArrayList<>();
        // In creative nothing drops, so the order doesn't matter there.
        boolean hanging = state.getBlock() instanceof VineBlock && !player.isCreative();
        for (BlockPos pos : blocks) (hanging && pos.getY() > origin.getY() ? later : now).add(pos);
        now.sort(Comparator.comparingInt(BlockPos::getY));
        later.sort(Comparator.comparingInt(BlockPos::getY));

        waiting = later.isEmpty() ? null : new Waiting(player, origin.immutable(), () -> cutAll(later, canGoOn, cut));
        cutAll(now, canGoOn, cut);
    }

    private static void cutAll(List<BlockPos> blocks, BooleanSupplier canGoOn, Consumer<BlockPos> cut) {
        ToolEvents.runChained(() -> {
            for (BlockPos pos : blocks) {
                if (!canGoOn.getAsBoolean()) break;
                cut.accept(pos);
            }
        });
    }

    /** The world is closed: don't keep parts of it in memory. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        currentCut = null;
        waiting = null;
    }

    /** The first block is gone: now the vines above it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (waiting == null || ToolEvents.isChaining()) return;
        Waiting next = waiting;
        waiting = null;
        if (event.getBreaker() == next.player() && event.getPos().equals(next.origin())) next.cut().run();
    }
}
