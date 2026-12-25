package com.dhtdesign.toolleveling.client.areamining;

import com.dhtdesign.toolleveling.client.ToolSettingsScreen;
import com.dhtdesign.toolleveling.network.ToolSettingPayload;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Area Mining Settings: choose 1x1, 3x3 or 5x5 on a tool with the 5x5 Mining card. Opened from its cell in Tool Settings.
 * From top to bottom: a button for each pattern (the chosen one has a blue edge), a picture of the pattern on a wall
 * (blue P = the block you hit, gray X = the extra blocks), the numbers, and Done.
 * The buttons only ask the server; the window changes when the server sends the tool back.
 */
public class AreaMiningScreen extends Screen {

    private static final int PANEL_WIDTH = 176;
    private static final int PADDING = 8;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 4;
    private static final int MODES_Y = 20;
    private static final int GRID_Y = 46;
    /** From one square of the picture to the next. */
    private static final int SQUARE = 16;
    /** The picture is never smaller than 5x5, so it doesn't jump around when you choose another pattern. */
    private static final int MIN_SQUARES = 5;

    /** Minecraft's own chest screen. We use its border and background, so this looks right with resource packs too. */
    private static final Identifier CHEST_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int CHEST_TEXTURE_SIZE = 256;
    /** The top edge with the rounded corners. */
    private static final int EDGE_TOP = 4;
    /** A part below it with only the side borders and the plain background: repeated to fill the height. */
    private static final int MIDDLE_HEIGHT = 12;
    /** The bottom edge of the picture. */
    private static final int EDGE_BOTTOM_Y = 215;
    private static final int EDGE_BOTTOM = 7;

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int EMPTY_EDGE_COLOR = 0xFFABABAB;
    private static final int EMPTY_COLOR = 0xFFB8B8B8;
    private static final int EXTRA_EDGE_COLOR = 0xFF46484C;
    private static final int EXTRA_COLOR = 0xFF76787D;
    private static final int HIT_EDGE_COLOR = 0xFF1F4F70;
    private static final int HIT_COLOR = 0xFF4189B8;
    private static final int LETTER_COLOR = 0xFFFFFFFF;

    /** The tool the buttons were made for. */
    private ItemStack shownStack = ItemStack.EMPTY;
    private int left;
    private int panelTop;
    private int panelHeight;
    /** Gets a blue edge. */
    private Button chosenButton;
    /** Squares in the picture from side to side. */
    private int squares;

    public AreaMiningScreen() {
        super(Component.literal("Area Mining Settings"));
    }

    private static ItemStack held() {
        return Minecraft.getInstance().player == null ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
    }

