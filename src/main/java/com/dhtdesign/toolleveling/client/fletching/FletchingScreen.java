package com.dhtdesign.toolleveling.client.fletching;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.IronSwitch;
import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.client.utilityupgrade.RestockControls;
import com.dhtdesign.toolleveling.compat.recipeviewer.FletchingPage;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.fletching.FletchingMenu;
import com.dhtdesign.toolleveling.fletching.FletchingOptions;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public final class FletchingScreen extends AbstractContainerScreen<FletchingMenu> {
    private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
    private static final int BODY_X = FletchingMenu.BODY_X;
    private static final int INK = 0xFF404040;
    private static final int WINDOW_HEIGHT = FletchingMenu.INVENTORY_Y + 82;
    private static final int LEFT = BODY_X + 8;
    private static final int INNER = 160;
    private static final int GRAY = 0xFF505050;
    private static final int RED = 0xFF9C1C1C;
    private static final int GREEN = 0xFF1F7A2C;
    private static final int BIG_SLOT = 26;
    private static final int ARROW = 0xFF8B8B8B;
    private static final int ARROW_HOVER = 0xFF5F6FA8;
    // The modifiers: a steel bar, and under it the name and the ingredient of the chosen one or the one under the mouse
    private static final int TILES = 7;
    private static final int TILE_Y = 54;
    private static final int TILE = 22;
    private static final int BAR_Y = TILE_Y + 1;
    private static final int BAR_HEIGHT = TILE - 2;
    private static final int BAR_HOVER = 0xFF8D92A3;
    private static final int FADED = 0x8C000000; // how much of the bar covers an item you don't have
    private static final int NAME_Y = 83;
    private static final int NEEDS_Y = NAME_Y + 14;
    private static final int QUIVER_Y = 78;
    private static final PotionContents NO_POTION = new PotionContents(Optional.empty(), Optional.of(0xA0A4B0), List.of(), Optional.empty());
    private final Inventory inventory;
    private final ItemStack quiver = new ItemStack(ModItems.QUIVER.get());
    private final Choice[] modifiers = new Choice[TILES];
    private QuiverSwitch quiverSwitch;
    private RecipeArrow recipeArrow;
    private boolean toldServer;
    private List<FletchingOptions> options = List.of();
    private static final String[] CRAFT_LABELS = {"tip", "shaft", "tail"};
    private static final String[] MODIFY_LABELS = {"ammo", "part"};
    private List<FletchingOptions> hints = List.of();
    private final ItemStack[] previous = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
    private boolean initialized;
    private boolean previousMode;
    private int ticks;

    @Override protected void containerTick() {
        super.containerTick();
        ticks++;
        lookForQuiver();
    }

    /** The item in one of the three places. On the Modify tab there are only two. */
    private ItemStack input(int index) {
        if (menu.modify()) return index == 2 ? ItemStack.EMPTY : menu.getSlot(FletchingMenu.MODIFY_SLOTS + index).getItem();
        return menu.getSlot(FletchingMenu.CRAFT_SLOTS + index).getItem();
    }

    private void updateHints() {
        boolean changed = !initialized || previousMode != menu.modify();
        for (int i = 0; i < previous.length; i++) {
            ItemStack item = input(i);
            if (!ItemStack.isSameItemSameComponents(item, previous[i])) {
                previous[i] = item.copy();
                changed = true;
            }
        }
        if (!changed) return;
        initialized = true;
        previousMode = menu.modify();
        ticks = 0;
        hints = FletchingOptions.hints(previousMode, previous[0], previous[1], previous[2]);
        options = previousMode ? FletchingOptions.forAmmo(previous[0]) : List.of();
    }

    @SubscribeEvent public static void register(RegisterMenuScreensEvent event) {
        event.register(ModMenus.FLETCHING, FletchingScreen::new);
    }

    public FletchingScreen(FletchingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, BODY_X + 176, WINDOW_HEIGHT);
        this.inventory = inventory;
    }

    private static Component label(String key) { return Component.translatable("toolleveling.fletching." + key); }

    @Override protected void init() {
        super.init();
        addRenderableWidget(new ModeTab(0, label("craft"), "craft"));
        addRenderableWidget(new ModeTab(1, label("modify"), "modify"));
        for (int i = 0; i < modifiers.length; i++) {
            modifiers[i] = addRenderableWidget(new Choice(i + 2, LEFT + (TILE + 1) * i, TILE_Y, TILE, Component.empty()));
        }
        quiverSwitch = addRenderableWidget(new QuiverSwitch());
        recipeArrow = addRenderableWidget(new RecipeArrow());
        menu.setToQuiver(ClientConfig.FLETCHING_TO_QUIVER.get());
        if (!toldServer) {
            toldServer = true;
            tellServer();
        }
        lookForQuiver();
        updateWidgets();
    }

    /** This goes through the whole inventory and the Curios slots, so once per tick and not for every picture. */
    private void lookForQuiver() {
        quiverSwitch.active = !QuiverEvents.findQuivers(inventory.player).isEmpty();
    }

    private void tellServer() {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                ClientConfig.FLETCHING_TO_QUIVER.get() ? FletchingMenu.QUIVER_ON : FletchingMenu.QUIVER_OFF);
    }

    private void updateWidgets() {
        updateHints();
        for (int i = 0; i < modifiers.length; i++) {
            modifiers[i].visible = menu.modify() && i < options.size();
            if (modifiers[i].visible) modifiers[i].setMessage(resultName(options.get(i)));
        }
        quiverSwitch.visible = !menu.modify();
        var result = resultSlot();
        recipeArrow.setX(leftPos + result.x - 30);
        recipeArrow.setY(topPos + result.y + 2);
        recipeArrow.visible = FletchingPage.available();
    }

    private Slot resultSlot() {
        return menu.getSlot(menu.modify() ? FletchingMenu.MODIFY_OUTPUT : FletchingMenu.CRAFT_OUTPUT);
    }

    private static boolean tipped(FletchingOptions option) { return option.result().is(Items.TIPPED_ARROW); }

    /** The picture on the bar: what it makes. All potions make a Tipped Arrow, so those show the potion. */
    private ItemStack picture(FletchingOptions option) { return tipped(option) ? ingredientItem(option) : option.result(); }

    /**
     * The ingredient as you would use it. The example potion is always Poison, so a potion is the one in the slot,
     * or else the one that a click takes from the inventory. Without any potion it is a gray one.
     */
    private ItemStack ingredientItem(FletchingOptions option) {
        if (!tipped(option)) return option.part();
        if (option == chosen()) return input(1);
        int source = option.source(inventory);
        if (source >= 0) return inventory.getItem(source);
        ItemStack empty = new ItemStack(option.part().getItem());
        if (empty.has(DataComponents.POTION_CONTENTS)) empty.set(DataComponents.POTION_CONTENTS, NO_POTION);
        return empty;
    }

    /** Enough of the ingredient in the slot or in the inventory. */
    private boolean present(FletchingOptions option) {
        return option.source(inventory) >= 0 || option == chosen() && input(1).getCount() >= option.part().getCount();
    }

    private static Component resultName(FletchingOptions option) {
        return tipped(option) ? label("tipped") : option.result().getHoverName();
    }

    /** "You need Iron Bars" or "Uses Iron Bars" for the tooltip, with the number if it is more than one. */
    private static Component ingredient(FletchingOptions option, String key) {
        Component part = Component.translatable(option.part().getItem().getDescriptionId());
        int count = option.part().getCount();
        return count > 1 ? Component.translatable("toolleveling.fletching." + key + "_count", count, part)
                : Component.translatable("toolleveling.fletching." + key, part);
    }

    /** The modifier in the slot, or null. */
    private FletchingOptions chosen() {
        ItemStack part = input(1);
        for (FletchingOptions option : options) {
            if (part.is(option.part().getItem())) return option;
        }
        return null;
    }

    private class QuiverSwitch extends AbstractButton {
        QuiverSwitch() {
            super(leftPos + BODY_X + 143, topPos + QUIVER_Y + 3, IronSwitch.WIDTH, IronSwitch.HEIGHT, label("to_quiver"));
            setTooltip(Tooltip.create(label("to_quiver_hint")));
        }
        @Override public void onPress(InputWithModifiers input) {
            boolean on = !ClientConfig.FLETCHING_TO_QUIVER.get();
            ClientConfig.FLETCHING_TO_QUIVER.set(on);
            ClientConfig.SPEC.save();
            menu.setToQuiver(on);
            tellServer();
        }
        @Override protected void extractContents(GuiGraphicsExtractor g, int x, int y, float tick) {
            IronSwitch.draw(g, getX(), getY(), ClientConfig.FLETCHING_TO_QUIVER.get(), active, isHoveredOrFocused());
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** The arrow before the result opens the recipes in JEI or EMI, like the one in a furnace. The window draws it, also without those mods. */
    private class RecipeArrow extends AbstractButton {
        RecipeArrow() {
            super(0, 0, 18, 13, label("show_recipes"));
            setTooltip(Tooltip.create(label("show_recipes")));
        }
        boolean marked() { return isHovered() || isFocused() && minecraft.getLastInputType().isKeyboard(); }
        @Override public void onPress(InputWithModifiers input) { FletchingPage.open(); }
        @Override protected void extractContents(GuiGraphicsExtractor g, int x, int y, float tick) {}
        @Override protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private class ModeTab extends AbstractButton {
        final int action;
        final Identifier icon, normal, selected;

        ModeTab(int action, Component title, String icon) {
            super(Math.max(0, leftPos), topPos + action * 28, BODY_X + 4 + Math.min(0, leftPos), 28, title);
            this.action = action;
            this.icon = WindowParts.tabIcon(icon);
            String id = "advancements/tab_left_" + (action == 0 ? "top" : "middle");
            normal = Identifier.withDefaultNamespace(id);
            selected = Identifier.withDefaultNamespace(id + "_selected");
            setTooltip(Tooltip.create(title));
        }
        @Override public void onPress(InputWithModifiers input) {
            if (menu.modify() != (action == 1)) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
        }
        @Override protected void extractContents(GuiGraphicsExtractor g, int x, int y, float tick) {
            g.blitSprite(RenderPipelines.GUI_TEXTURED, menu.modify() == (action == 1) ? selected : normal,
                    getX(), getY(), getWidth(), getHeight());
            int iconX = Math.min(getX() + (getWidth() - 16) / 2 + 2, leftPos + BODY_X - 17);
            if (isHovered() || isFocused() && minecraft.getLastInputType().isKeyboard())
                g.fill(iconX - 1, getY()+4, iconX+17, getY()+22, 0x55FFFFFF);
            g.blitSprite(RenderPipelines.GUI_TEXTURED, icon, iconX, getY()+5, 16, 16);
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private class Choice extends AbstractButton {
        final int action;
        Choice(int action, int x, int y, int width, Component text) {
            super(leftPos + x, topPos + y, width, TILE, text);
            this.action = action;
        }
        /** Under the mouse, or reached with the keyboard. A click also gives focus, but that must not win over the mouse. */
        boolean marked() {
            return isHovered() || isFocused() && minecraft.getLastInputType().isKeyboard();
        }
        @Override public void onPress(InputWithModifiers input) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
        @Override protected void extractContents(GuiGraphicsExtractor g, int x, int y, float tick) {
            if (action - 2 >= options.size()) return;
            var option = options.get(action - 2);
            boolean chosen = option == chosen();
            if (chosen) Steel.knob(g, getX() - 1, getY() - 1, TILE + 2, TILE + 2, true, marked());
            else if (marked()) g.fill(getX() + 1, getY() + 2, getX() + TILE - 1, getY() + TILE - 2, BAR_HOVER);
            int itemX = getX() + 3, itemY = getY() + 3;
            g.item(picture(option), itemX, itemY);
            if (chosen || marked() || present(option)) return;
            // Half covered with the colors of the bar behind it, so only the item gets fainter
            int low = topPos + BAR_Y + BAR_HEIGHT / 2 + 1;
            g.fill(itemX, itemY, itemX + 16, itemY + 1, FADED | Steel.DARK & 0xFFFFFF);
            g.fill(itemX, itemY + 1, itemX + 16, low, FADED | Steel.SLOT & 0xFFFFFF);
            g.fill(itemX, low, itemX + 16, itemY + 16, FADED | Steel.SLOT_LOW & 0xFFFFFF);
        }
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float tick) {
        super.extractBackground(g,mx,my,tick);
        updateWidgets();
        WindowParts.window(g, leftPos + BODY_X, topPos, 176, WINDOW_HEIGHT);
        var result = resultSlot();
        for (var slot : menu.slots) {
            if (!slot.isActive() || slot == result) continue;
            g.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
        }
        int x = leftPos + result.x - 5;
        int y = topPos + result.y - 5;
        RestockControls.inset(g, x, y, BIG_SLOT, BIG_SLOT, 0xFF8B8B8B);
        drawArrow(g, x - 25, y + 6, recipeArrow.visible && recipeArrow.marked() ? ARROW_HOVER : ARROW);
        if (!menu.modify()) g.item(quiver, leftPos + LEFT, topPos + QUIVER_Y);
        else if (!options.isEmpty()) {
            int choices = Math.min(options.size(), TILES);
            WindowParts.slider(g, leftPos + LEFT, topPos + BAR_Y, choices * (TILE + 1) - 1, BAR_HEIGHT);
        }
        if (!hints.isEmpty()) {
            var hint = hints.get((ticks / 40) % hints.size());
            ghost(g, 0, hint.base());
            ghost(g, 1, hint.part());
            if (!menu.modify()) ghost(g, 2, hint.tail());
        }
    }

    private static void drawArrow(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x, y + 6, x + 11, y + 9, color);
        for (int i = 0; i < 7; i++) g.fill(x + 10 + i, y + 1 + i, x + 11 + i, y + 14 - i, color);
    }

    private void ghost(GuiGraphicsExtractor g, int index, ItemStack example) {
        var slot = menu.getSlot((menu.modify() ? FletchingMenu.MODIFY_SLOTS : FletchingMenu.CRAFT_SLOTS) + index);
        if (!slot.isActive() || slot.hasItem() || example.isEmpty()) return;
        int x = leftPos + slot.x;
        int y = topPos + slot.y;
        g.fakeItem(example, x, y);
        g.fill(x, y, x + 16, y + 16, 0xAA8B8B8B);
    }

    @Override protected void extractLabels(GuiGraphicsExtractor g, int x, int y) {
        g.text(font, title, BODY_X + 8, 6, INK, false);
        Component mode = label(menu.modify() ? "modify" : "craft");
        int modeX = BODY_X + 168 - font.width(mode);
        if (modeX > BODY_X + 12 + font.width(title)) g.text(font, mode, modeX, 6, INK, false);
        if (menu.modify()) {
            g.text(font, "+", BODY_X + 30, 29, INK, false);
            drawModifierText(g);
            return;
        }
        for (int i = 0; i < CRAFT_LABELS.length; i++) {
            Component text = label(CRAFT_LABELS[i]);
            g.text(font, text, menu.getSlot(FletchingMenu.CRAFT_SLOTS + i).x + 8 - font.width(text) / 2, 26, GRAY, false);
        }
        g.text(font, label(quiverSwitch.active ? "to_quiver" : "no_quiver"), LEFT + 20, QUIVER_Y + 5, quiverSwitch.active ? INK : GRAY, false);
    }

    /** What the modifier under the mouse makes and needs, or else the one in the slot. */
    private void drawModifierText(GuiGraphicsExtractor g) {
        FletchingOptions option = chosen();
        for (int i = 0; i < options.size() && i < modifiers.length; i++) {
            if (!modifiers[i].visible || !modifiers[i].marked()) continue;
            option = options.get(i);
            if (modifiers[i].isHovered()) break; // the mouse wins over the keyboard
        }
        if (option == null) {
            drawLines(g, label(!input(0).isEmpty() && options.isEmpty() ? "no_modifiers" : "pick"), NAME_Y, GRAY);
            return;
        }
        g.text(font, resultName(option), LEFT, NAME_Y, INK, false);
        int color = present(option) ? GREEN : RED;
        Component needs = label("needs");
        g.text(font, needs, LEFT, NEEDS_Y, color, false);
        int itemX = LEFT + font.width(needs) + 4;
        g.item(ingredientItem(option), itemX, NEEDS_Y - 5);
        Component part = Component.translatable(option.part().getItem().getDescriptionId());
        int count = option.part().getCount();
        if (count > 1) part = Component.translatable("toolleveling.fletching.needs_count", count, part);
        g.text(font, part, itemX + 20, NEEDS_Y, color, false);
    }

    private void drawLines(GuiGraphicsExtractor g, Component text, int y, int color) {
        for (var line : font.split(text, INNER)) {
            g.text(font, line, LEFT, y, color, false);
            y += 9;
        }
    }

    /** With the switch on, the result says that it goes into the quiver. */
    @Override protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (hoveredSlot == null || hoveredSlot != menu.getSlot(FletchingMenu.CRAFT_OUTPUT)
                || !quiverSwitch.active || !ClientConfig.FLETCHING_TO_QUIVER.get() || !QuiverItem.isArrow(stack)) return lines;
        lines = new ArrayList<>(lines);
        lines.add(Component.translatable("toolleveling.fletching.to_quiver_line").withStyle(ChatFormatting.GRAY));
        return lines;
    }

    @Override protected void extractTooltip(GuiGraphicsExtractor g, int x, int y) {
        super.extractTooltip(g,x,y);
        if (menu.modify() && hoveredSlot != null && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            for (int i = 0; i < MODIFY_LABELS.length; i++) {
                if (hoveredSlot == menu.getSlot(FletchingMenu.MODIFY_SLOTS + i)) g.setTooltipForNextFrame(font, label(MODIFY_LABELS[i]), x, y);
            }
        }
        for (int i = 0; i < options.size() && i < modifiers.length; i++) {
            if (modifiers[i].visible && modifiers[i].isHovered()) {
                var option = options.get(i);
                int source = option.source(inventory);
                if (tipped(option)) {
                    g.setTooltipForNextFrame(font, ingredientItem(option), x, y);
                    continue;
                }
                // The text under the bar already says what matters, so the full tooltip only shows with Shift.
                if (!minecraft.hasShiftDown()) continue;
                boolean missing = source < 0 && option != chosen();
                List<Component> lines = new ArrayList<>(getTooltipFromItem(minecraft, option.result()));
                lines.add(ingredient(option, missing ? "need" : "uses").copy().withStyle(missing ? ChatFormatting.RED : ChatFormatting.GRAY));
                g.setComponentTooltipForNextFrame(font, lines, x, y);
            }
        }
    }
}
