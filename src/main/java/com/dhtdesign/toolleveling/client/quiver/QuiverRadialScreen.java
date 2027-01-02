package com.dhtdesign.toolleveling.client.quiver;

import static com.dhtdesign.toolleveling.client.toolbelt.ToolBeltRadialScreen.*;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.toolbelt.ToolBeltClient;
import com.dhtdesign.toolleveling.network.quiver.QuiverPayload;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.upgrade.sniper.SpecialBoltItem;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * The radial menu of the quiver. Hold the key (Shift) with a bow or crossbow in your main hand, point the mouse at an
 * arrow and let go. It only chooses which arrow is shot: no arrows move.
 * One segment per kind of arrow, clockwise from the top in the order of the quiver. The yellow edge is the arrow shot next.
 * Letting go in the middle, clicking there or right-clicking closes the menu without changing anything.
 * With a crossbow, the firework rockets in the quiver are there too.
 * It looks and works like the Tool Belt's menu, and uses its colors and round shapes.
 */
public class QuiverRadialScreen extends Screen {

    public static final Identifier FLIGHT = Identifier.fromNamespaceAndPath(ToolLeveling.MODID, "quiver/flight");
    private static final Identifier STAR = Identifier.fromNamespaceAndPath(ToolLeveling.MODID, "quiver/star");
    public static final int SMALL_ICON = 7;

    private List<ItemStack> choices = List.of();
    private ItemStack next = ItemStack.EMPTY;
    private int hovered = -1;
    private boolean done;
    private ClientInput normalInput;
    private ClientInput walkingInput;

