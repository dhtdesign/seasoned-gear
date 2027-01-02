package com.dhtdesign.toolleveling.client.repair;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.IronSwitch;
import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.repair.RepairKitPayload;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.repair.RepairKitMenu;
import com.dhtdesign.toolleveling.repair.RepairKitSettings;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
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
import net.minecraft.util.FormattedCharSequence;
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
 * It looks like Tool Settings. At the top the kit, what is stored in it and a slider with two pages:
 * - Charging: the inventory, 9 slots for materials and the Charge button. Shown when the window opens.
 *   Pointing at an item tells how much durability it gives.
 * - Settings: a box for each of the three categories, in the order they are repaired, and blue boxes for the mode, the reserve and the messages.
 *   Click a category to switch it on or off, its percentage to change the threshold, and its arrows to change the order.
 * The controls only ask the server to change something. They follow when the server sends the kit back.
 */
public class RepairKitScreen extends AbstractContainerScreen<RepairKitMenu> {

    private static final int WINDOW_WIDTH = 264;
    private static final int WINDOW_HEIGHT = 186;
    private static final int LEFT = 8;
    private static final int RIGHT = WINDOW_WIDTH - LEFT;

    // The top
    private static final int ITEM_BOX = 60;
    private static final int HEADER_X = 76;
    private static final int HEADER_WIDTH = RIGHT - HEADER_X;
    private static final int STORED_Y = 21;
    private static final int BAR_Y = 33;
    private static final int TABS_Y = 45;
    private static final int TAB_HEIGHT = 16;
    private static final int HEADINGS_Y = 74;

    // Settings
    private static final int ROWS_Y = 84;
    private static final int ROW_SPACING = 26;
    private static final int ROW_HEIGHT = 25;
    private static final int CATEGORY_WIDTH = 136;
    private static final int THRESHOLD_X = LEFT + 92;
    private static final int THRESHOLD_WIDTH = 27;
    private static final int ARROWS_X = LEFT + CATEGORY_WIDTH - 15;
    private static final int OPTIONS_X = 150;
    private static final int OPTIONS_WIDTH = RIGHT - OPTIONS_X;
    private static final int SWITCH_Y = 164;

    // Charging
    private static final int CHARGE_BUTTON_Y = 161;
    private static final int CHARGE_BUTTON_X = 178;
    private static final int CHARGE_BUTTON_WIDTH = RIGHT - CHARGE_BUTTON_X;
    private static final int CHARGE_MIDDLE = RepairKitMenu.CHARGE_X - 1 + RepairKitMenu.CHARGE_COLUMNS * RepairKitMenu.SLOT / 2;
    private static final int ADDS_Y = RepairKitMenu.CHARGE_Y + 3 * RepairKitMenu.SLOT;

    /** The thresholds you get by clicking. Scrolling goes in steps of 5. */
    private static final List<Integer> THRESHOLDS = List.of(10, 25, 50, 75, 90);

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private static final int TEXT_COLOR = WindowParts.TEXT_COLOR;
    private static final int GRAY = WindowParts.HEADING_COLOR;

    /** The page that is shown. Charging first, unless the server turned it off. */
    private boolean charging;
    private Button chargeButton;

