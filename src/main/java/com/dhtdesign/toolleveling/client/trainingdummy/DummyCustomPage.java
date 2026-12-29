package com.dhtdesign.toolleveling.client.trainingdummy;

import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.WIDTH;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.X;
import static com.dhtdesign.toolleveling.client.trainingdummy.TrainingDummyScreen.text;

import com.dhtdesign.toolleveling.network.trainingdummy.DummyPosePayload;
import com.dhtdesign.toolleveling.trainingdummy.DummyJoint;
import com.dhtdesign.toolleveling.trainingdummy.DummyJoint.Limb;
import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import com.dhtdesign.toolleveling.trainingdummy.DummyShape;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import com.mojang.blaze3d.platform.InputConstants;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * The page for a custom pose: choose a part of the body, and move it with the sliders. You see every change at once. The server hears of
 * it when you let go, or a moment after the last step with the mouse wheel or the arrow keys.
 * It has two panels with the dummy itself between them, and you can walk around it (DummyWalk). On a small screen it is one window with a picture.
 */
final class DummyCustomPage {

    private static final int PICTURE_Y = 20;
    private static final int PICTURE_WIDTH = 98;
    private static final int PICTURE_HEIGHT = 83;
    /** Below the picture. */
    private static final int RESET_Y = PICTURE_Y + PICTURE_HEIGHT + 1;
    private static final int PARTS_X = 102;
    private static final int PART_WIDTH = 58;
    private static final int PART_HEIGHT = 16;
    private static final int PARTS_WIDTH = 2 * PART_WIDTH + 1;
    /** From the first part to the names of the hands, and to the slots below them. */
    private static final int HANDS_Y = 71;
    private static final int SLOTS_Y = 81;
    private static final int SLIDERS_Y = 124;
    private static final int SLIDER_STEP = 17;
    /** With more than five sliders they are closer together. */
    private static final int CLOSER_STEP = 14;
    private static final int BUTTONS_Y = 212;

    // The two panels
    private static final int LEAST_SCREEN_WIDTH = 480;
    private static final int PANEL_HEIGHT = 134;
    private static final int BORDER = 7;
    private static final int LEFT_WIDTH = PARTS_WIDTH + 2 * BORDER;
    private static final int RIGHT_WIDTH = WIDTH + 2 * BORDER;
    /** On a small screen the right panel has shorter sliders and buttons. */
    private static final int NARROW = 21;
    private static final int NARROW_SCREEN_WIDTH = 520;
    /** From the middle of the screen to each panel, if there is room. */
    private static final int TO_PANEL = 196;
    private static final int TO_EDGE = 4;
    private static final int PANEL_PARTS_Y = 20;
    private static final int PANEL_BUTTONS_Y = 107;
    /** At the end of the title, away from the buttons that you click more often. */
    private static final int PANEL_RESET_Y = 4;
    private static final int PANEL_RESET_WIDTH = 42;
    private static final int RESET_HEIGHT = 15;
    private static final int HINT_UP = 30;

    /** This many ticks after the last small step it is sent. */
    private static final int QUIET_TICKS = 5;
    private static final float START_YAW = 25;
    private static final float START_PITCH = -10;
    private static final float MOST_PITCH = 80;

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private final TrainingDummyScreen screen;
    private final DummyPosePage page;
    private Limb chosen = Limb.WHOLE;
    /** From where you look at the picture. */
    private float yaw = START_YAW;
    private float pitch = START_PITCH;
    private boolean unsent;
    private boolean holding;
    private int quiet;

    // Where everything is on the screen
    private int leftPanel;
    private int rightPanel;
    private int panelY;
    private int partsX;
    private int partsY;
    private int slidersX;
    /** The width of a line with a slider. */
    private int lineWidth;

