package com.dhtdesign.toolleveling.client.lunchbox;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.HotbarCounter;
import com.dhtdesign.toolleveling.client.quiver.QuiverHud;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.lunchbox.CarriedBox;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxData;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxEvents;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The food counter left of the hotbar: the food your Lunch Box eats next and how much of it is left.
 * A green dot means automatic eating is on. It sits above the quiver's arrow counter if you carry both.
 * The side panel of the Tool Belt window switches it on and off for the basket in the belt.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class LunchBoxHud {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;
    private static final int GREEN = 0xFF3CD65A;

    /** What the counter shows. Looked up once per tick (see update), not every frame. */
    private static int updatedAt = -1;
    /** The food to show (or the box itself if there is nothing to eat), or EMPTY if the player carries no box. */
    private static ItemStack icon = ItemStack.EMPTY;
    private static int left;
    /** True if this box feeds the player by itself: shows the green dot. */
    private static boolean automatic;

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath("toolleveling", "lunch_box_food"), LunchBoxHud::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || player.isSpectator() || mc.gui.hud.isHidden()) return; // hidden = F1
        if (!ToolConfig.isLoaded() || !ToolConfig.LUNCH_BOX_SHOW_HUD.get()) return;
        update(player);
        if (icon.isEmpty()) return;

        int y = HotbarCounter.bottomRow(graphics);
        if (QuiverHud.isShown(player)) y -= HotbarCounter.ROW_HEIGHT;
        int x = HotbarCounter.drawLeft(mc, player, graphics, icon, String.valueOf(left), y, left > 0 ? WHITE : RED);
        if (automatic) {
            graphics.nextStratum(); // on top of the food
            graphics.fill(x - 1, y - 1, x + 4, y + 4, 0xFF000000);
            graphics.fill(x, y, x + 3, y + 3, GREEN);
        }
    }

    /** Finds the box and the food to show, at most once per tick. */
    private static void update(Player player) {
        if (updatedAt == ClientEvents.ticks()) return;
        updatedAt = ClientEvents.ticks();
        List<CarriedBox> boxes = LunchBoxEvents.findBoxes(player);
        if (!ClientConfig.TOOL_BELT_SHOW_FOOD.get()) boxes.removeIf(CarriedBox::isInBelt);
        if (boxes.isEmpty()) {
            icon = ItemStack.EMPTY;
            return;
        }

        // The first box that has something to eat. If none has, the empty box itself with a red 0.
        CarriedBox carried = boxes.getFirst();
        ItemStack box = carried.get();
        int slot = -1;
        for (CarriedBox candidate : boxes) {
            slot = LunchBoxClient.nextSlot(candidate.get());
            if (slot < 0) continue;
            carried = candidate;
            box = candidate.get();
            break;
        }
        LunchBoxData data = LunchBoxItem.data(box);
        icon = slot < 0 ? box : data.get(slot).copyWithCount(1);
        left = slot < 0 ? 0 : data.countOf(icon);
        automatic = LunchBoxEvents.findAutoBoxes(player).stream().anyMatch(carried::isSame);
    }
}
