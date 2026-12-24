package com.dhtdesign.toolleveling.client.lunchbox;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.FoodRules;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxData;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxMenu;
import com.dhtdesign.toolleveling.network.lunchbox.LunchBoxPayload;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The window of both Lunch Boxes, opened with sneak + right-click. From top to bottom: the food slots with a padlock
 * under each one, the food that is eaten next, the mode, automatic eating (Advanced Lunch Box only) and the inventory.
 * The food eaten next has a yellow border. Same look as Tool Settings and the Void Filter window.
 * The controls only ask the server to change something. They follow when the server sends the box back.
 */
public class LunchBoxScreen extends AbstractContainerScreen<LunchBoxMenu> {

    private static final int PANEL_WIDTH = 176;
    private static final int LEFT = 8;
    private static final int ROW_WIDTH = PANEL_WIDTH - 2 * LEFT;
    private static final int LOCK_Y = 37;
    private static final int LOCK_HEIGHT = 11;
    private static final int INFO_Y = 50;
    private static final int INFO_HEIGHT = 27;
    private static final int ARROW_WIDTH = 12;
    private static final int MODE_Y = 80;
    private static final int AUTO_Y = 100;
    private static final int CONTROL_HEIGHT = 16;
    private static final int SWITCH_WIDTH = 20;
    private static final int SWITCH_HEIGHT = 10;
    /** From the top of the inventory slots to the Done button, and to the bottom of the window. */
    private static final int DONE_BELOW = 81;
    private static final int HEIGHT_BELOW = DONE_BELOW + CONTROL_HEIGHT + 7;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    private static final int EDGE_TOP = 4;
    private static final int MIDDLE_HEIGHT = 12;
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int GRAY = 0xFF707070;
    private static final int GREEN = 0xFF1E9E3A;
    private static final int OFF_COLOR = 0xFF4A4A4A;
    private static final int BAR_COLOR = 0xFFA5A5A5;
    private static final int NEXT_COLOR = 0xFFFFD83D;
    private static final int LOCKED_COLOR = 0xFFC27A00;
    private static final int PROTECTED_COLOR = 0xFF9A3FD0;

    private Button previous;
    private Button next;
    private Button mode;

