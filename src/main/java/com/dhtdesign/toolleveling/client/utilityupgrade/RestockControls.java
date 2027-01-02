package com.dhtdesign.toolleveling.client.utilityupgrade;

import com.dhtdesign.toolleveling.client.IronSwitch;
import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.utilityupgrade.RestockSettings;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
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
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The controls of the Restocking Upgrade: the same in the settings window, the Picnic Basket and the Card Station.
 * They only ask the server to change something. The settings come from the item that the server sends back.
 *
 * @param settings the settings now, or null if there is no item with the upgrade
 * @param send     sends an action of UtilityUpgrades.change to the server
 */
public record RestockControls(Supplier<RestockSettings> settings, IntConsumer send) {

    private static final int LAMP_ON = 0xFF3CD65A;

    public static Component text(String key, Object... values) {
        return Component.translatable("toolleveling.restocking." + key, values);
    }

    public static Component mode(int mode) {
        return Component.translatable("toolleveling.utility.mode." + mode);
    }

    public static Component description(int mode) {
        return Component.translatable("toolleveling.utility.mode." + mode + ".info");
    }

    /** "Remembers 3 kinds", or without the last word if there is not enough room. */
    public static Component remembers(Font font, RestockSettings settings, int width) {
        int kinds = settings.known().size();
        Component full = text(kinds == 1 ? "remembers_one" : "remembers", kinds);
        return font.width(full) <= width ? full : text("remembers_short", kinds);
    }

    /** The on/off switch. */
    public class Toggle extends AbstractButton {

