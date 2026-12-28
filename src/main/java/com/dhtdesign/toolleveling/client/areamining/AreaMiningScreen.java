package com.dhtdesign.toolleveling.client.areamining;

import com.dhtdesign.toolleveling.client.ToolSettingsScreen;
import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.network.ToolSettingPayload;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiningMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Area Mining Settings: choose 1x1, 3x3 or 5x5 on a tool with the 5x5 Mining card. Opened from its cell in Tool Settings.
 * One big box for each pattern: a picture of it on a wall (blue = the block you hit), its size, how many blocks it breaks
 * and what that costs. Click a box to choose it: the chosen one is green.
 * The boxes only ask the server; the window changes when the server sends the tool back.
 */
public class AreaMiningScreen extends Screen {

    private static final int PADDING = 8;
    private static final int BOX_WIDTH = 76;
    private static final int BOX_HEIGHT = 84;
    private static final int BOX_GAP = 4;
    private static final int BOXES_Y = 20;
    private static final int DONE_Y = BOXES_Y + BOX_HEIGHT + 5;
    private static final int DONE_HEIGHT = 16;
    private static final int PANEL_WIDTH = 2 * PADDING + 3 * BOX_WIDTH + 2 * BOX_GAP;
    private static final int PANEL_HEIGHT = DONE_Y + DONE_HEIGHT + 7;
    /** The picture of a pattern, in every box the same size. */
    private static final int PICTURE = 40;
    private static final int MIN_SQUARES = 5;

    private static final int BOX_COLOR = 0xFFB8B8B8;
    private static final int EMPTY_EDGE_COLOR = 0xFFABABAB;
    private static final int EMPTY_COLOR = 0xFFC4C4C4;
    private static final int EXTRA_EDGE_COLOR = 0xFF46484C;
    private static final int EXTRA_COLOR = 0xFF76787D;
    private static final int HIT_EDGE_COLOR = 0xFF1F4F70;
    private static final int HIT_COLOR = 0xFF4189B8;

    /** The tool the boxes were made for. */
    private ItemStack shownStack = ItemStack.EMPTY;
    private int left;
    private int panelTop;

    public AreaMiningScreen() {
        super(Component.literal("Area Mining Settings"));
    }

    private static ItemStack held() {
        return Minecraft.getInstance().player == null ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
    }

    @Override
    protected void init() {
        shownStack = held();
        left = (width - PANEL_WIDTH) / 2;
        panelTop = (height - PANEL_HEIGHT) / 2;
        AreaMiningMode chosen = AreaMiningMode.of(shownStack);
        for (AreaMiningMode mode : AreaMiningMode.values()) addRenderableWidget(new PatternBox(mode, mode == chosen));
        addRenderableWidget(Button.builder(Component.literal("Done"), clicked -> onClose())
                .bounds(left + PADDING, panelTop + DONE_Y, PANEL_WIDTH - 2 * PADDING, DONE_HEIGHT).build());
    }

    @Override
    public void tick() {
        // Closed when the player no longer holds a tool with the card, and made again when the server sends the tool back.
        if (!AreaMiner.has5x5Upgrade(held())) Minecraft.getInstance().gui.setScreen(null);
        else if (held() != shownStack) rebuildWidgets();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        WindowParts.window(graphics, left, panelTop, PANEL_WIDTH, PANEL_HEIGHT);
        WindowParts.centered(graphics, font, title, left + PANEL_WIDTH / 2, panelTop + 7, WindowParts.TEXT_COLOR);
    }

    /** The pattern as you see it on a wall. The block you hit is in the same square in every box. */
    private static void drawPattern(GuiGraphicsExtractor graphics, AreaMiningMode mode, int middleX, int top) {
        // Smaller squares when the server made the 5x5 pattern bigger, so it still fits in the box.
        int squares = Math.max(MIN_SQUARES, 2 * AreaMiningMode.FIVE.radius() + 1);
        int size = PICTURE / squares;
        int gridLeft = middleX - squares * size / 2;
        int gridTop = top + (PICTURE - squares * size) / 2;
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
            }
        }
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

    /** One pattern. Gray and not clickable when it is turned off on the server. */
    private class PatternBox extends AbstractButton {

        private final AreaMiningMode mode;
        private final boolean chosen;

        PatternBox(AreaMiningMode mode, boolean chosen) {
            super(left + PADDING + mode.ordinal() * (BOX_WIDTH + BOX_GAP), panelTop + BOXES_Y, BOX_WIDTH, BOX_HEIGHT, Component.literal(mode.label()));
            this.mode = mode;
            this.chosen = chosen;
            active = mode.isAllowed();
            if (!active) setTooltip(Tooltip.create(Component.literal("Turned off on this server.")));
        }

        @Override
        public void onPress(InputWithModifiers input) {
            ClientPacketDistributor.sendToServer(new ToolSettingPayload(ToolSettingPayload.areaMiningMode(mode)));
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            WindowParts.box(graphics, getX(), getY(), getWidth(), getHeight(),
                    chosen ? WindowParts.GREEN_BOX : active ? BOX_COLOR : WindowParts.GRAY_BOX, active && isHoveredOrFocused());
            int middle = getX() + getWidth() / 2;
            drawPattern(graphics, mode, middle, getY() + 5);
            int blocks = mode.maxBlocks();
            int durability = 1 + (blocks - 1) * mode.durabilityPerBlock();
            line(graphics, mode.label(), middle, 50, active ? WindowParts.TEXT_COLOR : WindowParts.HEADING_COLOR);
            line(graphics, blocks == 1 ? "1 block" : blocks + " blocks", middle, 61, WindowParts.HEADING_COLOR);
            line(graphics, "Durability: " + durability, middle, 71, WindowParts.HEADING_COLOR);
        }

        private void line(GuiGraphicsExtractor graphics, String text, int middle, int y, int color) {
            WindowParts.centered(graphics, font, Component.literal(text), middle, getY() + y, color);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
