package com.dhtdesign.toolleveling.client.cardstation;

import com.dhtdesign.toolleveling.cardstation.CardStationMenu;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * The window of the Card Station: the gear on the left, a button for each of its upgrade cards, and the selected card on the right.
 * The panel beside it tells what the selected card does and what taking it off costs.
 * What the slots and buttons do is in cardstation/CardStationMenu.
 * New card: add its two texts to en_us.json, toolleveling.card_station.info.NAME and toolleveling.card_station.fits.NAME.
 */
public class CardStationScreen extends AbstractContainerScreen<CardStationMenu> {

    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 172;
    private static final int PANEL_X = WINDOW_WIDTH + 2;
    private static final int PANEL_WIDTH = 92;
    private static final int PANEL_HEIGHT = 118;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int TEXTURE_SIZE = 256;
    private static final int EDGE_TOP = 4;
    private static final int MIDDLE_HEIGHT = 12;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final int SLOT = 18;

    /** The big slot in Minecraft's stonecutter screen. */
    private static final Identifier STONECUTTER_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");
    private static final int BIG_SLOT_X = 138;
    private static final int BIG_SLOT_Y = 28;
    private static final int BIG_SLOT = 26;
    private static final int BIG_SLOT_BORDER = 5;

    // The card buttons: dark metal with a small light
    private static final Identifier BUTTON = sprite("button");
    private static final Identifier BUTTON_HOVERED = sprite("button_hovered");
    private static final Identifier BUTTON_SELECTED = sprite("button_selected");
    private static final Identifier BUTTON_EMPTY = sprite("button_empty");
    private static final int COLUMNS = 3;
    private static final int BUTTON_WIDTH = 22;
    private static final int BUTTON_HEIGHT = 25;
    private static final int BUTTON_GAP = 1;
    private static final int BUTTONS_X = 50;
    private static final int BUTTONS_Y = 20;
    private static final int BUTTON_ITEM = 3;

    // The text in the panel, from the panel's corner
    private static final Identifier LEVEL_SPRITE = sprite("level");
    private static final int LEVEL_SPRITE_SIZE = 5;
    private static final int TEXT_X = 8;
    private static final int TEXT_WIDTH = PANEL_WIDTH - 2 * TEXT_X;
    private static final int NAME_X = 28;
    private static final int INFO_Y = 31;
    private static final int COST_Y = 102;
    private static final int LINE = 10;
    private static final int PARAGRAPH = 4;
    private static final int DARK = 0xFF404040;
    private static final int GRAY = 0xFF505050;
    private static final int LIGHT_GRAY = 0xFF707070;
    private static final int GREEN = 0xFF80FF20;
    private static final int RED = 0xFFFF6060;
    /** Drawn over a card you can't pay for. The color of a slot, half see-through. */
    private static final int FADED = 0xA08B8B8B;