    public LunchBoxScreen(LunchBoxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, PANEL_WIDTH, menu.inventoryY() + HEIGHT_BELOW);
        inventoryLabelY = menu.inventoryY() - 11;
    }

    private ItemStack box() {
        return menu.box();
    }

    private LunchBoxData data() {
        return LunchBoxItem.data(box());
    }

    private static void send(int setting, int value) {
        ClientPacketDistributor.sendToServer(new LunchBoxPayload(LunchBoxPayload.OPEN_BOX, 0, setting, value));
    }

    // ---------------- Controls ----------------

    @Override
    protected void init() {
        super.init();
        for (int slot = 0; slot < menu.foodSlots(); slot++) addRenderableWidget(new LockButton(slot));

        int arrowY = topPos + INFO_Y + (INFO_HEIGHT - CONTROL_HEIGHT) / 2;
        previous = addRenderableWidget(Button.builder(Component.literal("<"), button -> selectNeighbour(1))
                .bounds(leftPos + LEFT, arrowY, ARROW_WIDTH, CONTROL_HEIGHT).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"), button -> selectNeighbour(-1))
                .bounds(leftPos + LEFT + ROW_WIDTH - ARROW_WIDTH, arrowY, ARROW_WIDTH, CONTROL_HEIGHT).build());
        previous.setTooltip(Tooltip.create(LunchBoxClient.text("select_other")));
        next.setTooltip(Tooltip.create(LunchBoxClient.text("select_other")));

        mode = addRenderableWidget(Button.builder(Component.empty(), button -> nextMode())
                .bounds(leftPos + LEFT, topPos + MODE_Y, ROW_WIDTH, CONTROL_HEIGHT).build());

        if (menu.advanced()) {
            boolean allowed = ToolConfig.LUNCH_BOX_AUTO_EAT_ENABLED.get();
            ThresholdSlider slider = addRenderableWidget(new ThresholdSlider(leftPos + LEFT, topPos + AUTO_Y));
            AutoEatSwitch toggle = addRenderableWidget(new AutoEatSwitch(
                    leftPos + LEFT + ROW_WIDTH - SWITCH_WIDTH, topPos + AUTO_Y));
            slider.active = allowed;
            toggle.active = allowed;
            Tooltip hint = Tooltip.create(LunchBoxClient.text(allowed ? "auto_hint" : "auto_disabled"));
            slider.setTooltip(hint);
            toggle.setTooltip(hint);
        }

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(leftPos + LEFT, topPos + menu.inventoryY() + DONE_BELOW, ROW_WIDTH, CONTROL_HEIGHT).build());
        updateControls();
    }

    private void selectNeighbour(int direction) {
        int slot = LunchBoxClient.neighbour(data(), LunchBoxClient.nextSlot(box()), direction);
        if (slot >= 0) send(LunchBoxItem.SELECT_SLOT, slot);
    }

    private void nextMode() {
        send(LunchBoxItem.SET_MODE, (data().mode().ordinal() + 1) % LunchBoxData.Mode.values().length);
    }

    /** What the mode button says when it was last updated. */
    private LunchBoxData.Mode shownMode;

    private void updateControls() {
        LunchBoxData data = data();
        previous.active = !data.isEmpty();
        next.active = !data.isEmpty();
        if (shownMode != data.mode() || mode.getMessage().getString().isEmpty()) {
            shownMode = data.mode();
            mode.setMessage(LunchBoxClient.text("mode", shownMode.label()));
            mode.setTooltip(Tooltip.create(shownMode.description()));
        }
    }

    @Override
    protected void containerTick() {
        updateControls();
    }

    // ---------------- Drawing ----------------

    /** The normal Minecraft window with the item slots on it. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int bottomEdge = topPos + imageHeight - EDGE_BOTTOM;
        drawPanelPart(graphics, topPos, 0, EDGE_TOP);
        for (int y = topPos + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE_BOTTOM);

        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1,
                    LunchBoxMenu.SLOT, LunchBoxMenu.SLOT);
        }
        int infoX = leftPos + LEFT + ARROW_WIDTH + 2;
        graphics.fill(infoX, topPos + INFO_Y, infoX + ROW_WIDTH - 2 * ARROW_WIDTH - 4, topPos + INFO_Y + INFO_HEIGHT, BAR_COLOR);
    }

    private void drawPanelPart(GuiGraphicsExtractor graphics, int y, int textureY, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, leftPos, y, 0, textureY,
                PANEL_WIDTH, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** Text and the food's numbers. Drawn from the window's top left corner. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        LunchBoxData data = data();
        String count = data.totalCount() + " / " + menu.foodSlots() * 64;
        int countWidth = font.width(count);
        graphics.text(font, font.plainSubstrByWidth(title.getString(), ROW_WIDTH - countWidth - 6), LEFT, 6, TEXT_COLOR, false);
        graphics.text(font, count, LEFT + ROW_WIDTH - countWidth, 6, GRAY, false);
        graphics.text(font, playerInventoryTitle, LEFT, inventoryLabelY, TEXT_COLOR, false);
        drawNextFood(graphics, data);
    }

    /** "Next: Steak", its shanks and its saturation. */
    private void drawNextFood(GuiGraphicsExtractor graphics, LunchBoxData data) {
        int x = LEFT + ARROW_WIDTH + 5;
        int width = ROW_WIDTH - 2 * ARROW_WIDTH - 10;
        int slot = LunchBoxClient.nextSlot(box());
        if (slot < 0) {
            graphics.text(font, LunchBoxClient.text("nothing"), x, INFO_Y + 10, TEXT_COLOR, false);
            return;
        }
        ItemStack food = data.get(slot);
        String name = LunchBoxClient.text("next", food.getHoverName()).getString();
        graphics.text(font, font.plainSubstrByWidth(name, width), x, INFO_Y + 4, TEXT_COLOR, false);
        FoodProperties numbers = food.get(DataComponents.FOOD);
        if (numbers == null) return;
        int points = Math.min(20, numbers.nutrition());
        for (int shank = 0; shank * 2 < points; shank++) {
            Identifier sprite = Identifier.withDefaultNamespace(shank * 2 + 1 == points ? "hud/food_half" : "hud/food_full");
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("hud/food_empty"),
                    x + shank * 8, INFO_Y + 15, 9, 9);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x + shank * 8, INFO_Y + 15, 9, 9);
        }
        String saturation = LunchBoxClient.text("saturation", String.format(Locale.ROOT, "%.1f", numbers.saturation())).getString();
        graphics.text(font, saturation, x + width - font.width(saturation), INFO_Y + 16, TEXT_COLOR, false);
    }

    /** A yellow border around the food that is eaten next. */
    @Override
    protected void extractSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractSlots(graphics, mouseX, mouseY);
        int slot = LunchBoxClient.nextSlot(box());
        if (slot < 0 || slot >= menu.foodSlots()) return;
        Slot shown = menu.getSlot(slot);
        graphics.outline(shown.x - 1, shown.y - 1, LunchBoxMenu.SLOT, LunchBoxMenu.SLOT, NEXT_COLOR);
    }

    // ---------------- Our own controls ----------------

    /** The padlock under a food slot. */
    private class LockButton extends AbstractButton {

        private final int slot;
        private String shownHint = "";

        LockButton(int slot) {
            super(leftPos + menu.getSlot(slot).x, topPos + LOCK_Y, 16, LOCK_HEIGHT, LunchBoxClient.text("lock", slot + 1));
            this.slot = slot;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(LunchBoxItem.SWITCH_LOCK, slot);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            LunchBoxData data = data();
            boolean locked = data.isLocked(slot);
            boolean isProtected = !locked && FoodRules.isProtected(data.get(slot));
            String hint = locked ? "locked" : isProtected ? "protected" : "unlocked";
            if (!hint.equals(shownHint)) {
                shownHint = hint;
                setTooltip(Tooltip.create(LunchBoxClient.text(hint)));
            }
            int color = locked ? LOCKED_COLOR : isProtected ? PROTECTED_COLOR : GRAY;
            if (isHoveredOrFocused()) graphics.fill(getX(), getY(), getRight(), getBottom(), 0x60FFFFFF);
            LunchBoxClient.drawPadlock(graphics, getX() + 5, getY() + 1, locked || isProtected, color);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** Automatic eating on or off. Looks like the switches in Tool Settings. */
    private class AutoEatSwitch extends AbstractButton {

        AutoEatSwitch(int x, int y) {
            super(x, y, SWITCH_WIDTH, CONTROL_HEIGHT, LunchBoxClient.text("auto"));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(LunchBoxItem.SET_AUTO_EAT, data().autoEat() ? 0 : 1);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int x = getX();
            int y = getY() + (CONTROL_HEIGHT - SWITCH_HEIGHT) / 2;
            int right = x + SWITCH_WIDTH;
            int bottom = y + SWITCH_HEIGHT;
            if (!active) {
                LunchBoxClient.drawPadlock(graphics, x + (SWITCH_WIDTH - 7) / 2, y, true, GRAY);
                return;
            }
            boolean on = data().autoEat();
            graphics.fill(x, y, right, bottom, 0xFF373737);
            graphics.fill(x + 1, y + 1, right, bottom, 0xFFFFFFFF);
            graphics.fill(x + 1, y + 1, right - 1, bottom - 1, 0xFF8B8B8B);
            if (isHoveredOrFocused()) graphics.outline(x, y, SWITCH_WIDTH, SWITCH_HEIGHT, 0xFFFFFFFF);
            int knobX = on ? right - 9 : x + 1;
            int color = on ? GREEN : OFF_COLOR;
            graphics.fill(knobX + 1, y + 1, knobX + 7, y + 9, color);
            graphics.fill(knobX, y + 2, knobX + 8, y + 8, color);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** At how many shanks (1 to 9) automatic eating starts. */
    private class ThresholdSlider extends AbstractSliderButton {

        private int points = LunchBoxItem.threshold(box());

        ThresholdSlider(int x, int y) {
            super(x, y, ROW_WIDTH - SWITCH_WIDTH - 4, CONTROL_HEIGHT, Component.empty(), 0);
            value = Math.clamp((points / 2.0 - 1) / 8, 0, 1);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(LunchBoxClient.text("auto_at", LunchBoxClient.shanks(points)));
        }

        @Override
        protected void applyValue() {
            int shanks = 1 + (int) Math.round(value * 8);
            if (shanks * 2 == points) return;
            points = shanks * 2;
            send(LunchBoxItem.SET_THRESHOLD, points);
        }
    }
}