    public RepairKitScreen(RepairKitMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WINDOW_WIDTH, WINDOW_HEIGHT);
        charging = !menu.isAdvanced() || menu.chargingAllowed();
    }

    @EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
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
        if (menu.isAdvanced()) {
            addRenderableWidget(new Tab(true));
            addRenderableWidget(new Tab(false));
        } else charging = true;
        if (charging) {
            chargeButton = addRenderableWidget(Button.builder(text("charge"), button -> send(RepairKitMenu.CHARGE, 0, 0))
                    .bounds(leftPos + CHARGE_BUTTON_X, topPos + CHARGE_BUTTON_Y, CHARGE_BUTTON_WIDTH, 18).build());
            chargeButton.setTooltip(Tooltip.create(text("only_fits")));
            containerTick();
            return;
        }
        int categories = RepairKitSettings.Category.values().length;
        for (int place = 0; place < categories; place++) {
            // The box first: the percentage and the arrows are drawn on top of it.
            addRenderableWidget(new CategoryBox(place));
            addRenderableWidget(new ThresholdButton(place));
            if (place > 0) addRenderableWidget(new MoveButton(place, true));
            if (place < categories - 1) addRenderableWidget(new MoveButton(place, false));
        }
        addRenderableWidget(new ModeBox());
        addRenderableWidget(new ReserveBox());
        addRenderableWidget(new MessagesBox());
        addRenderableWidget(new AutoSwitch());
        addRenderableWidget(new CounterSwitch());
    }

    private void showTab(boolean chargingTab) {
        charging = chargingTab;
        rebuildWidgets();
    }

    @Override
    protected void containerTick() {
        if (chargeButton != null) chargeButton.active = menu.chargingAllowed() && menu.durabilityToAdd() > 0;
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

    /** The normal Minecraft window with the kit in it. With the item slots on the Charging page. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        WindowParts.window(graphics, leftPos, topPos, WINDOW_WIDTH, WINDOW_HEIGHT);
        WindowParts.itemBox(graphics, leftPos + LEFT, topPos + LEFT, ITEM_BOX, menu.kit(), 3);
        WindowParts.xpBar(graphics, leftPos + HEADER_X, topPos + BAR_Y, HEADER_WIDTH,
                RepairKitItem.getStored(menu.kit()) / (float) RepairKitItem.capacity(menu.kit()));
        if (menu.isAdvanced()) WindowParts.slider(graphics, leftPos + HEADER_X, topPos + TABS_Y, HEADER_WIDTH, TAB_HEIGHT);
        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, leftPos + slot.x - 1, topPos + slot.y - 1,
                    RepairKitMenu.SLOT, RepairKitMenu.SLOT);
        }
    }

    /** The texts outside the boxes. Drawn from the window's top left corner. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, font.plainSubstrByWidth(title.getString(), HEADER_WIDTH), HEADER_X, 9, TEXT_COLOR, false);
        drawStored(graphics);
        if (!charging) {
            graphics.text(font, text("repairs"), LEFT, HEADINGS_Y, GRAY, false);
            graphics.text(font, text("options"), OPTIONS_X, HEADINGS_Y, GRAY, false);
            graphics.text(font, text("auto_label"), LEFT, SWITCH_Y + 3, TEXT_COLOR, false);
            graphics.text(font, text("counter_label"), OPTIONS_X, SWITCH_Y + 3, TEXT_COLOR, false);
            return;
        }
        graphics.text(font, playerInventoryTitle, LEFT, HEADINGS_Y, GRAY, false);
        WindowParts.centered(graphics, font, text("materials"), CHARGE_MIDDLE, HEADINGS_Y, GRAY);
        int adds = menu.durabilityToAdd();
        boolean empty = menu.slots.subList(0, RepairKitMenu.CHARGE_SLOTS).stream().noneMatch(Slot::hasItem);
        Component line = adds > 0 || empty ? text("adds", RepairKitItem.number(adds)) : text("nothing_fits");
        // "Nothing here fits" takes two lines.
        List<FormattedCharSequence> lines = font.split(line, CHARGE_BUTTON_WIDTH);
        int y = ADDS_Y + (lines.size() > 1 ? 1 : 6);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            graphics.text(font, lines.get(i), CHARGE_MIDDLE - font.width(lines.get(i)) / 2, y + i * 10, adds > 0 ? WindowParts.GREEN_TEXT_COLOR : GRAY, false);
        }
    }

    /** "24,970 / 25,000" and "99.8%". */
    private void drawStored(GuiGraphicsExtractor graphics) {
        int stored = RepairKitItem.getStored(menu.kit());
        int capacity = RepairKitItem.capacity(menu.kit());
        graphics.text(font, RepairKitItem.number(stored) + " / " + RepairKitItem.number(capacity), HEADER_X, STORED_Y, WindowParts.GREEN_TEXT_COLOR, false);
        String percent = (long) (stored * 1000.0 / capacity) / 10.0 + "%"; // rounded down, so 100% is really full
        graphics.text(font, percent, RIGHT - font.width(percent), STORED_Y, GRAY, false);
    }

    /** Items on the Charging page say below their name what one of them gives, and what the whole stack gives. */
    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = new ArrayList<>(super.getTooltipFromContainerItem(stack));
        if (charging) lines.addAll(Math.min(1, lines.size()), chargeLines(stack));
        return lines;
    }

    private static List<Component> chargeLines(ItemStack stack) {
        int each = RepairKitItem.durabilityFor(stack);
        if (each <= 0) return List.of(text("item_unusable").withStyle(ChatFormatting.RED));
        Component one = text("item_gives", RepairKitItem.number(each)).withStyle(ChatFormatting.GREEN);
        if (stack.getCount() == 1) return List.of(one);
        return List.of(one, text("stack_gives", stack.getCount(), RepairKitItem.number(each * stack.getCount())).withStyle(ChatFormatting.GREEN));
    }

    /** False for held items with a loose kit: that only repairs armor and the tools in the belt. */
    private boolean works(RepairKitSettings.Category category) {
        return menu.isInBelt() || category != RepairKitSettings.Category.HELD;
    }

    private static ItemStack icon(RepairKitSettings.Category category) {
        return new ItemStack(switch (category) {
            case ARMOR -> Items.IRON_CHESTPLATE;
            case HELD -> Items.IRON_SWORD;
            case TOOL_BELT -> ModItems.TOOL_BELT.get();
        });
    }

    // ---------------- Our own controls ----------------

    /** A button that draws itself, with text that can change while it is shown. */
    private abstract class KitButton extends AbstractButton {

        private Component shownTooltip;

        /** x and y are counted from the window's top left corner. */
        KitButton(int x, int y, int width, int height) {
            super(leftPos + x, topPos + y, width, height, Component.empty());
        }

        abstract Component label();

        /** Null for no tooltip. */
        abstract Component hint();

        abstract void draw(GuiGraphicsExtractor graphics, Component label, boolean hovered);

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            Component label = label();
            setMessage(label);
            Component hint = hint();
            if (hint != null && !hint.equals(shownTooltip)) {
                shownTooltip = hint;
                setTooltip(Tooltip.create(hint));
            }
            // After a click a button keeps the focus. Only show that to players who use the keyboard.
            boolean focused = isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard();
            draw(graphics, label, active && (isHovered() || focused));
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** One half of the slider at the top. */
    private class Tab extends KitButton {
        private final boolean chargingTab;

        Tab(boolean chargingTab) {
            super(HEADER_X + (chargingTab ? 0 : HEADER_WIDTH / 2), TABS_Y, HEADER_WIDTH / 2, TAB_HEIGHT);
            this.chargingTab = chargingTab;
            active = !chargingTab || menu.chargingAllowed();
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
        void draw(GuiGraphicsExtractor graphics, Component label, boolean hovered) {
            WindowParts.sliderPart(graphics, font, label, getX(), getY(), getWidth(), getHeight(), charging == chargingTab, active, hovered);
        }

        @Override
        public void onPress(InputWithModifiers input) {
            if (charging != chargingTab) showTab(chargingTab);
        }
    }

    /** A category: green = on, red = off, gray = the kit can't do it now. The box is wider than the part that switches it. */
    private class CategoryBox extends KitButton {
        private final int place;

        CategoryBox(int place) {
            super(LEFT, ROWS_Y + place * ROW_SPACING, THRESHOLD_X - LEFT, ROW_HEIGHT);
            this.place = place;
        }

        private RepairKitSettings.Rule rule() {
            return settings().rules().get(place);
        }

        @Override
        Component label() {
            return rule().category().label();
        }

        @Override
        Component hint() {
            RepairKitSettings.Category category = rule().category();
            MutableComponent hint = text("category." + category.getSerializedName() + ".description");
            if (!works(category)) hint.append("\n").append(text("only_in_belt").withStyle(ChatFormatting.YELLOW));
            return hint.append("\n").append(text(rule().on() ? "click_disable" : "click_enable").withStyle(ChatFormatting.GRAY));
        }

        @Override
        void draw(GuiGraphicsExtractor graphics, Component label, boolean hovered) {
            boolean on = rule().on();
            boolean works = works(rule().category());
            WindowParts.box(graphics, getX(), getY(), CATEGORY_WIDTH, getHeight(),
                    !on ? WindowParts.RED_BOX : works ? WindowParts.GREEN_BOX : WindowParts.GRAY_BOX, hovered);
            graphics.item(icon(rule().category()), getX() + 4, getY() + 4);
            graphics.text(font, label, getX() + 24, getY() + 4, TEXT_COLOR, false);
            graphics.text(font, text(!on ? "disabled" : works ? "enabled" : "not_in_use"), getX() + 24, getY() + 14,
                    !on ? WindowParts.RED_TEXT_COLOR : works ? WindowParts.GREEN_TEXT_COLOR : WindowParts.GRAY_TEXT_COLOR, false);
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.SWITCH_CATEGORY, place, 0);
        }
    }

    /** The percentage in a category's box. */
    private class ThresholdButton extends KitButton {
        private final int place;

        ThresholdButton(int place) {
            super(THRESHOLD_X, ROWS_Y + place * ROW_SPACING + 5, THRESHOLD_WIDTH, 15);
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

        @Override
        void draw(GuiGraphicsExtractor graphics, Component label, boolean hovered) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), 0x20000000);
            if (hovered) graphics.outline(getX(), getY(), getWidth(), getHeight(), 0xFFFFFFFF);
            WindowParts.centered(graphics, font, label, getX() + getWidth() / 2 + 1, getY() + 4, TEXT_COLOR);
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

    /** The small arrows: trade places with the category above or below. */
    private class MoveButton extends KitButton {
        private final int place;
        private final boolean up;

        MoveButton(int place, boolean up) {
            super(ARROWS_X, ROWS_Y + place * ROW_SPACING + (up ? 3 : 13), 13, 9);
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
        void draw(GuiGraphicsExtractor graphics, Component label, boolean hovered) {
            int color = hovered ? 0xFFFFFFFF : TEXT_COLOR;
            for (int row = 0; row < 4; row++) {
                int half = up ? row : 3 - row;
                graphics.fill(getX() + 6 - half, getY() + 3 + row, getX() + 7 + half, getY() + 4 + row, color);
            }
        }

        /** Moving down is the same as moving the one below up. */
        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.MOVE_UP, up ? place : place + 1, 0);
        }
    }

    /** A blue box with a name and below it the choice. A click goes to the next one, and Shift + click back. */
    private abstract class OptionBox extends KitButton {
        private final String name;

        OptionBox(int place, String name) {
            super(OPTIONS_X, ROWS_Y + place * ROW_SPACING, OPTIONS_WIDTH, ROW_HEIGHT);
            this.name = name;
        }

        abstract void choose(int step);

        static MutableComponent withClickHint(MutableComponent hint) {
            return hint.append("\n").append(text("click_next").withStyle(ChatFormatting.GRAY));
        }

        @Override
        void draw(GuiGraphicsExtractor graphics, Component label, boolean hovered) {
            WindowParts.box(graphics, getX(), getY(), getWidth(), getHeight(), WindowParts.BLUE_BOX, hovered);
            graphics.text(font, text(name), getX() + 5, getY() + 4, TEXT_COLOR, false);
            graphics.text(font, label, getX() + 5, getY() + 14, WindowParts.BLUE_TEXT_COLOR, false);
        }

        @Override
        public void onPress(InputWithModifiers input) {
            choose(input.hasShiftDown() ? -1 : 1);
        }
    }

    private class ModeBox extends OptionBox {
        ModeBox() {
            super(0, "mode_label");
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
            return withClickHint(text("mode." + mode.getSerializedName() + ".description", Math.round(number * 100)));
        }

        @Override
        void choose(int step) {
            send(RepairKitMenu.SET_MODE, 0, Math.floorMod(settings().mode().ordinal() + step, RepairKitSettings.Mode.values().length));
        }
    }

    private class ReserveBox extends OptionBox {
        ReserveBox() {
            super(1, "reserve_label");
        }

        /** A reserve from the config that isn't in the list just shows its number. */
        @Override
        Component label() {
            int reserve = settings().reserve();
            return RepairKitSettings.RESERVES.contains(reserve) ? text("reserve." + reserve) : Component.literal(RepairKitItem.number(reserve));
        }

        @Override
        Component hint() {
            return withClickHint(text("reserve.description"));
        }

        @Override
        void choose(int step) {
            List<Integer> choices = RepairKitSettings.RESERVES;
            send(RepairKitMenu.SET_RESERVE, 0, choices.get(Math.floorMod(choices.indexOf(settings().reserve()) + step, choices.size())));
        }
    }

    private class MessagesBox extends OptionBox {
        MessagesBox() {
            super(2, "messages_label");
        }

        @Override
        Component label() {
            return settings().messages().label();
        }

        @Override
        Component hint() {
            return withClickHint(text("messages." + settings().messages().getSerializedName() + ".description"));
        }

        @Override
        void choose(int step) {
            send(RepairKitMenu.SET_MESSAGES, 0, Math.floorMod(settings().messages().ordinal() + step, RepairKitSettings.Messages.values().length));
        }
    }

    /** A small switch at the bottom, at the right end of its column. extractLabels draws the text in front of it. */
    private abstract class Switch extends KitButton {
        Switch(int columnRight) {
            super(columnRight - IronSwitch.WIDTH, SWITCH_Y, IronSwitch.WIDTH, IronSwitch.HEIGHT);
        }

        abstract boolean isOn();

        @Override
        void draw(GuiGraphicsExtractor graphics, Component label, boolean hovered) {
            IronSwitch.draw(graphics, getX(), getY(), isOn(), active, hovered);
        }
    }

    /** All automatic repairs on or off. */
    private class AutoSwitch extends Switch {
        AutoSwitch() {
            super(LEFT + CATEGORY_WIDTH);
        }

        @Override
        boolean isOn() {
            return settings().auto();
        }

        @Override
        Component label() {
            return text("auto_label");
        }

        /** Also says how often the kit repairs, and what. */
        @Override
        Component hint() {
            return text("auto.description")
                    .append("\n").append(text("interval", RepairKitItem.intervalSeconds(menu.kit(), menu.isInBelt())).withStyle(ChatFormatting.GRAY))
                    .append("\n").append(text(menu.isInBelt() ? "broken_first" : "loose").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.SET_AUTO, 0, isOn() ? 0 : 1);
        }
    }

    /** The number next to the hotbar. */
    private class CounterSwitch extends Switch {
        CounterSwitch() {
            super(RIGHT);
            active = ToolConfig.ADVANCED_REPAIR_KIT_SHOW_HUD.get();
        }

        @Override
        boolean isOn() {
            return settings().counter();
        }

        @Override
        Component label() {
            return text("counter_label");
        }

        @Override
        Component hint() {
            return text(active ? "counter.description" : "counter_disabled");
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send(RepairKitMenu.SET_COUNTER, 0, isOn() ? 0 : 1);
        }
    }
}