    public CardStationScreen(CardStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_X + PANEL_WIDTH, WINDOW_HEIGHT);
    }

    @EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
    public static class Registration {
        @SubscribeEvent
        public static void registerScreen(RegisterMenuScreensEvent event) {
            event.register(ModMenus.CARD_STATION, CardStationScreen::new);
        }
    }

    private static Identifier sprite(String name) {
        return Identifier.fromNamespaceAndPath("toolleveling", "card_station/" + name);
    }

    private static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.card_station." + key, values);
    }

    /** "1 level" or "5 levels". */
    private static Component levels(int count) {
        return count == 1 ? text("level") : text("levels", count);
    }

    private static int buttonX(int button) {
        return BUTTONS_X + button % COLUMNS * (BUTTON_WIDTH + BUTTON_GAP);
    }

    private static int buttonY(int button) {
        return BUTTONS_Y + button / COLUMNS * (BUTTON_HEIGHT + BUTTON_GAP);
    }

    /** The button with a card under the mouse, or -1. */
    private int buttonAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        for (int i = 0; i < menu.installedCards().size(); i++) {
            if (x >= buttonX(i) && x < buttonX(i) + BUTTON_WIDTH && y >= buttonY(i) && y < buttonY(i) + BUTTON_HEIGHT) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int button = buttonAt(event.x(), event.y());
        if (button >= 0 && menu.clickMenuButton(minecraft.player, button)) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawPanel(graphics, leftPos, WINDOW_WIDTH, WINDOW_HEIGHT);
        drawPanel(graphics, leftPos + PANEL_X, PANEL_WIDTH, PANEL_HEIGHT);
        for (Slot slot : menu.slots) {
            if (CardStationMenu.isCardSlot(slot)) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, STONECUTTER_TEXTURE, leftPos + slot.x - BIG_SLOT_BORDER, topPos + slot.y - BIG_SLOT_BORDER,
                        BIG_SLOT_X, BIG_SLOT_Y, BIG_SLOT, BIG_SLOT, TEXTURE_SIZE, TEXTURE_SIZE);
            } else {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1, SLOT, SLOT);
            }
        }
        drawButtons(graphics, buttonAt(mouseX, mouseY));
        drawInfo(graphics, leftPos + PANEL_X, topPos);
    }

    /** A window of this size at the top, put together from the chest screen: its left part, and its right edge. */
    private void drawPanel(GuiGraphicsExtractor graphics, int x, int width, int height) {
        int bottomEdge = topPos + height - EDGE_BOTTOM;
        drawPanelPart(graphics, x, topPos, width, 0, EDGE_TOP);
        for (int y = topPos + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, x, y, width, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, x, bottomEdge, width, EDGE_BOTTOM_Y, EDGE_BOTTOM);
    }

    private static void drawPanelPart(GuiGraphicsExtractor graphics, int x, int y, int width, int textureY, int partHeight) {
        int left = width / 2;
        int right = width - left;
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, 0, textureY, left, partHeight, TEXTURE_SIZE, TEXTURE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x + left, y, WINDOW_WIDTH - right, textureY, right, partHeight,
                TEXTURE_SIZE, TEXTURE_SIZE);
    }

    private void drawButtons(GuiGraphicsExtractor graphics, int hovered) {
        List<UpgradeCards.Card> cards = menu.installedCards();
        for (int i = 0; i < CardStationMenu.MAX_BUTTONS; i++) {
            int x = leftPos + buttonX(i);
            int y = topPos + buttonY(i);
            Identifier picture = i >= cards.size() ? BUTTON_EMPTY : menu.isSelected(i) ? BUTTON_SELECTED : i == hovered ? BUTTON_HOVERED : BUTTON;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, picture, x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
            if (i < cards.size()) graphics.item(new ItemStack(cards.get(i).card().get()), x + BUTTON_ITEM, y + BUTTON_ITEM);
        }
        if (hovered >= 0) graphics.requestCursor(CursorTypes.POINTING_HAND);
    }

    /** The panel: the selected card, or what to do next. */
    private void drawInfo(GuiGraphicsExtractor graphics, int x, int y) {
        UpgradeCards.Card card = menu.selectedCard();
        if (card == null) {
            Component hint = !menu.hasGear() ? text("put_gear") : menu.installedCards().isEmpty() ? text("no_cards") : text("select");
            drawLines(graphics, hint, x + TEXT_X, y + TEXT_X, TEXT_WIDTH, GRAY);
            return;
        }
        ItemStack stack = new ItemStack(card.card().get());
        graphics.item(stack, x + TEXT_X, y + TEXT_X);
        String fullName = stack.getHoverName().getString();
        Component name = Component.literal(fullName.endsWith(" Card") ? fullName.substring(0, fullName.length() - " Card".length()) : fullName);
        int nameWidth = PANEL_WIDTH - NAME_X - EDGE_BOTTOM;
        boolean oneLine = font.width(name) <= nameWidth;
        int nameBottom = drawLines(graphics, name, x + NAME_X, y + (oneLine ? 12 : 7), nameWidth, DARK);

        String key = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        int textY = Math.max(y + INFO_Y, nameBottom + PARAGRAPH);
        if (Language.getInstance().has("toolleveling.card_station.info." + key)) {
            textY = drawLines(graphics, text("info." + key), x + TEXT_X, textY, TEXT_WIDTH, GRAY) + PARAGRAPH;
        }
        if (Language.getInstance().has("toolleveling.card_station.fits." + key)) {
            drawLines(graphics, text("fits." + key), x + TEXT_X, textY, TEXT_WIDTH, LIGHT_GRAY);
        }

        int cost = menu.cost();
        if (cost == 0) {
            graphics.text(font, text("free"), x + TEXT_X, y + COST_Y, DARK, false);
            return;
        }
        Component label = text("cost");
        graphics.text(font, label, x + TEXT_X, y + COST_Y, DARK, false);
        int costX = x + TEXT_X + font.width(label) + 4;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, LEVEL_SPRITE, costX, y + COST_Y + 1, LEVEL_SPRITE_SIZE, LEVEL_SPRITE_SIZE);
        graphics.text(font, Component.literal(String.valueOf(cost)), costX + LEVEL_SPRITE_SIZE + 2, y + COST_Y, menu.canPay() ? GREEN : RED, true);
    }

    /** Draws a text over as many lines as it needs. Returns where the next line would go. */
    private int drawLines(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(text, width)) {
            graphics.text(font, line, x, y, color, false);
            y += LINE;
        }
        return y;
    }

    /** Drawn from the window's top left corner, on top of the items. The word "Inventory" is left out. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, DARK, false);
        if (menu.selectedCard() != null && !menu.canPay()) {
            graphics.fill(CardStationMenu.CARD_X, CardStationMenu.CARD_Y, CardStationMenu.CARD_X + 16, CardStationMenu.CARD_Y + 16, FADED);
        }
    }

    /** The button under the mouse shows the card's normal tooltip. */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        int button = buttonAt(mouseX, mouseY);
        if (button >= 0 && menu.getCarried().isEmpty()) {
            graphics.setTooltipForNextFrame(font, new ItemStack(menu.installedCards().get(button).card().get()), mouseX, mouseY);
        }
    }

    /** The card in the right slot says what a click does. */
    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (hoveredSlot == null || !CardStationMenu.isCardSlot(hoveredSlot)) return lines;
        lines = new ArrayList<>(lines);
        lines.add(menu.canPay() ? text("click").withStyle(ChatFormatting.YELLOW)
                : text("too_few", levels(menu.cost())).withStyle(ChatFormatting.RED));
        return lines;
    }
}
