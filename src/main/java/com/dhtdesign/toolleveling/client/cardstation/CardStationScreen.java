package com.dhtdesign.toolleveling.client.cardstation;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.cardstation.CardStationMenu;
import com.dhtdesign.toolleveling.cardstation.StationRules;
import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.client.utilityupgrade.RestockControls;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.mixin.ContainerScreenAccessor;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.tome.MasteryTomeRecipe;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.UpgradeCards;
import com.dhtdesign.toolleveling.utilityupgrade.RestockSettings;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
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
 * The window of the Card Station, with its four tabs on the left. Only the Upgrades tab has a side panel.
 * All tabs have the same height and the same inventory, so nothing moves when you change the tab.
 * What the slots and buttons do is in cardstation/CardStationMenu.
 * New card: add its two texts to en_us.json, toolleveling.card_station.info.NAME and toolleveling.card_station.fits.NAME.
 */
public class CardStationScreen extends AbstractContainerScreen<CardStationMenu> {

    private static final int BODY_X = CardStationMenu.BODY_X;
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = CardStationMenu.INVENTORY_Y + 82;
    private static final int MAIN_WIDTH = BODY_X + WINDOW_WIDTH;
    private static final int LEFT = BODY_X + 8;
    private static final int INNER = WINDOW_WIDTH - 16;
    private static final int RIGHT = LEFT + INNER;

    // The side panel of the Upgrades tab
    private static final int PANEL_X = MAIN_WIDTH + 2;
    private static final int PANEL_WIDTH = 120;
    private static final int PANEL_LEFT = PANEL_X + 8;
    private static final int PANEL_INNER = PANEL_WIDTH - 16;
    private static final int MODES_Y = 28;
    private static final int SLIDER_Y = 106;
    private static final int FORGET_Y = 164;

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final int SLOT = 18;

    // Match the left-hand advancement tabs in ToolSettingsScreen.
    private static final int TAB_OVERLAP = 4;
    private static final int TAB_WIDTH = BODY_X + TAB_OVERLAP;
    private static final int TAB_HEIGHT = 28;

    // Cards: a dark panel with the card buttons on the left and the selected card on the right
    private static final Identifier BUTTON = sprite("button");
    private static final Identifier BUTTON_HOVERED = sprite("button_hovered");
    private static final Identifier BUTTON_SELECTED = sprite("button_selected");
    private static final int COLUMNS = 3;
    private static final int BUTTON_WIDTH = 22;
    private static final int BUTTON_HEIGHT = 25;
    private static final int BUTTON_GAP = 1;
    private static final int BUTTONS_X = BODY_X + 14;
    private static final int BUTTONS_Y = 47;
    private static final int BUTTON_ITEM = 3;
    private static final int CARDS_Y = 20;
    private static final int CARDS_HEIGHT = 106;
    private static final int CARD_X = 116;
    private static final int CARD_WIDTH = 78;
    private static final int CARD_MIDDLE = CARD_X + CARD_WIDTH / 2;
    private static final int TAKE_OFF_X = 121;
    private static final int TAKE_OFF_Y = 80;

    // Salvage
    private static final int RESULT_X = 140;
    private static final int RESULT_Y = 36;
    private static final int LIST_Y = 74;
    private static final int LIST_WIDTH = 92;
    private static final int LIST_LINES = 5;
    private static final int SALVAGE_BUTTON_X = 138;
    private static final int SALVAGE_BUTTON_Y = 82;

    // Mastery
    private static final int ROWS_Y = 44;
    private static final int ROW_STEP = 26;
    private static final int ROW_HEIGHT = 25;
    private static final int TOME_RESULT_X = 138;
    private static final int TOME_RESULT_Y = 44;

    private static final int LINE = 10;
    private static final int DARK = 0xFF404040;
    private static final int GRAY = 0xFF505050;
    private static final int GREEN = 0xFF226622;
    private static final int RED = 0xFF992222;
    private static final int LIGHT_GREEN = 0xFFB5D88A;
    private static final int LIGHT_RED = 0xFFFF7A6E;
    private static final int RED_SLOT = 0xFFD08A86;
    private static final int BIG_SLOT = 26;

    private final List<ModeTab> tabs = new ArrayList<>();
    /** The page that the widgets are for. */
    private int shownPage = -1;
    private final RestockControls restock = new RestockControls(() -> UtilityUpgrades.settings(menu.gear()),
            action -> send(CardStationMenu.SETTINGS_START + action));
    private final List<AbstractWidget> restockWidgets = new ArrayList<>();
    private RestockControls.ReserveSlider reserveSlider;
    private Steel.SteelButton mainButton, cancelButton;
    private final List<MakeRow> makeRows = new ArrayList<>();
    private final List<CardButton> cardButtons = new ArrayList<>();
    /** What every salvage slot gives, looked up once per tick. Empty slots are in the list too. */
    private List<SalvagePiece> salvagePieces = List.of();
    /** The gear in the tome slot, and what it is after one tome. */
    private ItemStack tomeGear = ItemStack.EMPTY, tomeResult = ItemStack.EMPTY;

