package com.dhtdesign.toolleveling.client.repair;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.repair.RepairKitPayload;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.repair.RepairKitMenu;
import com.dhtdesign.toolleveling.repair.RepairKitSettings;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The window of the Advanced Repair Kit, opened with a right-click on it in the Tool Belt, or with sneak + right-click.
 * At the top what is stored in the kit, and under it one of two tabs:
 * - Repair Settings: the three categories in the order they are repaired, the mode, the reserve, the messages and the counter.
 * - Charging: 9 slots for materials, the Charge button and the inventory.
 * The controls only ask the server to change something. They follow when the server sends the kit back.
 */
public class RepairKitScreen extends AbstractContainerScreen<RepairKitMenu> {

    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = RepairKitMenu.INVENTORY_Y + 82;
    private static final int LEFT = 8;
    private static final int INNER = WINDOW_WIDTH - 2 * LEFT;
    private static final int RIGHT = LEFT + INNER;

    private static final int AUTO_WIDTH = 48;
    private static final int STORED_Y = 19;
    private static final int STORED_HEIGHT = 25;
    private static final int TABS_Y = 47;
    private static final int TAB_HEIGHT = 15;
    private static final int SETTINGS_TAB_WIDTH = 92;
    private static final int CHARGING_TAB_WIDTH = INNER - SETTINGS_TAB_WIDTH - 2;

    // Repair Settings
    private static final int ROWS_Y = 65;
    private static final int ROW_HEIGHT = 19;
    private static final int ARROWS_X = RIGHT - 12;
    private static final int SWITCH_X = ARROWS_X - 23;
    private static final int THRESHOLD_X = SWITCH_X - 33;
    private static final int MODE_Y = 126;
    private static final int RESERVE_Y = 143;
    private static final int MESSAGES_Y = 160;
    private static final int COUNTER_Y = 178;
    private static final int CHOICE_X = 60;
    private static final int CHOICE_HEIGHT = 15;
    private static final int INFO_Y = 192;
    private static final int SWITCH_WIDTH = 20;
    private static final int SWITCH_HEIGHT = 10;

    // Charging
    private static final int MATERIALS_LABEL_Y = 67;
    private static final int CHARGE_BUTTON_Y = 100;
    private static final int CHARGE_BUTTON_WIDTH = 60;

    /** The thresholds you get by clicking. Scrolling goes in steps of 5. */
    private static final List<Integer> THRESHOLDS = List.of(10, 25, 50, 75, 90);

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
    private static final int INSET_COLOR = 0xFF8B8B8B;
    private static final int BUTTON_COLOR = 0xFFA5A5A5;
    private static final int HOVERED_COLOR = 0xFFBEBEBE;
    private static final int CHOSEN_COLOR = 0xFFDCDCDC;
    private static final int STORED_COLOR = 0xFFB0B0B0;
    private static final int BAR_COLOR = 0xFF55A834;
    private static final int BAR_EMPTY_COLOR = 0xFF555555;

    private boolean charging;
    private Button chargeButton;

