package com.dhtdesign.toolleveling.client;

import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Draws the counters next to the hotbar: an icon with a number. The icon is always on the hotbar's side.
 * On the left are the arrows (QuiverHud) and the food (LunchBoxHud), on the right the Advanced Repair Kit (RepairKitHud)
 * and the totem in the Tool Belt (BeltTotemHud, only an icon).
 */
public class HotbarCounter {

    /** How much higher the counter above another one is. */
    public static final int ROW_HEIGHT = 18;
    private static final int HALF_HOTBAR = 91;
    private static final int OFFHAND_WIDTH = 29;
    private static final int ICON = 16;
    /** Space between an icon and its number. More on the left, where the green dot of the food counter is in the corner. */
    private static final int LEFT_TEXT_GAP = 4;
    private static final int RIGHT_TEXT_GAP = 2;
    /** Space between the hotbar and an icon. The quiver has 2 empty pixels at its right edge, so both sides look the same. */
    private static final int LEFT_GAP = 10;
    private static final int RIGHT_GAP = 12;

    /** Where counters go that are not above another one: at the height of the hotbar items. */
    public static int bottomRow(GuiGraphicsExtractor graphics) {
        return graphics.guiHeight() - 19;
    }

    /** Draws the number and then the icon, left of the hotbar. Returns the x of the icon. */
    public static int drawLeft(Minecraft mc, Player player, GuiGraphicsExtractor graphics, ItemStack icon, String text, int y, int color) {
        int x = graphics.guiWidth() / 2 - HALF_HOTBAR - LEFT_GAP - ICON;
        if (sideInUse(mc, player, HumanoidArm.LEFT)) x -= OFFHAND_WIDTH;
        graphics.item(icon, x, y);
        graphics.text(mc.font, text, x - LEFT_TEXT_GAP - mc.font.width(text), y + 5, color);
        return x;
    }

    /** Draws the icon and then the number, right of the hotbar. */
    public static void drawRight(Minecraft mc, Player player, GuiGraphicsExtractor graphics, ItemStack icon, String text, int y, int color) {
        int x = graphics.guiWidth() / 2 + HALF_HOTBAR + RIGHT_GAP;
        if (sideInUse(mc, player, HumanoidArm.RIGHT)) x += OFFHAND_WIDTH;
        graphics.item(icon, x, y);
        graphics.text(mc.font, text, x + ICON + RIGHT_TEXT_GAP, y + 5, color);
    }

    /** Minecraft draws the offhand item on one side of the hotbar, and the attack indicator (if set to Hotbar) on the other side. */
    private static boolean sideInUse(Minecraft mc, Player player, HumanoidArm side) {
        if (player.getMainArm() != side) return !player.getOffhandItem().isEmpty();
        return mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR;
    }
}
