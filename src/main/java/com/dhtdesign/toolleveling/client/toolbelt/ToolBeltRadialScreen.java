package com.dhtdesign.toolleveling.client.toolbelt;

import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.network.toolbelt.ToolBeltPayload;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltData;
import com.dhtdesign.toolleveling.toolbelt.ToolBeltItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/**
 * The radial menu of the Tool Belt. Hold the key (R), point the mouse at a tool and let go.
 * The tool swaps places with the one you are holding. A held tool from the belt keeps its segment, with a yellow edge.
 * One segment per tool, clockwise from the top in the order of the belt, and Empty Hand as the last one if the belt has room.
 * The middle shows the tool you point at. Clicking works too: a tool selects it, the middle opens the belt.
 * You can keep walking while it is open. The quiver's menu (QuiverRadialScreen) uses its colors, round shapes and walking.
 */
public class ToolBeltRadialScreen extends Screen {

    public static final int OUTER = 108;
    public static final int INNER = 47;
    public static final int MIDDLE = 43;
    private static final int GAP = 1;
    /** Text in the middle must stay inside the circle. */
    public static final int MIDDLE_TEXT_WIDTH = 74;

    public static final int DIM = 0x50000000;
    public static final int SEGMENT = 0xD8000000 | Steel.DARK & 0xFFFFFF;
    public static final int SEGMENT_HOVERED = 0xE8000000 | Steel.SLOT & 0xFFFFFF;
    private static final int SEGMENT_BROKEN = 0xD8682622;
    private static final int SEGMENT_BROKEN_HOVERED = 0xE8963631;
    public static final int MIDDLE_COLOR = 0xE8000000 | Steel.DARKER & 0xFFFFFF;
    public static final int EDGE = Steel.OUTLINE;
    public static final int EDGE_HOVERED = 0xFFB5D88A;
    public static final int EDGE_IN_HAND = 0xFFFFD83D;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFFA0A0A0;
    private static final int RED = 0xFFFF6B60;

    /** One segment. slot = the belt slot, or ToolBelts.EMPTY_HAND. inHand = you are holding this right now. */
    private record Choice(int slot, ItemStack tool, boolean inHand) {
        boolean broken() {
            return ToolProgression.isBroken(tool);
        }
    }

    private List<Choice> choices = List.of();
    private int hovered = -1;
    private boolean done;
    private ClientInput normalInput;
    private ClientInput walkingInput;

    public ToolBeltRadialScreen() {
        super(ToolBeltClient.text("menu"));
    }

    @Override
    protected void init() {
        choices = findChoices();
        LocalPlayer player = minecraft.player;
        if (walkingInput == null && player != null) {
            normalInput = player.input;
            walkingInput = new WalkingInput(minecraft.options);
            player.input = walkingInput;
        }
    }

    @Override
    public void removed() {
        ToolBeltClient.waitForRelease = true;
        LocalPlayer player = minecraft.player;
        if (player != null && player.input == walkingInput) player.input = normalInput;
    }

