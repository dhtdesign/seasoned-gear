package com.dhtdesign.toolleveling.client.trainingdummy;

import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.WIDTH;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.X;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.text;

import com.dhtdesign.toolleveling.client.trainingdummy.Steel.SteelButton;
import com.dhtdesign.toolleveling.network.trainingdummy.DummyArmorPayload;
import com.dhtdesign.toolleveling.trainingdummy.DummyArmor;
import com.dhtdesign.toolleveling.trainingdummy.DummyMob;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The page of the Target tab for custom armor. At the top the four pieces the dummy wears, below them your own items: click armor to put a copy
 * of it on the dummy. Your items never move, and nobody can take the copies.
 */
final class DummyArmorPage {

    private static final int SLOT = 18;
    private static final int BOX_Y = 20;
    private static final int ROWS_Y = 35;
    private static final int ROW = 20;
    private static final int TOTAL_Y = 118;
    private static final int INVENTORY_Y = 145;
    private static final int HOTBAR_Y = 203;
    /** The column next to the inventory. */
    private static final int SIDE_X = X + 168;
    private static final int SIDE_WIDTH = 51;
    /** Where the numbers end: armor, toughness, Protection. */
    private static final int[] COLUMNS = {X + 159, X + 182, X + 203};
    private static final int NAME_X = X + 26;
    private static final int NAME_WIDTH = 108;
    /** Your own armor in the inventory, from the helmet down. */
    private static final int[] WORN_SLOTS = {39, 38, 37, 36};

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final List<Identifier> OUTLINES = List.of(Identifier.withDefaultNamespace("container/slot/helmet"), Identifier.withDefaultNamespace("container/slot/chestplate"),
            Identifier.withDefaultNamespace("container/slot/leggings"), Identifier.withDefaultNamespace("container/slot/boots"));
    private static final Identifier ARMOR = Identifier.fromNamespaceAndPath("toolleveling", "tooltip/armor");
    private static final Identifier TOUGHNESS = Identifier.fromNamespaceAndPath("toolleveling", "tooltip/toughness");

