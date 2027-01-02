package com.dhtdesign.toolleveling.client.lunchbox;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.IronSwitch;
import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.FoodRules;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxData;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxMenu;
import com.dhtdesign.toolleveling.mixin.ContainerScreenAccessor;
import com.dhtdesign.toolleveling.network.lunchbox.LunchBoxPayload;
import com.dhtdesign.toolleveling.client.utilityupgrade.RestockControls;
import com.dhtdesign.toolleveling.utilityupgrade.RestockSettings;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The window of both Lunch Boxes, opened with sneak + right-click.
 * - Main window: the food slots, the food that is eaten next, and the inventory. The food eaten next has a yellow border.
 *   Middle-click a food slot to lock it. Locked and protected food has a small padlock.
 * - Side panel: the mode, and automatic eating (Advanced Lunch Box only). The button in the top right corner opens and
 *   closes it, and shows the mode: in the Selected mode that is the selected food itself.
 * - With the Restocking Upgrade the side panel has two tabs on top: Eat (the above) and Refill.
 * The controls only ask the server to change something. They follow when the server sends the box back.
 */
public class LunchBoxScreen extends AbstractContainerScreen<LunchBoxMenu> {

    // The main window
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = LunchBoxMenu.INVENTORY_Y + 82;
    private static final int LEFT = 8;
    private static final int RIGHT = WINDOW_WIDTH - LEFT;
    private static final int NEXT_Y = 39;
    private static final int NEXT_HEIGHT = 19;
    private static final int ARROW_WIDTH = 12;
    private static final int PANEL_BUTTON_X = 155;
    private static final int PANEL_BUTTON_Y = 3;
    private static final int PANEL_BUTTON_SIZE = 14;
    /** The light left of that button: green = automatic eating is on. */
    private static final int LIGHT_X = 145;
    private static final int LIGHT_Y = 7;
    private static final int LIGHT_SIZE = 6;

    // The side panel. Its positions are counted from its own top left corner.
    private static final int PANEL_X = WINDOW_WIDTH + 2;
    private static final int PANEL_WIDTH = 113;
    private static final int PANEL_LEFT = 7;
    private static final int PANEL_INNER = PANEL_WIDTH - 2 * PANEL_LEFT;
    private static final int MODES_Y = 17;
    private static final int MODE_HEIGHT = 15;
    private static final int MODES_HEIGHT = LunchBoxData.Mode.values().length * MODE_HEIGHT;
    /** Without automatic eating the panel ends under the modes. */
    private static final int PANEL_HEIGHT_SMALL = MODES_Y + MODES_HEIGHT + 7;
    private static final int AUTO_Y = MODES_Y + MODES_HEIGHT + 8;
    private static final int SHANKS_Y = AUTO_Y + 13;
    private static final int SHANKS_HEIGHT = 16;
    private static final int FILL_Y = SHANKS_Y + SHANKS_HEIGHT + 4;
    private static final int SHANK_WIDTH = PANEL_INNER / 9;

    // The Refill page and the two tabs on top of the panel. The tabs are only there with the Restocking Upgrade.
    private static final int REFILL_MODES_Y = 20;
    private static final int KEEP_Y = 74;
    private static final int KEEP_SLIDER_Y = 86;
    private static final int REMEMBERS_Y = 107;
    private static final int FORGET_Y = 122;
    private static final int EAT_TAB_WIDTH = 46;
    private static final int REFILL_TAB_WIDTH = 65;
    private static final int TABS_Y = -20;
    private static final int TAB_HEIGHT = 24;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int EDGE_TOP = 4;
    private static final int EDGE_RIGHT = 4;
    private static final int MIDDLE_HEIGHT = 12;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final Identifier SHANK_EMPTY = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier SHANK_HALF = Identifier.withDefaultNamespace("hud/food_half");
    private static final Identifier SHANK_FULL = Identifier.withDefaultNamespace("hud/food_full");
    /** Drawn over the shanks when automatic eating is off. */
    private static final int SHANKS_OFF_COLOR = 0xB08B8B8B;

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int GRAY = 0xFF707070;
    private static final int LIGHT_EDGE = 0xFF373737;
    private static final int LIGHT_ON = 0xFF3CD65A;
    private static final int LIGHT_ON_SHINE = 0xFFC4FFCF;
    private static final int LIGHT_OFF = 0xFF7A7A7A;
    private static final int LIGHT_OFF_SHINE = 0xFFA0A0A0;
    private static final int INSET_COLOR = 0xFF8B8B8B;
    private static final int NEXT_COLOR = 0xFFFFD83D;
    private static final int LOCKED_COLOR = 0xFFFFB52E;
    private static final int PROTECTED_COLOR = 0xFFD08BFF;
    private static final int BADGE_COLOR = 0xFF1C1C1C;