    public QuiverRadialScreen() {
        super(Component.translatable("toolleveling.quiver.menu"));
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
        choices = QuiverEvents.choices(player);
        next = QuiverEvents.nextArrow(player);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---------------- Selecting ----------------

    @Override
    public void tick() {
        if (minecraft.player != null) findChoices(minecraft.player);
        if (minecraft.player == null || choices.isEmpty()) {
            onClose(); // the bow, the quiver or the arrows are gone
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

    /** Chooses the arrow the mouse points at, and closes the menu. In the middle: only closes it. */
    private void letGo() {
        if (done) return;
        done = true;
        if (hovered >= 0 && hovered < choices.size()) {
            ClientPacketDistributor.sendToServer(new QuiverPayload(choices.get(hovered).copyWithCount(1)));
        }
        onClose();
    }

    /** The segment in this direction, also outside the circle. -1 = the middle. */
    private int choiceAt(double mouseX, double mouseY) {
        double x = mouseX - width / 2.0;
        double y = mouseY - height / 2.0;
        if (choices.isEmpty() || x * x + y * y < INNER * INNER) return -1;
        double turn = Math.atan2(x, -y) / (2 * Math.PI); // 0 = up, clockwise
        return Math.floorMod(Math.round(turn * choices.size()), choices.size());
    }

    // ---------------- Drawing ----------------

    /** Only a little darker, without blur, so you still see what happens around you. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, DIM);
    }

    private boolean isNext(ItemStack arrow) {
        return ItemStack.isSameItemSameComponents(arrow, next);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        hovered = choiceAt(mouseX, mouseY);
        int centerX = width / 2;
        int centerY = height / 2;
        float size = Mth.TWO_PI / Math.max(1, choices.size());

        for (int i = 0; i < choices.size(); i++) {
            boolean isHovered = i == hovered;
            boolean isNext = isNext(choices.get(i));
            float from = (i - 0.5f) * size;
            ring(graphics, centerX, centerY, INNER, OUTER, from, from + size, isHovered ? SEGMENT_HOVERED : SEGMENT);
            ring(graphics, centerX, centerY, OUTER, OUTER + (isHovered || isNext ? 2 : 1), from, from + size,
                    isNext ? EDGE_IN_HAND : isHovered ? EDGE_HOVERED : EDGE);
        }
        ring(graphics, centerX, centerY, 0, MIDDLE, 0, Mth.TWO_PI, MIDDLE_COLOR);
        ring(graphics, centerX, centerY, MIDDLE, MIDDLE + 1, 0, Mth.TWO_PI, EDGE);

        graphics.nextStratum();
        float distance = (INNER + OUTER) / 2f;
        for (int i = 0; i < choices.size(); i++) {
            int x = centerX + Math.round(Mth.sin(i * size) * distance) - 8;
            int y = centerY - Math.round(Mth.cos(i * size) * distance) - 8;
            if (QuiverItem.isRocket(choices.get(i))) {
                y -= 5; // the rocket and the numbers together are in the middle of the segment
                drawRocketNumbers(graphics, choices.get(i), x + 8, y + 20);
            }
            graphics.item(choices.get(i), x, y);
            graphics.itemDecorations(font, choices.get(i), x, y); // the number of arrows
        }
        drawMiddle(graphics, centerX, centerY);
    }

    /** The name of the arrow you point at, its potion effect, and whether it is shot next. */
    private void drawMiddle(GuiGraphicsExtractor graphics, int x, int y) {
        if (hovered < 0 || hovered >= choices.size()) {
            drawLines(graphics, title, x, y - 9, WHITE);
            return;
        }
        ItemStack arrow = choices.get(hovered);
        int lineY = drawLines(graphics, arrow.getHoverName(), x, y - 24, WHITE) + 1;
        Component effect = QuiverItem.isRocket(arrow) ? rocketInfo(arrow) : effect(arrow);
        if (effect != null) lineY = drawLines(graphics, effect, x, lineY, GRAY) + 1;
        if (!isNext(arrow)) return;
        String key = (QuiverEvents.isOnlyRocket(choices) || arrow.is(net.minecraft.world.item.Items.TORCH) || SpecialBoltItem.isBolt(arrow)) ? "toolleveling.quiver.stop" : "toolleveling.quiver.next";
        drawLines(graphics, Component.translatable(key), x, lineY, EDGE_IN_HAND);
    }

    private static int flight(ItemStack rocket) {
        Fireworks fireworks = rocket.get(DataComponents.FIREWORKS);
        return fireworks == null ? 0 : fireworks.flightDuration();
    }

    private static int stars(ItemStack rocket) {
        Fireworks fireworks = rocket.get(DataComponents.FIREWORKS);
        return fireworks == null ? 0 : fireworks.explosions().size();
    }

    /** All rockets look the same, so their flight and their stars (if there are any) are under them, centered on x. */
    private void drawRocketNumbers(GuiGraphicsExtractor graphics, ItemStack rocket, int x, int y) {
        String flight = String.valueOf(flight(rocket));
        String stars = stars(rocket) == 0 ? "" : String.valueOf(stars(rocket));
        int flightWidth = SMALL_ICON + 1 + font.width(flight);
        int starsWidth = stars.isEmpty() ? 0 : 4 + SMALL_ICON + 1 + font.width(stars);
        int left = x - (flightWidth + starsWidth) / 2;
        drawNumber(graphics, font, FLIGHT, flight, left, y, WHITE);
        if (!stars.isEmpty()) drawNumber(graphics, font, STAR, stars, left + flightWidth + 4, y, EDGE_IN_HAND);
    }

    /** A small icon with a number right of it. Also used by RocketHud. */
    public static void drawNumber(GuiGraphicsExtractor graphics, Font font, Identifier icon, String number, int x, int y, int color) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon, x, y, SMALL_ICON, SMALL_ICON);
        graphics.text(font, number, x + SMALL_ICON + 1, y, color);
    }

    /** The same in words, for the middle. Without stars a rocket does no damage. */
    private static Component rocketInfo(ItemStack rocket) {
        int stars = stars(rocket);
        int flight = flight(rocket);
        return stars == 0 ? Component.translatable("toolleveling.quiver.rocket_no_stars", flight)
                : Component.translatable("toolleveling.quiver.rocket", flight, stars);
    }

    /** The first potion effect with its strength and time: "Arrow of Harming" has the same name for level I and II. */
    private Component effect(ItemStack arrow) {
        SpecialBoltItem.Kind bolt = SpecialBoltItem.kind(arrow);
        if (bolt != null) return bolt.effect();
        PotionContents potion = arrow.get(DataComponents.POTION_CONTENTS);
        if (potion == null || !potion.hasEffects() || minecraft.level == null) return null;
        List<Component> lines = new ArrayList<>();
        PotionContents.addPotionTooltip(potion.getAllEffects(), lines::add,
                arrow.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1f), minecraft.level.tickRateManager().tickrate());
        return lines.isEmpty() ? null : lines.getFirst();
    }

    /** Minecraft only starts a new line at a space and cuts a word that is too wide, such as "Armor-Piercin". This starts it after the hyphen. */
    private Component breakAtHyphens(Component text) {
        String[] words = text.getString().split(" ");
        boolean changed = false;
        for (int i = 0; i < words.length; i++) {
            if (font.width(words[i]) <= MIDDLE_TEXT_WIDTH) continue;
            int end = font.plainSubstrByWidth(words[i], MIDDLE_TEXT_WIDTH).lastIndexOf('-') + 1;
            if (end == 0) continue;
            words[i] = words[i].substring(0, end) + "\n" + words[i].substring(end);
            changed = true;
        }
        return changed ? Component.literal(String.join(" ", words)).withStyle(text.getStyle()) : text;
    }

    /** Centered text on at most two lines. Returns the height below it. */
    private int drawLines(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        List<FormattedCharSequence> lines = font.split(breakAtHyphens(text), MIDDLE_TEXT_WIDTH);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            graphics.centeredText(font, lines.get(i), x, y, color);
            y += 10;
        }
        return y;
    }
}
