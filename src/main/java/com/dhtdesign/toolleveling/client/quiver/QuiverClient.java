package com.dhtdesign.toolleveling.client.quiver;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.sniper.SniperZoom;
import com.dhtdesign.toolleveling.client.toolbelt.ToolBeltClient;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.client.rocketpouch.RocketPouchRadialScreen;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouches;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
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
 * Client side of the quiver: the shared key for the Quiver and Rocket Pouch radial menus, scrolling through the arrows while hovering over it (like a bundle), and its tooltip.
 * Minecraft only does the scrolling for items in the minecraft:bundles tag. The quiver can't be in that tag, because
 * then dyeing it would turn it into a normal bundle. So we call Minecraft's own bundle scrolling from here.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class QuiverClient {

    /** Hold it with a bow or crossbow for the Quiver, or while gliding for the Rocket Pouch. Default key: Left Shift, the same as Sneak. */
    public static final KeyMapping QUIVER_KEY = new KeyMapping(
            "key.toolleveling.quiver",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_LSHIFT,
            ClientEvents.CATEGORY);

    /** True when the menu has just closed: it must not open again while the key is still held. */
    public static boolean waitForRelease;

    @SubscribeEvent
    public static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(QUIVER_KEY);
    }

    /**
     * Opens the radial menu. Not while the bow is being drawn, and not with only one kind of arrow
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
        if (mc.player.isFallFlying() && !RocketPouches.carried(mc.player).isEmpty()) {
            mc.gui.setScreen(new RocketPouchRadialScreen());
            return;
        }
        if (mc.player.isUsingItem() || !QuiverEvents.canChoose(QuiverEvents.choices(mc.player))) return;
        mc.gui.setScreen(new QuiverRadialScreen());
    }

    private static BundleMouseActions bundleScrolling;

    /** The quiver slot we scrolled in, to clear the selection when the mouse leaves it. */
    private static Slot scrolledSlot;

    private static boolean isAmmoContainer(Slot slot) {
        return slot != null && (slot.getItem().is(ModItems.QUIVER.get()) || slot.getItem().is(ModItems.ROCKET_POUCH.get()));
    }

    @SubscribeEvent
    public static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        Slot slot = screen.getHoveredSlot();
        if (!isAmmoContainer(slot)) return;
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
        if (isAmmoContainer(scrolledSlot) && screen.getMenu().slots.contains(scrolledSlot)) {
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
        event.register(QuiverItem.Tooltip.class, tooltip -> new Picture(tooltip.contents(), tooltip.arrowStacks(), tooltip.crossbowStacks()));
    }

    /**
     * The arrows in a grid from left to right (the first one is shot first), with a bar as wide as the tooltip under it.
     * Under that the same for the firework rockets. A part with nothing in it says how much it holds instead.
     * It looks like a bundle's picture, but Minecraft centers that one, fills it from the right, and its bar is
     * already full at one stack.
     */
    private record Picture(BundleContents contents, int arrowStacks, int crossbowStacks) implements ClientTooltipComponent {
        private static final int COLUMNS = 5;
        private static final int SLOT = 24;
        private static final int MIN_WIDTH = 96;
        private static final int BAR_HEIGHT = 13;
        private static final int GAP = 4; // above and below the bar
        private static final int WHITE = 0xFFFFFFFF;
        private static final int GRAY = 0xFFAAAAAA;

        private static Identifier sprite(String name) {
            return Identifier.withDefaultNamespace("container/bundle/" + name);
        }

        /** Actual bundle indices, rather than assuming old saved quivers were already sorted by the new sections. */
        private record Part(boolean crossbow, List<Integer> shown, List<Integer> hidden, int maxStacks) {
            boolean isEmpty() { return shown.isEmpty() && hidden.isEmpty(); }
            int cells() { return shown.size() + (hidden.isEmpty() ? 0 : 1); }
            Component label() {
                return Component.translatable(crossbow ? "item.toolleveling.quiver.section_crossbow" : "item.toolleveling.quiver.section_arrows");
            }
            Component emptyText() {
                return Component.translatable("item.toolleveling.quiver.empty_section",
                        maxStacks);
            }
            int gridHeight(Font font) {
                return isEmpty() ? font.lineHeight : (cells() + COLUMNS - 1) / COLUMNS * SLOT;
            }
            int height(Font font) {
                return font.lineHeight + 2 + gridHeight(font) + GAP + BAR_HEIGHT + GAP;
            }
            int width(Font font) {
                return Math.max(font.width(label()), isEmpty() ? font.width(emptyText()) : Math.min(cells(), COLUMNS) * SLOT);
            }
        }

        private Part part(boolean crossbow) {
            List<Integer> shown = new ArrayList<>(), hidden = new ArrayList<>();
            int limit = contents.getNumberOfItemsToShow();
            for (int i = 0; i < contents.size(); i++) {
                if (QuiverItem.isCrossbowAmmo(contents.items().get(i).create()) != crossbow) continue;
                (i < limit ? shown : hidden).add(i);
            }
            return new Part(crossbow, shown, hidden, crossbow ? crossbowStacks : arrowStacks);
        }

        private List<Part> parts() {
            Part first = part(false), second = part(true);
            return second.isEmpty() && crossbowStacks == 0 ? List.of(first) : List.of(first, second);
        }

        @Override
        public int getHeight(Font font) {
            return parts().stream().mapToInt(part -> part.height(font)).sum();
        }

        @Override
        public int getWidth(Font font) {
            return Math.max(MIN_WIDTH, parts().stream().mapToInt(part -> part.width(font)).max().orElse(0));
        }

        /** Keep showing the tooltip while you hold arrows on the cursor, like a bundle. */
        @Override
        public boolean showTooltipWithItemInHand() {
            return true;
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
            int partY = y;
            for (Part part : parts()) {
                graphics.text(font, part.label(), x, partY, WHITE);
                int gridY = partY + font.lineHeight + 2;
                if (part.isEmpty()) graphics.text(font, part.emptyText(), x, gridY, GRAY);
                else drawGrid(font, part, x, gridY, graphics);
                drawBar(font, part, x, gridY + part.gridHeight(font) + GAP, w, graphics);
                partY += part.height(font);
            }
            drawSelectedName(font, x, y, w, graphics);
        }

        private void drawBar(Font font, Part part, int x, int y, int w, GuiGraphicsExtractor graphics) {
            float fullness = part.isEmpty() ? 0 : QuiverItem.fullness(contents, part.crossbow(), part.maxStacks());
            int fill = (int) (fullness * (w - 2));
            if (fill > 0) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
                        sprite(fullness >= 1f ? "bundle_progressbar_full" : "bundle_progressbar_fill"), x + 1, y, fill, BAR_HEIGHT);
            }
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite("bundle_progressbar_border"), x, y, w, BAR_HEIGHT);
            graphics.centeredText(font, barText(part, fullness), x + w / 2, y + 3, WHITE);
        }

        private void drawGrid(Font font, Part part, int x, int y, GuiGraphicsExtractor graphics) {
            for (int cell = 0; cell < part.cells(); cell++) {
                int slotX = x + cell % COLUMNS * SLOT;
                int slotY = y + cell / COLUMNS * SLOT;
                if (cell == part.shown().size()) { // the last place: how many are not shown
                    graphics.centeredText(font, "+" + count(part.hidden()), slotX + SLOT / 2, slotY + 10, WHITE);
                    continue;
                }
                int i = part.shown().get(cell);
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

        private int count(List<Integer> indices) {
            return indices.stream().map(contents.items()::get).mapToInt(ItemStackTemplate::count).sum();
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

        /** "Empty", "Full", or how many there are. */
        private Component barText(Part part, float fullness) {
            if (part.isEmpty()) return Component.translatable("item.minecraft.bundle.empty");
            if (fullness >= 1f) return Component.translatable("item.minecraft.bundle.full");
            return Component.literal(String.valueOf(count(part.shown()) + count(part.hidden())));
        }
    }
}