    DummyCustomPage(TrainingDummyScreen screen, DummyPosePage page) {
        this.screen = screen;
        this.page = page;
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    private DummyPosture posture() {
        return screen.settings().posture();
    }

    // ---------------- Changing it ----------------

    private void set(DummyJoint joint, int value) {
        screen.showPosture(posture().withShape(posture().shape().with(joint, value)));
        unsent = true;
        quiet = 0;
        screen.keepMine(true);
    }

    void tick() {
        if (unsent && !holding && ++quiet >= QUIET_TICKS) send();
    }

    /** Only if something changed. */
    void send() {
        holding = false;
        if (!unsent) return;
        unsent = false;
        screen.keepMine(false);
        screen.changeShape();
    }

    /** The items change hands too. */
    private void mirror() {
        DummyShape mirrored = posture().shape().mirrored();
        unsent = false;
        screen.keepMine(false);
        screen.showPosture(posture().swapped().withShape(mirrored));
        screen.changePose(DummyPose.CUSTOM, mirrored, DummyPosePayload.SWAP_HANDS, false);
        screen.rebuild();
    }

    /** Every slider back to 0, also those of the items. The items stay in the hands. */
    private void reset() {
        unsent = false;
        screen.keepMine(false);
        screen.showPosture(posture().withShape(DummyShape.DEFAULT));
        screen.changeShape();
        screen.rebuild();
    }

    // ---------------- Where it is ----------------

    boolean hasRoom() {
        return screen.width >= LEAST_SCREEN_WIDTH;
    }

    private void place() {
        boolean narrow = hasRoom() && screen.width < NARROW_SCREEN_WIDTH;
        lineWidth = narrow ? WIDTH - NARROW : WIDTH;
        leftPanel = Math.max(TO_EDGE, screen.width / 2 - TO_PANEL - LEFT_WIDTH);
        rightPanel = Math.min(screen.width - TO_EDGE - rightWidth(), screen.width / 2 + TO_PANEL);
        panelY = (screen.height - PANEL_HEIGHT) / 2;
        partsX = hasRoom() ? leftPanel + BORDER : screen.left() + X + PARTS_X;
        partsY = hasRoom() ? panelY + PANEL_PARTS_Y : screen.top() + PICTURE_Y;
        slidersX = hasRoom() ? rightPanel + BORDER : screen.left() + X;
    }

    private int rightWidth() {
        return RIGHT_WIDTH - WIDTH + lineWidth;
    }

    boolean isOnPanel(double x, double y) {
        return y >= panelY && y < panelY + PANEL_HEIGHT && (x >= leftPanel && x < leftPanel + LEFT_WIDTH || x >= rightPanel && x < rightPanel + rightWidth());
    }

    /** Once, when the page opens: the dummy is in the middle between the panels. */
    void lookAtDummy() {
        TrainingDummy dummy = screen.dummy();
        if (!hasRoom() || dummy == null) return;
        double middle = (leftPanel + LEFT_WIDTH + rightPanel) / 2.0;
        DummyWalk.lookAt(dummy.getBoundingBox().getCenter(), (middle - screen.width / 2.0) / (screen.height / 2.0));
    }

    // ---------------- What is on the page ----------------

    /** You come from the list of poses. From the other pages you come back to the part you were moving. */
    void open() {
        chosen = Limb.WHOLE;
    }

    void init() {
        place();
        if (!hasRoom()) screen.add(new Picture());
        if (chosen.isItem() && !holds(chosen)) chosen = chosen == Limb.LEFT_ITEM ? Limb.LEFT_ARM : Limb.RIGHT_ARM;
        for (Limb limb : Limb.values()) screen.add(new PartButton(limb));
        screen.add(new HandButton(false));
        screen.add(new HandButton(true));
        Steel.SteelButton reset = hasRoom()
                ? screen.button(partsX + PARTS_WIDTH - PANEL_RESET_WIDTH - screen.left(), panelY + PANEL_RESET_Y - screen.top(), PANEL_RESET_WIDTH, RESET_HEIGHT, text("reset_pose"), this::reset)
                : screen.button(X, RESET_Y, PICTURE_WIDTH, RESET_HEIGHT + 1, text("reset_pose"), this::reset);
        reset.setTooltip(Tooltip.create(text("reset_pose.hover")));
        List<DummyJoint> joints = chosen.joints();
        int step = joints.size() > 5 ? CLOSER_STEP : SLIDER_STEP;
        for (int i = 0; i < joints.size(); i++) screen.add(new JointSlider(joints.get(i), (hasRoom() ? partsY : screen.top() + SLIDERS_Y) + i * step));

        boolean narrow = lineWidth < WIDTH;
        button(0, narrow ? 70 : 72, text("start_from_button"), page::showStart).setTooltip(Tooltip.create(text("start_from.hover")));
        button(narrow ? 72 : 75, narrow ? 39 : 42, text("mirror"), this::mirror).setTooltip(Tooltip.create(text("mirror.hover")));
        button(narrow ? 113 : 120, narrow ? 46 : 54, text("paper"), page::showPaper).setTooltip(Tooltip.create(text("paper.hover")));
        int done = narrow ? 161 : 177;
        button(done, lineWidth - done, CommonComponents.GUI_DONE, () -> screen.showPosePage(false));
    }

    void draw(GuiGraphicsExtractor graphics) {
        if (hasRoom()) drawPanels(graphics);
        int handsY = partsY + HANDS_Y + handsDown();
        graphics.text(font(), text("right_hand.item"), partsX, handsY, Steel.LABEL, false);
        graphics.text(font(), text("left_hand.item"), partsX + PART_WIDTH + 1, handsY, Steel.LABEL, false);
    }

    private void drawPanels(GuiGraphicsExtractor graphics) {
        Steel.window(graphics, leftPanel, panelY, LEFT_WIDTH, PANEL_HEIGHT);
        Steel.window(graphics, rightPanel, panelY, rightWidth(), PANEL_HEIGHT);
        graphics.text(font(), text("custom_pose"), partsX, panelY + 8, Steel.TITLE, false);
        Component part = switch (chosen) {
            case RIGHT_ITEM -> text("right_hand.item");
            case LEFT_ITEM -> text("left_hand.item");
            default -> text("part." + chosen.name().toLowerCase(Locale.ROOT));
        };
        graphics.text(font(), part, slidersX, panelY + 8, Steel.TITLE, false);
        if (screen.showsNoSpace()) {
            Component problem = screen.noSpace();
            graphics.text(font(), problem, slidersX + lineWidth - font().width(problem), panelY + 8, Steel.LABEL_RED, false);
        }
        Component hint = text("custom_pose.walk");
        graphics.text(font(), hint, (screen.width - font().width(hint)) / 2, screen.height - HINT_UP, Steel.WHITE, true);
    }

    /** On a panel there is a bit more room above the hands. */
    private int handsDown() {
        return hasRoom() ? 2 : 0;
    }

    private Steel.SteelButton button(int x, int width, Component text, Runnable onClick) {
        int y = hasRoom() ? panelY + PANEL_BUTTONS_Y : screen.top() + BUTTONS_Y;
        return screen.button(slidersX + x - screen.left(), y - screen.top(), width, 20, text, onClick);
    }

    private boolean holds(Limb item) {
        return !(item == Limb.LEFT_ITEM ? posture().offhand() : posture().held()).isEmpty();
    }

    /** Drag it to look at the pose from another side. */
    private class Picture extends AbstractWidget {

        Picture() {
            super(screen.left() + X, screen.top() + PICTURE_Y, PICTURE_WIDTH, PICTURE_HEIGHT, text("custom_pose.drag"));
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double x, double y) {
            yaw = Mth.wrapDegrees(yaw - (float) x * 2);
            pitch = Mth.clamp(pitch - (float) y * 2, -MOST_PITCH, MOST_PITCH);
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            Steel.box(graphics, getX(), getY(), getWidth(), getHeight());
            page.picture(graphics, DummyPose.CUSTOM, getX() + 1, getY() + 1, getWidth() - 2, getHeight() - 2, yaw, pitch, partialTick);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** The parts of the body: two next to each other, and below them the whole body. The ones for an item are next to its slot. */
    private class PartButton extends AbstractButton {

        private final Limb limb;

        PartButton(Limb limb) {
            super(partsX + limb.ordinal() % 2 * (PART_WIDTH + 1), partsY + limb.ordinal() / 2 * (PART_HEIGHT + 1),
                    limb == Limb.WHOLE ? PARTS_WIDTH : PART_WIDTH, PART_HEIGHT, text("part." + limb.name().toLowerCase(Locale.ROOT)));
            this.limb = limb;
            if (!limb.isItem()) return;
            setPosition(partsX + HandButton.SLOT + 2 + (limb == Limb.LEFT_ITEM ? PART_WIDTH + 1 : 0), partsY + SLOTS_Y + handsDown() + 1);
            setWidth(PART_WIDTH - HandButton.SLOT - 2);
            active = holds(limb);
            setTooltip(Tooltip.create(text(active ? "turn_item.hover" : "turn_item.empty")));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            chosen = limb;
            screen.rebuild();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            boolean on = chosen == limb;
            if (on) Steel.knob(graphics, getX(), getY(), getWidth(), getHeight(), true, false);
            else Steel.box(graphics, getX(), getY(), getWidth(), getHeight(), isHoveredOrFocused());
            graphics.text(font(), getMessage(), getX() + (getWidth() - font().width(getMessage()) + 1) / 2, getY() + 4, on ? Steel.INK : active ? Steel.PALE : Steel.GRAY, !on);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** What is in one hand. Click it to choose something else. */
    private class HandButton extends AbstractButton {

        private static final int SLOT = 18;
        private static final int HOVERED = 0x80FFFFFF;

        private final boolean left;

        HandButton(boolean left) {
            super(partsX + (left ? PART_WIDTH + 1 : 0), partsY + SLOTS_Y + handsDown(), SLOT, SLOT, text(left ? "left_hand.item" : "right_hand.item"));
            this.left = left;
            ItemStack stack = stack();
            Component hover = text("hand.hover");
            setTooltip(Tooltip.create(stack.isEmpty() ? hover : Component.empty().append(stack.getHoverName()).append("\n").append(hover)));
        }

        private ItemStack stack() {
            return left ? posture().offhand() : posture().held();
        }

        @Override
        public void onPress(InputWithModifiers input) {
            page.showItems(left);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, getX(), getY(), SLOT, SLOT);
            if (!stack().isEmpty()) graphics.item(stack(), getX() + 1, getY() + 1);
            if (isHoveredOrFocused()) Steel.rect(graphics, getX() + 1, getY() + 1, SLOT - 2, SLOT - 2, HOVERED);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** One line: its name, the slider and the number. The wheel and the arrow keys go one step at a time, and a right-click puts it back. */
    private class JointSlider extends AbstractWidget {

        private static final int GROOVE_X = 64;
        private static final int HANDLE = 11;
        private static final int GROOVE_GREEN = 0xFF3FAE4E;

        private final DummyJoint joint;
        private final int grooveWidth = lineWidth - 95;

        JointSlider(DummyJoint joint, int y) {
            super(slidersX, y, lineWidth, CLOSER_STEP, text("joint." + joint.key()));
            this.joint = joint;
            setTooltip(Tooltip.create(text("joint.hover")));
            setTooltipDelay(Duration.ofMillis(700)); // not in the way while you move from one to the next
        }

        private int value() {
            return posture().shape().get(joint);
        }

        private void moveToMouse(MouseButtonEvent event) {
            double share = Mth.clamp((event.x() - getX() - GROOVE_X - HANDLE / 2.0) / (grooveWidth - HANDLE), 0, 1);
            set(joint, (int) Math.round(Mth.lerp(share, joint.least, joint.most)));
        }

        private void step(int by) {
            set(joint, value() + by);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (event.button() != InputConstants.MOUSE_BUTTON_RIGHT || !isMouseOver(event.x(), event.y())) return super.mouseClicked(event, doubleClick);
            set(joint, DummyShape.DEFAULT.get(joint));
            send();
            return true;
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            if (event.x() < getX() + GROOVE_X || event.x() >= getX() + GROOVE_X + grooveWidth) return;
            holding = true;
            moveToMouse(event);
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double x, double y) {
            if (holding) moveToMouse(event);
        }

        @Override
        public void onRelease(MouseButtonEvent event) {
            if (holding) send();
        }

        @Override
        public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
            if (scrollY == 0 || !isMouseOver(x, y)) return false;
            step(scrollY > 0 ? 1 : -1);
            return true;
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (!event.isLeft() && !event.isRight()) return false;
            step(event.isLeft() ? -1 : 1);
            return true;
        }

        private int place(int value) {
            return (value - joint.least) * (grooveWidth - HANDLE) / (joint.most - joint.least);
        }

        /** Green from 0 to the handle. */
        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            graphics.text(font(), getMessage(), getX(), getY() + 4, Steel.TITLE, false);
            String number = joint.kind.isDistance() ? String.valueOf(value()) : value() + "\u00B0";
            graphics.text(font(), Component.literal(number), getRight() - font().width(number), getY() + 4, Steel.TITLE, false);

            int x = getX() + GROOVE_X;
            int y = getY() + 4;
            Steel.slot(graphics, x, y, grooveWidth, 7);
            int zero = place(0) + HANDLE / 2;
            int now = place(value()) + HANDLE / 2;
            int from = Math.max(1, Math.min(zero, now));
            int length = Math.abs(now - zero);
            Steel.rect(graphics, x + from, y + 1, length, 5, GROOVE_GREEN);
            Steel.rect(graphics, x + from, y + 2, length, 1, Steel.GREEN);
            if (joint.least < 0) Steel.rect(graphics, x + zero, y + 1, 1, 5, Steel.PALE);
            Steel.knob(graphics, x + place(value()), y - 2, HANDLE, HANDLE, true, isHoveredOrFocused());
            for (int i = 0; i < 3; i++) Steel.rect(graphics, x + place(value()) + 3 + i * 2, y + 1, 1, 5, Steel.RIDGE);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