    private final TrainingDummyScreen screen;
    private final ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);

    DummyArmorPage(TrainingDummyScreen screen) {
        this.screen = screen;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    void init() {
        DummyArmor worn = screen.settings().worn();
        for (int i = 0; i < DummyArmor.SLOTS.size(); i++) {
            if (!worn.piece(DummyArmor.SLOTS.get(i)).isEmpty()) screen.add(new RemoveButton(i));
        }
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            int row = slot / 9; // the first 9 are the hotbar
            screen.add(new ItemButton(slot, X + slot % 9 * SLOT, row == 0 ? HOTBAR_Y : INVENTORY_Y + (row - 1) * SLOT));
        }
        for (int i = 0; i < WORN_SLOTS.length; i++) {
            screen.add(new ItemButton(WORN_SLOTS[i], SIDE_X + 7 + i % 2 * SLOT, INVENTORY_Y + i / 2 * SLOT));
        }
        SteelButton clear = screen.button(SIDE_X, 183, SIDE_WIDTH, 16, text("clear_armor"), () -> screen.changeArmor(false, DummyArmorPayload.ALL));
        clear.active = !worn.isEmpty();
        clear.setTooltip(Tooltip.create(text("clear_armor.hover")));
        boolean onPlayer = screen.settings().player().isPresent();
        SteelButton wearer = screen.button(SIDE_X, 200, SIDE_WIDTH, 16, text(onPlayer ? "to_zombie" : "to_player"), () -> screen.changeArmor(false, DummyArmorPayload.WEARER));
        wearer.active = !worn.isEmpty() && (onPlayer || !DummyMob.player().isBlacklisted());
        wearer.setTooltip(Tooltip.create(text(onPlayer ? "to_zombie.hover" : "to_player.hover")));
        screen.button(SIDE_X, 217, SIDE_WIDTH, 16, CommonComponents.GUI_DONE, () -> screen.showArmorPage(false));
    }

    // ---------------- Drawing ----------------

    /** Everything that you can't click. */
    void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int left = screen.left();
        int top = screen.top();
        DummySettings settings = screen.settings();
        DummyArmor worn = settings.worn();
        HolderLookup.Provider registries = TrainingDummyScreen.registries();

        Steel.box(graphics, left + X, top + BOX_Y, WIDTH, 110);
        Steel.rect(graphics, left + X + 1, top + BOX_Y + 1, WIDTH - 2, 13, Steel.SLOT_LOW);
        screen.write(graphics, text("wears"), X + 6, 24, Steel.PALE);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ARMOR, left + COLUMNS[0] - 9, top + 23, 9, 9);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, TOUGHNESS, left + COLUMNS[1] - 9, top + 23, 9, 9);
        graphics.pose().pushMatrix();
        graphics.pose().translate(left + COLUMNS[2] - 9, top + 23);
        graphics.pose().scale(9 / 16F, 9 / 16F);
        graphics.item(book, 0, 0);
        graphics.pose().popMatrix();
        String[] columnNames = {"armor", "toughness", "protection_levels"};
        for (int i = 0; i < COLUMNS.length; i++) {
            if (isOver(mouseX, mouseY, COLUMNS[i] - 12, 21, 15, 13)) graphics.setTooltipForNextFrame(font(), text(columnNames[i]), mouseX, mouseY);
        }

        for (int i = 0; i < DummyArmor.SLOTS.size(); i++) drawRow(graphics, worn, i, registries, mouseX, mouseY);

        Steel.rect(graphics, left + X + 1, top + 115, WIDTH - 2, 1, Steel.SLOT_LOW);
        Component total = text("total");
        screen.write(graphics, total, X + 6, TOTAL_Y, worn.isEmpty() ? Steel.GRAY : Steel.PALE);
        if (worn.isEmpty()) {
            numbers(graphics, TOTAL_Y, Steel.GRAY, "0", "0", "0");
        } else {
            if (settings.armor() > 0) {
                Component own = text("zombie_armor", TrainingDummyScreen.shorten(settings.armor()));
                int x = X + 12 + font().width(total);
                screen.write(graphics, own, x, TOTAL_Y, Steel.GRAY);
                if (isOver(mouseX, mouseY, x, TOTAL_Y, font().width(own), 9)) tooltip(graphics, "zombie_armor.hover", mouseX, mouseY);
            }
            numbers(graphics, TOTAL_Y, Steel.GREEN, TrainingDummyScreen.shorten(worn.total(Attributes.ARMOR, settings.armor())),
                    TrainingDummyScreen.shorten(worn.total(Attributes.ARMOR_TOUGHNESS, settings.toughness())), String.valueOf(worn.protection(registries)));
        }

        screen.label(graphics, text("copy_armor"), X, 135, Steel.LABEL);
        Component yours = text("you_wear");
        screen.label(graphics, yours, SIDE_X + (SIDE_WIDTH - font().width(yours)) / 2, 135, Steel.LABEL);
        Component hint = text("mod_effects");
        screen.label(graphics, hint, X, 224, Steel.LABEL);
        if (isOver(mouseX, mouseY, X, 223, font().width(hint), 10)) tooltip(graphics, "mod_effects.hover", mouseX, mouseY);
    }

    private void drawRow(GuiGraphicsExtractor graphics, DummyArmor worn, int row, HolderLookup.Provider registries, int mouseX, int mouseY) {
        EquipmentSlot slot = DummyArmor.SLOTS.get(row);
        ItemStack piece = worn.piece(slot);
        int x = screen.left() + X + 4;
        int y = screen.top() + ROWS_Y + row * ROW;
        int textY = ROWS_Y + row * ROW + 5;
        if (row > 0) Steel.rect(graphics, x + 1, y - 1, WIDTH - 10, 1, Steel.LINE);
        Steel.rect(graphics, x, y, SLOT, SLOT, Steel.OUTLINE);
        Steel.rect(graphics, x + 1, y + 1, SLOT - 2, SLOT - 2, Steel.SLOT);
        if (piece.isEmpty()) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, OUTLINES.get(row), x + 1, y + 1, 16, 16);
            screen.write(graphics, text("no_piece." + slot.getSerializedName()), NAME_X, textY, Steel.GRAY);
            numbers(graphics, textY, Steel.GRAY, "-", "-", "-");
            return;
        }
        graphics.item(piece, x + 1, y + 1);
        graphics.itemDecorations(font(), piece, x + 1, y + 1);
        String name = piece.getHoverName().getString();
        if (font().width(name) > NAME_WIDTH) name = font().plainSubstrByWidth(name, NAME_WIDTH - font().width("...")).trim() + "...";
        screen.write(graphics, Component.literal(name), NAME_X, textY, Steel.WHITE);
        numbers(graphics, textY, Steel.WHITE, TrainingDummyScreen.shorten(worn.of(slot, Attributes.ARMOR)),
                TrainingDummyScreen.shorten(worn.of(slot, Attributes.ARMOR_TOUGHNESS)), String.valueOf(worn.protection(slot, registries)));
        if (isOver(mouseX, mouseY, X + 4, ROWS_Y + row * ROW, NAME_X - X - 4 + NAME_WIDTH, SLOT)) graphics.setTooltipForNextFrame(font(), piece, mouseX, mouseY);
    }

    private void numbers(GuiGraphicsExtractor graphics, int y, int color, String... values) {
        for (int i = 0; i < values.length; i++) screen.right(graphics, Component.literal(values[i]), COLUMNS[i], y, color);
    }

    private void tooltip(GuiGraphicsExtractor graphics, String key, int mouseX, int mouseY) {
        graphics.setTooltipForNextFrame(font(), font().split(text(key), 170), mouseX, mouseY);
    }

    /** Places from the window's corner. */
    private boolean isOver(int mouseX, int mouseY, int x, int y, int width, int height) {
        int inX = mouseX - screen.left() - x;
        int inY = mouseY - screen.top() - y;
        return inX >= 0 && inX < width && inY >= 0 && inY < height;
    }

    // ---------------- What you can click ----------------

    /** One slot of your inventory. Everything that isn't armor is faded. */
    private class ItemButton extends AbstractButton {

        private static final int FADED = 0xB08B8B8B;
        private static final int HOVERED = 0x80FFFFFF;

        private final int slot;

        ItemButton(int slot, int x, int y) {
            super(screen.left() + x, screen.top() + y, SLOT, SLOT, Component.empty());
            this.slot = slot;
            update();
        }

        /** Your inventory can change while the window is open. */
        private ItemStack update() {
            Minecraft game = Minecraft.getInstance();
            ItemStack stack = game.player == null ? ItemStack.EMPTY : game.player.getInventory().getItem(slot);
            active = DummyArmor.slotOf(stack) != null;
            setMessage(stack.isEmpty() ? Component.empty() : stack.getHoverName());
            return stack;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            screen.changeArmor(true, slot);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            ItemStack stack = update();
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, getX(), getY(), SLOT, SLOT);
            if (stack.isEmpty()) return;
            graphics.item(stack, getX() + 1, getY() + 1);
            graphics.itemDecorations(font(), stack, getX() + 1, getY() + 1);
            if (!active) Steel.rect(graphics, getX() + 1, getY() + 1, SLOT - 2, SLOT - 2, FADED);
            else if (isHoveredOrFocused()) Steel.rect(graphics, getX() + 1, getY() + 1, SLOT - 2, SLOT - 2, HOVERED);
            if (isHovered()) graphics.setTooltipForNextFrame(font(), stack, mouseX, mouseY);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** The small red cross behind a piece. */
    private class RemoveButton extends AbstractButton {

        private static final int CROSS = 5;

        private final int row;

        RemoveButton(int row) {
            super(screen.left() + X + 205, screen.top() + ROWS_Y + row * ROW + 4, 11, 11, text("remove_piece"));
            this.row = row;
            setTooltip(Tooltip.create(getMessage()));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            screen.changeArmor(false, row);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int color = isHoveredOrFocused() ? Steel.WHITE : Steel.RED;
            for (int i = 0; i < CROSS; i++) {
                Steel.rect(graphics, getX() + 3 + i, getY() + 3 + i, 1, 1, color);
                Steel.rect(graphics, getX() + 7 - i, getY() + 3 + i, 1, 1, color);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
