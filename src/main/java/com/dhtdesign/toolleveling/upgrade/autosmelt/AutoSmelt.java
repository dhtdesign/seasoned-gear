package com.dhtdesign.toolleveling.upgrade.autosmelt;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import com.dhtdesign.toolleveling.tools.pick.PlacedOres;
import com.dhtdesign.toolleveling.tools.shovel.PlacedSoil;

/**
 * Auto Smelt card (any pickaxe or shovel). While it's on, blocks you break with the tool drop their smelted version:
 * raw iron becomes iron ingots, sand becomes glass, and so on. Every item with a furnace recipe works, also from other mods.
 * - Fortune is rolled first, then all the drops are smelted. So 3 raw iron becomes 3 iron ingots.
 * - Extra blocks from Vein Miner, 3x3 Mining and Column Clearer are smelted too.
 * - Silk Touch wins: while it's the active enchantment nothing is smelted, you get the block itself.
 * - Stone that comes out as stone again (stone, deepslate) costs a little extra durability (1 per 5 blocks): otherwise the card would be a free Silk Touch.
 *   Sand that becomes glass costs the same.
 * - You get the experience a furnace would have given (autoSmeltGivesXp in the config), for natural ores and shovel blocks.
 * Not craftable: it's found in bastion chests (see AutoSmeltLoot). Switch it on/off in Tool Settings.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public class AutoSmelt {

    /** Finds furnace recipes, and remembers the last one so mining the same block again is fast. */
    private static final RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> RECIPES =
            RecipeManager.createCheck(RecipeType.SMELTING);

    /** How many stone and sand blocks each player smelted since they last paid for it. Not saved: it starts at 0 again with the game. */
    private static final Map<UUID, Integer> UNPAID_BLOCKS = new HashMap<>();

    /** The last block that cost 1 extra durability: for 3x3 Mining, which charges its extra blocks itself. */
    private static BlockPos chargedBlock;

    /** Which items the card fits on: every pickaxe and shovel, also from other mods. */
    public static boolean fits(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS);
    }

    public static boolean hasUpgrade(ItemStack stack) {
        return stack.has(ModComponents.AUTO_SMELT.get());
    }

    public static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModComponents.AUTO_SMELT.get(), false) && ToolConfig.AUTO_SMELT_ENABLED.get();
    }

    // Low priority: after our own tool XP is counted from the drops (normal), but before Magnet pulls them (lowest).
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockDrops(BlockDropsEvent event) {
        chargedBlock = null;
        if (event.isCanceled() || !(event.getBreaker() instanceof ServerPlayer player)) return;
        ItemStack tool = event.getTool();
        if (!isOn(tool)) return;
        // Only blocks this tool is made for: a log broken with a pickaxe stays a log.
        if (!tool.isCorrectToolForDrops(event.getState())) return;
        ServerLevel level = event.getLevel();
        if (hasSilkTouch(level, tool)) return;

        float furnaceXp = 0;
        boolean costsExtra = false;
        List<ItemEntity> extraStacks = new ArrayList<>();
        for (ItemEntity drop : event.getDrops()) {
            ItemStack raw = drop.getItem();
            if (raw.isEmpty()) continue;
            SingleRecipeInput input = new SingleRecipeInput(raw);
            RecipeHolder<SmeltingRecipe> recipe = RECIPES.getRecipeFor(input, level).orElse(null);
            if (recipe == null) continue; // can't be smelted: drops as normal
            ItemStack smelted = recipe.value().assemble(input);
            if (smelted.isEmpty()) continue;

            // Stone drops cobblestone, which smelts back into stone: the same as with Silk Touch. And sand becomes glass.
            if (smelted.is(event.getState().getBlock().asItem()) || event.getState().is(BlockTags.SAND)) costsExtra = true;
            furnaceXp += recipe.value().experience() * raw.getCount();
            // Smelt the whole stack at once. If that is more than one stack, the rest drops beside it.
            int total = smelted.getCount() * raw.getCount();
            int max = smelted.getMaxStackSize();
            drop.setItem(smelted.copyWithCount(Math.min(total, max)));
            for (int left = total - max; left > 0; left -= max) {
                ItemEntity extra = new ItemEntity(level, drop.getX(), drop.getY(), drop.getZ(),
                        smelted.copyWithCount(Math.min(left, max)));
                extra.setDefaultPickUpDelay();
                extraStacks.add(extra);
            }
        }
        event.getDrops().addAll(extraStacks);
        if (costsExtra) payForSmelting(player, event.getPos());

        if (furnaceXp > 0 && ToolConfig.AUTO_SMELT_GIVES_XP.get() && givesFurnaceXp(level, event.getPos(), event.getState())) {
            // Like a furnace: 0.7 XP = 1 XP in 70% of the cases.
            int xp = (int) furnaceXp;
            if (level.getRandom().nextFloat() < furnaceXp - xp) xp++;
            event.setDroppedExperience(event.getDroppedExperience() + xp);
        }
    }

    /** Counts the stone and sand, and takes 1 extra durability from the held tool for every 5 blocks. Never past its broken point. */
    private static void payForSmelting(ServerPlayer player, BlockPos pos) {
        ItemStack held = player.getMainHandItem();
        if (player.isCreative() || !isOn(held) || !held.isDamageableItem()) return;
        int blocksPerDurability = ToolConfig.AUTO_SMELT_BLOCKS_PER_DURABILITY.get();
        if (blocksPerDurability <= 0) return; // free
        int unpaid = UNPAID_BLOCKS.merge(player.getUUID(), 1, Integer::sum);
        if (unpaid < blocksPerDurability) return;
        UNPAID_BLOCKS.remove(player.getUUID());

        boolean leveling = ToolProgression.isLevelingTool(held);
        int before = ToolProgression.usesLeft(held);
        int lowest = leveling ? ToolProgression.brokenAt(held) : 1;
        if (before <= lowest) return;
        held.setDamageValue(held.getDamageValue() + 1);
        chargedBlock = pos.immutable();
        if (leveling) ToolProgression.warnDurability(player, held, before, before - 1);
    }

    /** The extra durability that was just paid for smelting the block mined here. */
    public static int extraCostAt(BlockPos pos) {
        return pos.equals(chargedBlock) ? 1 : 0;
    }

    /**
     * Only natural ores, sand, clay and so on. Not stone or blocks a player placed: Auto Smelt turns cobblestone into stone
     * that you can place and mine again, so that would be free experience forever.
     */
    private static boolean givesFurnaceXp(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(Tags.BlockItems.ORES.block())) return !PlacedOres.isPlaced(level, pos);
        return state.is(BlockTags.MINEABLE_WITH_SHOVEL) && !PlacedSoil.isPlaced(level, pos);
    }

    /** Is Silk Touch the active enchantment? */
    public static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
        return tool.getEnchantmentLevel(
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH)) > 0;
    }

    /** Called from the Tool Settings screen (see ToolSettingPayload). */
    public static void toggle(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!hasUpgrade(stack)) return;
        if (!ToolConfig.AUTO_SMELT_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Auto Smelt is turned off on this server.")
                    .withStyle(ChatFormatting.GRAY), true);
            return;
        }
        boolean nowOn = !stack.getOrDefault(ModComponents.AUTO_SMELT.get(), false);
        stack.set(ModComponents.AUTO_SMELT.get(), nowOn);
        player.sendSystemMessage(Component.literal("Auto Smelt: " + (nowOn ? "ON" : "OFF"))
                .withStyle(nowOn ? ChatFormatting.GREEN : ChatFormatting.RED), true);
    }

    /** Tooltip line on the card itself: it can't be crafted, so say where to look. */
    public static Component cardHint() {
        return Component.literal("Found in Bastion Remnant chests").withStyle(ChatFormatting.DARK_AQUA);
    }
}