        public Toggle(int x, int y) {
            super(x, y, IronSwitch.WIDTH, IronSwitch.HEIGHT, text("title"));
            setTooltip(Tooltip.create(text("switch_hint")));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send.accept(UtilityUpgrades.TOGGLE);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            RestockSettings now = settings.get();
            IronSwitch.draw(graphics, getX(), getY(), now != null && now.enabled(), active, isHoveredOrFocused());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** One of the three modes. With a lamp: a light box of its own. Without: a part of an upright steel slider, and the first one draws its groove. */
    public class ModeRow extends AbstractButton {

        private final int mode;
        private final boolean lamp;

        public ModeRow(int mode, int x, int y, int width, int height, boolean lamp) {
            super(x, y, width, height, RestockControls.mode(mode));
            this.mode = mode;
            this.lamp = lamp;
            setTooltip(Tooltip.create(description(mode)));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            send.accept(UtilityUpgrades.MODE + mode);
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            RestockSettings now = settings.get();
            int chosen = now == null ? -1 : now.mode();
            Font font = Minecraft.getInstance().font;
            int x = getX(), y = getY();
            if (lamp) {
                inset(graphics, x, y, getWidth(), getHeight(), mode == chosen ? 0xFFDCDFEC : isHoveredOrFocused() ? 0xFFC8CAD4 : 0xFFB4B4B4);
                Steel.rect(graphics, x + 5, y + 5, 6, 6, Steel.OUTLINE);
                Steel.rect(graphics, x + 6, y + 6, 4, 4, mode == chosen ? LAMP_ON : Steel.SLOT_LOW);
                graphics.text(font, getMessage(), x + 16, y + 4, WindowParts.TEXT_COLOR, false);
                return;
            }
            if (mode == 0) {
                Steel.rect(graphics, x, y, getWidth(), 3 * getHeight() + 1, Steel.OUTLINE);
                Steel.rect(graphics, x + 1, y + 1, getWidth() - 2, 3 * getHeight() - 1, Steel.SLOT);
            }
            if (mode == chosen) {
                // The handle sticks out by one pixel on every side.
                Steel.knob(graphics, x - 1, y - 1, getWidth() + 2, getHeight() + 2, true, isHoveredOrFocused());
            } else {
                if (isHoveredOrFocused()) Steel.rect(graphics, x + 1, y + 1, getWidth() - 2, getHeight() - 1, Steel.RIDGE);
                // A line above it, but not at the top of the list or right under the handle.
                if (mode > 0 && mode != chosen + 1) Steel.rect(graphics, x + 1, y, getWidth() - 2, 1, Steel.SLOT_LOW);
            }
            graphics.text(font, getMessage(), x + (getWidth() - font.width(getMessage()) + 1) / 2, y + (getHeight() - 7) / 2,
                    mode == chosen ? Steel.INK : Steel.PALE, mode != chosen);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** How many items always stay in the inventory: 0 to 64. Drag the knob, click the groove, or use the left and right keys. */
    public class ReserveSlider extends AbstractWidget {

        private static final int KNOB = 9;
        private static final int OUT = 2;
        /** After this time without an answer we show the server's number again. */
        private static final long WAIT = 1000;

        private final boolean filled;
        private int dragged = -1;
        private int asked = -1;
        private long askedAt;

        /** The knob is 2 pixels higher and lower than the groove, and that is the part you can click. filled: green up to the knob. */
        public ReserveSlider(int x, int grooveY, int width, int grooveHeight, boolean filled) {
            super(x, grooveY - OUT, width, grooveHeight + 2 * OUT, text("keep"));
            this.filled = filled;
            setTooltip(Tooltip.create(text("keep_hint")));
        }

        /** The number to show: what the player is choosing right now, or what the server has. */
        public int value() {
            RestockSettings now = settings.get();
            int real = now == null ? 0 : now.reserve();
            if (dragged >= 0) return dragged;
            if (asked < 0) return real;
            if (asked != real && System.currentTimeMillis() - askedAt < WAIT) return asked;
            asked = -1;
            return real;
        }

        private int valueAt(double mouseX) {
            return Mth.clamp((int) Math.round((mouseX - getX() - KNOB / 2.0) * 64 / (getWidth() - KNOB)), 0, 64);
        }

        private void ask(int value) {
            if (value == value()) return;
            asked = value;
            askedAt = System.currentTimeMillis();
            send.accept(UtilityUpgrades.RESERVE + value);
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            dragged = valueAt(event.x());
        }

        @Override
        protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
            if (dragged >= 0) dragged = valueAt(event.x());
        }

        @Override
        public void onRelease(MouseButtonEvent event) {
            if (dragged < 0) return;
            int value = dragged;
            dragged = -1;
            ask(value);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (!active || !event.isLeft() && !event.isRight()) return false;
            ask(Mth.clamp(value() + (event.isRight() ? 1 : -1), 0, 64));
            return true;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int grooveY = getY() + OUT;
            int height = getHeight() - 2 * OUT;
            int knobX = getX() + (getWidth() - KNOB) * value() / 64;
            WindowParts.slider(graphics, getX(), grooveY, getWidth(), height);
            if (filled) Steel.rect(graphics, getX() + 1, grooveY + 1, knobX - getX(), height - 2, 0xFF4B8A3C);
            Steel.knob(graphics, knobX, getY(), KNOB, getHeight(), active, active && (dragged >= 0 || isHoveredOrFocused()));
            handleCursor(graphics);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    /** Forgets the remembered kinds. Its tooltip says how many there are. */
    public class ForgetButton extends Steel.SteelButton {

        private int kinds = -1;

        public ForgetButton(int x, int y, int width, int height, Component label) {
            super(x, y, width, height, label, () -> send.accept(UtilityUpgrades.FORGET));
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            RestockSettings now = settings.get();
            int count = now == null ? 0 : now.known().size();
            active = count > 0;
            if (count != kinds) {
                kinds = count;
                setTooltip(Tooltip.create(Component.empty().append(text(count == 1 ? "remembers_one" : "remembers", count))
                        .append("\n").append(text("forget_hint"))));
            }
            super.extractContents(graphics, mouseX, mouseY, partialTick);
        }
    }

    /** A sunken field with the same edges as an item slot. */
    public static void inset(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + height, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + width, y + height, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, color);
    }

    /** A line across a window. */
    public static void line(GuiGraphicsExtractor graphics, int x, int y, int width) {
        graphics.fill(x, y, x + width, y + 1, 0xFF8B8B8B);
        graphics.fill(x, y + 1, x + width, y + 2, 0xFFFFFFFF);
    }
}
