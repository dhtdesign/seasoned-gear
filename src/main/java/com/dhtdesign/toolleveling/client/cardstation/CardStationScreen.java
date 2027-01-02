package com.dhtdesign.toolleveling.client.cardstation;

import com.dhtdesign.toolleveling.cardstation.CardStationMenu;
import com.dhtdesign.toolleveling.cardstation.StationRules;
import com.dhtdesign.toolleveling.registry.ModItems;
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
import net.minecraft.client.gui.components.Tooltip;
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

    private static final int BODY_X = CardStationMenu.BODY_X;
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 192;
    private static final int PANEL_X = BODY_X + WINDOW_WIDTH + 2;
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

    // Match the left-hand advancement tabs in ToolSettingsScreen.
    private static final int TAB_OVERLAP = 4;
    private static final int TAB_WIDTH = BODY_X + TAB_OVERLAP;
    private static final int TAB_HEIGHT = 28;
    private static final int ACTION_Y = 79;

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
    private static final int BUTTONS_X = BODY_X + 50;
    private static final int BUTTONS_Y = CardStationMenu.GEAR_Y + 8 - BUTTON_HEIGHT;
    private static final int BUTTON_ITEM = 3;

    // The text in the panel, from the panel's corner
    private static final int TEXT_X = 8;
    private static final int TEXT_WIDTH = PANEL_WIDTH - 2 * TEXT_X;
    private static final int NAME_X = 28;
    private static final int INFO_Y = 31;
    private static final int COST_Y = 154;
    private static final int LINE = 10;
    private static final int PARAGRAPH = 4;
    private static final int DARK = 0xFF404040;
    private static final int GRAY = 0xFF505050;
    private static final int LIGHT_GRAY = 0xFF707070;
    private static final int GREEN = 0xFF80FF20;
    private static final int RED = 0xFFFF6060;
    /** Drawn over a card you can't pay for. The color of a slot, half see-through. */
    private static final int FADED = 0xA08B8B8B;

    private final List<ModeTab> tabs = new ArrayList<>();
    private final List<CardButton> cardButtons = new ArrayList<>();
    private Steel.SteelButton installButton;
    private Steel.SteelButton salvageButton;
    private Steel.SteelButton masteryButton;
    private Steel.SteelButton restockToggle;
    private Steel.SteelButton restockMode;
    private Steel.SteelButton reserveLess;
    private Steel.SteelButton reserveMore;
    private Steel.SteelButton forgetButton;

    public CardStationScreen(CardStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_X + PANEL_WIDTH, WINDOW_HEIGHT);
        titleLabelX = BODY_X + 8;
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

    private static int buttonX(int button) {
        return BUTTONS_X + button % COLUMNS * (BUTTON_WIDTH + BUTTON_GAP);
    }

    private static int buttonY(int button) {
        return BUTTONS_Y + button / COLUMNS * (BUTTON_HEIGHT + BUTTON_GAP);
    }

    /** The button with a card under the mouse, or -1. */
    private int buttonAt(double mouseX, double mouseY) {
        if (!menu.cards()) return -1;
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
        // At the minimum GUI width, let only the tab strip compress. Keep both windows on screen.
        if (width < imageWidth) leftPos = width - imageWidth;
        tabs.clear();
        addTab("cards_tab", CardStationMenu.CARDS, new ItemStack(ModItems.AREA_MINING_CARD.get()));
        addTab("upgrades_tab", CardStationMenu.UPGRADES, new ItemStack(ModItems.REINFORCED_STORAGE_UPGRADE.get()));
        addTab("salvage_tab", CardStationMenu.SALVAGE, new ItemStack(ModItems.MASTERY_FRAGMENT.get()));
        addTab("mastery_tab", CardStationMenu.MASTERY, new ItemStack(ModItems.MASTERY_TOME.get()));
        cardButtons.clear();
        for (int i = 0; i < CardStationMenu.MAX_BUTTONS; i++) {
            cardButtons.add(addRenderableWidget(new CardButton(i)));
        }

        salvageButton = addRenderableWidget(new Steel.SteelButton(leftPos + BODY_X + 21, topPos + ACTION_Y, 134, 20, text("salvage_tab"),
                () -> send(menu.confirming() ? CardStationMenu.CONFIRM : CardStationMenu.ARM)));
        masteryButton = steelButton(BODY_X + 21, ACTION_Y, 134, 20, text("make_tome"), CardStationMenu.ENCHANT);
        installButton = steelButton(BODY_X + 52, ACTION_Y, 72, 20, text("install"), CardStationMenu.INSTALL);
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
            button.visible = menu.cards();
            button.active = menu.cards() && button.index < cards.size();
            button.setMessage(button.active ? new ItemStack(cards.get(button.index).card().get()).getHoverName() : Component.empty());
        }

        salvageButton.visible = menu.salvaging();
        int count = menu.salvageYield();
        salvageButton.active = count > 0 && menu.roomFor(count);
        salvageButton.setMessage(menu.confirming() ? text("confirm").withStyle(ChatFormatting.RED) : text("salvage_tab"));
        masteryButton.visible = menu.mastery();
        masteryButton.active = menu.canEnchant();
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

    private void addTab(String key, int action, ItemStack icon) {
        tabs.add(addRenderableWidget(new ModeTab(tabs.size(), key, action, icon)));
    }

    private class ModeTab extends AbstractButton {
        private final int action;
        private final ItemStack icon;
        private final Identifier normal;
        private final Identifier selected;

        ModeTab(int position, String key, int action, ItemStack icon) {
            super(Math.max(0, leftPos), topPos + position * TAB_HEIGHT,
                    TAB_WIDTH + Math.min(0, leftPos), TAB_HEIGHT, text(key));
            this.action = action;
            this.icon = icon;
            String sprite = "advancements/tab_left_" + (position == 0 ? "top" : "middle");
            normal = Identifier.withDefaultNamespace(sprite);
            selected = Identifier.withDefaultNamespace(sprite + "_selected");
            setTooltip(Tooltip.create(getMessage()));
        }

        private boolean current() {
            return switch (action) {
                case CardStationMenu.CARDS -> menu.cards();
                case CardStationMenu.UPGRADES -> menu.upgrades();
                case CardStationMenu.SALVAGE -> menu.salvaging();
                default -> menu.mastery();
            };
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (!current()) select(action);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, current() ? selected : normal,
                    getX(), getY(), getWidth(), getHeight());
            int iconX = Math.min(getX() + (getWidth() - 16) / 2 + 2, leftPos + BODY_X - 17);
            int iconY = getY() + 5;
            if (isHovered() || isFocused() && minecraft.getLastInputType().isKeyboard()) {
                graphics.fill(iconX - 1, iconY - 1, iconX + 17, iconY + 17, 0x55FFFFFF);
            }
            graphics.item(icon, iconX, iconY);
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
        WindowParts.window(graphics, leftPos + BODY_X, topPos, WINDOW_WIDTH, WINDOW_HEIGHT);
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
        if (menu.mastery() || menu.salvaging()) drawMastery(graphics);
        else if (menu.upgrades()) drawUpgrades(graphics);
        else drawInfo(graphics, leftPos + PANEL_X, topPos);
    }

    private void drawUpgrades(GuiGraphicsExtractor graphics) {
        WindowParts.centered(graphics, font, text("gear_slot"), leftPos + CardStationMenu.GEAR_X + 8, topPos + CardStationMenu.GEAR_Y - 15, DARK);
        WindowParts.centered(graphics, font, text("upgrade_slot"), leftPos + CardStationMenu.UPGRADE_X + 8, topPos + CardStationMenu.GEAR_Y - 15, DARK);
        WindowParts.centered(graphics, font, text("template_slot"), leftPos + CardStationMenu.TEMPLATE_X + 8, topPos + CardStationMenu.GEAR_Y - 15, DARK);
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
        drawLines(graphics, text("price", cost), x + TEXT_X, y + COST_Y, TEXT_WIDTH, DARK);
        graphics.item(StationRules.fragments(1), x + TEXT_X, y + COST_Y + 12);
        graphics.text(font, Component.literal(menu.fragments() + " / " + cost), x + TEXT_X + 19, y + COST_Y + 16,
                menu.canPay() ? 0xFF226622 : 0xFF992222, false);
    }

    private int requirement(GuiGraphicsExtractor graphics, Component message, int y, boolean ok) {
        return drawLines(graphics, message, leftPos + PANEL_X + TEXT_X, y, TEXT_WIDTH,
                ok ? 0xFF226622 : 0xFF992222) + 5;
    }

    private void drawMastery(GuiGraphicsExtractor graphics) {
        int x = leftPos + PANEL_X + TEXT_X;
        int y = topPos + 9;
        boolean salvage = menu.salvaging();
        var reward = salvage ? StationRules.reward(menu.gear()) : null;
        int count = salvage ? reward.total() : ToolConfig.TOME_FRAGMENT_COST.get();
        boolean finished = menu.gear().is(ModItems.MASTERY_TOME.get());
        if (!salvage && finished) {
            drawLines(graphics, text("take_tome"), x, y, TEXT_WIDTH, DARK);
            return;
        }
        if (!salvage || count > 0) {
            int x0 = leftPos + BODY_X;
            int row = topPos + CardStationMenu.GEAR_Y;
            int resultX = leftPos + CardStationMenu.CARD_X;
            WindowParts.centered(graphics, font, Component.literal(salvage ? ">" : "+"), x0 + (salvage ? 88 : 56), row + 4, DARK);
            if (!salvage) {
                graphics.item(StationRules.fragments(1), x0 + 71, row);
                graphics.text(font, Component.literal("x" + count), x0 + 89, row + 5, DARK, false);
                WindowParts.centered(graphics, font, Component.literal(">"), x0 + 121, row + 4, DARK);
            }
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, resultX - 1, row - 1, SLOT, SLOT);
            ItemStack preview = salvage ? StationRules.fragments(1) : new ItemStack(ModItems.MASTERY_TOME.get());
            graphics.item(preview, resultX, row);
            if (salvage) {
                String amount = Integer.toString(count);
                graphics.text(font, Component.literal(amount), resultX + 17 - font.width(amount), row + 10, 0xFFFFFFFF, true);
            }
        }
        if (salvage) {
            y = drawLines(graphics, text("salvage_min", ToolConfig.SALVAGE_MIN.get()), x, y, TEXT_WIDTH, DARK) + 7;
            if (count == 0) {
                drawLines(graphics, text(StationRules.rejection(menu.gear())), x, y, TEXT_WIDTH, menu.hasGear() ? 0xFF992222 : GRAY);
                return;
            }
            if (reward.cards() > 0) {
                y = drawLines(graphics, text("salvage_base", reward.base()), x, y, TEXT_WIDTH, DARK) + 2;
                y = drawLines(graphics, text("salvage_cards", reward.cards(), reward.bonus()), x, y, TEXT_WIDTH, DARK) + 5;
            }
            y = requirement(graphics, text("fragment_count", count), y, true);
            if (!menu.roomFor(count)) y = requirement(graphics, text("need_room"), y, false);
            drawLines(graphics, text(reward.cards() > 0 ? "destroy_cards" : "destroy"), x, y, TEXT_WIDTH, 0xFF992222);
        } else {
            if (!ToolConfig.MASTERY_TOME_ENABLED.get()) {
                drawLines(graphics, text("disabled"), x, y, TEXT_WIDTH, DARK);
                return;
            }
            y = requirement(graphics, ModItems.BLANK_MASTERY_TOME.get().getDefaultInstance().getHoverName(), y, menu.blank());
            y = requirement(graphics, text("fragment_count", count), y, menu.enoughFragments());
            y = requirement(graphics, text("levels", ToolConfig.MASTERY_TOME_XP_LEVELS.get()), y, menu.enoughXp());
            if (ToolConfig.TOME_REQUIRE_TABLE.get()) y = requirement(graphics, text("table_range", ToolConfig.TOME_TABLE_RANGE.get()), y, menu.tablePresent());
            drawLines(graphics, text("inventory_payment"), x, y, TEXT_WIDTH, GRAY);
        }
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
        for (ModeTab tab : tabs) {
            if (!tab.current()) continue;
            int labelX = BODY_X + WINDOW_WIDTH - 8 - font.width(tab.getMessage());
            if (labelX >= titleLabelX + font.width(title) + 6) {
                graphics.text(font, tab.getMessage(), labelX, titleLabelY, GRAY, false);
            }
            break;
        }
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
                : text("too_few", text("fragment_count", menu.cost())).withStyle(ChatFormatting.RED));
        return lines;
    }
}
