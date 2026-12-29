package com.dhtdesign.toolleveling.client.trainingdummy;

import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.WIDTH;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.X;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.text;

import com.dhtdesign.toolleveling.network.trainingdummy.DummyPosePayload;
import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import com.dhtdesign.toolleveling.trainingdummy.DummyShape;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The page of the Settings tab with the poses of a player as a decoration, each with a picture of the dummy itself. Below them is the item it
 * holds: that button opens your inventory, where you click an item to copy it. The first pose is the custom one, which has a page with sliders
 * (DummyCustomPage). Every pose can be saved on paper (DummyPaperPage).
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
    private static final int ITEM_WIDTH = 97;
    private static final int BUTTON_WIDTH = 57;

    /** The custom pose comes first. */
    private static final List<DummyPose> POSES = Stream.concat(Stream.of(DummyPose.CUSTOM), Arrays.stream(DummyPose.values()).filter(pose -> pose != DummyPose.CUSTOM)).toList();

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

    private enum View {
        POSES, ITEMS, CUSTOM, PAPER
    }

    private View view = View.POSES;
    /** The page that this one goes back to. */
    private View before = View.POSES;
    /** The item is for the left hand. */
    private boolean offhand;
    /** The list is open to choose with which numbers the custom pose starts. */
    private boolean starting;
    private final DummyCustomPage custom;
    private final DummyPaperPage paper;

    DummyPosePage(TrainingDummyScreen screen) {
        this.screen = screen;
        custom = new DummyCustomPage(screen, this);
        paper = new DummyPaperPage(screen, this);
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    /** Starts with the current pose in sight. */
    void open() {
        view = View.POSES;
        starting = false;
        scroll = Mth.clamp(POSES.indexOf(posture().pose()) / COLUMNS - 1, 0, mostScroll());
    }

    /** Esc goes back one page. Returns whether there was one. */
    boolean back() {
        if (view == View.POSES && !starting) return false;
        show(starting ? View.CUSTOM : view == View.CUSTOM ? View.POSES : before);
        return true;
    }

    /** Only the custom pose, on a screen with enough room. */
    boolean isSplit() {
        return view == View.CUSTOM && custom.hasRoom();
    }

    boolean isOnPanel(double x, double y) {
        return custom.isOnPanel(x, y);
    }

    Component heading() {
        return text(starting ? "start_from" : switch (view) {
            case POSES -> "choose_pose";
            case ITEMS -> "choose_item";
            case CUSTOM -> "custom_pose";
            case PAPER -> "paper.title";
        });
    }

    Component summary() {
        return switch (view) {
            case CUSTOM -> text("custom_pose.drag");
            case PAPER -> Component.empty();
            case ITEMS -> text(offhand ? "left_hand.item" : "right_hand.item");
            case POSES -> text("pose_count", POSES.size() - 1);
        };
    }

    private DummyPosture posture() {
        return screen.settings().posture();
    }

    private void show(View next) {
        custom.send();
        starting = false;
        if (next == View.ITEMS || next == View.PAPER) before = view;
        view = next;
        screen.rebuild();
    }

    void showItems(boolean offhand) {
        this.offhand = offhand;
        show(View.ITEMS);
    }

    void showPaper() {
        paper.open();
        show(View.PAPER);
    }

    void showStart() {
        show(View.POSES);
        starting = true;
        scroll = 0;
        screen.rebuild();
    }

    /** Every tick while this page is open. */
    void tick() {
        custom.tick();
    }

    /** The page closes, or shows something else. */
    void close() {
        custom.send();
    }

    void init() {
        switch (view) {
            case POSES -> initPoses();
            case ITEMS -> initItems();
            case CUSTOM -> custom.init();
            case PAPER -> paper.init();
        }
    }

    private void initPoses() {
        for (int cell = 0; cell < COLUMNS * ROWS; cell++) screen.add(new PoseButton(cell));
        screen.add(new ScrollBar());
        if (starting) {
            screen.button(X + WIDTH - 74, BUTTONS_Y, 74, 20, CommonComponents.GUI_BACK, this::back);
            return;
        }
        DummyPosture posture = posture();
        Component name = posture.held().isEmpty() ? text("held_nothing") : posture.held().getHoverName();
        Steel.SteelButton item = screen.button(X, BUTTONS_Y, ITEM_WIDTH, 20, fitting(name), () -> showItems(false));
        item.active = posture.pose().holds;
        MutableComponent hover = text(posture.pose().holds ? "held.hover" : "held.no_hands");
        item.setTooltip(Tooltip.create(posture.held().isEmpty() ? hover : Component.empty().append(posture.held().getHoverName()).append("\n").append(hover)));
        screen.button(X + ITEM_WIDTH + 4, BUTTONS_Y, BUTTON_WIDTH, 20, text("paper"), this::showPaper).setTooltip(Tooltip.create(text("paper.hover")));
        screen.button(X + WIDTH - BUTTON_WIDTH, BUTTONS_Y, BUTTON_WIDTH, 20, CommonComponents.GUI_DONE, () -> screen.showPosePage(false));
    }

    private static Component fitting(Component name) {
        Component whole = text("held", name);
        int room = ITEM_WIDTH - 10;
        if (font().width(whole) <= room) return whole;
        int rest = font().width(text("held", "...")) + 2;
        return text("held", font().plainSubstrByWidth(name.getString(), room - rest).trim() + "...");
    }

    /** Whether you hold something in your own offhand, so that there is something to copy. */
    private static boolean hasOffhand() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && !player.getOffhandItem().isEmpty();
    }

    private void initItems() {
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            int row = slot / 9; // the first 9 are the hotbar
            screen.add(new ItemButton(slot, X + slot % 9 * SLOT, row == 0 ? HOTBAR_Y : INVENTORY_Y + (row - 1) * SLOT));
        }
        if (hasOffhand()) screen.add(new ItemButton(Inventory.SLOT_OFFHAND, SIDE_X + (SIDE_WIDTH - SLOT) / 2, INVENTORY_Y));
        Steel.SteelButton empty = screen.button(SIDE_X, 168, SIDE_WIDTH, 18, text("empty_hand"), () -> hold(DummyPosePayload.NO_ITEM));
        empty.active = !(offhand ? posture().offhand() : posture().held()).isEmpty();
        empty.setTooltip(Tooltip.create(text("empty_hand.hover")));
        screen.button(SIDE_X, 189, SIDE_WIDTH, 18, CommonComponents.GUI_BACK, this::back);
    }

    /** The first pose that holds something gets a copy of what is in your own hand. The first custom pose starts as the one you had. */
    private void choose(DummyPose pose) {
        if (starting) {
            screen.showPosture(posture().withPose(DummyPose.CUSTOM).withShape(DummyShape.of(pose)));
            screen.changeShape();
            show(View.CUSTOM);
            return;
        }
        if (pose == DummyPose.CUSTOM) {
            DummyPosture start = posture().shape().equals(DummyShape.DEFAULT) ? posture().withShape(DummyShape.of(posture().pose())) : posture();
            if (posture().pose() != DummyPose.CUSTOM) {
                // A sword from before shouldn't suddenly be in the hand of a pose without one.
                boolean empty = !posture().pose().holds && !posture().held().isEmpty() && !start.equals(posture());
                screen.showPosture((empty ? start.withHeld(ItemStack.EMPTY) : start).withPose(pose));
                screen.changePose(pose, start.shape(), empty ? DummyPosePayload.NO_ITEM : DummyPosePayload.SAME_ITEM, false);
            }
            custom.open();
            show(View.CUSTOM);
            custom.lookAtDummy();
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        boolean first = pose.holds && posture().held().isEmpty() && player != null && !player.getMainHandItem().isEmpty();
        screen.changePose(pose, first ? player.getInventory().getSelectedSlot() : DummyPosePayload.SAME_ITEM);
    }

    private void hold(int slot) {
        screen.changePose(posture().pose(), posture().shape(), slot, offhand);
    }

    private static int mostScroll() {
        return Mth.positiveCeilDiv(POSES.size(), COLUMNS) - ROWS;
    }

    /** Returns whether there was something to scroll. */
    boolean scrollBy(double lines) {
        if (view != View.POSES) return false;
        scroll = Mth.clamp(scroll - (int) Math.signum(lines), 0, mostScroll());
        return true;
    }

    // ---------------- Drawing ----------------

    /** Everything that you can't click. */
    void draw(GuiGraphicsExtractor graphics, float partialTick) {
        if (view == View.CUSTOM) custom.draw(graphics);
        if (view == View.PAPER) paper.draw(graphics, partialTick);
        if (view != View.ITEMS) return;
        int x = screen.left() + X;
        int y = screen.top() + GRID_Y;
        Steel.box(graphics, x, y, WIDTH, PICTURE_HEIGHT);
        picture(graphics, posture().pose(), x + 1, y + 1, WIDTH - 2, PICTURE_HEIGHT - 2, partialTick);
        screen.label(graphics, text("copy_item"), X, 119, Steel.LABEL);
        Component own = text("offhand");
        if (hasOffhand()) screen.label(graphics, own, X + WIDTH - font().width(own), 119, Steel.LABEL);
    }

    void picture(GuiGraphicsExtractor graphics, DummyPose pose, int x, int y, int width, int height, float partialTick) {
        picture(graphics, pose, x, y, width, height, VIEW_YAW, VIEW_PITCH, partialTick);
    }

    /** From the side that you turned it to. */
    void picture(GuiGraphicsExtractor graphics, DummyPose pose, int x, int y, int width, int height, float yaw, float pitch, float partialTick) {
        if (Minecraft.getInstance().level == null) return;
        // Only the page where you move it shows how far it is from its place.
        DummyPosture shown = posture().withPose(pose).withShape(view == View.CUSTOM ? posture().shape() : posture().shape().centered());
        pictures.drawPose(graphics, Minecraft.getInstance().level, screen.settings().withPosture(shown), x, y, width, height, yaw, pitch, partialTick);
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
            int index = scroll * COLUMNS + cell + (starting ? 1 : 0);
            DummyPose pose = index < POSES.size() ? POSES.get(index) : null;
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
            boolean chosen = !starting && pose == posture().pose();
            Steel.box(graphics, getX(), getY(), CELL_WIDTH, CELL_HEIGHT, isHoveredOrFocused());
            if (chosen || isHoveredOrFocused()) {
                int color = chosen ? Steel.GREEN : Steel.WHITE;
                Steel.rect(graphics, getX(), getY(), CELL_WIDTH, 1, color);
                Steel.rect(graphics, getX(), getBottom() - 1, CELL_WIDTH, 1, color);
                Steel.rect(graphics, getX(), getY(), 1, CELL_HEIGHT, color);
                Steel.rect(graphics, getRight() - 1, getY(), 1, CELL_HEIGHT, color);
            }
            picture(graphics, pose, getX() + 1, getY() + 1, CELL_WIDTH - 2, CELL_HEIGHT - NAME_HEIGHT - 1, partialTick);
            if (pose == DummyPose.CUSTOM) sliders(graphics, getX() + 4, getY() + 4);
            graphics.text(font(), getMessage(), getX() + (CELL_WIDTH - font().width(getMessage()) + 1) / 2, getBottom() - NAME_HEIGHT, chosen ? Steel.GREEN : Steel.PALE, true);
        }

        /** The same little picture as on the Settings tab. */
        private static void sliders(GuiGraphicsExtractor graphics, int x, int y) {
            for (int i = 0; i < 3; i++) {
                Steel.rect(graphics, x, y + 1 + i * 4, 9, 1, Steel.PALE);
                Steel.rect(graphics, x + 5 - i % 2 * 4, y + i * 4, 2, 3, Steel.GREEN);
            }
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
