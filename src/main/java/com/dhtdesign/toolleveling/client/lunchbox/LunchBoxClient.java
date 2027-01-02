package com.dhtdesign.toolleveling.client.lunchbox;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.compat.ModCompat;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.FoodRules;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxData;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.network.lunchbox.LunchBoxPayload;
import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.joml.Vector2i;

/** Client side of the Lunch Box: its window, scrolling over it to choose a food, and its tooltip. */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class LunchBoxClient {

    private static final ScrollWheelHandler SCROLLING = new ScrollWheelHandler();

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.LUNCH_BOX, LunchBoxScreen::new);
    }

    @SubscribeEvent
    public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(LunchBoxItem.Tooltip.class, tooltip -> new Picture(tooltip.box()));
    }

    /** The slot the box eats from next, or -1. */
    static int nextSlot(ItemStack box) {
        Player player = Minecraft.getInstance().player;
        return player == null ? -1 : FoodRules.nextSlot(LunchBoxItem.data(box), player, false);
    }

    /** The slot next to the selected one that has food in it, or -1. direction: the scroll wheel, positive = to the left. */
    static int neighbour(LunchBoxData data, int from, int direction) {
        List<Integer> filled = new ArrayList<>();
        for (int slot = 0; slot < data.usedSlots(); slot++) {
            if (!data.get(slot).isEmpty()) filled.add(slot);
        }
        if (filled.isEmpty()) return -1;
        return filled.get(ScrollWheelHandler.getNextScrollWheelSelection(direction, filled.indexOf(from), filled.size()));
    }

    // ---------------- Scrolling ----------------

    @SubscribeEvent
    public static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        Slot slot = screen.getHoveredSlot();
        if (slot == null || !LunchBoxItem.isLunchBox(slot.getItem())) return;
        ItemStack box = slot.getItem();
        if (LunchBoxItem.data(box).isEmpty()) return;
        event.setCanceled(true);

        Vector2i wheel = SCROLLING.onMouseScroll(event.getScrollDeltaX(), event.getScrollDeltaY());
        int direction = wheel.y == 0 ? -wheel.x : wheel.y;
        if (direction == 0) return;
        int selected = neighbour(LunchBoxItem.data(box), nextSlot(box), direction);
        if (selected < 0) return;

        LunchBoxItem.change(box, LunchBoxItem.SELECT_SLOT, selected); // show it right away, the server does the same
        boolean ownInventory = slot.container instanceof Inventory;
        ClientPacketDistributor.sendToServer(new LunchBoxPayload(
                ownInventory ? LunchBoxPayload.INVENTORY : LunchBoxPayload.MENU_SLOT,
                ownInventory ? inventoryIndex(slot) : slot.index,
                LunchBoxItem.SELECT_SLOT, selected));
    }

    /** The place in the player's inventory. The Creative screen numbers its slots differently, so look for the item itself. */
    public static int inventoryIndex(Slot slot) {
        Inventory inventory = Minecraft.getInstance().player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i) == slot.getItem()) return i;
        }
        return slot.getContainerSlot();
    }

    // ---------------- Tooltip ----------------

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack box = event.getItemStack();
        if (!LunchBoxItem.isLunchBox(box)) return;
        List<Component> lines = event.getToolTip();
        LunchBoxData data = LunchBoxItem.data(box);
        if (data.isEmpty()) {
            lines.add(text("holds", LunchBoxItem.openSlots(box)).withStyle(ChatFormatting.GRAY));
        } else {
            int next = nextSlot(box);
            lines.add((next < 0 ? text("nothing") : text("next", data.get(next).getHoverName())).withStyle(ChatFormatting.AQUA));
        }
        lines.add(text("mode", data.mode().label()).withStyle(ChatFormatting.GRAY));
        if (LunchBoxItem.isAdvanced(box)) {
            lines.add(autoEatLine(box).withStyle(ChatFormatting.GRAY));
            lines.add(fillToFullLine(box).withStyle(ChatFormatting.GRAY));
        }
        lines.add(text("hint_eat").withStyle(ChatFormatting.DARK_GRAY));
        lines.add(text("hint_open").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** "Auto-eat: at 7 shanks", or that it is off. */
    static MutableComponent autoEatLine(ItemStack box) {
        if (ToolConfig.isLoaded() && !ToolConfig.LUNCH_BOX_AUTO_EAT_ENABLED.get()) return text("auto_disabled");
        if (!LunchBoxItem.data(box).autoEat()) return text("auto_off");
        boolean beltOnly = ModCompat.curiosLoaded() && ToolConfig.isLoaded() && ToolConfig.LUNCH_BOX_AUTO_EAT_REQUIRES_CURIOS.get();
        return text(beltOnly ? "auto_on_belt" : "auto_on", shanks(LunchBoxItem.threshold(box)));
    }

    static MutableComponent fillToFullLine(ItemStack box) {
        return text(LunchBoxItem.data(box).fillToFull() ? "fill_to_full_on" : "fill_to_full_off");
    }

    static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.lunch_box." + key, values);
    }

    /** Hunger points as shanks: 14 = "7", 15 = "7.5". */
    static String shanks(int points) {
        return points % 2 == 0 ? String.valueOf(points / 2) : points / 2 + ".5";
    }

    /** A 7x9 padlock, closed or open. Also used in the window. */
    public static void drawPadlock(GuiGraphicsExtractor graphics, int x, int y, boolean closed, int color) {
        graphics.fill(x + 2, y, x + 5, y + 1, color);
        graphics.fill(x + 1, y + 1, x + 2, y + 4, color);
        graphics.fill(x + 5, y + 1, x + 6, y + (closed ? 4 : 2), color);
        graphics.fill(x, y + 4, x + 7, y + 9, color);
        graphics.fill(x + 3, y + 5, x + 4, y + 7, 0xFF2B2B2B);
    }

    /** The food in the box, 5 per row like the quiver. The food eaten next is highlighted, locked food has a padlock. */
    private record Picture(ItemStack box) implements ClientTooltipComponent {
        private static final int COLUMNS = 5;
        private static final int SLOT = 24;
        private static final int GAP = 4;
        static final int LOCK_COLOR = 0xFFFFC83D;

        private static Identifier sprite(String name) {
            return Identifier.withDefaultNamespace("container/bundle/" + name);
        }

        private List<Integer> filledSlots() {
            LunchBoxData data = LunchBoxItem.data(box);
            List<Integer> filled = new ArrayList<>();
            for (int slot = 0; slot < data.usedSlots(); slot++) {
                if (!data.get(slot).isEmpty()) filled.add(slot);
            }
            return filled;
        }

        @Override
        public int getHeight(Font font) {
            return (filledSlots().size() + COLUMNS - 1) / COLUMNS * SLOT + GAP;
        }

        @Override
        public int getWidth(Font font) {
            return Math.min(filledSlots().size(), COLUMNS) * SLOT;
        }

        /** Keep showing the tooltip while you hold food on the cursor, like a bundle. */
        @Override
        public boolean showTooltipWithItemInHand() {
            return true;
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
            LunchBoxData data = LunchBoxItem.data(box);
            int next = nextSlot(box);
            List<Integer> filled = filledSlots();
            for (int i = 0; i < filled.size(); i++) {
                int slot = filled.get(i);
                int slotX = x + i % COLUMNS * SLOT;
                int slotY = y + i / COLUMNS * SLOT;
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
                        sprite(slot == next ? "slot_highlight_back" : "slot_background"), slotX, slotY, SLOT, SLOT);
                ItemStack food = data.get(slot);
                graphics.item(food, slotX + 4, slotY + 4, i);
                graphics.itemDecorations(font, food, slotX + 4, slotY + 4);
                if (slot == next) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite("slot_highlight_front"), slotX, slotY, SLOT, SLOT);
                }
                if (data.isLocked(slot)) {
                    graphics.nextStratum();
                    drawPadlock(graphics, slotX + 2, slotY + 2, true, LOCK_COLOR);
                }
            }
        }
    }
}
