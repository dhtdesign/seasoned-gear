package com.dhtdesign.toolleveling.client.rocketpouch;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.quiver.QuiverClient;
import com.dhtdesign.toolleveling.network.rocketpouch.RocketBoostPayload;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouchItem;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouches;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Rocket Boost and the pouch tooltip. The Quiver client shares its scrolling and radial-menu key. */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class RocketPouchClient {
    public static final KeyMapping BOOST_KEY = new KeyMapping("key.toolleveling.rocket_boost",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD, InputConstants.KEY_X, ClientEvents.CATEGORY);
    private static boolean boostWasHeld;

    @SubscribeEvent public static void registerKey(RegisterKeyMappingsEvent event) { event.register(BOOST_KEY); }

    @SubscribeEvent public static void onBoostKey(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (BOOST_KEY.consumeClick()) pressed = true;
        boolean held = BOOST_KEY.isDown();
        boolean send = pressed && !boostWasHeld || held && ClientEvents.ticks() % 4 == 0;
        boostWasHeld = held;
        if (!send || mc.player == null || !mc.player.isFallFlying() || mc.gui.screen() != null
                || RocketPouches.carried(mc.player).isEmpty()) return;
        ClientPacketDistributor.sendToServer(new RocketBoostPayload());
    }

    @SubscribeEvent public static void onTooltip(ItemTooltipEvent event) {
        ItemStack pouch = event.getItemStack();
        if (!pouch.is(ModItems.ROCKET_POUCH.get())) return;
        event.getToolTip().add(Component.translatable("item.toolleveling.rocket_pouch.hint", RocketPouchItem.capacity(pouch)).withStyle(ChatFormatting.GRAY));
        event.getToolTip().add(Component.translatable("item.toolleveling.rocket_pouch.select", QuiverClient.QUIVER_KEY.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
        event.getToolTip().add(Component.translatable("item.toolleveling.rocket_pouch.boost", BOOST_KEY.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_GRAY));
    }

    @SubscribeEvent public static void registerTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(RocketPouchItem.PouchTooltip.class, tooltip -> new Picture(tooltip.contents(), tooltip.selected(), tooltip.capacity()));
    }

    /** Three combined totals, followed by the actual stacks for scrolling/withdrawal. */
    private record Picture(BundleContents contents, int selected, int capacity) implements ClientTooltipComponent {
        private static final int COLUMNS = 6, SLOT = 24, WIDTH = COLUMNS * SLOT;
        private static Identifier sprite(String name) { return Identifier.withDefaultNamespace("container/bundle/" + name); }
        @Override public int getWidth(Font font) { return WIDTH; }
        private int shown() { return contents.getNumberOfItemsToShow(); }
        private int cells() { return shown() + (shown() < contents.size() ? 1 : 0); }
        @Override public int getHeight(Font font) {
            return 38 + ((cells() + COLUMNS - 1) / COLUMNS) * SLOT;
        }
        @Override public boolean showTooltipWithItemInHand() { return true; }
        @Override public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
            int[] counts = new int[3];
            for (ItemStackTemplate template : contents.items()) {
                ItemStack stack = template.create();
                if (RocketPouchItem.accepts(stack)) counts[RocketPouchItem.flight(stack) - 1] += stack.getCount();
            }
            for (int i = 0; i < 3; i++) {
                int center = x + (2 * i + 1) * WIDTH / 6;
                int color = selected == i + 1 ? 0xFFFFD83D : 0xFFFFFFFF;
                graphics.centeredText(font, Component.translatable("toolleveling.rocket_pouch.flight", i + 1), center, y, color);
                graphics.centeredText(font, String.valueOf(counts[i]), center, y + 11, color);
            }
            int total = RocketPouchItem.count(contents);
            int barY = y + 22;
            float fullness = Math.min(1f, (float) total / capacity);
            if (fullness * (WIDTH - 2) >= 1) graphics.blitSprite(RenderPipelines.GUI_TEXTURED,
                    sprite(fullness >= 1 ? "bundle_progressbar_full" : "bundle_progressbar_fill"), x + 1, barY, (int) (fullness * (WIDTH - 2)), 13);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite("bundle_progressbar_border"), x, barY, WIDTH, 13);
            graphics.centeredText(font, total + "/" + capacity, x + WIDTH / 2, barY + 3, 0xFFFFFFFF);
            for (int i = 0; i < cells(); i++) {
                int sx = x + i % COLUMNS * SLOT, sy = y + 38 + i / COLUMNS * SLOT;
                if (i == shown()) {
                    int hidden = contents.items().subList(i, contents.size()).stream().mapToInt(ItemStackTemplate::count).sum();
                    graphics.centeredText(font, "+" + hidden, sx + SLOT / 2, sy + 10, 0xFFFFFFFF);
                    continue;
                }
                boolean highlight = i == contents.getSelectedItemIndex();
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite(highlight ? "slot_highlight_back" : "slot_background"), sx, sy, SLOT, SLOT);
                ItemStack stack = contents.items().get(i).create();
                graphics.item(stack, sx + 4, sy + 4, i);
                graphics.itemDecorations(font, stack, sx + 4, sy + 4);
                graphics.text(font, String.valueOf(RocketPouchItem.flight(stack)), sx + 2, sy + 2, 0xFFFFD83D);
                if (highlight) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite("slot_highlight_front"), sx, sy, SLOT, SLOT);
            }
        }
    }
}
