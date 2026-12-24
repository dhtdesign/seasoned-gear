package com.dhtdesign.toolleveling.client.tome;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.tome.MasteryTomeRecipe;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Mastery Tome texts: how to use the tomes, what the enchanting table's button really costs, and what a tome
 * will do to the item in the smithing table.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class MasteryTomeClient {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!ToolConfig.isLoaded()) return; // no world loaded yet: config not available
        ItemStack stack = event.getItemStack();
        List<Component> lines = event.getToolTip();
        boolean blank = stack.is(ModItems.BLANK_MASTERY_TOME.get());

        if (blank || stack.is(ModItems.MASTERY_TOME.get())) {
            if (!ToolConfig.MASTERY_TOME_ENABLED.get()) {
                lines.add(text("turned_off").withStyle(ChatFormatting.DARK_GRAY));
            } else if (blank) {
                lines.add(text("blank_1").withStyle(ChatFormatting.GRAY));
                lines.add(text("blank_2", ToolConfig.MASTERY_TOME_XP_LEVELS.get()).withStyle(ChatFormatting.GRAY));
                if (ToolConfig.MASTERY_TOME_BOOKSHELVES.get() > 0) {
                    lines.add(text("blank_3", ToolConfig.MASTERY_TOME_BOOKSHELVES.get()).withStyle(ChatFormatting.GRAY));
                }
            } else {
                lines.add(text("full_1", ToolConfig.MASTERY_TOME_LEVELS.get()).withStyle(ChatFormatting.AQUA));
                if (ToolConfig.MASTERY_TOME_HIGH_LEVELS.get() < ToolConfig.MASTERY_TOME_LEVELS.get()) {
                    lines.add(text("full_high", ToolConfig.MASTERY_TOME_HIGH_LEVELS.get(), ToolConfig.MASTERY_TOME_HIGH_FROM.get()).withStyle(ChatFormatting.AQUA));
                }
                lines.add(text("full_2").withStyle(ChatFormatting.GRAY));
            }
            return;
        }
        if (event.getEntity() != null && event.getEntity().containerMenu instanceof SmithingMenu menu) smithingTable(menu, stack, lines);
    }

    /**
     * A smithing table with a tome in it. On the result: "level 12 to 17", and a warning if the level cap eats some.
     * On the item itself: why there is no result, if it is already at its cap.
     */
    private static void smithingTable(SmithingMenu menu, ItemStack stack, List<Component> lines) {
        if (!ToolConfig.MASTERY_TOME_ENABLED.get()) return;
        if (!menu.getSlot(SmithingMenu.ADDITIONAL_SLOT).getItem().is(ModItems.MASTERY_TOME.get())) return;
        ItemStack gear = menu.getSlot(SmithingMenu.BASE_SLOT).getItem();
        if (stack == gear && ToolProgression.isLevelingTool(gear)
                && ToolProgression.getLevel(gear) >= ToolProgression.tierMaxLevel(gear.getItem())) {
            lines.add(text("at_cap").withStyle(ChatFormatting.RED));
            return;
        }
        if (stack != menu.getSlot(SmithingMenu.RESULT_SLOT).getItem() || !gear.is(stack.getItem())) return;

        int before = ToolProgression.getLevel(gear);
        int after = ToolProgression.getLevel(stack);
        int full = MasteryTomeRecipe.levelsAt(before);
        lines.add(text("result", before, after).withStyle(ChatFormatting.AQUA));
        if (after - before < full) {
            lines.add(text("result_capped", after - before, full, after).withStyle(ChatFormatting.RED));
        }
    }

    /**
     * The enchanting table's own tooltip for its bottom button always says "3 Enchantment Levels", and names an enchantment.
     * For a blank tome we replace those two lines with the truth.
     */
    @SubscribeEvent
    public static void onTableTooltip(RenderTooltipEvent.GatherComponents event) {
        var player = Minecraft.getInstance().player;
        if (player == null || !ToolConfig.isLoaded() || !(player.containerMenu instanceof EnchantmentMenu menu)) return;
        if (!menu.getSlot(0).getItem().is(ModItems.BLANK_MASTERY_TOME.get())) return;

        List<Either<FormattedText, TooltipComponent>> lines = event.getTooltipElements();
        for (int i = 0; i < lines.size(); i++) {
            FormattedText line = lines.get(i).left().orElse(null);
            if (!(line instanceof Component component) || !(component.getContents() instanceof TranslatableContents contents)) continue;
            switch (contents.getKey()) {
                case "container.enchant.clue" -> lines.set(i, Either.left(
                        text("table", ToolConfig.MASTERY_TOME_LEVELS.get()).withStyle(ChatFormatting.WHITE)));
                case "container.enchant.level.many" -> lines.set(i, Either.left(
                        Component.translatable("container.enchant.level.many", menu.costs[2]).withStyle(component.getStyle())));
                default -> { }
            }
        }
    }

    private static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.mastery_tome." + key, values);
    }
}
