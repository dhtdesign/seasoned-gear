package com.dhtdesign.toolleveling.tools;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.axe.Forestry;
import com.dhtdesign.toolleveling.tools.axe.Lumberjack;
import com.dhtdesign.toolleveling.tools.axe.PlacedLogs;
import com.dhtdesign.toolleveling.tools.hoe.HoeEvents;
import com.dhtdesign.toolleveling.tools.othergear.OtherGear;
import com.dhtdesign.toolleveling.tools.othergear.OtherGearEvents;
import com.dhtdesign.toolleveling.tools.pick.MiningPerks;
import com.dhtdesign.toolleveling.tools.pick.PlacedOres;
import com.dhtdesign.toolleveling.tools.pick.StoneMining;
import com.dhtdesign.toolleveling.tools.pick.VeinMiner;
import com.dhtdesign.toolleveling.tools.shears.ShearsEvents;
import com.dhtdesign.toolleveling.tools.shovel.ColumnClearer;
import com.dhtdesign.toolleveling.tools.shovel.PlacedSoil;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * Game events for all leveling tools. @EventBusSubscriber makes NeoForge find this class by itself.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class ToolEvents {

    /** True while Vein Miner, Lumberjack or Column Clearer is breaking extra blocks, so those breaks don't start another chain. */
    private static boolean chaining = false;

    /** True while extra blocks are being broken (vein, tree, column or 3x3), so those breaks don't start another chain. */
    public static boolean isChaining() {
        return chaining;
    }

    /** Runs extra block breaks (vein / tree / column / 3x3) with the chain guard switched on. */
    public static void runChained(Runnable breaks) {
        boolean before = chaining; // it can be used inside itself
        chaining = true;
        try {
            breaks.run();
        } finally {
            chaining = before;
        }
    }

    /** Fires after a player breaks a block and it is about to drop. Gives XP and starts Vein Miner / Lumberjack / Column Clearer. */
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player)) return;
        ItemStack held = player.getMainHandItem();
        ServerLevel level = event.getLevel();
        BlockState state = event.getState();

        // Logs: check if it grew naturally, then forget it (whatever broke it, the block is gone now).
        boolean naturalLog = Lumberjack.isNaturalLog(level, event.getPos(), state);
        if (state.is(BlockTags.LOGS)) PlacedLogs.forget(level, event.getPos());

        if (ToolProgression.isPickaxe(held)) {
            // Pickaxe: XP from blocks it can actually mine. Natural stone gives a little (see StoneMining) ...
            if (!held.isCorrectToolForDrops(state)) return;
            MiningPerks.payForStone(player, held, event); // Stone Saver
            StoneMining.onMined(player, held, level, event.getPos(), state);

            // ... and ores give XP per item dropped (Fortune helps). None from ores a player placed.
            boolean ore = state.is(Tags.BlockItems.ORES.block());
            int dropped = 0;
            for (ItemEntity drop : event.getDrops()) {
                dropped += drop.getItem().getCount();
            }
            if (ore && dropped > 0 && !PlacedOres.isPlaced(level, event.getPos())) {
                addPartialXp(player, held, dropped * ToolConfig.ORE_XP_PER_DROP.get());
            }

            // Mineral Recovery and Motherlode: after the drops were counted, because what they add gives no XP.
            MiningPerks.addFinds(player, event);

            if (!chaining) VeinMiner.start(player, level, event.getPos());

        } else if (ToolProgression.isAxe(held)) {
            // Axe: 1 XP per naturally grown log (logs a player placed give nothing).
            if (!naturalLog) return;
            Forestry.onNaturalLog(player, event); // Timber Saver and Timber Master
            ToolProgression.addXp(player, held, 1);

            if (!chaining && ToolProgression.lumberjackActive(held)) {
                Lumberjack.fellTree(player, level, event.getPos());
            }

        } else if (ToolProgression.isShovel(held)) {
            // Shovel: XP for natural blocks only. Thin snow layers give none (they come back every snowfall).
            if (state.is(BlockTags.MINEABLE_WITH_SHOVEL) && !state.is(Blocks.SNOW)
                    && !PlacedSoil.isPlaced(level, event.getPos())) {
                addPartialXp(player, held, ToolConfig.SHOVEL_XP_PER_BLOCK.get());
            }

            if (chaining) return;
            if (VeinMiner.takesOver(player, held, state)) {
                VeinMiner.start(player, level, event.getPos());
            } else if (ToolProgression.columnClearerActive(held)) {
                ColumnClearer.clearColumn(player, level, event.getPos(), state);
            }

        } else if (ToolProgression.isHoe(held)) {
            // Hoe: XP for ripe crops only, broken by hand or with the right-click harvest (see HoeEvents).
            if (HoeEvents.isRipeCrop(state)) {
                addPartialXp(player, held, ToolConfig.HOE_XP_PER_CROP.get());
                HoeEvents.bountifulHarvest(player, held, event);
                // Broken by hand. (The right-click harvest does this itself, once everything is replanted.)
                if (!chaining) HoeEvents.greenThumb(player, level, held, List.of(event.getPos()));
            }

        } else if (ToolProgression.isShears(held)) {
            // Shears: XP for natural leaves, vines and cobwebs. (Sheep and beehives: see ShearsEvents.)
            if (ShearsEvents.isNaturalCutting(level, event.getPos(), state)) {
                addPartialXp(player, held, ToolConfig.SHEARS_XP_PER_BLOCK.get());
            }

        } else if (OtherGear.isTool(held)) {
            // Gear from other mods, wood, gold ...: the block decides the XP.
            OtherGearEvents.onMined(player, held, event, naturalLog);
        }
    }

    /** The config allows parts of an XP: 0.5 = 1 XP half of the time. */
    private static void addPartialXp(ServerPlayer player, ItemStack tool, double xp) {
        int amount = (int) xp + (player.getRandom().nextDouble() < xp - (int) xp ? 1 : 0);
        if (amount > 0) ToolProgression.addXp(player, tool, amount);
    }

    /** Sneak + right-click with a maxed tool (and the right material in the offhand) upgrades it. */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!event.getEntity().isShiftKeyDown()) return;
        ItemStack stack = event.getItemStack();
        if (!ToolProgression.canUpgrade(stack)) return;

        if (event.getEntity() instanceof ServerPlayer player) {
            ToolProgression.tryUpgrade(player, stack);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** Just before a block breaks: stop broken tools, and warn about low durability. */
    @SubscribeEvent
    public static void onBreakBlock(BreakBlockEvent event) {
        if (event.isCanceled() || ExtraBlocks.isAsking()) return;
        ItemStack held = event.getPlayer().getMainHandItem();
        if (OtherGear.isTool(held)) { // its warnings come from OtherGear.limitDamage
            if (ToolProgression.isBroken(held)) event.setCanceled(true);
            return;
        }
        if (!ToolProgression.isPickaxe(held) && !ToolProgression.isAxe(held)
                && !ToolProgression.isShovel(held) && !ToolProgression.isHoe(held) && !ToolProgression.isSword(held)
                && !ToolProgression.isShears(held) && !ToolProgression.isTrident(held)) return;

        if (ToolProgression.isBroken(held)) {
            event.setCanceled(true);
            return;
        }
        // Crops and other blocks that break instantly don't wear a hoe, so no warning for those.
        if (ToolProgression.isHoe(held) && event.getState().getDestroySpeed(event.getLevel(), event.getPos()) == 0) return;
        if (event.getPlayer() instanceof ServerPlayer player && !player.isCreative()) {
            // Timber Saver: this log costs nothing, so there is nothing to warn about.
            if (Forestry.rollTimberSaver(player, event.getPos(), event.getState(), held)) return;
            // Stone Saver: whether this block costs anything is only known when it drops. The warning waits for that.
            if (ToolProgression.isPickaxe(held) && MiningPerks.paysLater(player.level(), event.getPos(), event.getState(), held)) return;
            ToolProgression.checkDurabilityWarnings(player, held);
        }
    }

    /** A broken shovel can't make paths, a broken axe can't strip logs, a broken hoe can't till and broken shears can't trim plants (that would use up its last durability). */
    @SubscribeEvent
    public static void onUseOnBlock(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        ItemStack stack = event.getItemStack();
        if (!ToolProgression.isShovel(stack) && !ToolProgression.isAxe(stack) && !ToolProgression.isHoe(stack)
                && !ToolProgression.isShears(stack) && !OtherGear.isTool(stack)) return;
        if (!ToolProgression.isBroken(stack)) return;
        // PASS = do nothing with this tool, but the offhand and sneak + right-click upgrading still work.
        event.cancelWithResult(InteractionResult.PASS);
        if (ToolProgression.isHoe(stack) && event.getPlayer() instanceof ServerPlayer player) {
            player.sendSystemMessage(Component.literal("Your tool is broken. Repair it first.")
                    .withStyle(ChatFormatting.RED), true);
        }
    }

    /** A broken tool can't hit mobs either (that would use up its last durability). */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        ItemStack held = event.getEntity().getMainHandItem();
        if (ToolProgression.isBrokenTool(held)) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer player) {
                player.sendSystemMessage(Component.literal("Your tool is broken. Repair it first.")
                        .withStyle(ChatFormatting.RED), true);
            }
        }
    }

    /** Broken tools can't mine at all; tools with speed perks mine faster; Lumberjack is slower on big trees; Deep Miner helps underwater and in the air. */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemStack held = event.getEntity().getMainHandItem();
        if (ToolProgression.isBrokenTool(held)) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer player) {
                player.sendSystemMessage(Component.literal("Your tool is broken. Repair it first.")
                        .withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        float multiplier = ToolProgression.speedMultiplier(held);

        // Lumberjack: chopping a natural tree is slower the more logs it has.
        if (ToolProgression.lumberjackActive(held) && event.getPosition().isPresent()) {
            multiplier /= Lumberjack.slowdown(event.getEntity(), event.getEntity().level(),
                    event.getPosition().get(), event.getState());
        }

        multiplier *= MiningPerks.deepMinerSpeed(event.getEntity(), held);

        if (multiplier != 1.0f) {
            event.setNewSpeed(event.getNewSpeed() * multiplier);
        }
    }

    /**
     * Pickaxes and shovels never break a block instantly, whatever the level or Efficiency. Exceptions:
     * - Shovel: any block, while you have Haste.
     * - Pickaxe: only normal stone, at the highest level (netherite 50), while you have Haste.
     * After that limit, Column Clearer adds the time of every block that comes down, and 3x3 Mining (any tool with the card)
     * some time for each extra block.
     * Lowest priority: runs after all speed bonuses.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDigSpeedLimit(PlayerEvent.BreakSpeed event) {
        ItemStack held = event.getEntity().getMainHandItem();
        boolean pickaxe = ToolProgression.isPickaxe(held);
        if (event.isCanceled()) return;
        Level level = event.getEntity().level();
        BlockState state = event.getState();
        BlockPos pos = event.getPosition().orElse(event.getEntity().blockPosition());
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness <= 0) return; // flowers, torches and so on break instantly with anything

        float areaSlowdown = AreaMiner.slowdown(event.getEntity(), held, pos, state);
        if (!pickaxe && !ToolProgression.isShovel(held)) { // no speed limit for other tools
            if (areaSlowdown != 1.0f) event.setNewSpeed(event.getNewSpeed() / areaSlowdown);
            return;
        }

        boolean haste = event.getEntity().hasEffect(MobEffects.HASTE); // beacon or potion
        boolean mayBeInstant = pickaxe
                ? haste && state.is(Blocks.STONE) && ToolProgression.isAtHighestLevel(held)
                : haste;

        float speed = event.getNewSpeed();
        if (!mayBeInstant) {
            // Minecraft: share of the block dug per tick = speed / hardness / 30. (The tiny extra avoids losing a tick to rounding.)
            int minTicks = pickaxe ? ToolConfig.PICKAXE_MIN_DIG_TICKS.get() : ToolConfig.SHOVEL_MIN_DIG_TICKS.get();
            speed = Math.min(speed, hardness * 30f / minTicks * 1.0001f);
        }
        if (ToolProgression.columnClearerActive(held) && !VeinMiner.takesOver(event.getEntity(), held, state)) speed /= ColumnClearer.slowdown(level, pos, state);
        event.setNewSpeed(speed / areaSlowdown);
    }
}
