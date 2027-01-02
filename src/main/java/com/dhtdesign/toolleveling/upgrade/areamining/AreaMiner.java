package com.dhtdesign.toolleveling.upgrade.areamining;

import com.dhtdesign.toolleveling.tools.ExtraBlocks;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.shovel.ColumnClearer;
import com.dhtdesign.toolleveling.tools.pick.MiningPerks;
import com.dhtdesign.toolleveling.tools.pick.VeinMiner;
import com.dhtdesign.toolleveling.tools.shears.HedgeTrimmer;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.autosmelt.AutoSmelt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * 3x3 Mining upgrade (from the smithing table, see UpgradeSmithingRecipe and UpgradeCards).
 * When it's on, breaking a block also breaks the 8 blocks around it in a 3x3x1 square facing you
 * (flat against the side of the block you hit). Only blocks the tool can properly mine are broken,
 * and only ones not much harder than the first block, so you don't dig out obsidian with stone.
 * Each extra block drops its items, gives XP (ores) and always uses durability (areaMiningDurabilityPerBlock,
 * Unbreaking doesn't save it, the pickaxe perk Stone Saver does). Switch it on/off in the Tool Settings screen (default key V).
 * Every extra block also makes mining a bit slower (see slowdown).
 * Vein Miner wins: while it works (see VeinMiner), the 3x3 doesn't fire.
 * On shears it cuts leaves, vines, cobwebs, wool and glow lichen. While Hedge Trimmer works, the 3x3 doesn't fire.
 * On a hoe it also tills 3x3 (see AreaTiller).
 * Works together with the shovel's Column Clearer: the sand and gravel above all the blocks comes down too.
 *
 * The 5x5 Mining card adds a bigger pattern with the same rules. On a wall it sits one block higher than centered, so the
 * floor of a tunnel stays flat when you mine at eye level. AreaMiningMode says which pattern a tool uses.
 */
@EventBusSubscriber(modid = "toolleveling")
public class AreaMiner {

    /** Extra blocks may be at most this many times harder than the block you mined. */
    private static final float MAX_HARDNESS_RATIO = 2.0f;

    /** Blocks the 3x3 and 5x5 leave alone: data/toolleveling/tags/block/area_mining_skips.json. */
    private static final TagKey<Block> SKIPPED =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("toolleveling", "area_mining_skips"));

    /**
     * Never broken as an extra block: the ones in the tag (budding amethyst, rails), and every block that holds something, like
     * suspicious sand with its loot, spawners, hoppers and shulker boxes. You can still mine them one by one.
     */
    public static boolean isKept(BlockState state) {
        return state.hasBlockEntity() || state.is(SKIPPED);
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.AREA_MINING.get());
    }

    public static boolean has5x5Upgrade(ItemStack stack) {
        return stack.has(ModComponents.AREA_MINING_5X5.get());
    }

    /**
     * The 5x5 card goes on pickaxes, shovels and hoes of diamond or netherite. Shears have no material, so they need the level
     * at which other tools become diamond (20). The tool may already have the 3x3 card, but doesn't need it.
     */
    public static boolean fits5x5(ItemStack stack) {
        if (stack.getItem() instanceof ShearsItem) {
            return ToolProgression.isShears(stack) && ToolProgression.getLevel(stack) >= shearsLevelFor5x5();
        }
        return stack.is(Items.DIAMOND_PICKAXE) || stack.is(Items.NETHERITE_PICKAXE)
                || stack.is(Items.DIAMOND_SHOVEL) || stack.is(Items.NETHERITE_SHOVEL)
                || stack.is(Items.DIAMOND_HOE) || stack.is(Items.NETHERITE_HOE);
    }

    private static int shearsLevelFor5x5() {
        return ToolConfig.isLoaded() ? ToolConfig.IRON_MAX_LEVEL.get() : ToolConfig.IRON_MAX_LEVEL.getDefault();
    }

    /** The icon of the chosen pattern, without _on or _off. On 1x1: the one of the card. */
    public static String iconName(ItemStack stack) {
        return has5x5Upgrade(stack) && AreaMiningMode.of(stack) != AreaMiningMode.THREE ? "area_mining_5x5" : "area_mining";
    }

    /** The 5x5 card replaces the 3x3 card, and starts with the 5x5 pattern. */
    public static void install5x5(ItemStack stack) {
        AreaMiningMode.FIVE.choose(stack);
    }

    /** The Card Station takes the 5x5 card off: no pattern is left, because it replaced the 3x3 card. */
    public static void takeOff5x5(ItemStack stack) {
        stack.remove(ModComponents.AREA_MINING.get());
        stack.remove(ModComponents.AREA_MINING_5X5.get());
    }

    // Lowest priority, so we only run if no other mod (or our broken-tool check) cancelled the break.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreakBlock(BreakBlockEvent event) {
        if (event.isCanceled() || ToolEvents.isChaining()) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack held = player.getMainHandItem();
        AreaMiningMode mode = AreaMiningMode.of(held);
        if (mode == AreaMiningMode.ONE || ToolProgression.isBroken(held)) return;

        BlockState origin = event.getState();
        BlockPos center = event.getPos();
        if (!worksOn(player, held, origin)) return;
        Direction face = hitFace(player);
        if (face == null) return;
        List<BlockPos> targets = findTargets(player.level(), held, center, origin, face, mode);

        // Shovel with Column Clearer: find the columns above all the blocks now, before the 3x3 or 5x5 makes gaps in them.
        List<BlockPos> columns = new ArrayList<>();
        if (ToolProgression.columnClearerActive(held)) {
            columns.addAll(ColumnClearer.columnAbove(player.level(), center, origin));
            for (BlockPos pos : targets) {
                columns.addAll(ColumnClearer.columnAbove(player.level(), pos, player.level().getBlockState(pos)));
            }
            columns.removeAll(targets);
            columns.remove(center);
        }
        List<BlockPos> columnBlocks = columns.stream().distinct().toList();

        // Stops if the tool changed or broke partway through.
        HedgeTrimmer.cutAround(player, center, origin, targets,
                () -> player.getMainHandItem() == held && !ToolProgression.isBroken(held),
                pos -> breakOne(player, held, pos, mode.durabilityPerBlock()));
        ToolEvents.runChained(() -> ColumnClearer.breakAll(player, columnBlocks));
    }

    /** Would mining this block also mine the ones around it? A pattern has to be chosen already. Works in the player's own game too. */
    private static boolean worksOn(Player player, ItemStack held, BlockState origin) {
        if (!canMine(held, origin)) return false;
        // Vein Miner takes over while its key is held: on ores, and at level 50 on other blocks too.
        if (VeinMiner.takesOver(player, held, origin)) return false;
        // Shears: Hedge Trimmer does the same while the key is held.
        return !HedgeTrimmer.takesOver(player, held, origin);
    }

    /** The blocks around `center` that break together with it: a flat square facing the player, on walls moved up by the mode's offset. */
    private static List<BlockPos> findTargets(Level level, ItemStack held, BlockPos center, BlockState origin, Direction face,
                                              AreaMiningMode mode) {
        int radius = mode.radius();
        int up = face.getAxis() == Direction.Axis.Y ? 0 : mode.verticalOffset();
        float originHardness = origin.getDestroySpeed(level, center);
        List<BlockPos> targets = new ArrayList<>();
        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                BlockPos pos = switch (face.getAxis()) {
                    case X -> center.offset(0, b + up, a);
                    case Y -> center.offset(a, 0, b);
                    case Z -> center.offset(a, b + up, 0);
                };
                if (pos.equals(center)) continue;
                BlockState state = level.getBlockState(pos);
                if (state.isAir()) continue;
                float hardness = state.getDestroySpeed(level, pos);
                if (hardness < 0) continue; // unbreakable (bedrock)
                if (hardness > Math.max(originHardness, 0.5f) * MAX_HARDNESS_RATIO) continue;
                if (isKept(state) || !canMine(held, state)) continue;
                targets.add(pos);
            }
        }
        return targets;
    }

    /**
     * How many times longer this block takes because of the 3x3 or 5x5: 15% (areaMiningExtraTimePerBlock) for each extra block that
     * breaks with it, so 2.2 for a full 3x3 and 4.6 for a full 5x5. 1 = nothing extra breaks. The player's own game and the server both ask this, while digging.
     */
    public static float slowdown(Player player, ItemStack held, BlockPos pos, BlockState state) {
        AreaMiningMode mode = AreaMiningMode.of(held);
        if (mode == AreaMiningMode.ONE || ToolProgression.isBroken(held) || !worksOn(player, held, state)) return 1.0f;
        Direction face = hitFace(player);
        if (face == null) return 1.0f;
        int extra = findTargets(player.level(), held, pos, state, face, mode).size();
        return 1.0f + extra * ToolConfig.AREA_MINING_EXTRA_TIME_PER_BLOCK.get().floatValue();
    }

    /** For the outline and the cracks: every block that would break, with the one you look at (last). Empty when nothing extra breaks. */
    public static List<BlockPos> preview(Player player, BlockPos pos, Direction face) {
        ItemStack held = player.getMainHandItem();
        BlockState state = player.level().getBlockState(pos);
        AreaMiningMode mode = AreaMiningMode.of(held);
        if (mode == AreaMiningMode.ONE || ToolProgression.isBroken(held) || !worksOn(player, held, state)) return List.of();
        if (state.getDestroySpeed(player.level(), pos) < 0) return List.of(); // bedrock
        List<BlockPos> blocks = findTargets(player.level(), held, pos, state, face, mode);
        if (!blocks.isEmpty()) blocks.add(pos.immutable());
        return blocks;
    }

    /** Breaks the block as if mined by hand: drops, XP and all events. */
    private static void breakOne(ServerPlayer player, ItemStack held, BlockPos pos, int durabilityPerBlock) {
        if (!ExtraBlocks.mayChange(player, pos)) return; // spawn protection
        int damageBefore = held.getDamageValue();
        boolean broken = player.gameMode.destroyBlock(pos);
        if (broken && !player.isCreative() && held.isDamageableItem() && !MiningPerks.wasFree(pos)) {
            // What Auto Smelt took for smelting stone comes on top.
            int taken = held.getDamageValue() - damageBefore - AutoSmelt.extraCostAt(pos);
            chargeDurability(held, taken, durabilityPerBlock);
        }
    }

    /** Is the tool made for this block? Shears aren't the "correct tool" for leaves or wool in the game's rules, only faster. */
    private static boolean canMine(ItemStack tool, BlockState state) {
        return tool.isCorrectToolForDrops(state) || (tool.getItem() instanceof ShearsItem && HedgeTrimmer.isCuttable(tool, state));
    }

    /**
     * Makes sure every extra block costs at least `cost` durability (AreaMiningMode.durabilityPerBlock, default 1),
     * even when Unbreaking or another mod skipped the normal wear. Never takes the tool past its broken point.
     */
    static void chargeDurability(ItemStack tool, int alreadyTaken, int cost) {
        int missing = cost - alreadyTaken;
        if (missing <= 0) return;
        int lowestUsesLeft = ToolProgression.isLevelingTool(tool) ? ToolProgression.brokenAt() : 1;
        int maxDamage = tool.getMaxDamage() - lowestUsesLeft;
        tool.setDamageValue(Math.min(maxDamage, tool.getDamageValue() + missing));
    }

    /** Which side of the block the player is looking at. */
    public static Direction hitFace(Player player) {
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0f, false);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            return blockHit.getDirection();
        }
        return null;
    }

    /** Called from the Tool Settings screen (see ToolSettingPayload): 3x3 on or off, for a tool with only the 3x3 card. */
    public static void toggle(ServerPlayer player) {
        choose(player, AreaMiningMode.of(player.getMainHandItem()) == AreaMiningMode.ONE ? AreaMiningMode.THREE : AreaMiningMode.ONE);
    }

    /** Called when the player presses the key: 1x1, 3x3, 5x5 and back to 1x1. Skips what the tool can't do or the server turned off. */
    public static void next(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        AreaMiningMode[] modes = AreaMiningMode.values();
        int now = AreaMiningMode.of(stack).ordinal();
        for (int step = 1; step < modes.length; step++) {
            AreaMiningMode mode = modes[(now + step) % modes.length];
            if (!mode.isAllowed() || (mode == AreaMiningMode.FIVE && !has5x5Upgrade(stack))) continue;
            choose(player, mode);
            return;
        }
        choose(player, AreaMiningMode.THREE); // everything is turned off: this says so
    }

    /** Called from the Area Mining Settings screen (see ToolSettingPayload), and by toggle. */
    public static void choose(ServerPlayer player, AreaMiningMode mode) {
        ItemStack stack = player.getMainHandItem();
        if (!hasUpgrade(stack)) {
            player.sendSystemMessage(Component.literal("Hold a pickaxe, shovel, hoe or shears with the 3x3 Mining upgrade to toggle it.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (mode == AreaMiningMode.FIVE && !has5x5Upgrade(stack)) return; // the screen doesn't offer this
        if (!mode.isAllowed()) {
            player.sendSystemMessage(Component.literal(mode.label() + " Mining is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        mode.choose(stack);
        boolean on = mode != AreaMiningMode.ONE;
        String message = has5x5Upgrade(stack) ? "Area Mining: " + mode.label() : "3x3 Mining: " + (on ? "ON" : "OFF");
        player.sendSystemMessage(Component.literal(message).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }
}