    public CardStationScreen(CardStationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, MAIN_WIDTH, WINDOW_HEIGHT);
        titleLabelX = LEFT;
    }

    @EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
    public static class Registration {
        @SubscribeEvent
        public static void registerScreen(RegisterMenuScreensEvent event) {
            event.register(ModMenus.CARD_STATION, CardStationScreen::new);
        }
    }

    private static Identifier sprite(String name) {
        return ToolLeveling.id("card_station/" + name);
    }

    private static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.card_station." + key, values);
    }

    /** "1 piece" or "3 pieces" */
    private static Component count(String key, int count) {
        return text(count == 1 ? key + "_one" : key, count);
    }

    // ---------------- Controls ----------------

    // Real widgets, so the mouse, the keyboard and the narrator all work.
    @Override
    protected void init() {
        shownPage = menu.page();
        // The side panel counts as a part of the window, so clicks on it are not "outside" and item lists stay next to it.
        ((ContainerScreenAccessor) this).toolleveling$setImageWidth(menu.upgrades() ? PANEL_X + PANEL_WIDTH : MAIN_WIDTH);
        super.init();
        // The main window stays in the same place on every tab. Only on a very narrow screen it moves left, or the panel would not fit.
        leftPos = Math.min((width - MAIN_WIDTH) / 2, width - imageWidth);
        tabs.clear();
        addTab("cards_tab", CardStationMenu.CARDS, "cards");
        addTab("upgrades_tab", CardStationMenu.UPGRADES, "upgrades");
        addTab("salvage_tab", CardStationMenu.SALVAGE, "salvage");
        addTab("mastery_tab", CardStationMenu.MASTERY, "mastery");

        restockWidgets.clear();
        makeRows.clear();
        cardButtons.clear();
        mainButton = null;
        cancelButton = null;
        if (menu.cards()) addCardControls();
        else if (menu.upgrades()) addUpgradeControls();
        else if (menu.salvaging()) addSalvageControls();
        else addMasteryControls();
        updateControls();
    }

    private void addCardControls() {
        for (int i = 0; i < CardStationMenu.MAX_BUTTONS; i++) cardButtons.add(addRenderableWidget(new CardButton(i)));
        mainButton = steelButton(TAKE_OFF_X, TAKE_OFF_Y, 68, 17, text("take_off"), CardStationMenu.TAKE_OFF);
    }

    private void addUpgradeControls() {
        mainButton = steelButton(BODY_X + 52, 89, 72, 20, text("install"), CardStationMenu.INSTALL);
        int x = leftPos + PANEL_LEFT;
        restockWidgets.add(restock.new Toggle(x + PANEL_INNER - 25, topPos + 10));
        for (int mode = 0; mode < 3; mode++) {
            restockWidgets.add(restock.new ModeRow(mode, x, topPos + MODES_Y + mode * 17, PANEL_INNER, 16, true));
        }
        reserveSlider = restock.new ReserveSlider(x, topPos + SLIDER_Y, PANEL_INNER, 9, false);
        restockWidgets.add(reserveSlider);
        restockWidgets.add(restock.new ForgetButton(x, topPos + FORGET_Y, PANEL_INNER, 17, RestockControls.text("forget_them")));
        restockWidgets.forEach(this::addRenderableWidget);
    }

    private void addSalvageControls() {
        if (menu.confirming()) {
            cancelButton = steelButton(LEFT, 101, 78, 18, Component.translatable("gui.cancel"), CardStationMenu.CANCEL);
            mainButton = steelButton(LEFT + 82, 101, 78, 18, text("destroy_button").withStyle(style -> style.withColor(0x9C1C1C)), CardStationMenu.CONFIRM);
        } else {
            mainButton = steelButton(SALVAGE_BUTTON_X, SALVAGE_BUTTON_Y, 58, 20, text("salvage_tab"), CardStationMenu.ARM);
        }
    }

    private void addMasteryControls() {
        addRenderableWidget(new PageButton(false));
        addRenderableWidget(new PageButton(true));
        if (menu.usingTome()) {
            mainButton = steelButton(LEFT, 105, INNER, 18, text("use_tome"), CardStationMenu.USE_TOME);
            return;
        }
        for (int kind = 0; kind < CardStationMenu.KINDS; kind++) makeRows.add(new MakeRow(kind));
    }

    private Steel.SteelButton steelButton(int x, int y, int width, int height, Component label, int action) {
        return addRenderableWidget(new Steel.SteelButton(leftPos + x, topPos + y, width, height, label, () -> send(action)));
    }

    private void send(int action) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
    }

    /** Tabs, pages and cards change right away. Everything else waits for the server. */
    private void select(int action) {
        if (!menu.clickMenuButton(minecraft.player, action)) return;
        send(action);
        if (shownPage != menu.page()) rebuildWidgets();
        else updateControls();
    }

    @Override
    protected void containerTick() {
        if (shownPage != menu.page() || menu.salvaging() && menu.confirming() != (cancelButton != null)) rebuildWidgets();
        else updateControls();
    }

    private void updateControls() {
        if (menu.cards()) {
            int installed = menu.installedCards().size();
            for (int i = 0; i < cardButtons.size(); i++) cardButtons.get(i).visible = i < installed;
            mainButton.visible = menu.selectedCard() != null;
            boolean room = menu.roomForCard();
            mainButton.active = menu.canPay() && room;
            mainButton.setTooltip(mainButton.active || !mainButton.visible ? null : Tooltip.create(
                    menu.canPay() ? text("missing.room") : text("too_few", text("fragment_count", menu.cost()))));
        } else if (menu.upgrades()) {
            mainButton.active = menu.canInstall();
            boolean show = showRestock();
            for (AbstractWidget widget : restockWidgets) widget.visible = show;
        } else if (menu.salvaging()) {
            salvagePieces = menu.salvageGear().stream().map(SalvagePiece::of).toList();
            if (menu.confirming()) return;
            int total = salvageTotal();
            boolean room = menu.roomFor(total);
            int pieces = acceptedPieces();
            mainButton.active = total > 0 && room;
            mainButton.setMessage(pieces > 0 ? text("salvage_count", pieces) : text("salvage_tab"));
            mainButton.setTooltip(total > 0 && !room ? Tooltip.create(text("need_room")) : null);
        } else if (menu.usingTome()) {
            mainButton.active = menu.canUseTome();
            updateTomeResult();
        } else {
            makeRows.forEach(MakeRow::update);
        }
    }

    /** The side panel shows the restocking settings, unless there is a new upgrade to read about. */
    private boolean showRestock() {
        return menu.requestedUpgrade() == null && UtilityUpgrades.settings(menu.gear()) != null;
    }

    private void addTab(String key, int action, String icon) {
        tabs.add(addRenderableWidget(new ModeTab(tabs.size(), key, action, icon)));
    }

    private class ModeTab extends AbstractButton {
        private final int action;
        private final Identifier icon;
        private final Identifier normal;
        private final Identifier selected;

        ModeTab(int position, String key, int action, String icon) {
            super(Math.max(0, leftPos), topPos + position * TAB_HEIGHT,
                    TAB_WIDTH + Math.min(0, leftPos), TAB_HEIGHT, text(key));
            this.action = action;
            this.icon = WindowParts.tabIcon(icon);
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
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon, iconX, iconY, 16, 16);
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
            super(leftPos + BUTTONS_X + index % COLUMNS * (BUTTON_WIDTH + BUTTON_GAP),
                    topPos + BUTTONS_Y + index / COLUMNS * (BUTTON_HEIGHT + BUTTON_GAP), BUTTON_WIDTH, BUTTON_HEIGHT, Component.empty());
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
            if (index >= cards.size()) return;
            ItemStack card = new ItemStack(cards.get(index).card().get());
            setMessage(card.getHoverName());
            boolean focused = isFocused() && minecraft.getLastInputType().isKeyboard();
            Identifier picture = menu.isSelected(index) ? BUTTON_SELECTED : isHovered() || focused ? BUTTON_HOVERED : BUTTON;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, picture, getX(), getY(), getWidth(), getHeight());
            graphics.item(card, getX() + BUTTON_ITEM, getY() + BUTTON_ITEM);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** One half of the Mastery tab's slider: Make or Use a tome. */
    private class PageButton extends AbstractButton {
        private final boolean tomes;

        PageButton(boolean tomes) {
            super(leftPos + LEFT + (tomes ? INNER / 2 : 0), topPos + 21, INNER / 2, 17, text(tomes ? "tome_page" : "make_page"));
            this.tomes = tomes;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (menu.usingTome() != tomes) select(tomes ? CardStationMenu.PAGE_TOME : CardStationMenu.PAGE_MAKE);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            WindowParts.sliderPart(graphics, font, getMessage(), getX(), getY(), getWidth(), getHeight(), menu.usingTome() == tomes, true, isHoveredOrFocused());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** The button of a row that makes a crystal, a blank tome or a tome. The row itself is drawn by drawMake. */
    private class MakeRow {
        private final int kind;
        private final ItemStack product;
        private final Steel.SteelButton button;
        private String missing = "";

        MakeRow(int kind) {
            this.kind = kind;
            product = CardStationMenu.product(kind);
            button = steelButton(154, ROWS_Y + kind * ROW_STEP + 4, 39, 17, text("make_page"), CardStationMenu.MAKE + kind);
        }

        void update() {
            missing = menu.missing(kind);
            button.active = missing.isEmpty();
        }

        boolean isHovered(double mouseX, double mouseY) {
            return isHovering(LEFT, ROWS_Y + kind * ROW_STEP, INNER, ROW_HEIGHT, mouseX, mouseY);
        }

        Component price() {
            int fragments = menu.fragmentCost(kind);
            return switch (kind) {
                case CardStationMenu.CRYSTAL -> Component.literal(Integer.toString(fragments));
                case CardStationMenu.BLANK_TOME -> text("price_book", fragments);
                default -> text("price_levels", fragments, ToolConfig.MASTERY_TOME_XP_LEVELS.get());
            };
        }

        List<Component> tooltip() {
            List<Component> lines = new ArrayList<>();
            lines.add(product.getHoverName());
            if (missing.equals("off")) {
                lines.add(text("disabled").withStyle(ChatFormatting.RED));
                return lines;
            }
            if (kind == CardStationMenu.BLANK_TOME) lines.add(need(new ItemStack(net.minecraft.world.item.Items.BOOK).getHoverName(), menu.hasBook()));
            if (kind == CardStationMenu.TOME) lines.add(need(new ItemStack(ModItems.BLANK_MASTERY_TOME.get()).getHoverName(), menu.hasBlankTome()));
            lines.add(need(text("fragment_count", menu.fragmentCost(kind)), menu.enoughFragments(kind)));
            if (kind == CardStationMenu.TOME) {
                lines.add(need(text("levels", ToolConfig.MASTERY_TOME_XP_LEVELS.get()), menu.enoughXp()));
                if (ToolConfig.TOME_REQUIRE_TABLE.get()) lines.add(need(text("table_range", ToolConfig.TOME_TABLE_RANGE.get()), menu.tablePresent()));
            }
            if (missing.equals("room")) lines.add(need(text("missing.room"), false));
            lines.add(text("inventory_payment").withStyle(ChatFormatting.DARK_GRAY));
            return lines;
        }
    }

    private static Component need(Component what, boolean ok) {
        return Component.empty().append(what).withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    // ---------------- Drawing ----------------

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        WindowParts.window(graphics, leftPos + BODY_X, topPos, WINDOW_WIDTH, WINDOW_HEIGHT);
        if (shownPage != menu.page()) return; // the widgets follow at the next tick
        if (menu.cards()) drawCards(graphics);
        else if (menu.upgrades()) drawUpgrades(graphics);
        else if (menu.salvaging()) drawSalvage(graphics);
        else if (menu.usingTome()) drawUseTome(graphics);
        else drawMake(graphics);
        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            int x = leftPos + slot.x, y = topPos + slot.y;
            if (CardStationMenu.isCardGearSlot(slot)) {
                Steel.rect(graphics, x - 1, y - 1, SLOT, SLOT, Steel.OUTLINE);
                Steel.rect(graphics, x, y, 16, 16, Steel.SLOT);
                Steel.rect(graphics, x, y, 16, 1, Steel.LINE);
                continue;
            }
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, x - 1, y - 1, SLOT, SLOT);
            int salvageIndex = CardStationMenu.salvageIndex(slot);
            if (salvageIndex >= 0 && salvageIndex < salvagePieces.size() && slot.hasItem() && salvagePieces.get(salvageIndex).rejected()) {
                graphics.fill(x, y, x + 16, y + 16, RED_SLOT);
            }
        }
    }

    private void drawCards(GuiGraphicsExtractor graphics) {
        int x = leftPos + LEFT, y = topPos + CARDS_Y;
        Steel.rect(graphics, x, y, INNER, CARDS_HEIGHT, Steel.OUTLINE);
        Steel.rect(graphics, x + 1, y + 1, INNER - 2, CARDS_HEIGHT - 2, Steel.DARK);
        Steel.rect(graphics, x + 1, y + 1, INNER - 2, 22, Steel.SLOT_LOW);
        int nameX = leftPos + 64;
        Component name = menu.hasGear() ? menu.gear().getHoverName() : text("put_gear");
        graphics.text(font, cut(name, leftPos + RIGHT - 4 - nameX), nameX, topPos + 28, menu.hasGear() ? Steel.WHITE : Steel.GRAY, true);
        if (!menu.hasGear()) {
            Component hint = menu.cost() == 0 ? text("cards_hint_free") : text("cards_hint", menu.cost());
            drawLines(graphics, hint, x + 6, topPos + 104, INNER - 10, Steel.GRAY);
            return;
        }
        if (!menu.installedCards().isEmpty()) Steel.rect(graphics, leftPos + CARD_X - 2, topPos + 47, 1, 50, Steel.SLOT_LOW);
        Steel.rect(graphics, x + 4, topPos + 100, INNER - 8, 1, Steel.SLOT_LOW);

        UpgradeCards.Card card = menu.selectedCard();
        if (card == null) {
            drawLines(graphics, text(menu.installedCards().isEmpty() ? "no_cards" : "select"), x + 6, topPos + 104, INNER - 10, Steel.GRAY);
            return;
        }
        ItemStack stack = new ItemStack(card.card().get());
        List<FormattedCharSequence> lines = font.split(shortName(stack), CARD_WIDTH);
        int nameY = topPos + (lines.size() > 1 ? 45 : 48);
        for (FormattedCharSequence line : lines) {
            graphics.text(font, line, leftPos + CARD_MIDDLE - font.width(line) / 2, nameY, Steel.WHITE, true);
            nameY += 9;
        }
        int costY = topPos + (lines.size() > 1 ? 63 : 59);
        int cost = menu.cost();
        Component price = cost == 0 ? text("free") : text("cost_of", cost, menu.fragments());
        int priceX = leftPos + CARD_MIDDLE - (19 + font.width(price)) / 2;
        graphics.item(StationRules.fragments(1), priceX, costY);
        graphics.text(font, price, priceX + 19, costY + 5, menu.canPay() ? LIGHT_GREEN : LIGHT_RED, true);
        String key = "toolleveling.card_station.info." + key(stack);
        if (Language.getInstance().has(key)) drawLines(graphics, Component.translatable(key), x + 6, topPos + 104, INNER - 8, Steel.PALE);
    }

    private static String key(ItemStack card) {
        return BuiltInRegistries.ITEM.getKey(card.getItem()).getPath();
    }

    /** A card's name without the word "Card". */
    private static Component shortName(ItemStack card) {
        String name = card.getHoverName().getString();
        return Component.literal(name.endsWith(" Card") ? name.substring(0, name.length() - " Card".length()) : name);
    }

    private String cut(Component text, int width) {
        String full = text.getString();
        return font.width(full) <= width ? full : font.plainSubstrByWidth(full, width - font.width("...")) + "...";
    }

    private void drawUpgrades(GuiGraphicsExtractor graphics) {
        int labelY = topPos + CardStationMenu.UPGRADE_Y - 15;
        WindowParts.centered(graphics, font, text("gear_slot"), leftPos + CardStationMenu.UPGRADE_GEAR_X + 8, labelY, DARK);
        WindowParts.centered(graphics, font, text("upgrade_slot"), leftPos + CardStationMenu.UPGRADE_X + 8, labelY, DARK);
        WindowParts.centered(graphics, font, text("template_slot"), leftPos + CardStationMenu.TEMPLATE_X + 8, labelY, DARK);

        WindowParts.window(graphics, leftPos + PANEL_X, topPos, PANEL_WIDTH, WINDOW_HEIGHT);
        ItemStack gear = menu.gear();
        int x = leftPos + PANEL_LEFT;
        int y = topPos + 10;
        var upgrade = menu.requestedUpgrade();
        if (upgrade != null) {
            y = drawLines(graphics, upgrade.title(), x, y, PANEL_INNER, DARK) + 4;
            y = drawLines(graphics, text(upgrade == UtilityUpgrades.Upgrade.STORAGE ? "storage_info" : "restock_info",
                            ToolConfig.isLoaded() ? ToolConfig.REINFORCED_STORAGE_MULTIPLIER.get() : 2), x, y, PANEL_INNER, GRAY) + 4;
            Component status = gear.isEmpty() ? text("utility_hint") : upgrade.installed(gear) ? text("already_installed")
                    : !upgrade.enabled() ? text("disabled") : !upgrade.compatible(gear) ? text("incompatible")
                    : menu.canInstall() ? text("ready") : text("need_template");
            drawLines(graphics, status, x, y, PANEL_INNER, menu.canInstall() ? GREEN : DARK);
            return;
        }
        RestockSettings settings = UtilityUpgrades.settings(gear);
        if (settings != null) {
            graphics.text(font, RestockControls.text("title"), x, topPos + 13, DARK, false);
            RestockControls.line(graphics, x, topPos + 84, PANEL_INNER);
            graphics.text(font, RestockControls.text("keep"), x, topPos + 92, DARK, false);
            int keep = reserveSlider.value();
            Component number = RestockControls.text(keep == 1 ? "items_one" : "items", keep);
            graphics.text(font, number, x + PANEL_INNER - font.width(number), topPos + 121, WindowParts.GREEN_TEXT_COLOR, false);
            RestockControls.line(graphics, x, topPos + 136, PANEL_INNER);
            graphics.text(font, RestockControls.remembers(font, settings, PANEL_INNER), x, topPos + 143, GRAY, false);
            if (UtilityUpgrades.Upgrade.STORAGE.compatible(gear)) {
                boolean has = UtilityUpgrades.Upgrade.STORAGE.installed(gear);
                drawLines(graphics, text(has ? "storage_yes" : "storage_no"), x, topPos + 190, PANEL_INNER, has ? GREEN : GRAY);
            }
            return;
        }
        for (UtilityUpgrades.Upgrade installed : UtilityUpgrades.Upgrade.values()) {
            if (!installed.compatible(gear)) continue;
            y = drawLines(graphics, installed.title(), x, y, PANEL_INNER, DARK);
            y = drawLines(graphics, text(installed.installed(gear) ? "already_installed" : "not_installed"),
                    x, y, PANEL_INNER, installed.installed(gear) ? GREEN : GRAY) + 4;
        }
        if (gear.isEmpty()) drawLines(graphics, text("utility_hint"), x, y, PANEL_INNER, GRAY);
    }

    /** A copy of the gear in one salvage slot, why it gives nothing (or empty), and what it gives. */
    private record SalvagePiece(ItemStack gear, String why, StationRules.SalvageReward reward) {
        static SalvagePiece of(ItemStack gear) {
            return new SalvagePiece(gear.copy(), StationRules.rejection(gear), StationRules.reward(gear));
        }

        boolean rejected() { return !gear.isEmpty() && reward.total() == 0; }
    }

    private int salvageTotal() {
        return salvagePieces.stream().mapToInt(piece -> piece.reward().total()).sum();
    }

    private int acceptedPieces() {
        return (int) salvagePieces.stream().filter(piece -> piece.reward().total() > 0).count();
    }

    /** "Sword 20". The whole name if it fits, or else its last word. */
    private String pieceName(ItemStack stack, int width) {
        String name = stack.getItemName().getString();
        String level = " " + ToolProgression.getLevel(stack);
        return font.width(name + level) <= width ? name + level : name.substring(name.lastIndexOf(' ') + 1) + level;
    }

    private void drawSalvage(GuiGraphicsExtractor graphics) {
        int x = leftPos + LEFT;
        graphics.text(font, text("salvage_gear"), x, topPos + 21, GRAY, false);
        drawArrow(graphics, leftPos + 114, topPos + 42, 18);
        RestockControls.inset(graphics, leftPos + RESULT_X, topPos + RESULT_Y, BIG_SLOT, BIG_SLOT, 0xFF8B8B8B);
        int total = salvageTotal();
        if (total > 0) {
            graphics.item(StationRules.fragments(1), leftPos + RESULT_X + 5, topPos + RESULT_Y + 5);
            graphics.text(font, Integer.toString(total), leftPos + RESULT_X + 32, topPos + RESULT_Y + 9, WindowParts.GREEN_TEXT_COLOR, false);
        }
        List<SalvagePiece> gear = salvagePieces.stream().filter(piece -> !piece.gear().isEmpty()).toList();
        if (cancelButton != null) {
            WindowParts.box(graphics, x, topPos + 71, INNER, 27, WindowParts.RED_BOX, false);
            int pieces = acceptedPieces();
            int cards = gear.stream().mapToInt(piece -> piece.reward().cards()).sum();
            drawLines(graphics, cards > 0 ? text("destroy_ask_cards", count("pieces", pieces), count("cards", cards))
                    : text("destroy_ask", count("pieces", pieces)), x + 5, topPos + 75, INNER - 8, 0xFF9C1C1C);
            return;
        }
        if (gear.isEmpty()) {
            boolean on = ToolConfig.SALVAGE_ENABLED.get();
            int y = drawLines(graphics, text(on ? "insert_gear" : "disabled"), x, topPos + LIST_Y, LIST_WIDTH + 6, GRAY);
            if (on) drawLines(graphics, text("salvage_min", ToolConfig.SALVAGE_MIN.get()), x, y, LIST_WIDTH + 6, GRAY);
            return;
        }
        int lines = gear.size() > LIST_LINES ? LIST_LINES - 1 : gear.size();
        int y = topPos + LIST_Y;
        for (int i = 0; i < lines; i++, y += LINE) {
            ItemStack stack = gear.get(i).gear();
            String why = gear.get(i).why();
            int yield = gear.get(i).reward().total();
            if (yield == 0) {
                String name = stack.getItemName().getString();
                Component line = text("rejected", name.substring(name.lastIndexOf(' ') + 1), text("short." + (why.isEmpty() ? "no_yield" : why)));
                graphics.text(font, cut(line, LIST_WIDTH + 8), x, y, 0xFF9C1C1C, false);
                continue;
            }
            String number = Integer.toString(yield);
            graphics.text(font, pieceName(stack, LIST_WIDTH - font.width(number) - 4), x, y, GRAY, false);
            graphics.text(font, number, x + LIST_WIDTH - font.width(number), y, WindowParts.GREEN_TEXT_COLOR, false);
        }
        if (lines < gear.size()) graphics.text(font, text("more", gear.size() - lines), x, y, GRAY, false);
    }

    private void drawMake(GuiGraphicsExtractor graphics) {
        WindowParts.slider(graphics, leftPos + LEFT, topPos + 21, INNER, 17);
        for (MakeRow row : makeRows) {
            boolean ok = row.missing.isEmpty();
            int x = leftPos + LEFT, y = topPos + ROWS_Y + row.kind * ROW_STEP;
            RestockControls.inset(graphics, x, y, INNER, ROW_HEIGHT, ok ? 0xFFDCDFEC : 0xFFB4B4B4);
            graphics.item(row.product, x + 4, y + 4);
            graphics.text(font, text("make." + row.kind), x + 24, y + 3, DARK, false);
            if (!ok) {
                graphics.text(font, text("missing." + row.missing), x + 24, y + 14, 0xFF9C1C1C, false);
                continue;
            }
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + 22, y + 11.5f);
            graphics.pose().scale(0.75f, 0.75f);
            graphics.item(StationRules.fragments(1), 0, 0);
            graphics.pose().popMatrix();
            graphics.text(font, row.price(), x + 35, y + 14, GREEN, false);
        }
    }

    private void updateTomeResult() {
        ItemStack gear = menu.gear();
        if (ItemStack.matches(gear, tomeGear)) return;
        tomeGear = gear.copy();
        tomeResult = gear.isEmpty() ? ItemStack.EMPTY : CardStationMenu.withTome(gear);
    }

    private void drawUseTome(GuiGraphicsExtractor graphics) {
        WindowParts.slider(graphics, leftPos + LEFT, topPos + 21, INNER, 17);
        int x = leftPos + LEFT, y = topPos + 76;
        WindowParts.centered(graphics, font, text("tome_on"), leftPos + 70, topPos + 53, DARK);
        drawArrow(graphics, leftPos + 104, topPos + 50, 24);
        RestockControls.inset(graphics, leftPos + TOME_RESULT_X, topPos + TOME_RESULT_Y, BIG_SLOT, BIG_SLOT, 0xFF8B8B8B);
        RestockControls.inset(graphics, x, y, INNER, 26, 0xFFB4B4B4);
        if (!ToolConfig.MASTERY_TOME_ENABLED.get()) {
            graphics.text(font, text("disabled"), x + 5, y + 9, 0xFF9C1C1C, false);
            return;
        }
        ItemStack gear = menu.gear();
        if (gear.isEmpty()) {
            drawLines(graphics, text("tome_hint"), x + 5, y + 4, INNER - 8, GRAY);
            return;
        }
        int level = ToolProgression.getLevel(gear), cap = ToolProgression.tierMaxLevel(gear.getItem());
        int next = ToolProgression.getLevel(tomeResult);
        boolean top = level >= cap;
        if (!top && menu.hasTome()) graphics.item(tomeResult, leftPos + TOME_RESULT_X + 5, topPos + TOME_RESULT_Y + 5);
        graphics.text(font, text("level_label"), x + 5, y + 4, DARK, false);
        Component change = top ? text("tome_top", level) : text("tome_change", level, next);
        graphics.text(font, change, x + INNER - 5 - font.width(change), y + 4, top ? 0xFF9C1C1C : WindowParts.GREEN_TEXT_COLOR, false);
        int barWidth = INNER - 10;
        float start = cap == 0 ? 0 : (float) level / cap;
        WindowParts.xpBar(graphics, x + 5, y + 16, barWidth, start);
        if (!top) {
            int from = x + 5 + Math.round(start * barWidth), to = x + 5 + Math.round((float) next / cap * barWidth);
            Steel.rect(graphics, from, y + 17, to - from, 3, 0xFFFFD83D);
        }
    }

    /** A gray arrow to the right. */
    private static void drawArrow(GuiGraphicsExtractor graphics, int x, int y, int width) {
        Steel.rect(graphics, x, y + 6, width - 7, 3, 0xFF8B8B8B);
        for (int i = 0; i < 7; i++) Steel.rect(graphics, x + width - 8 + i, y + 1 + i, 1, 13 - 2 * i, 0xFF8B8B8B);
    }

    /** Draws a text over as many lines as it needs. Returns where the next line would go. */
    private int drawLines(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(text, width)) {
            graphics.text(font, line, x, y, color, false);
            y += LINE;
        }
        return y;
    }

    /** Drawn from the window's top left corner. The word "Inventory" is left out. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, DARK, false);
        for (ModeTab tab : tabs) {
            if (!tab.current()) continue;
            int labelX = RIGHT - font.width(tab.getMessage());
            if (labelX >= titleLabelX + font.width(title) + 6) graphics.text(font, tab.getMessage(), labelX, titleLabelY, GRAY, false);
            break;
        }
    }

    // ---------------- Tooltips ----------------

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (!menu.getCarried().isEmpty() || shownPage != menu.page()) return;
        for (MakeRow row : makeRows) {
            if (row.isHovered(mouseX, mouseY)) graphics.setComponentTooltipForNextFrame(font, row.tooltip(), mouseX, mouseY);
        }
        if (menu.usingTome() && menu.hasTome() && menu.hasGear() && isHovering(TOME_RESULT_X, TOME_RESULT_Y, BIG_SLOT, BIG_SLOT, mouseX, mouseY)) {
            List<Component> lines = new ArrayList<>(getTooltipFromItem(minecraft, tomeResult));
            lines.addAll(tomeLines());
            graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        } else if (menu.usingTome() && menu.hasGear() && isHovering(LEFT, 76, INNER, 26, mouseX, mouseY)) {
            List<Component> lines = tomeLines();
            if (!lines.isEmpty()) graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
        if (!menu.cards()) return;
        for (int i = 0; i < menu.installedCards().size(); i++) {
            if (!isHovering(BUTTONS_X + i % COLUMNS * (BUTTON_WIDTH + BUTTON_GAP), BUTTONS_Y + i / COLUMNS * (BUTTON_HEIGHT + BUTTON_GAP),
                    BUTTON_WIDTH, BUTTON_HEIGHT, mouseX, mouseY)) continue;
            ItemStack card = new ItemStack(menu.installedCards().get(i).card().get());
            List<Component> lines = new ArrayList<>(getTooltipFromItem(minecraft, card));
            String fits = "toolleveling.card_station.fits." + key(card);
            if (Language.getInstance().has(fits)) lines.add(Component.translatable(fits).withStyle(ChatFormatting.GRAY));
            graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
    }

    /** Warns when some or all levels of the tome are lost at the level cap. */
    private List<Component> tomeLines() {
        int level = ToolProgression.getLevel(menu.gear()), cap = ToolProgression.tierMaxLevel(menu.gear().getItem());
        if (level >= cap) return List.of(Component.translatable("toolleveling.mastery_tome.at_cap").withStyle(ChatFormatting.RED));
        int levels = MasteryTomeRecipe.levelsAt(level);
        return level + levels <= cap ? List.of()
                : List.of(Component.translatable("toolleveling.mastery_tome.result_capped", cap - level, levels, cap).withStyle(ChatFormatting.RED));
    }

    /** Gear in a salvage slot says what it gives, or why it gives nothing. */
    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (!menu.salvaging() || CardStationMenu.salvageIndex(hoveredSlot) < 0) return lines;
        lines = new ArrayList<>(lines);
        var reward = StationRules.reward(stack);
        if (reward.total() == 0) {
            String why = StationRules.rejection(stack);
            lines.add(text(why.isEmpty() ? "no_yield" : why).withStyle(ChatFormatting.RED));
            return lines;
        }
        lines.add(text("fragment_count", reward.total()).withStyle(ChatFormatting.GREEN));
        if (reward.cards() > 0) {
            lines.add(text("salvage_base", reward.base()).withStyle(ChatFormatting.GRAY));
            lines.add(text("salvage_cards", reward.cards(), reward.bonus()).withStyle(ChatFormatting.GRAY));
        }
        lines.add(text(reward.cards() > 0 ? "destroy_cards" : "destroy").withStyle(ChatFormatting.RED));
        return lines;
    }
}
