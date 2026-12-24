package com.dhtdesign.toolleveling.upgrade.areamining;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.shovel.ColumnClearer;
import com.dhtdesign.toolleveling.tools.shears.HedgeTrimmer;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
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
 * Unbreaking doesn't save it). Switch it on/off in the Tool Settings screen (default key V).
 * Vein Miner wins: while you vein mine an ore, the 3x3 doesn't fire.
 * On shears it cuts leaves, vines, cobwebs, wool and glow lichen. While Hedge Trimmer works, the 3x3 doesn't fire.
 * On a hoe it also tills 3x3 (see AreaTiller).
 * Works together with the shovel's Column Clearer: the sand and gravel above all 9 blocks comes down too.
 */
@EventBusSubscriber(modid = "toolleveling")
public class AreaMiner {

    /** Extra blocks may be at most this many times harder than the block you mined. */
    private static final float MAX_HARDNESS_RATIO = 2.0f;

    /** Blocks the 3x3 leaves alone: data/toolleveling/tags/block/area_mining_skips.json. */
    private static final TagKey<Block> SKIPPED =
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("toolleveling", "area_mining_skips"));

    /**
     * Never broken as an extra block: the ones in the tag (budding amethyst, rails), and every block that holds something, like
     * suspicious sand with its loot, spawners, hoppers and shulker boxes. You can still mine them one by one.
     */
    private static boolean isKept(BlockState state) {
        return state.hasBlockEntity() || state.is(SKIPPED);
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.AREA_MINING.get());
    }

    public static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModComponents.AREA_MINING.get(), false);
    }

    // Lowest priority, so we only run if no other mod (or our broken-tool check) cancelled the break.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreakBlock(BreakBlockEvent event) {
        if (event.isCanceled() || ToolEvents.isChaining()) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!ToolConfig.AREA_MINING_ENABLED.get()) return;
        ItemStack held = player.getMainHandItem();
        if (!isOn(held) || ToolProgression.isBroken(held)) return;

        BlockState origin = event.getState();
        BlockPos center = event.getPos();
        if (!canMine(held, origin)) return;
        // Vein Miner takes over on ores while its key is held.
        if (ToolProgression.veinMinerOn(held) && com.dhtdesign.toolleveling.tools.pick.VeinMiner.canVeinMine(player)
                && origin.is(net.neoforged.neoforge.common.Tags.BlockItems.ORES.block())) return;

        // Shears: Hedge Trimmer does the same while the key is held.
        if (HedgeTrimmer.takesOver(player, held, origin)) return;

        Direction face = hitFace(player);
        if (face == null) return;
        float originHardness = origin.getDestroySpeed(player.level(), center);

        List<BlockPos> targets = new ArrayList<>();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                BlockPos pos = switch (face.getAxis()) {
                    case X -> center.offset(0, a, b);
                    case Y -> center.offset(a, 0, b);
                    case Z -> center.offset(a, b, 0);
                };
                BlockState state = player.level().getBlockState(pos);
                if (state.isAir()) continue;
                float hardness = state.getDestroySpeed(player.level(), pos);
                if (hardness < 0) continue; // unbreakable (bedrock)
                if (hardness > Math.max(originHardness, 0.5f) * MAX_HARDNESS_RATIO) continue;
                if (isKept(state) || !canMine(held, state)) continue;
                targets.add(pos);
            }
        }

        // Shovel with Column Clearer: find the columns above all 9 blocks now, before the 3x3 makes gaps in them.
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
                pos -> breakOne(player, held, pos));
        ToolEvents.runChained(() -> ColumnClearer.breakAll(player, columnBlocks));
    }

    /** Breaks the block as if mined by hand: drops, XP and all events. */
    private static void breakOne(ServerPlayer player, ItemStack held, BlockPos pos) {
        int damageBefore = held.getDamageValue();
        boolean broken = player.gameMode.destroyBlock(pos);
        if (broken && !player.isCreative() && held.isDamageableItem()) {
            chargeDurability(held, held.getDamageValue() - damageBefore);
        }
    }

    /** Is the tool made for this block? Shears aren't the "correct tool" for leaves or wool in the game's rules, only faster. */
    private static boolean canMine(ItemStack tool, BlockState state) {
        return tool.isCorrectToolForDrops(state) || (tool.getItem() instanceof ShearsItem && HedgeTrimmer.isCuttable(tool, state));
    }

    /**
     * Makes sure every extra 3x3 block costs at least areaMiningDurabilityPerBlock durability (default 1),
     * even when Unbreaking or another mod skipped the normal wear. Never takes the tool past its broken point.
     */
    static void chargeDurability(ItemStack tool, int alreadyTaken) {
        int missing = ToolConfig.AREA_MINING_DURABILITY_PER_BLOCK.get() - alreadyTaken;
        if (missing <= 0) return;
        int lowestUsesLeft = ToolProgression.isLevelingTool(tool) ? ToolProgression.brokenAt() : 1;
        int maxDamage = tool.getMaxDamage() - lowestUsesLeft;
        tool.setDamageValue(Math.min(maxDamage, tool.getDamageValue() + missing));
    }

    /** Which side of the block the player is looking at. */
    private static Direction hitFace(ServerPlayer player) {
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0f, false);
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            return blockHit.getDirection();
        }
        return null;
    }

    /** Called from the Tool Settings screen (see ToolSettingPayload). */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!ToolConfig.AREA_MINING_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("3x3 Mining is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (!hasUpgrade(stack)) {
            player.sendSystemMessage(Component.literal("Hold a pickaxe, shovel, hoe or shears with the 3x3 Mining upgrade to toggle it.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        boolean nowOn = !isOn(stack);
        stack.set(ModComponents.AREA_MINING.get(), nowOn);
        player.sendSystemMessage(Component.literal("3x3 Mining: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }
}