    private List<Choice> findChoices() {
        List<Choice> found = new ArrayList<>();
        if (minecraft.player == null) return found;
        ItemStack belt = ToolBelts.active(minecraft.player);
        ToolBeltData data = ToolBeltItem.data(belt);
        ItemStack held = minecraft.player.getMainHandItem();
        int heldHome = ToolBelts.emptyHome(data, held);
        for (int slot = 0; slot < ToolBeltData.MAX_SLOTS; slot++) {
            boolean inHand = slot == heldHome;
            ItemStack tool = inHand ? held : data.get(slot);
            if (!tool.isEmpty()) found.add(new Choice(slot, tool, inHand));
        }
        // In a full belt there is no place to put the held tool, so Empty Hand could do nothing.
        if (ToolBeltItem.freeSlot(belt) >= 0) found.add(new Choice(ToolBelts.EMPTY_HAND, ItemStack.EMPTY, held.isEmpty()));
        return found;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---------------- Selecting ----------------

    @Override
    public void tick() {
        if (minecraft.player == null || ToolBelts.active(minecraft.player).isEmpty()) {
            onClose(); // the belt is gone
            return;
        }
        choices = findChoices();
        // The key may already have been let go before this screen opened.
        boolean keyboard = ToolBeltClient.TOOL_BELT_KEY.getKey().getType() == InputConstants.Type.KEYBOARD;
        if (keyboard && !ToolBeltClient.isHeld(ToolBeltClient.TOOL_BELT_KEY)) letGo();
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (!ToolBeltClient.TOOL_BELT_KEY.matches(event)) return super.keyReleased(event);
        letGo();
        return true;
    }

    /** For players who bound the menu to a mouse button. */
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!ToolBeltClient.TOOL_BELT_KEY.matchesMouse(event)) return super.mouseReleased(event);
        hovered = choiceAt(event.x(), event.y());
        letGo();
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        hovered = choiceAt(event.x(), event.y());
        if (hovered >= 0) {
            letGo();
        } else if (!done) {
            done = true;
            ToolBeltClient.choose(ToolBeltPayload.OPEN_BELT);
        }
        return true;
    }

    /** Selects what the mouse points at. In the middle: closes the menu and changes nothing. */
    private void letGo() {
        if (done) return;
        done = true;
        if (hovered >= 0 && hovered < choices.size() && !choices.get(hovered).inHand()) ToolBeltClient.choose(choices.get(hovered).slot());
        else onClose();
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

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        hovered = choiceAt(mouseX, mouseY);
        int centerX = width / 2;
        int centerY = height / 2;
        float size = Mth.TWO_PI / choices.size();

        for (int i = 0; i < choices.size(); i++) {
            Choice choice = choices.get(i);
            boolean isHovered = i == hovered;
            int color = choice.broken() ? (isHovered ? SEGMENT_BROKEN_HOVERED : SEGMENT_BROKEN)
                    : isHovered ? SEGMENT_HOVERED : SEGMENT;
            int edge = isHovered ? (choice.broken() ? RED : EDGE_HOVERED) : choice.inHand() ? EDGE_IN_HAND : EDGE;
            float from = (i - 0.5f) * size;
            ring(graphics, centerX, centerY, INNER, OUTER, from, from + size, color);
            ring(graphics, centerX, centerY, OUTER, OUTER + (isHovered || choice.inHand() ? 2 : 1), from, from + size, edge);
        }
        ring(graphics, centerX, centerY, 0, MIDDLE, 0, Mth.TWO_PI, MIDDLE_COLOR);
        ring(graphics, centerX, centerY, MIDDLE, MIDDLE + 1, 0, Mth.TWO_PI, EDGE);

        graphics.nextStratum();
        float distance = (INNER + OUTER) / 2f;
        for (int i = 0; i < choices.size(); i++) {
            int x = centerX + Math.round(Mth.sin(i * size) * distance);
            int y = centerY - Math.round(Mth.cos(i * size) * distance);
            drawChoice(graphics, choices.get(i), x, y);
        }
        drawMiddle(graphics, centerX, centerY);
    }

    /** The tool, its level, and its own name if it was renamed. x and y are the middle of the segment. */
    private void drawChoice(GuiGraphicsExtractor graphics, Choice choice, int x, int y) {
        ItemStack tool = choice.tool();
        if (tool.isEmpty()) {
            graphics.centeredText(font, ToolBeltClient.text("empty_hand_1"), x, y - 9, WHITE);
            graphics.centeredText(font, ToolBeltClient.text("empty_hand_2"), x, y + 1, WHITE);
            return;
        }
        boolean renamed = tool.has(DataComponents.CUSTOM_NAME);
        int top = y - (renamed ? 18 : 13);
        if (renamed) {
            int room = Math.min(64, (int) (Mth.TWO_PI * (INNER + OUTER) / 2 / choices.size()) - 10);
            graphics.centeredText(font, shorten(tool.getHoverName().getString(), room), x, top, choice.broken() ? RED : WHITE);
            top += 10;
        }
        graphics.item(tool, x - 8, top);
        if (ToolConfig.TOOL_BELT_SHOW_DURABILITY.get()) graphics.itemDecorations(font, tool, x - 8, top);
        if (ToolConfig.TOOL_BELT_SHOW_LEVEL.get() && ToolProgression.isLevelingTool(tool)) {
            graphics.centeredText(font, ToolBeltClient.text("level_short", ToolProgression.getLevel(tool)), x, top + 18,
                    choice.broken() ? RED : WHITE);
        }
    }

    private String shorten(String name, int room) {
        if (font.width(name) <= room) return name;
        return font.plainSubstrByWidth(name, room - font.width("...")).stripTrailing() + "...";
    }

    /** Everything about the tool you point at. */
    private void drawMiddle(GuiGraphicsExtractor graphics, int x, int y) {
        if (hovered < 0 || hovered >= choices.size()) {
            drawLines(graphics, ToolBeltClient.text("open_belt"), x, y - 9, 2, GRAY);
            return;
        }
        Choice choice = choices.get(hovered);
        ItemStack tool = choice.tool();
        if (tool.isEmpty()) {
            drawLines(graphics, ToolBeltClient.text("empty_hand"), x, y - 4, 1, WHITE);
            return;
        }
        boolean showLevel = ToolConfig.TOOL_BELT_SHOW_LEVEL.get() && ToolProgression.isLevelingTool(tool);
        boolean showDurability = ToolConfig.TOOL_BELT_SHOW_DURABILITY.get() && tool.isDamageableItem();
        int lineY = drawLines(graphics, tool.getHoverName(), x, y - 24, 2, choice.broken() ? RED : WHITE) + 1;
        if (choice.broken()) {
            graphics.centeredText(font, ToolBeltClient.text("broken"), x, lineY, RED);
            lineY += 11;
        } else if (showLevel) {
            graphics.centeredText(font, ToolBeltClient.text("level", ToolProgression.getLevel(tool)), x, lineY, WHITE);
            lineY += 11;
        }
        if (!showDurability) return;
        int left = ToolProgression.usesLeft(tool);
        int barWidth = 50;
        int filled = Mth.clamp(Math.round(barWidth * left / (float) tool.getMaxDamage()), 0, barWidth);
        graphics.fill(x - barWidth / 2, lineY, x + barWidth / 2, lineY + 3, 0xFF454545);
        graphics.fill(x - barWidth / 2, lineY, x - barWidth / 2 + filled, lineY + 3, 0xFF000000 | tool.getBarColor());
        graphics.centeredText(font, left + "/" + tool.getMaxDamage(), x, lineY + 6, GRAY);
    }

    /** Centered text on at most this many lines. Returns the height below it. */
    private int drawLines(GuiGraphicsExtractor graphics, Component text, int x, int y, int maxLines, int color) {
        List<FormattedCharSequence> lines = font.split(text, MIDDLE_TEXT_WIDTH);
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            graphics.centeredText(font, lines.get(i), x, y, color);
            y += 10;
        }
        return y;
    }

    // ---------------- Round shapes ----------------

    public static void ring(GuiGraphicsExtractor graphics, int x, int y, float inner, float outer, float from, float to, int color) {
        ScreenRectangle bounds = new ScreenRectangle(x - OUTER - 3, y - OUTER - 3, 2 * OUTER + 6, 2 * OUTER + 6)
                .transformMaxBounds(graphics.pose());
        graphics.submitGuiElementRenderState(
                new Ring(new Matrix3x2f(graphics.pose()), x, y, inner, outer, from, to, color, bounds));
    }

    /** A piece of a ring. Angles in radians: 0 = up, clockwise. Neighbours keep a small gap between them. */
    private record Ring(Matrix3x2fc pose, int x, int y, float inner, float outer, float from, float to, int color,
                        ScreenRectangle bounds) implements GuiElementRenderState {

        private static final float STEP = Mth.TWO_PI / 120;

        @Override
        public void buildVertices(VertexConsumer vertices) {
            boolean full = to - from >= Mth.TWO_PI - 0.001f;
            int steps = Math.max(1, Mth.ceil((to - from) / STEP));
            for (int i = 0; i < steps; i++) {
                float start = i / (float) steps;
                float end = (i + 1) / (float) steps;
                vertex(vertices, outer, start, full);
                vertex(vertices, inner, start, full);
                vertex(vertices, inner, end, full);
                vertex(vertices, outer, end, full);
            }
        }

        private void vertex(VertexConsumer vertices, float radius, float part, boolean full) {
            float gap = full || radius <= 0 ? 0 : GAP / 2f / radius;
            float angle = Mth.lerp(part, from + gap, to - gap);
            vertices.addVertexWith2DPose(pose, x + (float) Math.sin(angle) * radius, y - (float) Math.cos(angle) * radius).setColor(color);
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }

    // ---------------- Walking ----------------

    /** Minecraft ignores the movement keys while a screen is open. This reads them directly, so you don't stop. */
    public static class WalkingInput extends ClientInput {
        private final Options options;

        public WalkingInput(Options options) {
            this.options = options;
        }

        @Override
        public void tick() {
            keyPresses = new Input(
                    ToolBeltClient.isHeld(options.keyUp), ToolBeltClient.isHeld(options.keyDown),
                    ToolBeltClient.isHeld(options.keyLeft), ToolBeltClient.isHeld(options.keyRight),
                    ToolBeltClient.isHeld(options.keyJump), ToolBeltClient.isHeld(options.keyShift),
                    ToolBeltClient.isHeld(options.keySprint));
            moveVector = new Vec2(direction(keyPresses.left(), keyPresses.right()),
                    direction(keyPresses.forward(), keyPresses.backward())).normalized();
        }

        private static float direction(boolean positive, boolean negative) {
            return positive == negative ? 0 : positive ? 1 : -1;
        }
    }
}
