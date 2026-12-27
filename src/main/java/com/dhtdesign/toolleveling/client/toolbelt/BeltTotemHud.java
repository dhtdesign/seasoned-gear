package com.dhtdesign.toolleveling.client.toolbelt;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.HotbarCounter;
import com.dhtdesign.toolleveling.client.repair.RepairKitHud;
import com.dhtdesign.toolleveling.config.ClientConfig;
import com.dhtdesign.toolleveling.toolbelt.BeltTotem;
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
 * The totem icon right of the hotbar, while a Totem of Undying in a Tool Belt can save you.
 * The side panel of the Tool Belt window switches it on and off.
 * It sits above the counter of the Advanced Repair Kit, or in its place if that isn't shown.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class BeltTotemHud {

    private static final int WHITE = 0xFFFFFFFF;

    /** The totem to show, or EMPTY. Looked up once per tick (see draw), not every frame. */
    private static ItemStack icon = ItemStack.EMPTY;
    private static int updatedAt = -1;

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath("toolleveling", "tool_belt_totem"), BeltTotemHud::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || player.isSpectator() || mc.gui.hud.isHidden()) return; // hidden = F1
        if (updatedAt != ClientEvents.ticks()) {
            updatedAt = ClientEvents.ticks();
            icon = ClientConfig.TOOL_BELT_SHOW_TOTEM.get() ? BeltTotem.find(player) : ItemStack.EMPTY;
        }
        if (icon.isEmpty()) return;

        int y = HotbarCounter.bottomRow(graphics);
        if (RepairKitHud.isShown(player)) y -= HotbarCounter.ROW_HEIGHT;
        HotbarCounter.drawRight(mc, player, graphics, icon, "", y, WHITE);
    }
}
