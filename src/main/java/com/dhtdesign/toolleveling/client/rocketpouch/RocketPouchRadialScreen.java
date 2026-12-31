package com.dhtdesign.toolleveling.client.rocketpouch;

import static com.dhtdesign.toolleveling.client.toolbelt.ToolBeltRadialScreen.*;

import com.dhtdesign.toolleveling.client.toolbelt.ToolBeltClient;
import com.dhtdesign.toolleveling.network.rocketpouch.RocketPouchSelectPayload;
import com.dhtdesign.toolleveling.client.quiver.QuiverClient;
import com.dhtdesign.toolleveling.rocketpouch.RocketPouches;
import net.minecraft.world.item.Items;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Selects a flight duration while gliding, using the existing Quiver menu key. */
public class RocketPouchRadialScreen extends Screen {

    private final int[] counts = new int[3];
    private int active;
    private int hovered = -1;
    private boolean done;
    private ClientInput normalInput;
    private ClientInput walkingInput;

    public RocketPouchRadialScreen() {
        super(Component.translatable("toolleveling.rocket_pouch.menu"));
    }

    @Override
    protected void init() {
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        findChoices(player);
        if (walkingInput == null) {
            normalInput = player.input;
            walkingInput = new WalkingInput(minecraft.options);
            player.input = walkingInput;
        }
    }

    @Override
    public void removed() {
        QuiverClient.waitForRelease = true;
        LocalPlayer player = minecraft.player;
        if (player != null && player.input == walkingInput) player.input = normalInput;
    }

    private void findChoices(LocalPlayer player) {
        int[] available = RocketPouches.counts(player);
        System.arraycopy(available, 0, counts, 0, counts.length);
        active = RocketPouches.activeFlight(player);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---------------- Selecting ----------------

    @Override
    public void tick() {
        if (minecraft.player != null) findChoices(minecraft.player);
        if (minecraft.player == null || !minecraft.player.isFallFlying() || RocketPouches.carried(minecraft.player).isEmpty()) {
            onClose(); // no longer gliding or carrying a pouch
            return;
        }
        // The key may already have been let go before this screen opened.
        boolean keyboard = QuiverClient.QUIVER_KEY.getKey().getType() == InputConstants.Type.KEYBOARD;
        if (keyboard && !ToolBeltClient.isHeld(QuiverClient.QUIVER_KEY)) letGo();
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (!QuiverClient.QUIVER_KEY.matches(event)) return super.keyReleased(event);
        letGo();
        return true;
    }

    /** For players who bound the menu to a mouse button. */
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!QuiverClient.QUIVER_KEY.matchesMouse(event)) return super.mouseReleased(event);
        hovered = choiceAt(event.x(), event.y());
        letGo();
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) hovered = choiceAt(event.x(), event.y());
        else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) hovered = -1;
        else return super.mouseClicked(event, doubleClick);
        letGo();
        return true;
    }

    /** Chooses the flight duration the mouse points at, and closes the menu. In the middle: only closes it. */
    private void letGo() {
        if (done) return;
        done = true;
        if (hovered >= 0 && hovered < 3 && counts[hovered] > 0) {
            ClientPacketDistributor.sendToServer(new RocketPouchSelectPayload(hovered + 1));
        }
        onClose();
    }

    /** The segment in this direction, also outside the circle. -1 = the middle. */
    private int choiceAt(double mouseX, double mouseY) {
        double x = mouseX - width / 2.0;
        double y = mouseY - height / 2.0;
        if (x * x + y * y < INNER * INNER) return -1;
        double turn = Math.atan2(x, -y) / (2 * Math.PI); // 0 = up, clockwise
        return Math.floorMod(Math.round(turn * 3), 3);
    }

    // ---------------- Drawing ----------------

    /** Only a little darker, without blur, so you still see what happens around you. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, DIM);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        hovered = choiceAt(mouseX, mouseY);
        int centerX = width / 2;
        int centerY = height / 2;
        float size = Mth.TWO_PI / 3;

        for (int i = 0; i < 3; i++) {
            boolean isHovered = i == hovered;
            boolean isNext = i + 1 == active;
            float from = (i - 0.5f) * size;
            ring(graphics, centerX, centerY, INNER, OUTER, from, from + size, isHovered ? SEGMENT_HOVERED : SEGMENT);
            ring(graphics, centerX, centerY, OUTER, OUTER + (isHovered || isNext ? 2 : 1), from, from + size,
                    isNext ? EDGE_IN_HAND : isHovered ? EDGE_HOVERED : EDGE);
        }
        ring(graphics, centerX, centerY, 0, MIDDLE, 0, Mth.TWO_PI, MIDDLE_COLOR);
        ring(graphics, centerX, centerY, MIDDLE, MIDDLE + 1, 0, Mth.TWO_PI, EDGE);

        graphics.nextStratum();
        float distance = (INNER + OUTER) / 2f;
        for (int i = 0; i < 3; i++) {
            int x = centerX + Math.round(Mth.sin(i * size) * distance) - 8;
            int y = centerY - Math.round(Mth.cos(i * size) * distance) - 8;
            graphics.item(new ItemStack(Items.FIREWORK_ROCKET), x, y - 10);
            graphics.centeredText(font, Component.translatable("toolleveling.rocket_pouch.flight", i + 1), x + 8, y + 9,
                    counts[i] == 0 ? GRAY : WHITE);
            graphics.centeredText(font, String.valueOf(counts[i]), x + 8, y + 20, counts[i] == 0 ? GRAY : WHITE);
        }
        drawMiddle(graphics, centerX, centerY);
    }

    private void drawMiddle(GuiGraphicsExtractor graphics, int x, int y) {
        int flight = hovered >= 0 ? hovered + 1 : active;
        if (flight == 0) {
            graphics.centeredText(font, Component.translatable("toolleveling.rocket_pouch.empty"), x, y, GRAY);
            return;
        }
        graphics.centeredText(font, Component.translatable("toolleveling.rocket_pouch.flight", flight), x, y - 12, WHITE);
        graphics.centeredText(font, String.valueOf(counts[flight - 1]), x, y, counts[flight - 1] == 0 ? GRAY : WHITE);
        if (flight == active) graphics.centeredText(font, Component.translatable("toolleveling.rocket_pouch.next"), x, y + 12, EDGE_IN_HAND);
    }
}
