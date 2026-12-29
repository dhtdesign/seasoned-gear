package com.dhtdesign.toolleveling.client.trainingdummy;

import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.WIDTH;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.X;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.text;

import com.dhtdesign.toolleveling.network.trainingdummy.DummyPosePayload;
import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The page of the Settings tab with the poses of a player as a decoration, each with a picture of the dummy itself. Below them is the item it
 * holds: that button opens your inventory, where you click an item to copy it.
 */
final class DummyPosePage {

    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    private static final int GRID_Y = 20;
    private static final int CELL_WIDTH = 51;
    private static final int CELL_HEIGHT = 62;
    private static final int BAR_X = X + 210;
    private static final int BAR_WIDTH = 9;
    private static final int GRID_HEIGHT = ROWS * (CELL_HEIGHT + 1) - 1;
    private static final int BUTTONS_Y = 212;
    private static final int ITEM_WIDTH = 141;

    private static final int SLOT = 18;
    private static final int PICTURE_HEIGHT = 92;
    private static final int INVENTORY_Y = 131;
    private static final int HOTBAR_Y = 189;
    /** The column next to the inventory. */
    private static final int SIDE_X = X + 168;
    private static final int SIDE_WIDTH = 51;

    /** Every picture shows the player from the same side, from a bit above. */
    private static final float VIEW_YAW = 25;
    private static final float VIEW_PITCH = -10;

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private final TrainingDummyScreen screen;
    private final DummyPreview pictures = new DummyPreview();
    /** The first row you see. */
    private int scroll;
    private boolean choosingItem;

    DummyPosePage(TrainingDummyScreen screen) {
        this.screen = screen;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    /** Starts with the current pose in sight. */
    void open() {
        choosingItem = false;
        scroll = Mth.clamp(posture().pose().ordinal() / COLUMNS - 1, 0, mostScroll());
    }

    /** Esc goes back from the items first. Returns whether it did. */
    boolean back() {
        if (!choosingItem) return false;
        showItems(false);
        return true;
    }

    Component heading() {
        return text(choosingItem ? "choose_item" : "choose_pose");
    }

    private DummyPosture posture() {
        return screen.settings().posture();
    }

    private void showItems(boolean show) {
        choosingItem = show;
        screen.rebuild();
    }

    void init() {
        if (choosingItem) {
            initItems();
            return;
        }
        for (int cell = 0; cell < COLUMNS * ROWS; cell++) screen.add(new PoseButton(cell));
        screen.add(new ScrollBar());
        DummyPosture posture = posture();
        Component name = posture.held().isEmpty() ? text("held_nothing") : posture.held().getHoverName();
        Steel.SteelButton item = screen.button(X, BUTTONS_Y, ITEM_WIDTH, 20, fitting(name), () -> showItems(true));
        item.active = posture.pose().holds;
        item.setTooltip(Tooltip.create(text(posture.pose().holds ? "held.hover" : "held.no_hands")));
        screen.button(X + ITEM_WIDTH + 4, BUTTONS_Y, WIDTH - ITEM_WIDTH - 4, 20, CommonComponents.GUI_DONE, () -> screen.showPosePage(false));
    }

    private static Component fitting(Component name) {
        Component whole = text("held", name);
        int room = ITEM_WIDTH - 10;
        if (font().width(whole) <= room) return whole;
        int rest = font().width(text("held", "...")) + 2;
        return text("held", font().plainSubstrByWidth(name.getString(), room - rest).trim() + "...");
    }

    private void initItems() {
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            int row = slot / 9; // the first 9 are the hotbar
            screen.add(new ItemButton(slot, X + slot % 9 * SLOT, row == 0 ? HOTBAR_Y : INVENTORY_Y + (row - 1) * SLOT));
        }
        screen.add(new ItemButton(Inventory.SLOT_OFFHAND, SIDE_X + (SIDE_WIDTH - SLOT) / 2, INVENTORY_Y));
        Steel.SteelButton empty = screen.button(SIDE_X, 168, SIDE_WIDTH, 18, text("empty_hand"), () -> hold(DummyPosePayload.NO_ITEM));
        empty.active = !posture().held().isEmpty();
        empty.setTooltip(Tooltip.create(text("empty_hand.hover")));
        screen.button(SIDE_X, 189, SIDE_WIDTH, 18, CommonComponents.GUI_BACK, () -> showItems(false));
    }

