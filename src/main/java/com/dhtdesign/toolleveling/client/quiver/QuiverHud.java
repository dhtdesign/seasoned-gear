package com.dhtdesign.toolleveling.client.quiver;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.HotbarCounter;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import com.dhtdesign.toolleveling.quiver.QuiverItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The arrow counter left of the hotbar: a quiver icon and the number of arrows in your quivers.
 * Only shows while you carry a quiver (in the inventory or its Curios slot). With several quivers it adds them up.
 * A switch in the Tool Belt's window hides it. Without a belt you can't reach that switch, so then it always shows.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class QuiverHud {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;

    /** What the counter shows. Looked up once per tick (see update), not every frame. */
    private static int updatedAt = -1;
    /** The quiver to show, or EMPTY if the player carries none. */
    private static ItemStack icon = ItemStack.EMPTY;
    private static int arrows;

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath("toolleveling", "quiver_arrows"), QuiverHud::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || player.isSpectator() || mc.gui.hud.isHidden()) return; // hidden = F1
        if (!isShown(player)) return;

        HotbarCounter.drawLeft(mc, player, graphics, icon, String.valueOf(arrows), HotbarCounter.bottomRow(graphics), arrows > 0 ? WHITE : RED);
    }

    /** True if the counter is on the screen: the player carries a quiver and didn't hide the counter. The Lunch Box counter then goes above it. */
    public static boolean isShown(Player player) {
        update(player);
        return !icon.isEmpty();
    }

    /** Searches the inventory for quivers and counts the arrows, at most once per tick. */
    private static void update(Player player) {
        if (updatedAt == ClientEvents.ticks()) return;
        updatedAt = ClientEvents.ticks();
        icon = ItemStack.EMPTY;
        arrows = 0;
        if (!ClientConfig.TOOL_BELT_SHOW_ARROWS.get() && !ToolBelts.carried(player).isEmpty()) return;
        for (ItemStack quiver : QuiverEvents.findQuivers(player)) {
            int count = countArrows(quiver);
            // Show the first quiver that has arrows, so the icon looks filled as long as there are any.
            if (icon.isEmpty() || (arrows == 0 && count > 0)) icon = quiver;
            arrows += count;
        }
    }

    /** Counts ordinary arrows, excluding both kinds of crossbow-only ammunition. */
    private static int countArrows(ItemStack quiver) {
        return quiver.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)
                .items().stream().filter(item -> !QuiverItem.isCrossbowAmmo(item.create())).mapToInt(ItemStackTemplate::count).sum();
    }
}
