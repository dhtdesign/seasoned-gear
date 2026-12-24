package com.dhtdesign.toolleveling.client.quiver;

import com.dhtdesign.toolleveling.client.ClientEvents;
import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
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
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class QuiverHud {

    private static final int HALF_HOTBAR = 91;
    private static final int OFFHAND_WIDTH = 29;
    private static final int GAP = 4;
    public static final int ICON = 16;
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

        String text = String.valueOf(arrows);
        int x = counterX(mc, player, graphics, text);
        int y = graphics.guiHeight() - 19; // same height as the hotbar items

        graphics.item(icon, x, y);
        graphics.text(mc.font, text, x + ICON + 2, y + 5, arrows > 0 ? WHITE : RED);
    }

    /** True if the player carries a quiver, so the counter is on the screen. The Lunch Box counter then goes above it. */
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
        for (ItemStack quiver : QuiverEvents.findQuivers(player)) {
            int count = countArrows(quiver);
            // Show the first quiver that has arrows, so the icon looks filled as long as there are any.
            if (icon.isEmpty() || (arrows == 0 && count > 0)) icon = quiver;
            arrows += count;
        }
    }

    /** Where a counter starts, so that it ends just left of the hotbar. */
    public static int counterX(Minecraft mc, Player player, GuiGraphicsExtractor graphics, String text) {
        // Room for 3 digits, so the icon doesn't move when the number gets shorter.
        int textWidth = Math.max(mc.font.width("000"), mc.font.width(text));
        int right = graphics.guiWidth() / 2 - HALF_HOTBAR - GAP;
        if (leftSideInUse(mc, player)) right -= OFFHAND_WIDTH;
        return right - textWidth - 2 - ICON;
    }

    private static int countArrows(ItemStack quiver) {
        return quiver.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)
                .items().stream().mapToInt(ItemStackTemplate::count).sum();
    }

    /** Minecraft draws the offhand item left of the hotbar. For left-handed players it's the attack indicator (if set to Hotbar). */
    private static boolean leftSideInUse(Minecraft mc, Player player) {
        if (player.getMainArm() == HumanoidArm.RIGHT) return !player.getOffhandItem().isEmpty();
        return mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR;
    }
}