    private boolean restockPage;
    private boolean hasRestock;
    private final RestockControls restock = new RestockControls(() -> UtilityUpgrades.settings(box()), action -> send(LunchBoxItem.RESTOCK_SETTING, action));
    private RestockControls.ReserveSlider keepSlider;
    private Button previous;
    private Button next;

    public LunchBoxScreen(LunchBoxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WINDOW_WIDTH, WINDOW_HEIGHT + menu.extraHeight());
    }

    private ItemStack box() {
        return menu.box();
    }

    private LunchBoxData data() {
        return LunchBoxItem.data(box());
    }

    private static boolean panelOpen() {
        return ClientConfig.LUNCH_BOX_PANEL_OPEN.get();
    }

    private int nextY() { return NEXT_Y + menu.extraHeight(); }

    private int panelHeight() {
        return menu.advanced() ? WINDOW_HEIGHT + menu.extraHeight() : PANEL_HEIGHT_SMALL;
    }

    private static void send(int setting, int value) {
        ClientPacketDistributor.sendToServer(new LunchBoxPayload(LunchBoxPayload.OPEN_BOX, 0, setting, value));
    }

    // ---------------- Controls ----------------

    @Override
    protected void init() {
        // The side panel counts as a part of the window, so clicks on it are not "outside" and item lists stay next to it.
        ((ContainerScreenAccessor) this).toolleveling$setImageWidth(panelOpen() ? PANEL_X + PANEL_WIDTH : WINDOW_WIDTH);
        super.init();
        // The main window stays centered. Only on a very narrow screen it moves left, or the panel would not fit.
        leftPos = Math.min((width - WINDOW_WIDTH) / 2, width - imageWidth);
        addRenderableWidget(new PanelButton());

        previous = addRenderableWidget(Button.builder(Component.literal("<"), button -> selectNeighbour(1))
                .bounds(leftPos + LEFT - 1, topPos + nextY(), ARROW_WIDTH, NEXT_HEIGHT).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"), button -> selectNeighbour(-1))
                .bounds(leftPos + RIGHT + 1 - ARROW_WIDTH, topPos + nextY(), ARROW_WIDTH, NEXT_HEIGHT).build());
        previous.setTooltip(Tooltip.create(LunchBoxClient.text("select_other")));
        next.setTooltip(Tooltip.create(LunchBoxClient.text("select_other")));

        hasRestock = UtilityUpgrades.settings(box()) != null;
        if (!hasRestock) restockPage = false;
        if (panelOpen()) addPanelControls();
        updateArrows();
    }

    private void addPanelControls() {
        int x = leftPos + PANEL_X + PANEL_LEFT;
        if (hasRestock) {
            int tabX = leftPos + PANEL_X;
            addRenderableWidget(new PanelTab(false, tabX, EAT_TAB_WIDTH));
            addRenderableWidget(new PanelTab(true, tabX + PANEL_WIDTH - REFILL_TAB_WIDTH, REFILL_TAB_WIDTH));
        }
        if (restockPage) {
            addRenderableWidget(restock.new Toggle(x + PANEL_INNER - IronSwitch.WIDTH, topPos + 4));
            for (int mode = 0; mode < 3; mode++) {
                addRenderableWidget(restock.new ModeRow(mode, x, topPos + REFILL_MODES_Y + mode * MODE_HEIGHT, PANEL_INNER, MODE_HEIGHT, false));
            }
            keepSlider = addRenderableWidget(restock.new ReserveSlider(x, topPos + KEEP_SLIDER_Y, PANEL_INNER, 9, false));
            addRenderableWidget(restock.new ForgetButton(x, topPos + FORGET_Y, PANEL_INNER, 18, RestockControls.text("forget")));
            return;
        }
        for (LunchBoxData.Mode mode : LunchBoxData.Mode.values()) {
            addRenderableWidget(new ModeButton(mode, x, topPos + MODES_Y + mode.ordinal() * MODE_HEIGHT));
        }
        if (!menu.advanced()) return;
        int switchX = x + PANEL_INNER - IronSwitch.WIDTH;
        BasketSwitch toggle = addRenderableWidget(new BasketSwitch(switchX, topPos + AUTO_Y - 3, false));
        ShankBar shanks = addRenderableWidget(new ShankBar(x, topPos + SHANKS_Y));
        BasketSwitch fill = addRenderableWidget(new BasketSwitch(switchX, topPos + FILL_Y - 3, true));
        boolean allowed = ToolConfig.LUNCH_BOX_AUTO_EAT_ENABLED.get();
        Tooltip hint = Tooltip.create(LunchBoxClient.text(allowed ? "auto_hint" : "auto_disabled"));
        toggle.active = allowed;
        shanks.active = allowed;
        fill.active = allowed;
        toggle.setTooltip(hint);
        shanks.setTooltip(hint);
        fill.setTooltip(Tooltip.create(LunchBoxClient.text(allowed ? "fill_to_full_hint" : "auto_disabled")));
    }

    private void switchPanel() {
        ClientConfig.LUNCH_BOX_PANEL_OPEN.set(!panelOpen());
        ClientConfig.SPEC.save();
        rebuildWidgets();
    }

    private void selectNeighbour(int direction) {
        int slot = LunchBoxClient.neighbour(data(), LunchBoxClient.nextSlot(box()), direction);
        if (slot >= 0) send(LunchBoxItem.SELECT_SLOT, slot);
    }

    private void updateArrows() {
        boolean hasFood = !data().isEmpty();
        previous.active = hasFood;
        next.active = hasFood;
    }

    @Override
    protected void containerTick() {
        if (hasRestock != (UtilityUpgrades.settings(box()) != null)) rebuildWidgets();
        updateArrows();
    }

    // ---------------- Locking with the middle mouse button ----------------

    private boolean isMiddleClickOnFood(MouseButtonEvent event) {
        return event.button() == InputConstants.MOUSE_BUTTON_MIDDLE && hoveredSlot != null && isFoodSlot(hoveredSlot);
    }

    private boolean isFoodSlot(Slot slot) {
        return slot.index < menu.foodSlots();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!isMiddleClickOnFood(event)) return super.mouseClicked(event, doubleClick);
        send(LunchBoxItem.SWITCH_LOCK, hoveredSlot.index);
        AbstractWidget.playButtonClickSound(minecraft.getSoundManager());
        return true;
    }

    /** Otherwise Creative would also copy the item. */
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        return isMiddleClickOnFood(event) || super.mouseReleased(event);
    }

    private static boolean isProtected(LunchBoxData data, int slot) {
        return !data.isLocked(slot) && FoodRules.isProtected(data.get(slot));
    }

    /** Food in the box says whether it is locked, and how to change that. */
    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (hoveredSlot == null || !isFoodSlot(hoveredSlot)) return lines;
        lines = new ArrayList<>(lines);
        lines.addAll(lockLines(hoveredSlot.index));
        return lines;
    }

    private List<Component> lockLines(int slot) {
        LunchBoxData data = data();
        List<Component> lines = new ArrayList<>();
        if (data.isLocked(slot)) lines.add(LunchBoxClient.text("locked").withStyle(ChatFormatting.GOLD));
        else if (isProtected(data, slot)) lines.add(LunchBoxClient.text("protected").withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.add(LunchBoxClient.text(data.isLocked(slot) ? "click_unlock" : "click_lock").withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    /** The light's own tooltip. And an empty slot has no item with a tooltip, so show the lines about locking by themselves. */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (menu.advanced() && isHovering(LIGHT_X, LIGHT_Y, LIGHT_SIZE, LIGHT_SIZE, mouseX, mouseY)) {
            graphics.setComponentTooltipForNextFrame(font, List.of(LunchBoxClient.autoEatLine(box()), LunchBoxClient.fillToFullLine(box())), mouseX, mouseY);
            return;
        }
        if (hoveredSlot != null && isFoodSlot(hoveredSlot) && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            graphics.setComponentTooltipForNextFrame(font, lockLines(hoveredSlot.index), mouseX, mouseY);
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }

    // ---------------- Drawing ----------------

    /** The normal Minecraft window with the item slots on it, and the side panel. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawWindow(graphics, leftPos, WINDOW_WIDTH, WINDOW_HEIGHT + menu.extraHeight());
        if (panelOpen()) {
            drawWindow(graphics, leftPos + PANEL_X, PANEL_WIDTH, panelHeight());
            if (!restockPage) drawModeGroove(graphics, leftPos + PANEL_X + PANEL_LEFT, topPos + MODES_Y);
        }
        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1,
                    LunchBoxMenu.SLOT, LunchBoxMenu.SLOT);
        }
    }

    private void drawWindow(GuiGraphicsExtractor graphics, int x, int width, int height) {
        int bottomEdge = topPos + height - EDGE_BOTTOM;
        drawWindowPart(graphics, x, topPos, width, 0, EDGE_TOP);
        for (int y = topPos + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawWindowPart(graphics, x, y, width, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawWindowPart(graphics, x, bottomEdge, width, EDGE_BOTTOM_Y, EDGE_BOTTOM);
    }

    /** A strip of the chest screen: its left side, as wide as we need, and then its right edge. */
    private void drawWindowPart(GuiGraphicsExtractor graphics, int x, int y, int width, int textureY, int partHeight) {
        int main = width - EDGE_RIGHT;
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x, y, 0, textureY,
                main, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, x + main, y, WINDOW_WIDTH - EDGE_RIGHT, textureY,
                EDGE_RIGHT, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** The dark groove behind the five modes. The chosen mode is a light steel handle on it (ModeButton). */
    private static void drawModeGroove(GuiGraphicsExtractor graphics, int x, int y) {
        Steel.rect(graphics, x, y, PANEL_INNER, MODES_HEIGHT + 1, Steel.OUTLINE);
        Steel.rect(graphics, x + 1, y + 1, PANEL_INNER - 2, MODES_HEIGHT - 1, Steel.SLOT);
    }

    /** A sunken field with the same edges as an item slot. */
    private static void drawInset(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + width, y + height, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color);
    }

    /** Text and the food's numbers. Drawn from the window's top left corner. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        LunchBoxData data = data();
        String count = data.totalCount() + " / " + LunchBoxItem.openSlots(box()) * 64;
        int countX = (menu.advanced() ? LIGHT_X - 4 : PANEL_BUTTON_X - 3) - font.width(count);
        graphics.text(font, font.plainSubstrByWidth(title.getString(), countX - LEFT - 6), LEFT, 6, TEXT_COLOR, false);
        graphics.text(font, count, countX, 6, GRAY, false);
        if (menu.advanced()) drawLight(graphics);
        drawNextFood(graphics, data);
        if (!panelOpen()) return;

        int x = PANEL_X + PANEL_LEFT;
        graphics.text(font, restockPage ? RestockControls.text("title") : LunchBoxClient.text("panel"), x, 6, TEXT_COLOR, false);
        if (restockPage) {
            var settings = UtilityUpgrades.settings(box());
            if (settings != null) drawRefill(graphics, settings, x);
            return;
        }
        if (!menu.advanced()) return;
        Component auto = autoEatOn()
                ? LunchBoxClient.text("auto_label_on", LunchBoxClient.shanks(LunchBoxItem.threshold(box())))
                : LunchBoxClient.text("auto_label_off");
        graphics.text(font, auto, x, AUTO_Y, TEXT_COLOR, false);
        graphics.text(font, LunchBoxClient.text("fill_to_full"), x, FILL_Y, TEXT_COLOR, false);
    }

    private void drawRefill(GuiGraphicsExtractor graphics, RestockSettings settings, int x) {
        String keep = Integer.toString(keepSlider.value());
        graphics.text(font, RestockControls.text("keep_short"), x, KEEP_Y, TEXT_COLOR, false);
        graphics.text(font, keep, x + PANEL_INNER - font.width(keep), KEEP_Y, WindowParts.GREEN_TEXT_COLOR, false);
        graphics.text(font, RestockControls.remembers(font, settings, PANEL_INNER), x, REMEMBERS_Y, WindowParts.GRAY_TEXT_COLOR, false);
    }

    private boolean autoEatOn() {
        return data().autoEat() && ToolConfig.LUNCH_BOX_AUTO_EAT_ENABLED.get();
    }

    /** Only shows whether automatic eating is on. The switch is in the side panel. */
    private void drawLight(GuiGraphicsExtractor graphics) {
        boolean on = autoEatOn();
        int right = LIGHT_X + LIGHT_SIZE;
        int bottom = LIGHT_Y + LIGHT_SIZE;
        graphics.fill(LIGHT_X + 1, LIGHT_Y, right - 1, bottom, LIGHT_EDGE);
        graphics.fill(LIGHT_X, LIGHT_Y + 1, right, bottom - 1, LIGHT_EDGE);
        graphics.fill(LIGHT_X + 1, LIGHT_Y + 1, right - 1, bottom - 1, on ? LIGHT_ON : LIGHT_OFF);
        graphics.fill(LIGHT_X + 1, LIGHT_Y + 1, LIGHT_X + 2, LIGHT_Y + 2, on ? LIGHT_ON_SHINE : LIGHT_OFF_SHINE);
    }

    /** "Next: Steak", and under it its shanks and its saturation. */
    private void drawNextFood(GuiGraphicsExtractor graphics, LunchBoxData data) {
        int x = LEFT + ARROW_WIDTH + 4;
        int right = RIGHT - ARROW_WIDTH - 4;
        int slot = LunchBoxClient.nextSlot(box());
        if (slot < 0) {
            graphics.text(font, LunchBoxClient.text("nothing"), x, nextY() + 6, TEXT_COLOR, false);
            return;
        }
        ItemStack food = data.get(slot);
        String name = LunchBoxClient.text("next", food.getHoverName()).getString();
        graphics.text(font, font.plainSubstrByWidth(name, right - x), x, nextY(), TEXT_COLOR, false);
        FoodProperties numbers = food.get(DataComponents.FOOD);
        if (numbers == null) return;
        int points = Math.min(20, numbers.nutrition());
        for (int shank = 0; shank * 2 < points; shank++) drawShank(graphics, x + shank * 8, nextY() + 10, points - shank * 2);
        String saturation = LunchBoxClient.text("saturation", String.format(Locale.ROOT, "%.1f", numbers.saturation())).getString();
        graphics.text(font, saturation, right - font.width(saturation), nextY() + 11, GRAY, false);
    }

    /** One shank with this many hunger points left for it: 2 or more = full, 1 = half, 0 or less = empty. */
    private static void drawShank(GuiGraphicsExtractor graphics, int x, int y, int points) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SHANK_EMPTY, x, y, 9, 9);
        if (points > 0) graphics.blitSprite(RenderPipelines.GUI_TEXTURED, points == 1 ? SHANK_HALF : SHANK_FULL, x, y, 9, 9);
    }

    /** A yellow border around the food that is eaten next, and padlocks on locked and protected food. */
    @Override
    protected void extractSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractSlots(graphics, mouseX, mouseY);
        LunchBoxData data = data();
        int nextSlot = LunchBoxClient.nextSlot(box());
        if (nextSlot >= 0 && nextSlot < menu.foodSlots()) {
            Slot shown = menu.getSlot(nextSlot);
            graphics.outline(shown.x - 1, shown.y - 1, LunchBoxMenu.SLOT, LunchBoxMenu.SLOT, NEXT_COLOR);
        }
        graphics.nextStratum(); // on top of the items
        for (int i = 0; i < menu.foodSlots(); i++) {
            Slot slot = menu.getSlot(i);
            if (data.isLocked(i)) drawBadge(graphics, slot.x - 1, slot.y - 1, LOCKED_COLOR);
            else if (isProtected(data, i)) drawBadge(graphics, slot.x - 1, slot.y - 1, PROTECTED_COLOR);
        }
    }

    /** A 7x8 dark field with a tiny padlock. */
    private static void drawBadge(GuiGraphicsExtractor graphics, int x, int y, int color) {
        graphics.fill(x, y, x + 7, y + 8, BADGE_COLOR);
        graphics.fill(x + 2, y + 1, x + 5, y + 2, color);
        graphics.fill(x + 2, y + 2, x + 3, y + 3, color);
        graphics.fill(x + 4, y + 2, x + 5, y + 3, color);
        graphics.fill(x + 1, y + 3, x + 6, y + 7, color);
        graphics.fill(x + 3, y + 4, x + 4, y + 6, BADGE_COLOR);
    }

    /** The 12x12 picture of a mode. For the Selected mode that is the selected food, or a hand if that slot is empty. */
    private void drawModeIcon(GuiGraphicsExtractor graphics, LunchBoxData.Mode mode, int x, int y) {
        ItemStack selected = data().get(data().selected());
        if (mode == LunchBoxData.Mode.SELECTED && !selected.isEmpty()) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(0.75f, 0.75f); // 16 -> 12
            graphics.item(selected, 0, 0);
            graphics.pose().popMatrix();
        } else if (mode == LunchBoxData.Mode.HUNGER) {
            drawShank(graphics, x + 2, y + 1, 2);
        } else {
            Identifier icon = ToolLeveling.id("lunch_box/mode_" + mode.getSerializedName());
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon, x + 1, y, 11, 11);
        }
    }

    // ---------------- Our own controls ----------------

    /** Opens and closes the side panel, and shows the mode. */
    private class PanelButton extends AbstractButton {

        /** The mode in the tooltip. */
        private LunchBoxData.Mode shownMode;

        PanelButton() {
            super(leftPos + PANEL_BUTTON_X, topPos + PANEL_BUTTON_Y, PANEL_BUTTON_SIZE, PANEL_BUTTON_SIZE,
                    LunchBoxClient.text(panelOpen() ? "panel_hide" : "panel_show"));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            switchPanel();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            LunchBoxData.Mode mode = data().mode();
            if (mode != shownMode) {
                shownMode = mode;
                setTooltip(Tooltip.create(Component.empty().append(getMessage()).append("\n")
                        .append(LunchBoxClient.text("mode", mode.label()).withStyle(ChatFormatting.GRAY))));
            }
            drawModeIcon(graphics, mode, getX() + 1, getY() + 1);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** A tab on top of the side panel: Eat or Refill. The chosen one is joined to the panel. */
    private class PanelTab extends AbstractButton {

        private final boolean refill;
        private final ItemStack icon;

        PanelTab(boolean refill, int x, int width) {
            super(x, topPos + TABS_Y, width, refill == restockPage ? TAB_HEIGHT : -TABS_Y, RestockControls.text(refill ? "refill_tab" : "eat_tab"));
            this.refill = refill;
            icon = new ItemStack(refill ? Items.HOPPER : Items.COOKED_BEEF);
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (refill == restockPage) return;
            restockPage = refill;
            rebuildWidgets();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean chosen = refill == restockPage;
            int x = getX(), y = getY(), width = getWidth();
            int height = -TABS_Y + (chosen ? 3 : 0); // the chosen one covers the edge of the panel
            int face = chosen ? 0xFFC6C6C6 : isHoveredOrFocused() ? 0xFF9E9E9E : 0xFF8B8B8B;
            Steel.rect(graphics, x + 1, y, width - 2, 1, 0xFF000000);
            Steel.rect(graphics, x, y + 1, width, -TABS_Y - 1 + (chosen ? 2 : 0), 0xFF000000);
            Steel.rect(graphics, x + 1, y + 1, width - 2, height - 1, 0xFF555555);
            Steel.rect(graphics, x + 1, y + 1, width - 3, height - 1, chosen ? 0xFFFFFFFF : 0xFFB0B0B0);
            Steel.rect(graphics, x + 3, y + 3, width - 5, height - 3, face);
            graphics.item(icon, x + 5, y + 4);
            graphics.text(font, getMessage(), x + 24, y + 8, TEXT_COLOR, false);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** One of the five modes in the side panel. */
    private class ModeButton extends AbstractButton {

        private final LunchBoxData.Mode mode;

        ModeButton(LunchBoxData.Mode mode, int x, int y) {
            super(x, y, PANEL_INNER, MODE_HEIGHT, mode.label());
            this.mode = mode;
            setTooltip(Tooltip.create(mode.description()));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(LunchBoxItem.SET_MODE, mode.ordinal());
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int chosenMode = data().mode().ordinal();
            boolean chosen = chosenMode == mode.ordinal();
            if (chosen) {
                // The handle sticks out by one pixel on every side.
                Steel.knob(graphics, getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2, true, isHoveredOrFocused());
            } else {
                if (isHoveredOrFocused()) Steel.rect(graphics, getX() + 1, getY() + 1, getWidth() - 2, getHeight() - 1, Steel.RIDGE);
                // A line above it, but not at the top of the list or right under the handle.
                if (mode.ordinal() > 0 && mode.ordinal() != chosenMode + 1) {
                    Steel.rect(graphics, getX() + 1, getY(), getWidth() - 2, 1, Steel.SLOT_LOW);
                }
            }
            drawModeIcon(graphics, mode, getX() + 3, getY() + 2);
            graphics.text(font, mode.label(), getX() + 19, getY() + 4, chosen ? Steel.INK : Steel.PALE, !chosen);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** Reuses the same switch widget for both automatic-eating settings. */
    private class BasketSwitch extends AbstractButton {
        private final boolean fill;

        BasketSwitch(int x, int y, boolean fill) {
            super(x, y, IronSwitch.WIDTH, IronSwitch.HEIGHT, LunchBoxClient.text(fill ? "fill_to_full" : "auto"));
            this.fill = fill;
        }

        private boolean on() {
            return fill ? data().fillToFull() : data().autoEat();
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(fill ? LunchBoxItem.SET_FILL_TO_FULL : LunchBoxItem.SET_AUTO_EAT, on() ? 0 : 1);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            IronSwitch.draw(graphics, getX(), getY(), on(), active, isHoveredOrFocused());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** Nine shanks. Click one, or drag over them, to choose at how many shanks automatic eating starts. */
    private class ShankBar extends AbstractWidget {

        /** What we last asked the server for, so dragging doesn't send the same number again and again. */
        private int asked;

        ShankBar(int x, int y) {
            super(x, y, PANEL_INNER, SHANKS_HEIGHT, LunchBoxClient.text("auto"));
        }

        private int shankAt(double mouseX) {
            return Mth.clamp((int) ((mouseX - getX()) / SHANK_WIDTH) + 1, 1, 9);
        }

        private void choose(int shanks) {
            if (shanks == asked) return;
            asked = shanks;
            send(LunchBoxItem.SET_THRESHOLD, shanks * 2);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            asked = 0;
            choose(shankAt(event.x()));
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
            choose(shankAt(event.x()));
        }

        /** With the keyboard: left and right. */
        @Override
        public boolean keyPressed(KeyEvent event) {
            if (!active || !event.isLeft() && !event.isRight()) return false;
            asked = 0;
            choose(Mth.clamp(LunchBoxItem.threshold(box()) / 2 + (event.isRight() ? 1 : -1), 1, 9));
            return true;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int points = LunchBoxItem.threshold(box());
            drawInset(graphics, getX(), getY(), getWidth(), getHeight(), INSET_COLOR);
            if (active && isHovered()) {
                int x = getX() + (shankAt(mouseX) - 1) * SHANK_WIDTH;
                graphics.fill(Math.max(x, getX() + 1), getY() + 1, Math.min(x + SHANK_WIDTH, getRight() - 1), getBottom() - 1, 0x60FFFFFF);
            }
            for (int shank = 0; shank < 9; shank++) {
                drawShank(graphics, getX() + 1 + shank * SHANK_WIDTH, getY() + (SHANKS_HEIGHT - 9) / 2, points - shank * 2);
            }
            if (!active || !data().autoEat()) {
                graphics.fill(getX() + 1, getY() + 1, getRight() - 1, getBottom() - 1, SHANKS_OFF_COLOR);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
