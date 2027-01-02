package com.dhtdesign.toolleveling.tools.axe;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.torch.TorchPlacer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;

/**
 * Axe perk: sneak + right-click a log to strip all connected logs of the same block, 8 at level 10 up to 128 at level 50.
 * Without sneaking, the axe strips one log, as always.
 *
 * Minecraft's own axe code strips every log, so each one keeps its direction, and logs from other mods work if a normal
 * axe can strip them. Placed logs count too, and it gives no tool XP.
 * The outline around those logs is drawn by client/axe/BarkStripperOutline, with the same logsToStrip search.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class BarkStripper {

    // All the numbers (levels, amounts, durability) are in config/ToolConfig.java, section "barkStripper".

    /** True while the server strips the logs one by one, so those don't start another round. Only used on the server. */
    private static boolean stripping = false;

    // ---------------- Which logs? ----------------

    /** True if a right-click with this axe on this side of the block takes the bark off. False for stripped logs, copper and so on. */
    private static boolean isStrippable(Level level, BlockPos pos, Direction face, ItemStack axe) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return false;
        Holder<BlockTransformer> transformer = axe.get(DataComponents.BLOCK_TRANSFORMER);
        if (transformer == null) return false;
        // The list of everything this axe can change, from Minecraft and other mods. The first match is the one that happens.
        for (BlockTransformer.BlockTransformData change : DataMapHooks.getAllTransformers(transformer)) {
            if (change.disallowedFaces().contains(face)) continue;
            if (change.blockStateProvider().value().getOptionalState(level, RandomSource.create(0L), pos) == null) continue;
            // Axes also scrape copper: only count logs, and blocks that make the bark stripping sound (like bamboo blocks).
            return state.is(BlockTags.LOGS) || change.sound().value().equals(SoundEvents.AXE_STRIP.value());
        }
        return false;
    }

    /**
     * The logs that sneak + right-click on `origin` strips, closest first and including `origin`. Empty = Bark Stripper doesn't
     * work here. Never more than the axe has durability for, so it can't break halfway.
     * The outline and the stripping both use this, so they always pick the same logs.
     */
    public static List<BlockPos> logsToStrip(Player player, ItemStack axe, Level level, BlockPos origin, Direction face) {
        List<BlockPos> found = new ArrayList<>();
        if (!canUse(player, axe) || isUpgrading(player, axe)) return found;
        int max = maxLogs(player, axe);
        if (max < 1 || !isStrippable(level, origin, face, axe)) return found;

        Block log = level.getBlockState(origin).getBlock();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        BlockPos start = origin.immutable();
        visited.add(start);
        queue.add(start);
        found.add(start);

        while (!queue.isEmpty() && found.size() < max) {
            BlockPos current = queue.poll();
            for (Direction direction : Direction.values()) {
                if (found.size() >= max) break;
                BlockPos pos = current.relative(direction);
                if (!visited.add(pos)) continue;
                if (!level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
                if (!level.getBlockState(pos).is(log) || !isStrippable(level, pos, face, axe)) continue;
                found.add(pos);
                queue.add(pos);
            }
        }
        return found;
    }

    /** Sneaking with a working axe that has Bark Stripper switched on. (Not in Adventure mode: there you can't change blocks.) */
    private static boolean canUse(Player player, ItemStack axe) {
        return player.isShiftKeyDown() && player.getAbilities().mayBuild
                && ToolProgression.barkStripperActive(axe) && !ToolProgression.isBroken(axe);
    }

    /** Sneak + right-click also upgrades a maxed axe. With the upgrade material in the offhand, that click is only for upgrading. */
    private static boolean isUpgrading(Player player, ItemStack axe) {
        return TorchPlacer.isUpgrading(player, axe, player.getOffhandItem());
    }

    /** The limit of the axe's level, or less when it hasn't enough durability left before its broken point. */
    private static int maxLogs(Player player, ItemStack axe) {
        int max = ToolProgression.barkStripperSize(axe);
        int cost = ToolConfig.BARK_STRIPPER_DURABILITY.get();
        if (cost <= 0 || player.hasInfiniteMaterials() || !axe.isDamageableItem()) return max;
        return Math.min(max, (ToolProgression.usesLeft(axe) - ToolProgression.brokenAt()) / cost);
    }

    // ---------------- Stripping ----------------

    /** Runs on your own game too, so the log you click changes right away. Low priority: the broken-tool check and other mods go first. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onUseOnBlock(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        Player player = event.getPlayer();
        ItemStack axe = event.getItemStack();
        Level level = event.getLevel();
        if (player == null || (!level.isClientSide() && stripping) || !canUse(player, axe)) return;

        Direction face = event.getUseOnContext().getClickedFace();
        if (isUpgrading(player, axe)) {
            // PASS = strip nothing, and go on to the upgrade (see ToolEvents.onRightClickItem).
            if (isStrippable(level, event.getPos(), face, axe)) event.cancelWithResult(InteractionResult.PASS);
            return;
        }
        List<BlockPos> logs = logsToStrip(player, axe, level, event.getPos(), face);
        if (logs.isEmpty()) return; // not a log: the axe does what it always does

        if (player instanceof ServerPlayer serverPlayer) {
            event.cancelWithResult(stripAll(serverPlayer, axe, logs, face) > 0 ? InteractionResult.SUCCESS : InteractionResult.FAIL);
        } else {
            // Your own game only does the log you clicked, with one sound. The server sends the others.
            event.cancelWithResult(axe.getItem().useOn(event.getUseOnContext()));
        }
    }

    /** Strips the logs and charges the durability. Returns how many were really stripped (logs in someone's claim are skipped). */
    private static int stripAll(ServerPlayer player, ItemStack axe, List<BlockPos> logs, Direction face) {
        int damageBefore = axe.getDamageValue();
        int stripped = 0;
        stripping = true;
        try {
            for (BlockPos pos : logs) {
                if (player.getMainHandItem() != axe) break;
                if (stripOne(player, axe, pos, face, pos.equals(logs.getFirst()))) stripped++;
                if (axe.isDamageableItem()) axe.setDamageValue(damageBefore); // Minecraft charged this log already: undo that, we charge all of them below
            }
        } finally {
            stripping = false;
        }

        int cost = stripped * ToolConfig.BARK_STRIPPER_DURABILITY.get();
        if (cost > 0 && !player.hasInfiniteMaterials() && axe.isDamageableItem()) {
            int usesBefore = ToolProgression.usesLeft(axe);
            axe.hurtAndBreak(cost, player, EquipmentSlot.MAINHAND); // Unbreaking can make this less, never more
            ToolProgression.warnDurability(player, axe, usesBefore, ToolProgression.usesLeft(axe));
        }
        return stripped;
    }

    /** Does a full right-click on one log, so protection and claim mods can refuse each log separately. */
    private static boolean stripOne(ServerPlayer player, ItemStack axe, BlockPos pos, Direction face, boolean clicked) {
        Level level = player.level();
        if (!level.mayInteract(player, pos)) return false; // spawn protection
        Vec3 middleOfFace = Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        BlockHitResult hit = new BlockHitResult(middleOfFace, face, pos, false);
        if (!clicked) { // Minecraft already asked for the log you clicked
            PlayerInteractEvent.RightClickBlock ask = CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, pos, hit);
            if (ask.isCanceled() || ask.getUseItem().isFalse()) return false;
        }
        // Also tells other mods that the block changes. They can still undo it: then this is not a success.
        return axe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction();
    }

    // ---------------- Tool Settings ----------------

    /** Called from the Tool Settings screen: turns Bark Stripper on/off on the held axe. */
    public static void toggle(ServerPlayer player) {
        ItemStack axe = player.getMainHandItem();
        if (!ToolProgression.hasBarkStripper(axe)) return;
        boolean nowOn = !ToolProgression.barkStripperActive(axe);
        axe.set(ModComponents.BARK_STRIPPER.get(), nowOn);
        player.sendSystemMessage(Component.literal("Bark Stripper: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }
}
