package com.dhtdesign.toolleveling.client.cardstation;

import com.dhtdesign.toolleveling.cardstation.CardStationMenu;
import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import com.dhtdesign.toolleveling.utilityupgrade.RestockSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.sounds.SoundManager;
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
    private static final int WINDOW_HEIGHT = 192;
    private static final int PANEL_X = WINDOW_WIDTH + 2;
    private static final int PANEL_WIDTH = 122;
    private static final int PANEL_HEIGHT = 192;

    private static final int TEXTURE_SIZE = 256;
    private static final int EDGE_BOTTOM = 7;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final int SLOT = 18;

    /** The big slot in Minecraft's stonecutter screen. */
    private static final Identifier STONECUTTER_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");
    private static final int BIG_SLOT_X = 138;
    private static final int BIG_SLOT_Y = 28;
    private static final int BIG_SLOT = 26;
    private static final int BIG_SLOT_BORDER = 5;

    // The same two-part steel slider as the Repair Kit.
    private static final int TABS_X = 8;
    private static final int TABS_Y = 17;
    private static final int TABS_WIDTH = WINDOW_WIDTH - 2 * TABS_X;
    private static final int TAB_WIDTH = TABS_WIDTH / 2;
    private static final int TAB_HEIGHT = 16;

    private static final int SETTINGS_X = PANEL_X + 8;
    private static final int SETTINGS_WIDTH = PANEL_WIDTH - 16;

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
    private static final int BUTTONS_Y = 40;
    private static final int BUTTON_ITEM = 3;

    // The text in the panel, from the panel's corner
    private static final Identifier LEVEL_SPRITE = sprite("level");
    private static final int LEVEL_SPRITE_SIZE = 5;
    private static final int TEXT_X = 8;
    private static final int TEXT_WIDTH = PANEL_WIDTH - 2 * TEXT_X;
    private static final int NAME_X = 28;
    private static final int INFO_Y = 31;
    private static final int COST_Y = 125;
    private static final int LINE = 10;
    private static final int PARAGRAPH = 4;
    private static final int DARK = 0xFF404040;
    private static final int GRAY = 0xFF505050;
    private static final int LIGHT_GRAY = 0xFF707070;
    private static final int GREEN = 0xFF80FF20;
    private static final int RED = 0xFFFF6060;
    /** Drawn over a card you can't pay for. The color of a slot, half see-through. */
    private static final int FADED = 0xA08B8B8B;

    private final List<CardButton> cardButtons = new ArrayList<>();
    private Steel.SteelButton installButton;
    private Steel.SteelButton restockToggle;
    private Steel.SteelButton restockMode;
    private Steel.SteelButton reserveLess;
    private Steel.SteelButton reserveMore;
    private Steel.SteelButton forgetButton;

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
        if (menu.upgrades()) return -1;
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        for (int i = 0; i < menu.installedCards().size(); i++) {
            if (x >= buttonX(i) && x < buttonX(i) + BUTTON_WIDTH && y >= buttonY(i) && y < buttonY(i) + BUTTON_HEIGHT) return i;
        }
        return -1;
    }

    // Use real widgets rather than a second, manual mouse hitbox. Minecraft 26.3's
    // AbstractButton handles mouse button 1 (left click), keyboard and focus.
    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new ModeTab(false));
        addRenderableWidget(new ModeTab(true));
        cardButtons.clear();
        for (int i = 0; i < CardStationMenu.MAX_BUTTONS; i++) {
            cardButtons.add(addRenderableWidget(new CardButton(i)));
        }

        installButton = steelButton(52, 82, 72, 18, text("install"), CardStationMenu.INSTALL);
        restockToggle = steelButton(SETTINGS_X, 100, SETTINGS_WIDTH, 16, Component.empty(), CardStationMenu.SETTINGS_START);
        restockMode = steelButton(SETTINGS_X, 118, SETTINGS_WIDTH, 16, Component.empty(), CardStationMenu.SETTINGS_START + 1);
        reserveLess = steelButton(SETTINGS_X, 152, SETTINGS_WIDTH / 2 - 1, 16, Component.literal("-"), CardStationMenu.SETTINGS_START + 2);
        reserveMore = steelButton(SETTINGS_X + SETTINGS_WIDTH / 2 + 1, 152, SETTINGS_WIDTH / 2 - 1, 16, Component.literal("+"), CardStationMenu.SETTINGS_START + 3);
        forgetButton = steelButton(SETTINGS_X, 171, SETTINGS_WIDTH, 16, text("forget"), CardStationMenu.SETTINGS_START + 4);
        updateControls();
    }

    private Steel.SteelButton steelButton(int x, int y, int width, int height, Component label, int action) {
        return addRenderableWidget(new Steel.SteelButton(leftPos + x, topPos + y, width, height, label, () -> send(action)));
    }

    private void send(int action) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
    }

    /** Tabs and card previews can be predicted; installation and settings are validated on the server. */
    private void select(int action) {
        if (menu.clickMenuButton(minecraft.player, action)) {
            send(action);
            updateControls();
        }
    }

    @Override
    protected void containerTick() {
        updateControls();
    }

    private void updateControls() {
        boolean upgrades = menu.upgrades();
        List<UpgradeCards.Card> cards = menu.installedCards();
        for (CardButton button : cardButtons) {
            button.visible = !upgrades;
            button.active = !upgrades && button.index < cards.size();
            button.setMessage(button.active ? new ItemStack(cards.get(button.index).card().get()).getHoverName() : Component.empty());
        }

        installButton.visible = upgrades;
        installButton.active = menu.canInstall();

        RestockSettings settings = upgrades ? UtilityUpgrades.settings(menu.gear()) : null;
        boolean showRestock = settings != null;
        for (Steel.SteelButton button : List.of(restockToggle, restockMode, reserveLess, reserveMore, forgetButton)) {
            button.visible = showRestock;
            button.active = showRestock;
        }
        if (settings == null) return;
        restockToggle.setMessage(text(settings.enabled() ? "restock_on" : "restock_off"));
        restockMode.setMessage(Component.translatable("toolleveling.utility.mode." + settings.mode()));
        reserveLess.active = settings.reserve() > 0;
        reserveMore.active = settings.reserve() < 64;
    }

    private class ModeTab extends AbstractButton {
        private final boolean upgrades;

        ModeTab(boolean upgrades) {
            super(leftPos + TABS_X + (upgrades ? TAB_WIDTH : 0), topPos + TABS_Y,
                    TAB_WIDTH, TAB_HEIGHT, text(upgrades ? "upgrades_tab" : "cards_tab"));
            this.upgrades = upgrades;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (menu.upgrades() != upgrades) select(upgrades ? CardStationMenu.UPGRADES : CardStationMenu.CARDS);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean focused = isFocused() && minecraft.getLastInputType().isKeyboard();
            WindowParts.sliderPart(graphics, font, getMessage(), getX(), getY(), getWidth(), getHeight(),
                    menu.upgrades() == upgrades, active, isHovered() || focused);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** Retains the original card sprites, now with the normal widget input handling. */
    private class CardButton extends AbstractButton {
        private final int index;

        CardButton(int index) {
            super(leftPos + buttonX(index), topPos + buttonY(index), BUTTON_WIDTH, BUTTON_HEIGHT, Component.empty());
            this.index = index;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            select(index);
        }

        @Override
        public void playDownSound(SoundManager manager) {
            manager.play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            List<UpgradeCards.Card> cards = menu.installedCards();
            boolean present = index < cards.size();
            boolean focused = isFocused() && minecraft.getLastInputType().isKeyboard();
            Identifier picture = !present ? BUTTON_EMPTY : menu.isSelected(index) ? BUTTON_SELECTED : isHovered() || focused ? BUTTON_HOVERED : BUTTON;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, picture, getX(), getY(), getWidth(), getHeight());
            if (present) graphics.item(new ItemStack(cards.get(index).card().get()), getX() + BUTTON_ITEM, getY() + BUTTON_ITEM);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        updateControls();
        WindowParts.window(graphics, leftPos, topPos, WINDOW_WIDTH, WINDOW_HEIGHT);
        WindowParts.window(graphics, leftPos + PANEL_X, topPos, PANEL_WIDTH, PANEL_HEIGHT);
        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            if (CardStationMenu.isCardSlot(slot)) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, STONECUTTER_TEXTURE, leftPos + slot.x - BIG_SLOT_BORDER, topPos + slot.y - BIG_SLOT_BORDER,
                        BIG_SLOT_X, BIG_SLOT_Y, BIG_SLOT, BIG_SLOT, TEXTURE_SIZE, TEXTURE_SIZE);
            } else {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1, SLOT, SLOT);
            }
        }
        WindowParts.slider(graphics, leftPos + TABS_X, topPos + TABS_Y, TABS_WIDTH, TAB_HEIGHT);
        if (menu.upgrades()) drawUpgrades(graphics);
        else drawInfo(graphics, leftPos + PANEL_X, topPos);
    }

    private void drawUpgrades(GuiGraphicsExtractor graphics) {
        WindowParts.centered(graphics, font, text("gear_slot"), leftPos + CardStationMenu.GEAR_X + 8, topPos + 42, DARK);
        WindowParts.centered(graphics, font, text("upgrade_slot"), leftPos + CardStationMenu.UPGRADE_X + 8, topPos + 42, DARK);
        WindowParts.centered(graphics, font, text("template_slot"), leftPos + CardStationMenu.TEMPLATE_X + 8, topPos + 42, DARK);
        ItemStack gear = menu.gear();
        int x = leftPos + PANEL_X + 8;
        int y = topPos + 7;
        int width = PANEL_WIDTH - 16;
        var upgrade = menu.requestedUpgrade();
        if (upgrade != null) {
            y = drawLines(graphics, upgrade.title(), x, y, width, DARK) + 3;
            y = drawLines(graphics, text(upgrade == UtilityUpgrades.Upgrade.STORAGE ? "storage_info" : "restock_info",
                            ToolConfig.isLoaded() ? ToolConfig.REINFORCED_STORAGE_MULTIPLIER.get() : 2),
                    x, y, width, GRAY) + 3;
            Component status = upgrade.installed(gear) ? text("already_installed")
                    : !upgrade.enabled() ? text("disabled") : !upgrade.compatible(gear) ? text("incompatible")
                    : menu.canInstall() ? text("ready") : text("need_template");
            drawLines(graphics, status, x, y, width, menu.canInstall() ? 0xFF276A24 : DARK);
        } else {
            for (UtilityUpgrades.Upgrade installed : UtilityUpgrades.Upgrade.values()) {
                if (!installed.compatible(gear)) continue;
                y = drawLines(graphics, installed.title(), x, y, width, DARK);
                y = drawLines(graphics, text(installed.installed(gear) ? "already_installed" : "not_installed"),
                        x, y, width, installed.installed(gear) ? 0xFF276A24 : GRAY) + 3;
            }
            if (gear.isEmpty()) drawLines(graphics, text("utility_hint"), x, y, width, GRAY);
        }
        RestockSettings settings = UtilityUpgrades.settings(gear);
        if (settings == null) return;
        WindowParts.centered(graphics, font, text("reserve", settings.reserve()), leftPos + PANEL_X + PANEL_WIDTH / 2, topPos + 140, DARK);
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