    public RepairKitScreen(RepairKitMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WINDOW_WIDTH, WINDOW_HEIGHT);
    }

    @EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
    public static class Registration {
        @SubscribeEvent
        public static void registerScreen(RegisterMenuScreensEvent event) {
            event.register(ModMenus.REPAIR_KIT, RepairKitScreen::new);
        }
    }

    private static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.repair_kit." + key, values);
    }

    private RepairKitSettings settings() {
        return RepairKitItem.settings(menu.kit());
    }

    private static void send(int setting, int place, int value) {
        ClientPacketDistributor.sendToServer(new RepairKitPayload(setting, place, value));
    }

    // ---------------- Controls ----------------

    @Override
    protected void init() {
        super.init();
        menu.slotsShown = charging;
        chargeButton = null;
        addRenderableWidget(new AutoButton());
        addRenderableWidget(new Tab(false, LEFT, SETTINGS_TAB_WIDTH));
        addRenderableWidget(new Tab(true, RIGHT - CHARGING_TAB_WIDTH, CHARGING_TAB_WIDTH));
        if (charging) {
            chargeButton = addRenderableWidget(Button.builder(text("charge"), button -> send(RepairKitMenu.CHARGE, 0, 0))
                    .bounds(leftPos + RIGHT - CHARGE_BUTTON_WIDTH, topPos + CHARGE_BUTTON_Y, CHARGE_BUTTON_WIDTH, 18).build());
            chargeButton.setTooltip(Tooltip.create(text("only_fits")));
            containerTick();
            return;
        }
        for (int place = 0; place < RepairKitSettings.Category.values().length; place++) {
            addRenderableWidget(new ThresholdButton(place));
            addRenderableWidget(new CategorySwitch(place));
            if (place > 0) addRenderableWidget(new MoveButton(place, true));
            if (place < RepairKitSettings.Category.values().length - 1) addRenderableWidget(new MoveButton(place, false));
        }
        addRenderableWidget(new ModeButton());
        addRenderableWidget(new ReserveButton());
        addRenderableWidget(new MessagesButton());
        addRenderableWidget(new CounterSwitch());
    }

    private void showTab(boolean chargingTab) {
        charging = chargingTab;
        rebuildWidgets();
    }

    @Override
    protected void containerTick() {
        if (chargeButton != null) chargeButton.active = menu.durabilityToAdd() > 0;
    }

    /** Container windows don't pass the mouse wheel on to their buttons, so do that here. */
    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        for (GuiEventListener child : children()) {
            if (child instanceof ThresholdButton button && button.isMouseOver(x, y) && scrollY != 0) {
                button.step(scrollY > 0 ? 5 : -5);
                return true;
            }
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    // ---------------- Drawing ----------------

    /** The normal Minecraft window. With the item slots on the Charging tab. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int bottomEdge = topPos + WINDOW_HEIGHT - EDGE_BOTTOM;
        drawWindowPart(graphics, topPos, 0, EDGE_TOP);
        for (int y = topPos + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawWindowPart(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawWindowPart(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE_BOTTOM);
        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1,
                    RepairKitMenu.SLOT, RepairKitMenu.SLOT);
        }
        if (charging) return;
        for (int place = 0; place < RepairKitSettings.Category.values().length; place++) {
            drawInset(graphics, leftPos + LEFT, topPos + ROWS_Y + place * ROW_HEIGHT, INNER, ROW_HEIGHT - 1, STORED_COLOR);
        }
    }

    private void drawWindowPart(GuiGraphicsExtractor graphics, int y, int textureY, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, leftPos, y, 0, textureY,
                WINDOW_WIDTH, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** A sunken field with the same edges as an item slot. */
    private static void drawInset(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + width, y + height, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color);
    }

    /** Text and the bar. Drawn from the window's top left corner. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, font.plainSubstrByWidth(title.getString(), INNER - AUTO_WIDTH - 4), LEFT, 6, TEXT_COLOR, false);
        drawStored(graphics);
        if (charging) {
            graphics.text(font, text("materials"), LEFT, MATERIALS_LABEL_Y, TEXT_COLOR, false);
            int adds = menu.durabilityToAdd();
            boolean empty = menu.slots.subList(0, RepairKitMenu.CHARGE_SLOTS).stream().noneMatch(Slot::hasItem);
            Component line = adds > 0 || empty ? text("adds", RepairKitItem.number(adds)) : text("nothing_fits");
            graphics.text(font, line, LEFT, CHARGE_BUTTON_Y + 5, adds > 0 ? GREEN : GRAY, false);
            graphics.text(font, playerInventoryTitle, LEFT, RepairKitMenu.INVENTORY_Y - 11, TEXT_COLOR, false);
            return;
        }
        List<RepairKitSettings.Rule> rules = settings().rules();
        for (int place = 0; place < rules.size(); place++) drawRule(graphics, place, rules.get(place));
        graphics.text(font, text("mode_label"), LEFT, MODE_Y + 4, TEXT_COLOR, false);
        graphics.text(font, text("reserve_label"), LEFT, RESERVE_Y + 4, TEXT_COLOR, false);
        graphics.text(font, text("messages_label"), LEFT, MESSAGES_Y + 4, TEXT_COLOR, false);
        graphics.text(font, text("counter_label"), LEFT, COUNTER_Y + 1, TEXT_COLOR, false);
        graphics.text(font, text("interval", RepairKitItem.intervalSeconds(menu.kit(), menu.isInBelt())), LEFT, INFO_Y, GRAY, false);
        graphics.text(font, text(menu.isInBelt() ? "broken_first" : "loose"), LEFT, INFO_Y + 10, GRAY, false);
    }

    /** "24,970 / 25,000", "99.8%" and the green bar. */
    private void drawStored(GuiGraphicsExtractor graphics) {
        int stored = RepairKitItem.getStored(menu.kit());
        int capacity = RepairKitItem.capacity(menu.kit());
        drawInset(graphics, LEFT, STORED_Y, INNER, STORED_HEIGHT, STORED_COLOR);
        graphics.text(font, RepairKitItem.number(stored) + " / " + RepairKitItem.number(capacity), LEFT + 4, STORED_Y + 4, TEXT_COLOR, false);
        String percent = (long) (stored * 1000.0 / capacity) / 10.0 + "%"; // rounded down, so 100% is really full
        graphics.text(font, percent, RIGHT - 4 - font.width(percent), STORED_Y + 4, GRAY, false);
        int barWidth = INNER - 8;
        int barY = STORED_Y + 15;
        graphics.fill(LEFT + 4, barY, LEFT + 4 + barWidth, barY + 5, BAR_EMPTY_COLOR);
        graphics.fill(LEFT + 4, barY, LEFT + 4 + Math.round(barWidth * Math.min(1f, stored / (float) capacity)), barY + 5, BAR_COLOR);
    }

    /** False for held items with a loose kit: that only repairs armor and the tools in the belt. */
    private boolean works(RepairKitSettings.Category category) {
        return menu.isInBelt() || category != RepairKitSettings.Category.HELD;
    }

    private void drawRule(GuiGraphicsExtractor graphics, int place, RepairKitSettings.Rule rule) {
        int y = ROWS_Y + place * ROW_HEIGHT;
        int color = rule.on() && works(rule.category()) ? TEXT_COLOR : GRAY;
        graphics.text(font, place + 1 + ".", LEFT + 4, y + 5, color, false);
        graphics.pose().pushMatrix();
        graphics.pose().translate(LEFT + 15, y + 3);
        graphics.pose().scale(0.75f, 0.75f); // 16 -> 12
        graphics.item(icon(rule.category()), 0, 0);
        graphics.pose().popMatrix();
        graphics.text(font, rule.category().label(), LEFT + 30, y + 5, color, false);
    }

    private static ItemStack icon(RepairKitSettings.Category category) {
        return new ItemStack(switch (category) {
            case ARMOR -> Items.IRON_CHESTPLATE;
            case HELD -> Items.IRON_SWORD;
            case TOOL_BELT -> ModItems.TOOL_BELT.get();
        });
    }

    /** The name of a category in a row says what belongs to it. */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        for (int place = 0; !charging && place < RepairKitSettings.Category.values().length; place++) {
            if (!isHovering(LEFT, ROWS_Y + place * ROW_HEIGHT, THRESHOLD_X - LEFT - 2, ROW_HEIGHT - 1, mouseX, mouseY)) continue;
            RepairKitSettings.Category category = settings().rules().get(place).category();
            Component name = text("category." + category.getSerializedName() + ".description");
            if (works(category)) {
                graphics.setComponentTooltipForNextFrame(font, List.of(name), mouseX, mouseY);
            } else {
                graphics.setComponentTooltipForNextFrame(font, List.of(name, text("only_in_belt").withStyle(ChatFormatting.YELLOW)), mouseX, mouseY);
            }
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }

    // ---------------- Our own controls ----------------

    /** A flat button with text that can change while it is shown. */
    private abstract class FlatButton extends AbstractButton {

        private Component shownTooltip;

        /** x and y are counted from the window's top left corner. */
        FlatButton(int x, int y, int width, int height) {
            super(leftPos + x, topPos + y, width, height, Component.empty());
        }

        abstract Component label();

        /** Null for no tooltip. */
        abstract Component hint();

        boolean chosen() {
            return false;
        }

        int textColor() {
            return TEXT_COLOR;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            Component label = label();
            setMessage(label);
            updateTooltip();
            drawInset(graphics, getX(), getY(), getWidth(), getHeight(),
                    chosen() ? CHOSEN_COLOR : active && isHoveredOrFocused() ? HOVERED_COLOR : BUTTON_COLOR);
            graphics.text(font, label, getX() + (getWidth() - font.width(label)) / 2, getY() + (getHeight() - 7) / 2,
                    active ? textColor() : GRAY, false);
        }

        final void updateTooltip() {
            Component hint = hint();
            if (hint == null || hint.equals(shownTooltip)) return;
            shownTooltip = hint;
            setTooltip(Tooltip.create(hint));
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** A switch like the one for automatic eating in the Picnic Basket. */
    private abstract class Switch extends FlatButton {

        Switch(int x, int y) {
            super(x, y, SWITCH_WIDTH, SWITCH_HEIGHT);
        }

        abstract boolean isOn();

        @Override
        Component label() {
            return hint();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            setMessage(label());
            updateTooltip();
            int x = getX();
            int y = getY();
            drawInset(graphics, x, y, SWITCH_WIDTH, SWITCH_HEIGHT, INSET_COLOR);
            if (active && isHoveredOrFocused()) graphics.outline(x, y, SWITCH_WIDTH, SWITCH_HEIGHT, 0xFFFFFFFF);
            int knobX = isOn() ? getRight() - 9 : x + 1;
            int color = isOn() && active ? GREEN : OFF_COLOR;
            graphics.fill(knobX + 1, y + 1, knobX + 7, y + 9, color);
            graphics.fill(knobX, y + 2, knobX + 8, y + 8, color);
        }
    }

    /** All automatic repairs on or off. */
    private class AutoButton extends FlatButton {
        AutoButton() {
            super(RIGHT - AUTO_WIDTH, 3, AUTO_WIDTH, 14);
        }

        @Override
        Component label() {
            return text(settings().auto() ? "auto_on" : "auto_off");
        }

        @Override
        Component hint() {
            return text("auto.description");
        }

        @Override
        int textColor() {
            return settings().auto() ? GREEN : TEXT_COLOR;
        }

        @Override
        boolean chosen() {
            return settings().auto();
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.SET_AUTO, 0, settings().auto() ? 0 : 1);
        }
    }

    private class Tab extends FlatButton {
        private final boolean chargingTab;

        Tab(boolean chargingTab, int x, int width) {
            super(x, TABS_Y, width, TAB_HEIGHT);
            this.chargingTab = chargingTab;
            active = !chargingTab || RepairKitMenu.chargingAllowed();
        }

        @Override
        Component label() {
            return text(chargingTab ? "tab_charging" : "tab_settings");
        }

        @Override
        Component hint() {
            return active ? null : text("charging_disabled");
        }

        @Override
        boolean chosen() {
            return charging == chargingTab;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (charging != chargingTab) showTab(chargingTab);
        }
    }

    private class ThresholdButton extends FlatButton {
        private final int place;

        ThresholdButton(int place) {
            super(THRESHOLD_X, ROWS_Y + place * ROW_HEIGHT + 2, 30, 14);
            this.place = place;
        }

        private int threshold() {
            return settings().rules().get(place).threshold();
        }

        @Override
        Component label() {
            return Component.literal(threshold() + "%");
        }

        @Override
        Component hint() {
            return text("threshold", threshold());
        }

        /** The next value, or with Shift the previous one. After the last one it starts again. */
        @Override
        public void onPress(InputWithModifiers input) {
            int now = threshold();
            int chosen = input.hasShiftDown()
                    ? THRESHOLDS.reversed().stream().filter(value -> value < now).findFirst().orElse(THRESHOLDS.getLast())
                    : THRESHOLDS.stream().filter(value -> value > now).findFirst().orElse(THRESHOLDS.getFirst());
            send(RepairKitMenu.SET_THRESHOLD, place, chosen);
        }

        void step(int change) {
            send(RepairKitMenu.SET_THRESHOLD, place, Mth.clamp(threshold() + change, 5, 95));
        }
    }

    private class CategorySwitch extends Switch {
        private final int place;

        CategorySwitch(int place) {
            super(SWITCH_X, ROWS_Y + place * ROW_HEIGHT + 4);
            this.place = place;
        }

        @Override
        boolean isOn() {
            return settings().rules().get(place).on();
        }

        @Override
        Component hint() {
            return text("switch");
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.SWITCH_CATEGORY, place, 0);
        }
    }

    /** The small arrows: trade places with the category above or below. */
    private class MoveButton extends FlatButton {
        private final int place;
        private final boolean up;

        MoveButton(int place, boolean up) {
            super(ARROWS_X, ROWS_Y + place * ROW_HEIGHT + (up ? 1 : 9), 11, 8);
            this.place = place;
            this.up = up;
        }

        @Override
        Component label() {
            return hint();
        }

        @Override
        Component hint() {
            return text(up ? "move_up" : "move_down");
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            setMessage(label());
            updateTooltip();
            int color = isHoveredOrFocused() ? 0xFFFFFFFF : TEXT_COLOR;
            for (int row = 0; row < 4; row++) {
                int half = up ? row : 3 - row;
                graphics.fill(getX() + 5 - half, getY() + 2 + row, getX() + 6 + half, getY() + 3 + row, color);
            }
        }

        /** Moving down is the same as moving the one below up. */
        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.MOVE_UP, up ? place : place + 1, 0);
        }
    }

    private class ModeButton extends FlatButton {
        ModeButton() {
            super(CHOICE_X, MODE_Y, RIGHT - CHOICE_X, CHOICE_HEIGHT);
        }

        @Override
        Component label() {
            return settings().mode().label();
        }

        @Override
        Component hint() {
            RepairKitSettings.Mode mode = settings().mode();
            double number = switch (mode) {
                case FULL -> 1;
                case MAINTENANCE -> ToolConfig.ADVANCED_REPAIR_KIT_MAINTENANCE_INCREASE.get();
                case EMERGENCY -> ToolConfig.ADVANCED_REPAIR_KIT_EMERGENCY_TARGET.get();
            };
            return text("mode." + mode.getSerializedName() + ".description", Math.round(number * 100))
                    .append("\n").append(text("click_next").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            int modes = RepairKitSettings.Mode.values().length;
            send(RepairKitMenu.SET_MODE, 0, Math.floorMod(settings().mode().ordinal() + (input.hasShiftDown() ? -1 : 1), modes));
        }
    }

    private class ReserveButton extends FlatButton {
        ReserveButton() {
            super(CHOICE_X, RESERVE_Y, RIGHT - CHOICE_X, CHOICE_HEIGHT);
        }

        /** A reserve from the config that isn't in the list just shows its number. */
        @Override
        Component label() {
            int reserve = settings().reserve();
            return RepairKitSettings.RESERVES.contains(reserve) ? text("reserve." + reserve) : Component.literal(RepairKitItem.number(reserve));
        }

        @Override
        Component hint() {
            return text("reserve.description").append("\n").append(text("click_next").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            List<Integer> choices = RepairKitSettings.RESERVES;
            int next = Math.floorMod(choices.indexOf(settings().reserve()) + (input.hasShiftDown() ? -1 : 1), choices.size());
            send(RepairKitMenu.SET_RESERVE, 0, choices.get(next));
        }
    }

    private class MessagesButton extends FlatButton {
        MessagesButton() {
            super(CHOICE_X, MESSAGES_Y, RIGHT - CHOICE_X, CHOICE_HEIGHT);
        }

        @Override
        Component label() {
            return settings().messages().label();
        }

        @Override
        Component hint() {
            return text("messages." + settings().messages().getSerializedName() + ".description")
                    .append("\n").append(text("click_next").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            int choices = RepairKitSettings.Messages.values().length;
            send(RepairKitMenu.SET_MESSAGES, 0, Math.floorMod(settings().messages().ordinal() + (input.hasShiftDown() ? -1 : 1), choices));
        }
    }

    private class CounterSwitch extends Switch {
        CounterSwitch() {
            super(RIGHT - SWITCH_WIDTH, COUNTER_Y);
            active = ToolConfig.ADVANCED_REPAIR_KIT_SHOW_HUD.get();
        }

        @Override
        boolean isOn() {
            return settings().counter();
        }

        @Override
        Component hint() {
            return text(active ? "counter.description" : "counter_disabled");
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.SET_COUNTER, 0, settings().counter() ? 0 : 1);
        }
    }
}
