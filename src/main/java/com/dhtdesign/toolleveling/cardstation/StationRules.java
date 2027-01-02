package com.dhtdesign.toolleveling.cardstation;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.toolkit.TrashCanMenu;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Rules shared by station transactions, previews and the optional recipe viewers. */
public final class StationRules {
    private StationRules() {}

    private static final TagKey<Block> TABLES = TagKey.create(Registries.BLOCK,
            Identifier.fromNamespaceAndPath("toolleveling", "mastery_enchanting_tables"));

    public static boolean nearby(Level world, BlockPos center) {
        if (!ToolConfig.TOME_REQUIRE_TABLE.get()) return true;
        int range = ToolConfig.TOME_TABLE_RANGE.get();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (p.distSqr(center) > range * range || !world.isLoaded(p)) continue;
            var state = world.getBlockState(p);
            if (state.is(Blocks.ENCHANTING_TABLE) || state.is(TABLES)) return true;
        }
        return false;
    }

    public static int yieldAt(int level) {
        if (!ToolConfig.isLoaded()) return yieldFor(level, 5, ToolConfig.SALVAGE_LEVELS.getDefault(), ToolConfig.SALVAGE_FRAGMENTS.getDefault());
        if (!ToolConfig.SALVAGE_ENABLED.get()) return 0;
        return yieldFor(level, ToolConfig.SALVAGE_MIN.get(), ToolConfig.SALVAGE_LEVELS.get(), ToolConfig.SALVAGE_FRAGMENTS.get());
    }

    static int yieldFor(int level, int minimum, List<? extends Integer> tiers, List<? extends Integer> amounts) {
        if (level < minimum || tiers.size() != amounts.size()) return 0;
        int best = 0, count = 0;
        for (int i = 0; i < tiers.size(); i++) {
            int tier = tiers.get(i);
            if (tier <= level && tier > best) {
                best = tier;
                count = amounts.get(i);
            }
        }
        return count > 0 && count <= 64 ? count : 0;
    }

    public static int perCard() {
        return ToolConfig.isLoaded() ? ToolConfig.SALVAGE_PER_CARD.get() : ToolConfig.SALVAGE_PER_CARD.getDefault();
    }

    public record SalvageReward(int base, int cards, int bonus) {
        public int total() { return base + bonus; }
    }

    // Only eligible gear earns a bonus. The installed list excludes cards replaced by stronger versions.
    public static SalvageReward reward(ItemStack gear) {
        if (!rejection(gear).isEmpty()) return new SalvageReward(0, 0, 0);
        int cards = UpgradeCards.installed(gear).size();
        return new SalvageReward(yieldAt(ToolProgression.getLevel(gear)), cards, cards * perCard());
    }

    public static ItemStack fragments(int count) {
        return count <= 0 ? ItemStack.EMPTY : new ItemStack(ModItems.MASTERY_FRAGMENT.get(), count);
    }

    public static String rejection(ItemStack stack) {
        if (!ToolConfig.SALVAGE_ENABLED.get()) return "disabled";
        if (stack.isEmpty()) return "insert_gear";
        if (stack.getCount() != 1 || !ToolProgression.isLevelingTool(stack)
                || ToolConfig.SALVAGE_BLACKLIST.get().contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())) return "incompatible";
        if (!ToolConfig.SALVAGE_PLAYER_GEAR.get() && !stack.getOrDefault(ModComponents.LEVELED_LOOT.get(), false)) return "loot_only";
        var ammo = stack.get(DataComponents.CHARGED_PROJECTILES);
        if (ammo != null && !ammo.isEmpty()) return "empty_first";
        if (TrashCanMenu.hasItemsInside(stack)) return "empty_first";
        if (ToolProgression.getLevel(stack) < ToolConfig.SALVAGE_MIN.get()) return "too_low";
        if (yieldAt(ToolProgression.getLevel(stack)) == 0) return "no_yield";
        return "";
    }
}