    /** The first pose that holds something gets a copy of what is in your own hand. */
    private void choose(DummyPose pose) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean first = pose.holds && posture().held().isEmpty() && player != null && !player.getMainHandItem().isEmpty();
        screen.changePose(pose, first ? player.getInventory().getSelectedSlot() : DummyPosePayload.SAME_ITEM);
    }

    private void hold(int slot) {
        screen.changePose(posture().pose(), slot);
    }

    private static int mostScroll() {
        return Mth.positiveCeilDiv(DummyPose.values().length, COLUMNS) - ROWS;
    }

    void scrollBy(double lines) {
        scroll = Mth.clamp(scroll - (int) Math.signum(lines), 0, mostScroll());
    }

    // ---------------- Drawing ----------------

    /** Everything that you can't click. */
    void draw(GuiGraphicsExtractor graphics, float partialTick) {
        if (!choosingItem) return;
        int x = screen.left() + X;
        int y = screen.top() + GRID_Y;
        Steel.box(graphics, x, y, WIDTH, PICTURE_HEIGHT);
        picture(graphics, posture().pose(), x + 1, y + 1, WIDTH - 2, PICTURE_HEIGHT - 2, partialTick);
        screen.label(graphics, text("copy_item"), X, 119, Steel.LABEL);
        Component offhand = text("offhand");
        screen.label(graphics, offhand, SIDE_X + (SIDE_WIDTH - font().width(offhand)) / 2, 119, Steel.LABEL);
    }

    private void picture(GuiGraphicsExtractor graphics, DummyPose pose, int x, int y, int width, int height, float partialTick) {
        if (Minecraft.getInstance().level == null) return;
        pictures.drawPose(graphics, Minecraft.getInstance().level, screen.settings().withPosture(posture().withPose(pose)), x, y, width, height, VIEW_YAW, VIEW_PITCH, partialTick);
    }

    // ---------------- What you can click ----------------

    /** One of the twelve places for a pose. Which pose it is changes when you scroll. */
    private class PoseButton extends AbstractButton {

        private static final int NAME_HEIGHT = 11;

        private final int cell;

        PoseButton(int cell) {
            super(screen.left() + X + cell % COLUMNS * (CELL_WIDTH + 1), screen.top() + GRID_Y + cell / COLUMNS * (CELL_HEIGHT + 1), CELL_WIDTH, CELL_HEIGHT, Component.empty());
            this.cell = cell;
            update();
        }

        /** Null for the places after the last pose. */
        private DummyPose update() {
            int index = scroll * COLUMNS + cell;
            DummyPose pose = index < DummyPose.values().length ? DummyPose.values()[index] : null;
            active = pose != null;
            setMessage(pose == null ? Component.empty() : text("pose." + pose.getSerializedName()));
            return pose;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            DummyPose pose = update();
            if (pose != null) choose(pose);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            DummyPose pose = update();
            if (pose == null) return;
            boolean chosen = pose == posture().pose();
            Steel.box(graphics, getX(), getY(), CELL_WIDTH, CELL_HEIGHT, isHoveredOrFocused());
            if (chosen || isHoveredOrFocused()) {
                int color = chosen ? Steel.GREEN : Steel.WHITE;
                Steel.rect(graphics, getX(), getY(), CELL_WIDTH, 1, color);
                Steel.rect(graphics, getX(), getBottom() - 1, CELL_WIDTH, 1, color);
                Steel.rect(graphics, getX(), getY(), 1, CELL_HEIGHT, color);
                Steel.rect(graphics, getRight() - 1, getY(), 1, CELL_HEIGHT, color);
            }
            picture(graphics, pose, getX() + 1, getY() + 1, CELL_WIDTH - 2, CELL_HEIGHT - NAME_HEIGHT - 1, partialTick);
            graphics.text(font(), getMessage(), getX() + (CELL_WIDTH - font().width(getMessage()) + 1) / 2, getBottom() - NAME_HEIGHT, chosen ? Steel.GREEN : Steel.PALE, true);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    private class ScrollBar extends AbstractWidget {

        private static final int HANDLE = GRID_HEIGHT * ROWS / (ROWS + mostScroll());

        private boolean dragged;

        ScrollBar() {
            super(screen.left() + BAR_X, screen.top() + GRID_Y, BAR_WIDTH, GRID_HEIGHT, Component.empty());
        }

        /** The middle of the handle goes to the mouse. */
        private void moveToMouse(MouseButtonEvent event) {
            double share = (event.y() - getY() - HANDLE / 2.0) / (GRID_HEIGHT - HANDLE);
            scroll = Mth.clamp((int) Math.round(share * mostScroll()), 0, mostScroll());
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            dragged = true;
            moveToMouse(event);
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double x, double y) {
            if (dragged) moveToMouse(event);
        }

        @Override
        public void onRelease(MouseButtonEvent event) {
            dragged = false;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            Steel.slot(graphics, getX(), getY(), BAR_WIDTH, GRID_HEIGHT);
            Steel.knob(graphics, getX(), getY() + (GRID_HEIGHT - HANDLE) * scroll / mostScroll(), BAR_WIDTH, HANDLE, true, dragged || isHovered());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }

    /** One slot of your inventory. The item in it never moves. */
    private class ItemButton extends AbstractButton {

        private static final int HOVERED = 0x80FFFFFF;

        private final int slot;

        ItemButton(int slot, int x, int y) {
            super(screen.left() + x, screen.top() + y, SLOT, SLOT, Component.empty());
            this.slot = slot;
            update();
        }

        /** Your inventory can change while the window is open. */
        private ItemStack update() {
            LocalPlayer player = Minecraft.getInstance().player;
            ItemStack stack = player == null ? ItemStack.EMPTY : player.getInventory().getItem(slot);
            active = !stack.isEmpty();
            setMessage(stack.isEmpty() ? Component.empty() : stack.getHoverName());
            return stack;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            hold(slot);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            ItemStack stack = update();
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, getX(), getY(), SLOT, SLOT);
            if (stack.isEmpty()) return;
            graphics.item(stack, getX() + 1, getY() + 1);
            graphics.itemDecorations(font(), stack, getX() + 1, getY() + 1);
            if (isHoveredOrFocused()) Steel.rect(graphics, getX() + 1, getY() + 1, SLOT - 2, SLOT - 2, HOVERED);
            if (isHovered()) graphics.setTooltipForNextFrame(font(), stack, mouseX, mouseY);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
