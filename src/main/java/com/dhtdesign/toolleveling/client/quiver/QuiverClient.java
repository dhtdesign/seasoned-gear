package com.dhtdesign.toolleveling.client.quiver;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.sniper.SniperZoom;
import com.dhtdesign.toolleveling.client.toolbelt.ToolBeltClient;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Client side of the quiver: the key for the radial menu, scrolling through the arrows while hovering over it (like a bundle), and its tooltip.
 * Minecraft only does the scrolling for items in the minecraft:bundles tag. The quiver can't be in that tag, because
 * then dyeing it would turn it into a normal bundle. So we call Minecraft's own bundle scrolling from here.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class QuiverClient {

    /** Hold it with a bow or crossbow in your main hand for the radial menu. Default key: Left Shift, the same as Sneak. */
    public static final KeyMapping QUIVER_KEY = new KeyMapping(
            "key.toolleveling.quiver",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_LSHIFT,
            ClientEvents.CATEGORY);

    /** True when the menu has just closed: it must not open again while the key is still held. */
    static boolean waitForRelease;

    @SubscribeEvent
    public static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(QUIVER_KEY);
    }

    /**
     * Opens the radial menu. Not while the bow is being drawn, and not with fewer than two kinds of arrows
     * (nothing to choose): then Shift only sneaks.
     */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (QUIVER_KEY.consumeClick()) pressed = true;
        if (waitForRelease && ToolBeltClient.isHeld(QUIVER_KEY)) return;
        waitForRelease = false;
        if (!pressed || mc.player == null || mc.player.isSpectator() || mc.gui.screen() != null) return;
        if (SniperZoom.isZooming()) return; // you can sneak while aiming
        if (mc.player.isUsingItem() || QuiverEvents.choices(mc.player).size() < 2) return;
        mc.gui.setScreen(new QuiverRadialScreen());
    }

    private static BundleMouseActions bundleScrolling;

    /** The quiver slot we scrolled in, to clear the selection when the mouse leaves it. */
    private static Slot scrolledSlot;

    private static boolean isQuiver(Slot slot) {
        return slot != null && slot.getItem().is(ModItems.QUIVER.get());
    }

    @SubscribeEvent
    public static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        Slot slot = screen.getHoveredSlot();
        if (!isQuiver(slot)) return;
        if (bundleScrolling == null) bundleScrolling = new BundleMouseActions(Minecraft.getInstance());
        if (bundleScrolling.onMouseScrolled(event.getScrollDeltaX(), event.getScrollDeltaY(), slot.index, slot.getItem())) {
            scrolledSlot = slot;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        if (scrolledSlot == null || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        if (screen.getHoveredSlot() == scrolledSlot) return;
        if (isQuiver(scrolledSlot) && screen.getMenu().slots.contains(scrolledSlot)) {
            bundleScrolling.onStopHovering(scrolledSlot);
        }
        scrolledSlot = null;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.QUIVER.get())) return;
        event.getToolTip().add(Component.translatable(ModCompat.curiosLoaded()
                ? "item.toolleveling.quiver.hint_curios" : "item.toolleveling.quiver.hint").withStyle(ChatFormatting.GRAY));
        event.getToolTip().add(Component.translatable("item.toolleveling.quiver.hint_key", QUIVER_KEY.getTranslatedKeyMessage())
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    // ---------------- The picture in the tooltip ----------------

    @SubscribeEvent
    public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(QuiverItem.Tooltip.class, tooltip -> new Picture(tooltip.contents()));
    }

    /**
     * The arrows in a grid from left to right (the first one is shot first), with a bar as wide as the tooltip under it.
     * It looks like a bundle's picture, but Minecraft centers that one, fills it from the right, and its bar is
     * already full at one stack. An empty quiver shows how much it holds instead of the grid.
     */
    private record Picture(BundleContents contents) implements ClientTooltipComponent {
        private static final int COLUMNS = 5;
        private static final int SLOT = 24;
        private static final int MIN_WIDTH = 96;
        private static final int BAR_HEIGHT = 13;
        private static final int GAP = 4; // above and below the bar
        private static final int WHITE = 0xFFFFFFFF;
        private static final int GRAY = 0xFFAAAAAA;

        private static Component emptyText() {
            return Component.translatable("item.toolleveling.quiver.empty", QuiverItem.maxStacks());
        }

        private static Identifier sprite(String name) {
            return Identifier.withDefaultNamespace("container/bundle/" + name);
        }

        /** Grid places used: the arrow stacks shown, plus one for "+123" if there are more than fit. */
        private int cells() {
            int shown = contents.getNumberOfItemsToShow();
            return shown < contents.size() ? shown + 1 : shown;
        }

        private int topHeight(Font font) {
            return contents.isEmpty() ? font.lineHeight : (cells() + COLUMNS - 1) / COLUMNS * SLOT;
        }

        @Override
        public int getHeight(Font font) {
            return topHeight(font) + GAP + BAR_HEIGHT + GAP;
        }

        @Override
        public int getWidth(Font font) {
            return Math.max(MIN_WIDTH, contents.isEmpty() ? font.width(emptyText()) : Math.min(cells(), COLUMNS) * SLOT);
        }

        /** Keep showing the tooltip while you hold arrows on the cursor, like a bundle. */
        @Override
        public boolean showTooltipWithItemInHand() {
            return true;
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
            if (contents.isEmpty()) graphics.text(font, emptyText(), x, y, GRAY);
            else drawGrid(font, x, y, graphics);

            int barY = y + topHeight(font) + GAP;
            float fullness = QuiverItem.fullness(contents);
            int fill = (int) (fullness * (w - 2));
            if (fill > 0) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
                        sprite(fullness >= 1f ? "bundle_progressbar_full" : "bundle_progressbar_fill"),
                        x + 1, barY, fill, BAR_HEIGHT);
            }
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite("bundle_progressbar_border"), x, barY, w, BAR_HEIGHT);
            graphics.centeredText(font, barText(fullness), x + w / 2, barY + 3, WHITE);

            drawSelectedName(font, x, y, w, graphics);
        }

        private void drawGrid(Font font, int x, int y, GuiGraphicsExtractor graphics) {
            int shown = contents.getNumberOfItemsToShow();
            for (int i = 0; i < cells(); i++) {
                int slotX = x + i % COLUMNS * SLOT;
                int slotY = y + i / COLUMNS * SLOT;
                if (i == shown) { // the last place: how many arrows are not shown
                    int hidden = contents.items().stream().skip(shown).mapToInt(ItemStackTemplate::count).sum();
                    graphics.centeredText(font, "+" + hidden, slotX + SLOT / 2, slotY + 10, WHITE);
                    continue;
                }
                boolean selected = i == contents.getSelectedItemIndex(); // chosen by scrolling
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
                        sprite(selected ? "slot_highlight_back" : "slot_background"), slotX, slotY, SLOT, SLOT);
                ItemStack arrow = contents.items().get(i).create();
                graphics.item(arrow, slotX + 4, slotY + 4, i);
                graphics.itemDecorations(font, arrow, slotX + 4, slotY + 4);
                if (selected) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite("slot_highlight_front"), slotX, slotY, SLOT, SLOT);
                }
            }
        }

        /** The name of the arrows chosen by scrolling, in a small tooltip above the grid. */
        private void drawSelectedName(Font font, int x, int y, int w, GuiGraphicsExtractor graphics) {
            ItemStackTemplate selected = contents.getSelectedItem();
            if (selected == null) return;
            ItemStack arrow = selected.create();
            ClientTooltipComponent name = ClientTooltipComponent.create(arrow.getStyledHoverName().getVisualOrderText());
            graphics.tooltip(font, List.of(name), x + w / 2 - 12 - name.getWidth(font) / 2, y - 15,
                    DefaultTooltipPositioner.INSTANCE, arrow.get(DataComponents.TOOLTIP_STYLE), false);
        }

        /** "Empty", "Full", or the number of arrows. */
        private Component barText(float fullness) {
            if (contents.isEmpty()) return Component.translatable("item.minecraft.bundle.empty");
            if (fullness >= 1f) return Component.translatable("item.minecraft.bundle.full");
            int arrows = contents.items().stream().mapToInt(ItemStackTemplate::count).sum();
            return Component.literal(String.valueOf(arrows));
        }
    }
}