    @Override
    protected void init() {
        shownStack = held();
        squares = Math.max(MIN_SQUARES, 2 * AreaMiningMode.FIVE.radius() + 1);
        int numbersY = GRID_Y + squares * squareSize() + 6;
        panelHeight = numbersY + 24 + BUTTON_HEIGHT + PADDING;
        left = (width - PANEL_WIDTH) / 2;
        panelTop = (height - panelHeight) / 2;

        AreaMiningMode chosen = AreaMiningMode.of(shownStack);
        AreaMiningMode[] modes = AreaMiningMode.values();
        int buttonWidth = (PANEL_WIDTH - 2 * PADDING - (modes.length - 1) * BUTTON_GAP) / modes.length;
        for (int i = 0; i < modes.length; i++) {
            AreaMiningMode mode = modes[i];
            Button button = Button.builder(Component.literal(mode.label()),
                            clicked -> ClientPacketDistributor.sendToServer(new ToolSettingPayload(ToolSettingPayload.areaMiningMode(mode))))
                    .bounds(left + PADDING + i * (buttonWidth + BUTTON_GAP), panelTop + MODES_Y, buttonWidth, BUTTON_HEIGHT).build();
            button.active = mode.isAllowed();
            if (mode == chosen) chosenButton = button;
            if (!mode.isAllowed()) button.setTooltip(Tooltip.create(Component.literal("Turned off on this server.")));
            addRenderableWidget(button);
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), clicked -> onClose())
                .bounds(left + PADDING, panelTop + panelHeight - PADDING - BUTTON_HEIGHT, PANEL_WIDTH - 2 * PADDING, BUTTON_HEIGHT).build());
    }

    /** Smaller squares when the server made the 5x5 pattern bigger, so the window still fits on the screen. */
    private int squareSize() {
        return SQUARE * MIN_SQUARES / squares;
    }

    @Override
    public void tick() {
        // Closed when the player no longer holds a tool with the card, and made again when the server sends the tool back.
        if (!AreaMiner.has5x5Upgrade(held())) Minecraft.getInstance().gui.setScreen(null);
        else if (held() != shownStack) rebuildWidgets();
    }

    /** The normal Minecraft window: rounded corners, light edge at the top left, dark edge at the bottom right. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int bottomEdge = panelTop + panelHeight - EDGE_BOTTOM;
        drawPanelPart(graphics, panelTop, 0, EDGE_TOP);
        for (int y = panelTop + EDGE_TOP; y < bottomEdge; y += MIDDLE_HEIGHT) {
            drawPanelPart(graphics, y, EDGE_TOP, Math.min(MIDDLE_HEIGHT, bottomEdge - y));
        }
        drawPanelPart(graphics, bottomEdge, EDGE_BOTTOM_Y, EDGE_BOTTOM);

        drawCentered(graphics, title.getString(), width / 2, panelTop + PADDING);
        graphics.fill(chosenButton.getX() - 1, chosenButton.getY() - 1, chosenButton.getRight() + 1, chosenButton.getBottom() + 1, HIT_COLOR);
        AreaMiningMode mode = AreaMiningMode.of(shownStack);
        drawPattern(graphics, mode);
        int numbersY = panelTop + GRID_Y + squares * squareSize() + 6;
        int extra = mode.maxBlocks() - 1;
        int leftNumberX = left + 44;
        int rightNumberX = left + 124;
        drawCentered(graphics, "Max blocks", leftNumberX, numbersY);
        drawCentered(graphics, String.valueOf(mode.maxBlocks()), leftNumberX, numbersY + 11);
        drawCentered(graphics, "Extra durability", rightNumberX, numbersY);
        drawCentered(graphics, String.valueOf(extra * mode.durabilityPerBlock()), rightNumberX, numbersY + 11);
    }

    private void drawPanelPart(GuiGraphicsExtractor graphics, int y, int textureY, int partHeight) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CHEST_TEXTURE, left, y, 0, textureY,
                PANEL_WIDTH, partHeight, CHEST_TEXTURE_SIZE, CHEST_TEXTURE_SIZE);
    }

    /** The pattern as you see it on a wall. The block you hit stays in the same square, whichever pattern is chosen. */
    private void drawPattern(GuiGraphicsExtractor graphics, AreaMiningMode mode) {
        int size = squareSize();
        int gridLeft = width / 2 - squares * size / 2;
        int gridTop = panelTop + GRID_Y;
        int hitColumn = squares / 2;
        int hitRow = squares / 2 + AreaMiningMode.FIVE.verticalOffset(); // counted from the top
        int middleRow = hitRow - mode.verticalOffset();
        for (int row = 0; row < squares; row++) {
            for (int column = 0; column < squares; column++) {
                boolean hit = row == hitRow && column == hitColumn;
                boolean extra = !hit && Math.abs(row - middleRow) <= mode.radius() && Math.abs(column - hitColumn) <= mode.radius();
                int x = gridLeft + column * size;
                int y = gridTop + row * size;
                graphics.fill(x, y, x + size - 1, y + size - 1, hit ? HIT_EDGE_COLOR : extra ? EXTRA_EDGE_COLOR : EMPTY_EDGE_COLOR);
                graphics.fill(x + 1, y + 1, x + size - 2, y + size - 2, hit ? HIT_COLOR : extra ? EXTRA_COLOR : EMPTY_COLOR);
                if (hit || extra) {
                    String letter = hit ? "P" : "X";
                    graphics.text(font, letter, x + (size - font.width(letter)) / 2, y + (size - 8) / 2, LETTER_COLOR, false);
                }
            }
        }
    }

    /** Dark text without a shadow, like the titles in Minecraft's own windows. */
    private void drawCentered(GuiGraphicsExtractor graphics, String text, int x, int y) {
        graphics.text(font, text, x - font.width(text) / 2, y, TEXT_COLOR, false);
    }

    /** Esc and Done return to Tool Settings. */
    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(new ToolSettingsScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
