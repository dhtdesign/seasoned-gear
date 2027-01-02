package com.dhtdesign.toolleveling.client.trainingdummy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/**
 * Dark steel boxes and light steel for what you can press. It has the colors and parts of IronSwitch.
 * The windows of the Training Dummy use it on Minecraft's light gray, and also the eating modes (LunchBoxScreen), the Hotbar Info rows (ToolBeltScreen)
 * and the radial menus (ToolBeltRadialScreen).
 */
public final class Steel {

    public static final int WHITE = 0xFFFFFFFF;
    /** Text on steel. */
    public static final int INK = 0xFF2B2E3A;
    /** Less important text on steel. */
    public static final int INK_OFF = 0xFF5D6172;
    /** Text on dark. */
    public static final int PALE = 0xFFE6E8F2;
    public static final int GRAY = 0xFFA9AEC0;
    public static final int GREEN = 0xFF6CFF7A;
    public static final int RED = 0xFFFF6B5E;

    /** Text right on the light gray window. It has no shadow. */
    static final int TITLE = 0xFF404040;
    static final int LABEL = 0xFF555555;
    static final int LABEL_OFF = 0xFF707070;
    static final int LABEL_GREEN = 0xFF1F7A2C;
    static final int LABEL_RED = 0xFF9C1C1C;

    public static final int OUTLINE = 0xFF1E1E1E;
    public static final int DARK = 0xFF3F4350;
    public static final int DARKER = 0xFF30333E;
    static final int WINDOW = 0xFFC6C6C6;
    private static final int WINDOW_LOW = 0xFF555555;
    private static final int WINDOW_OUTLINE = 0xFF000000;
    public static final int SLOT = 0xFF6F7382;
    public static final int SLOT_LOW = 0xFF5D6172;
    public static final int RIDGE = 0xFF7D8192;
    public static final int LINE = 0xFF4D5262;

    private Steel() {
    }

    public static void rect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        if (width > 0 && height > 0) graphics.fill(x, y, x + width, y + height, color);
    }

    /** The window, light gray like Minecraft's own. Only its own corners are round. */
    static void window(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        rect(graphics, x + 2, y, width - 4, height, WINDOW_OUTLINE);
        rect(graphics, x + 1, y + 1, width - 2, height - 2, WINDOW_OUTLINE);
        rect(graphics, x, y + 2, width, height - 4, WINDOW_OUTLINE);
        inside(graphics, x + 1, y + 1, width - 2, height - 2, WINDOW_LOW);
        inside(graphics, x + 1, y + 1, width - 3, height - 3, WHITE);
        rect(graphics, x + 3, y + 3, width - 6, height - 6, WINDOW);
    }

    private static void inside(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        rect(graphics, x + 2, y, width - 4, height, color);
        rect(graphics, x + 1, y + 1, width - 2, height - 2, color);
        rect(graphics, x, y + 2, width, height - 4, color);
    }

    /** A piece of steel, like the handle of a switch. */
    public static void knob(GuiGraphicsExtractor graphics, int x, int y, int width, int height, boolean active, boolean hovered) {
        int low = Math.max(3, height / 4);
        rect(graphics, x, y, width, height, hovered ? WHITE : OUTLINE);
        rect(graphics, x + 1, y + 1, width - 2, height - 2, active ? 0xFFDCDFEC : 0xFF9DA1B2);
        rect(graphics, x + 1, y + height - 1 - low, width - 2, low, active ? 0xFFB9BDCC : 0xFF8B90A2);
        rect(graphics, x + 1, y + height - 2, width - 2, 1, active ? 0xFF9DA1B2 : RIDGE);
        rect(graphics, x + 1, y + 1, width - 2, 1, active ? WHITE : 0xFFB9BDCC);
    }

    /** A button that can't be clicked now: dark steel, so that its light text is easy to read. */
    private static void darkKnob(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        int low = Math.max(3, height / 4);
        rect(graphics, x, y, width, height, OUTLINE);
        rect(graphics, x + 1, y + 1, width - 2, height - 2, SLOT);
        rect(graphics, x + 1, y + height - 1 - low, width - 2, low, SLOT_LOW);
        rect(graphics, x + 1, y + 1, width - 2, 1, DARK);
    }

    /** The groove that a handle slides in. */
    static void slot(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        rect(graphics, x, y, width, height, OUTLINE);
        rect(graphics, x + 1, y + 1, width - 2, height - 2, SLOT);
        rect(graphics, x + 1, y + height / 2 + 1, width - 2, height - 2 - height / 2, SLOT_LOW);
        rect(graphics, x + 1, y + 1, width - 2, height > 9 ? 2 : 1, DARK);
    }

    /** A dark box for a setting or for numbers. */
    static void box(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        box(graphics, x, y, width, height, false);
    }

    /** The same box, a bit lighter while the mouse is on it. For boxes that you can click. */
    public static void box(GuiGraphicsExtractor graphics, int x, int y, int width, int height, boolean hovered) {
        rect(graphics, x, y, width, height, OUTLINE);
        rect(graphics, x + 1, y + 1, width - 2, height - 2, hovered ? LINE : DARK);
        rect(graphics, x + 1, y + 1, width - 2, 1, DARKER);
        rect(graphics, x + 1, y + height - 2, width - 2, 1, SLOT_LOW);
    }

    /** A steel button. */
    public static class SteelButton extends AbstractButton {

        private final Runnable onClick;

        public SteelButton(int x, int y, int width, int height, Component text, Runnable onClick) {
            super(x, y, width, height, text);
            this.onClick = onClick;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            onClick.run();
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            if (active) knob(graphics, getX(), getY(), getWidth(), getHeight(), true, isHoveredOrFocused());
            else darkKnob(graphics, getX(), getY(), getWidth(), getHeight());
            Font font = Minecraft.getInstance().font;
            // Not getMessage(): on an inactive button that has Minecraft's own gray, which wins over the color below.
            Component text = active ? message : message.copy().withColor(PALE & 0xFFFFFF);
            graphics.text(font, text, getX() + (getWidth() - font.width(text) + 1) / 2, getY() + (getHeight() - 8) / 2, active ? INK : PALE, !active);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
