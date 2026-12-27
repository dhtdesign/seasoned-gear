package com.dhtdesign.toolleveling.client.repair;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.client.HotbarCounter;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.repair.CarriedKit;
import com.dhtdesign.toolleveling.repair.RepairKitItem;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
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
 * The counter of the Advanced Repair Kit right of the hotbar: how much durability is stored in the kit in your Tool Belt.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class RepairKitHud {

    private static final int GREEN = 0xFF55FF55;
    private static final int YELLOW = 0xFFFFFF55;
    private static final int RED = 0xFFFF5555;
    private static final int DARK_RED = 0xFFAA0000;

    /** What the counter shows. Looked up once per tick (see update), not every frame. */
    private static int updatedAt = -1;
    /** The kit to show, or EMPTY for no counter. */
    private static ItemStack icon = ItemStack.EMPTY;
    private static String text = "";
    private static int color = GREEN;

    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath("toolleveling", "repair_kit_durability"), RepairKitHud::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || player.isSpectator() || mc.gui.hud.isHidden()) return; // hidden = F1
        update(player);
        if (icon.isEmpty()) return;

        HotbarCounter.drawRight(mc, player, graphics, icon, text, HotbarCounter.bottomRow(graphics), color);
    }

    /** True if the counter is there now. The totem icon goes above it. */
    public static boolean isShown(Player player) {
        update(player);
        return !icon.isEmpty();
    }

    /** Looks at the kit in the belt, at most once per tick. */
    private static void update(Player player) {
        if (updatedAt == ClientEvents.ticks()) return;
        updatedAt = ClientEvents.ticks();
        icon = ItemStack.EMPTY;
        if (!ToolConfig.isLoaded() || !ToolConfig.ADVANCED_REPAIR_KIT_SHOW_HUD.get()) return;
        ItemStack belt = ToolBelts.active(player);
        if (belt.isEmpty()) return;
        ItemStack kit = CarriedKit.inBelt(belt).get();
        if (!RepairKitItem.isAdvanced(kit) || !RepairKitItem.settings(kit).counter()) return;

        int stored = RepairKitItem.getStored(kit);
        float filled = stored / (float) RepairKitItem.capacity(kit);
        icon = kit;
        text = RepairKitItem.number(stored);
        color = stored <= 0 ? DARK_RED : filled < 0.10f ? RED : filled <= 0.25f ? YELLOW : GREEN;
    }
}
