package com.dhtdesign.toolleveling.upgrade;

import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingSync;
import com.dhtdesign.toolleveling.upgrade.unraveling.UnravelingRecipe;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.tools.ToolProgress;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

/**
 * What you lose when you craft with leveled gear: levels, XP and upgrade cards that are on the items in the crafting grid,
 * but not on what comes out. It only tells, it never stops a recipe. Shown by client/CraftingWarning.
 */
public class CraftingLoss {

    /** "Level 30", "Magnet Card" ... Empty if nothing is lost. used = the items in the crafting grid. */
    public static List<Component> of(List<ItemStack> used, ItemStack result) {
        if (!ToolConfig.isLoaded() || result.isEmpty()) return List.of();
        List<ToolProgress> progress = new ArrayList<>();
        Map<Item, Integer> cards = new LinkedHashMap<>();
        List<ItemStack> kept = new ArrayList<>(List.of(result));
        boolean returnsShears = UnravelingSync.returnsShears(used, result);
        for (ItemStack stack : used) {
            if (stack.isEmpty()) continue;
            if (returnsShears && UnravelingRecipe.installed(stack)) continue;
            if (hasProgress(stack)) progress.add(progress(stack));
            UpgradeCards.installed(stack).forEach(card -> cards.merge(card.card().get(), 1, Integer::sum));
            // An item that stays in the grid, such as a hammer that only wears down.
            ItemStackTemplate stays = stack.getCraftingRemainder();
            if (stays != null) kept.add(stays.create());
        }
        if (progress.isEmpty() && cards.isEmpty()) return List.of();

        // Highest first, so an item that is kept is taken off the highest one that it covers.
        Comparator<ToolProgress> byLevel = Comparator.comparingInt(ToolProgress::level).thenComparingInt(ToolProgress::xp);
        progress.sort(byLevel.reversed());
        for (ItemStack stack : kept) {
            if (hasProgress(stack)) {
                ToolProgress now = progress(stack);
                progress.stream().filter(before -> byLevel.compare(now, before) >= 0).findFirst().ifPresent(progress::remove);
            }
            UpgradeCards.installed(stack).forEach(card -> cards.computeIfPresent(card.card().get(), (item, count) -> count > 1 ? count - 1 : null));
        }

        Map<Component, Integer> lost = new LinkedHashMap<>();
        for (ToolProgress before : progress) {
            lost.merge(before.level() > 0 ? text("level", before.level()) : text("xp", before.xp()), 1, Integer::sum);
        }
        cards.forEach((card, count) -> lost.merge(new ItemStack(card).getHoverName(), count, Integer::sum));
        return lost.entrySet().stream()
                .map(entry -> entry.getValue() > 1 ? text("several", entry.getValue(), entry.getKey()) : entry.getKey()).toList();
    }

    private static boolean hasProgress(ItemStack stack) {
        ToolProgress progress = progress(stack);
        return progress.level() > 0 || progress.xp() > 0;
    }

    /** The level the item shows, with its XP. Nothing for items that don't level. */
    private static ToolProgress progress(ItemStack stack) {
        if (!ToolProgression.isLevelingTool(stack)) return ToolProgress.EMPTY;
        return ToolProgress.EMPTY.withXpAndLevel(ToolProgression.getProgress(stack).xp(), ToolProgression.getLevel(stack));
    }

    public static Component text(String key, Object... values) {
        return Component.translatable("toolleveling.crafting_loss." + key, values);
    }
}
