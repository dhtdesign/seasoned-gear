package com.dhtdesign.toolleveling.client.chestplate;

import com.dhtdesign.toolleveling.armor.chestplate.ChestplatePerk;
import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * The Guardian barrier: a shield in the middle, above the XP level and between the hearts and the hunger bar.
 * It has four states, so you see at a glance how much of the barrier is left:
 * gold rim = full, silver rim = used, but more than a third left, dim = a third or less left, dark = empty, it is recharging.
 */
@EventBusSubscriber(modid = "toolleveling", value = Dist.CLIENT)
public class GuardianHud {

    /** hud/guardian_shield_0 (empty) to hud/guardian_shield_3 (full). */
    private static final Identifier[] STATES = {state(0), state(1), state(2), state(3)};
    private static final int WIDTH = 17;
    private static final int HEIGHT = 18;

    /** Distance from the bottom of the screen to the bottom of the shield: just above the XP level number. */
    private static final int BOTTOM = 37;
    /** The name of the selected item is normally in the same place: it has to stay this far from the bottom of the screen. */
    private static final int ITEM_NAME_HEIGHT = BOTTOM + HEIGHT + 11;

    private static Identifier state(int number) {
        return Identifier.fromNamespaceAndPath("toolleveling", "hud/guardian_shield_" + number);
    }

    /** Above the XP level = after the hearts, armor, food and air bars, and before the name of the selected item. */
    @SubscribeEvent
    public static void registerLayer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL,
                Identifier.fromNamespaceAndPath("toolleveling", "guardian_barrier"), GuardianHud::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.gui.hud.isHidden()) return; // hidden = F1
        if (mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return; // no hearts in creative and spectator
        if (!ToolConfig.isLoaded() || !ChestplatePerk.GUARDIAN.worksFor(player)) return;

        int x = graphics.guiWidth() / 2 - WIDTH / 2;
        int y = graphics.guiHeight() - BOTTOM - HEIGHT;
        double left = player.getData(ModAttachments.GUARDIAN_BARRIER) / ToolConfig.GUARDIAN_ABSORPTION.get(); // 1 = full
        int state = left >= 0.999 ? 3 : left > 0.334 ? 2 : left > 0 ? 1 : 0;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, STATES[state], x, y, WIDTH, HEIGHT);

        // Minecraft puts the item name and messages like "Last Stand!" above the higher one of the left and right bars.
        mc.gui.hud.leftHeight = Math.max(mc.gui.hud.leftHeight, ITEM_NAME_HEIGHT);
    }
}
