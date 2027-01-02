package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolEvents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Pickaxe and shovel perk: while holding the Vein Miner key, mining one block also mines others. What it mines (see Mode):
 * - an ore: the connected ores of the same kind, from level 5. This goes before the chosen shape (veinMinerOrePriority);
 * - another block, from level 50: connected blocks of the same kind in front of you (Shapeless), or a tunnel (see VeinShape).
 * Shovels get it at level 50 (shovelVeinMinerLevel), with everything at once. Column Clearer does nothing while Vein Miner works.
 * VeinPlan decides which blocks. The outline (client/pick/VeinOutline) uses the same plan.
 *
 * The extra blocks aren't broken all at once, but a few every tick (veinMinerBlocksPerTick; sand and
 * other falling blocks at once, or they would fall away first). Each one is broken as if the player
 * mined it: own drops, XP and durability. It also costs hunger. A player has one of these operations at a time. It stops when the
 * player changes tools, gets too hungry, dies or goes to another dimension, and before the tool becomes broken.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class VeinMiner {

    /** What Vein Miner does with the block you mine. NONE = nothing, so normal or 3x3 mining. */
    public enum Mode { NONE, ORE, SHAPELESS, TUNNEL }

    // ---------------- The key ----------------

    /** Players who are currently holding the Vein Miner key (sent by the client, see VeinKeyPayload). */
    private static final Set<UUID> KEY_HELD = new HashSet<>();

    public static void setKeyHeld(ServerPlayer player, boolean held) {
        if (held) KEY_HELD.add(player.getUUID());
        else KEY_HELD.remove(player.getUUID());
    }

    /** Only in the player's own game: is the key held right now? Kept apart from KEY_HELD, because singleplayer runs both sides. */
    private static boolean heldHere = false;

    /** Called by ClientEvents when you press or release the key. */
    public static void setHeldHere(boolean held) {
        heldHere = held;
    }

    public static boolean isKeyHeld(Player player) {
        return player.level().isClientSide() ? heldHere : KEY_HELD.contains(player.getUUID());
    }

    // ---------------- When does it work? ----------------

    /** Vein mining needs the key held, and (outside creative) more than 3 hunger shanks, like sprinting. */
    public static boolean canVeinMine(Player player) {
        return isKeyHeld(player) && hasEnoughFood(player);
    }

    public static boolean hasEnoughFood(Player player) {
        return player.isCreative() || player.getFoodData().hasEnoughFood();
    }

    public static boolean isOre(BlockState state) {
        return state.is(Tags.BlockItems.ORES.block());
    }

    /** What this pickaxe or shovel would do with this block while the key is held. */
    public static Mode mode(ItemStack tool, BlockState state) {
        if (!ToolProgression.veinMinerOn(tool) || ToolProgression.isBroken(tool) || !fits(tool, state)) return Mode.NONE;
        VeinShape shape = VeinShape.of(tool);
        if (isOre(state) && (!shape.isTunnel() || ToolConfig.VEIN_MINER_ORE_PRIORITY.get())) return Mode.ORE;
        if (shape.isTunnel()) return Mode.TUNNEL;
        return ToolProgression.veinMinesAllBlocks(tool) ? Mode.SHAPELESS : Mode.NONE;
    }

    /** Does Vein Miner handle this block now? Then 3x3 and 5x5 Mining and Column Clearer do nothing. */
    public static boolean takesOver(Player player, ItemStack held, BlockState state) {
        return canVeinMine(player) && mode(held, state) != Mode.NONE;
    }

    // ---------------- Which blocks may be mined? ----------------

    /** The tool is made for it, it holds nothing (chests, spawners ...) and it isn't on a list of blocks to leave alone. */
    private static boolean fits(ItemStack tool, BlockState state) {
        return tool.isCorrectToolForDrops(state) && !AreaMiner.isKept(state) && !isBlacklisted(state.getBlock());
    }

    /** May the player mine this extra block? Spawn protection counts too. Mods that protect land say no when the block is broken. */
    static boolean canMine(Player player, ItemStack tool, Level level, BlockPos pos, BlockState state) {
        return !state.isAir() && state.getDestroySpeed(level, pos) >= 0 // below 0 = unbreakable (bedrock)
                && fits(tool, state) && level.mayInteract(player, pos);
    }

    /** The blacklist from the config, and the same list as a set. A changed config gives a new list, and then the set is made again. */
    private record Blacklist(List<? extends String> source, Set<String> entries) {}
    private static volatile Blacklist blacklist = new Blacklist(List.of(), Set.of());

    private static boolean isBlacklisted(Block block) {
        List<? extends String> source = ToolConfig.VEIN_MINER_BLACKLIST.get();
        Blacklist current = blacklist;
        if (current.source() != source) {
            Set<String> entries = new HashSet<>();
            for (String entry : source) entries.add(entry.trim());
            current = new Blacklist(source, entries);
            blacklist = current;
        }
        if (current.entries().isEmpty()) return false;
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        return current.entries().contains(id.getNamespace()) || current.entries().contains(id.toString());
    }

    // ---------------- How many blocks? ----------------

    /** The most blocks this tool and player can mine now, with the one that is hit: level, durability and food. */
    static int limit(Player player, ItemStack tool) {
        int most = ToolProgression.veinSize(tool);
        if (player.isCreative()) return most;
        if (tool.isDamageableItem()) {
            // Counted without Unbreaking, because that is luck.
            most = Math.min(most, ToolProgression.usesLeft(tool) - ToolProgression.brokenAt() - 1);
        }
        return Math.max(1, Math.min(most, 1 + extraBlocksForFood(player, most - 1)));
    }

    /**
     * How many extra blocks the player can mine before getting too hungry. Plays the mining in advance, with Minecraft's own rules
     * (FoodData): blocks add exhaustion (never more than 40), and every tick 4 of it becomes 1 point of saturation, or else hunger.
     */
    private static int extraBlocksForFood(Player player, int most) {
        int food = player.getFoodData().getFoodLevel();
        float saturation = player.getFoodData().getSaturationLevel();
        float cost = ToolConfig.VEIN_EXHAUSTION_PER_BLOCK.get().floatValue();
        boolean peaceful = player.level().getDifficulty() == Difficulty.PEACEFUL;
        return extraBlocksForFood(food, saturation, cost, ToolConfig.VEIN_MINER_BLOCKS_PER_TICK.get(), peaceful, most);
    }

    static int extraBlocksForFood(int food, float saturation, float cost, int perTick, boolean peaceful, int most) {
        float exhaustion = 0;
        int blocks = 0;
        while (blocks < most) {
            if (food <= 6) return blocks; // FoodData.hasEnoughFood
            int now = Math.min(perTick, most - blocks);
            blocks += now;
            exhaustion = Math.min(exhaustion + now * cost, 40);
            if (exhaustion > 4) {
                exhaustion -= 4;
                if (saturation > 0) saturation = Math.max(saturation - 1, 0);
                else if (!peaceful) food--;
            }
        }
        return blocks;
    }

    // ---------------- Mining ----------------

    /** Made just before the first block breaks, because its side can't be found any more after that. Used when it drops. */
    private static final Map<UUID, VeinPlan> PLANNED = new HashMap<>();

    /** The blocks that are being mined now. One per player. */
    private static final Map<UUID, Operation> RUNNING = new HashMap<>();

    // Lowest priority, so we only run if no other mod (or our broken-tool check) cancelled the break.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreakBlock(BreakBlockEvent event) {
        if (event.isCanceled() || ToolEvents.isChaining() || !(event.getPlayer() instanceof ServerPlayer player)) return;
        PLANNED.remove(player.getUUID());
        if (RUNNING.containsKey(player.getUUID()) || !takesOver(player, player.getMainHandItem(), event.getState())) return;
        Direction face = AreaMiner.hitFace(player);
        if (face == null) return;
        PLANNED.put(player.getUUID(), VeinPlan.make(player, player.level(), event.getPos(), event.getState(), face));
    }

    /** Called by ToolEvents when the block that the player mined drops: start with the other blocks. */
    public static void start(ServerPlayer player, ServerLevel level, BlockPos origin) {
        VeinPlan plan = PLANNED.remove(player.getUUID());
        if (plan == null || !plan.origin().equals(origin) || plan.blocks().size() < 2) return;
        RUNNING.put(player.getUUID(), new Operation(player, level, player.getMainHandItem(), plan));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (RUNNING.isEmpty()) return;
        // A copy: breaking blocks runs code of other mods, which could make a player leave.
        for (Operation operation : List.copyOf(RUNNING.values())) {
            if (operation.mineSome()) RUNNING.remove(operation.player.getUUID(), operation);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        KEY_HELD.remove(id);
        PLANNED.remove(id);
        RUNNING.remove(id);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        KEY_HELD.clear();
        PLANNED.clear();
        RUNNING.clear();
    }

    /** One player's extra blocks, a few per tick. */
    private static class Operation {
        private final ServerPlayer player;
        private final ServerLevel level;
        private final ItemStack tool;
        private final VeinPlan plan;
        private final int blocksPerTick;
        /** The blocks that were mined. Only blocks next to these can be mined. */
        private final Set<BlockPos> mined = new HashSet<>();
        private int next = 1; // 0 is the block the player mined

        private Operation(ServerPlayer player, ServerLevel level, ItemStack tool, VeinPlan plan) {
            this.player = player;
            this.level = level;
            this.tool = tool;
            this.plan = plan;
            // Sand and gravel start to fall 2 ticks after the block under them is gone. All at once is quicker than that.
            boolean falling = plan.blocks().stream().anyMatch(pos -> level.getBlockState(pos).getBlock() instanceof FallingBlock);
            this.blocksPerTick = falling ? plan.blocks().size() : ToolConfig.VEIN_MINER_BLOCKS_PER_TICK.get();
            mined.add(plan.origin());
        }

        /** Mines the blocks of this tick. True = done, or cancelled. */
        private boolean mineSome() {
            int[] left = {blocksPerTick};
            boolean[] stop = {false};
            ToolEvents.runChained(() -> {
                while (next < plan.blocks().size() && left[0] > 0 && !stop[0]) {
                    if (mustStop()) stop[0] = true;
                    else if (mineOne(plan.blocks().get(next++))) left[0]--;
                }
            });
            return stop[0] || next >= plan.blocks().size();
        }

        private boolean mustStop() {
            return player.isRemoved() || !player.isAlive() || player.level() != level
                    || player.getMainHandItem() != tool || !hasEnoughFood(player)
                    || (!player.isCreative() && tool.isDamageableItem()
                    && ToolProgression.usesLeft(tool) <= ToolProgression.brokenAt() + 1);
        }

        /**
         * Looks at the block again, since things may have changed after the plan was made. A block that another mod protects is not
         * broken, so nothing behind it can be reached through it. True = a block was mined.
         */
        private boolean mineOne(BlockPos pos) {
            if (!level.isLoaded(pos) || !plan.touches(mined, pos)) return false;
            BlockState state = level.getBlockState(pos);
            if (!plan.mines(player, tool, level, pos, state)) return false;
            // Breaks the block as if the player mined it: drops (with Fortune), durability, XP and all events.
            if (!player.gameMode.destroyBlock(pos)) return false;
            mined.add(pos);
            player.causeFoodExhaustion(ToolConfig.VEIN_EXHAUSTION_PER_BLOCK.get().floatValue());
            return true;
        }
    }
}
