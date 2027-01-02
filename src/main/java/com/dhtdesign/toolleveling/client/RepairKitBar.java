package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/** The green bar in the tooltip of a repair kit, under the "Stored Durability" line. As wide as the tooltip. */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class RepairKitBar {

    /** How full the kit is: 0 = empty, 1 = full (also when it is over its capacity). */
    public record Bar(float filled) implements TooltipComponent {
    }

    @SubscribeEvent
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof RepairKitItem)) return;
        List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        int line = elements.indexOf(Either.left(RepairKitItem.storedLine(stack)));
        if (line < 0) return; // another mod removed the line
        float filled = Math.min(1f, RepairKitItem.getStored(stack) / (float) RepairKitItem.capacity(stack));
        elements.add(line + 1, Either.right(new Bar(filled)));
    }

    @SubscribeEvent
    public static void registerFactory(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(Bar.class, Renderer::new);
    }

    public record Renderer(Bar bar) implements ClientTooltipComponent {
        private static final int MIN_WIDTH = 100;
        private static final int BAR_HEIGHT = 2;
        /** Space under the bar, before the next line. */
        private static final int SPACE = 3;
        private static final int FILLED_COLOR = 0xFF55FF55;
        private static final int EMPTY_COLOR = 0xFF3A3A3A;

        @Override
        public int getHeight(Font font) {
            return BAR_HEIGHT + SPACE;
        }

        @Override
        public int getWidth(Font font) {
            return MIN_WIDTH;
        }

        /** width = the width of the whole tooltip. */
        @Override
        public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
            graphics.fill(x, y, x + width, y + BAR_HEIGHT, EMPTY_COLOR);
            graphics.fill(x, y, x + Math.round(width * bar.filled()), y + BAR_HEIGHT, FILLED_COLOR);
        }
    }
}
