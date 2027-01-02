package com.dhtdesign.toolleveling.client.fletching;

import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.fletching.FletchingMenu;
import com.dhtdesign.toolleveling.fletching.FletchingOptions;
import com.dhtdesign.toolleveling.registry.ModMenus;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public final class FletchingScreen extends AbstractContainerScreen<FletchingMenu> {
    private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
    private static final int BODY_X = FletchingMenu.BODY_X;
    private static final int INK = 0xFF404040;
    private final Inventory inventory;
    private final Choice[] modifiers = new Choice[8];
    private List<FletchingOptions> options = List.of();
    private static final Identifier TABLE = Identifier.withDefaultNamespace("textures/gui/container/crafting_table.png");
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
    }

    private void updateHints() {
        boolean changed = !initialized || previousMode != menu.modify();
        for (int i = 0; i < previous.length; i++) {
            ItemStack item = menu.getSlot(i).getItem();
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
        super(menu, inventory, title, BODY_X + 176, 166);
        this.inventory = inventory;
    }

    private static Component label(String key) { return Component.translatable("toolleveling.fletching." + key); }

    @Override protected void init() {
        super.init();
        addRenderableWidget(new ModeTab(0, label("craft"), new ItemStack(Items.ARROW)));
        addRenderableWidget(new ModeTab(1, label("modify"), new ItemStack(Items.SPECTRAL_ARROW)));
        for (int i = 0; i < modifiers.length; i++) {
            modifiers[i] = addRenderableWidget(new Choice(i + 2, BODY_X + 8 + 20 * i, 59, 18, Component.empty()));
        }
    }

    private class ModeTab extends AbstractButton {
        final int action;
        final ItemStack icon;
        final Identifier normal, selected;

        ModeTab(int action, Component title, ItemStack icon) {
            super(Math.max(0, leftPos), topPos + action * 28, BODY_X + 4 + Math.min(0, leftPos), 28, title);
            this.action = action;
            this.icon = icon;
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
            g.item(icon, iconX, getY()+5);
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private class Choice extends AbstractButton {
        final int action;
        Choice(int action, int x, int y, int width, Component text) {
            super(leftPos + x, topPos + y, width, 18, text);
            this.action = action;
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
            boolean present = option.source(inventory) >= 0;
            g.item(option.part(), getX()+1, getY()+1);
            if (!present) g.fill(getX(),getY(),getX()+18,getY()+18,0x99000000);
            g.outline(getX(),getY(),18,18,isHovered() ? 0xFFFFFFFF : present ? 0xFFFFDA41 : INK);
        }
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float tick) {
        super.extractBackground(g,mx,my,tick);
        updateHints();
        for (int i = 0; i < modifiers.length; i++) {
            modifiers[i].visible = menu.modify() && i < options.size();
            if (modifiers[i].visible) modifiers[i].setMessage(options.get(i).part().getHoverName());
        }
        WindowParts.window(g,leftPos + BODY_X,topPos,176,166);
        for (var slot : menu.slots) {
            if (!slot.isActive() || slot == menu.getSlot(3)) continue;
            g.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT, leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18);
        }
        var result = menu.getSlot(3);
        int x = leftPos + result.x - 5;
        int y = topPos + result.y - 5;
        g.blit(RenderPipelines.GUI_TEXTURED, TABLE, x - 29, y, 90, 30, 55, 26, 256, 256);
        if (!hints.isEmpty()) {
            var hint = hints.get((ticks / 40) % hints.size());
            ghost(g, 0, hint.base());
            ghost(g, 1, hint.part());
            ghost(g, 2, hint.tail());
        }
    }

    private void ghost(GuiGraphicsExtractor g, int index, ItemStack example) {
        var slot = menu.getSlot(index);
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
        String[] labels = menu.modify() ? MODIFY_LABELS : CRAFT_LABELS;
        int right = BODY_X + 6;
        for (int i = 0; i < labels.length; i++) {
            Component text = label(labels[i]);
            int start = Math.max(right, menu.getSlot(i).x + 8 - font.width(text) / 2);
            g.text(font, text, start, 23, INK, false);
            right = start + font.width(text) + 5;
        }
    }

    @Override protected void extractTooltip(GuiGraphicsExtractor g, int x, int y) {
        super.extractTooltip(g,x,y);
        for (int i = 0; i < options.size() && i < modifiers.length; i++) {
            if (modifiers[i].visible && modifiers[i].isHovered()) {
                var option = options.get(i);
                int source = option.source(inventory);
                g.setTooltipForNextFrame(font,source < 0 ? option.part() : inventory.getItem(source),x,y);
            }
        }
    }
}
