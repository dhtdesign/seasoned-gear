package com.dhtdesign.toolleveling.client.toolbelt;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.network.toolbelt.ToolBeltPayload;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Client side of the Tool Belt: the key for the radial menu, its window, and its tooltip. */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class ToolBeltClient {

    /** Hold it for the radial menu, let go to select. Default key: R. */
    public static final KeyMapping TOOL_BELT_KEY = new KeyMapping(
            "key.toolleveling.tool_belt",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_R,
            ClientEvents.CATEGORY);

    /** True when the menu has just closed: it must not open again while the key is still held. */
    static boolean waitForRelease;

    @SubscribeEvent
    public static void registerKey(RegisterKeyMappingsEvent event) {
        event.register(TOOL_BELT_KEY);
    }

    @SubscribeEvent
    public static void registerScreen(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TOOL_BELT, ToolBeltScreen::new);
    }

    @SubscribeEvent
    public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ToolBeltItem.Tooltip.class, tooltip -> new Picture(tooltip.belt()));
    }

    static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.tool_belt." + key, values);
    }

    // ---------------- The key ----------------

    /** Is this key held down right now? Also works while a screen is open. Only for keyboard keys, not mouse buttons. */
    public static boolean isHeld(KeyMapping key) {
        return key.getKey().getType() == InputConstants.Type.KEYBOARD && !key.isUnbound()
                && InputConstants.isKeyDown(key.getKey().getValue());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (TOOL_BELT_KEY.consumeClick()) pressed = true;
        if (waitForRelease && isHeld(TOOL_BELT_KEY)) return;
        waitForRelease = false;
        if (!pressed || mc.player == null || mc.player.isSpectator() || mc.gui.screen() != null) return;

        if (!ToolBelts.active(mc.player).isEmpty()) {
            mc.gui.setScreen(new ToolBeltRadialScreen());
        } else if (!ToolBelts.carried(mc.player).isEmpty()) { // only possible with Curios
            mc.gui.hud.setOverlayMessage(text("message.not_worn").withStyle(ChatFormatting.YELLOW), false);
        }
    }

    /**
     * A held key keeps sending key presses. After the radial menu closes, they would go to the window that opens next,
     * where R is also the recipe key of JEI. So ignore them until the key is let go. A new press works as normal.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (waitForRelease && TOOL_BELT_KEY.matches(event.getKeyEvent())) event.setCanceled(true);
    }

    /** Closes the radial menu and tells the server what was picked. */
    static void choose(int choice) {
        Minecraft.getInstance().gui.setScreen(null);
        ClientPacketDistributor.sendToServer(new ToolBeltPayload(choice));
    }

    // ---------------- Tooltip ----------------

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack belt = event.getItemStack();
        if (!ToolBeltItem.isBelt(belt)) return;
        List<Component> lines = event.getToolTip();
        int count = ToolBeltItem.data(belt).count();
        lines.add(text("occupied", count, ToolBeltItem.shownSlots(belt)).withStyle(ChatFormatting.GRAY));
        if (ToolBelts.needsCurios()) lines.add(text("hint_curios").withStyle(ChatFormatting.DARK_GRAY));
        lines.add(text("hint_key", TOOL_BELT_KEY.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
        lines.add(text("hint_open").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** The tools in the belt, 4 per row, followed by the Repair Kit, the Picnic Basket and the totem. */
    private record Picture(ItemStack belt) implements ClientTooltipComponent {
        private static final int COLUMNS = 4;
        private static final int SLOT = 24;
        private static final int GAP = 4;
        private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("container/bundle/slot_background");

        private List<ItemStack> items() {
            return ToolBeltItem.data(belt).allItems();
        }

        @Override
        public int getHeight(Font font) {
            return (items().size() + COLUMNS - 1) / COLUMNS * SLOT + GAP;
        }

        @Override
        public int getWidth(Font font) {
            return Math.min(items().size(), COLUMNS) * SLOT;
        }

        /** Keep showing the tooltip while you hold a tool on the cursor, like a bundle. */
        @Override
        public boolean showTooltipWithItemInHand() {
            return true;
        }

        @Override
        public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
            List<ItemStack> items = items();
            for (int i = 0; i < items.size(); i++) {
                int slotX = x + i % COLUMNS * SLOT;
                int slotY = y + i / COLUMNS * SLOT;
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND, slotX, slotY, SLOT, SLOT);
                graphics.item(items.get(i), slotX + 4, slotY + 4, i);
                graphics.itemDecorations(font, items.get(i), slotX + 4, slotY + 4);
            }
        }
    }
}
