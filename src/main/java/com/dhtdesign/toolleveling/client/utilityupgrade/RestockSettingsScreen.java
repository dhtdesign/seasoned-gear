package com.dhtdesign.toolleveling.client.utilityupgrade;

import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.network.utilityupgrade.RestockSettingsPayload;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** The existing Tool Settings key opens this panel when a restocking utility is held. */
public class RestockSettingsScreen extends Screen {
    private final int slot;
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 148;
    private Steel.SteelButton enabled, mode, reserveLess, reserveMore;

    private int left() { return (width - WINDOW_WIDTH) / 2; }
    private int top() { return (height - WINDOW_HEIGHT) / 2; }

    private Steel.SteelButton button(int x, int y, int width, Component label, Runnable action) {
        return addRenderableWidget(new Steel.SteelButton(left() + x, top() + y, width, 20, label, action));
    }
    public RestockSettingsScreen(int slot) {
        super(Component.translatable("item.toolleveling.restocking_upgrade"));
        this.slot = slot;
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("toolleveling.card_station." + key, args);
    }

    private void send(int action) {
        ClientPacketDistributor.sendToServer(new RestockSettingsPayload(slot, action));
    }

    @Override protected void init() {
        enabled = button(8, 28, 160, text("restock_on"), () -> send(0));
        mode = button(8, 50, 160, Component.empty(), () -> send(1));
        reserveLess = button(8, 74, 20, Component.literal("-"), () -> send(2));
        reserveMore = button(148, 74, 20, Component.literal("+"), () -> send(3));
        button(8, 97, 160, text("forget"), () -> send(4));
        button(8, 120, 160, Component.translatable("gui.done"), this::onClose);
        tick();
    }

    @Override public void tick() {
        if (minecraft.player == null || minecraft.player.getInventory().getSelectedSlot() != slot) { onClose(); return; }
        var settings = UtilityUpgrades.settings(minecraft.player.getMainHandItem());
        if (settings == null) { onClose(); return; }
        enabled.setMessage(text(settings.enabled() ? "restock_on" : "restock_off"));
        mode.setMessage(Component.translatable("toolleveling.utility.mode." + settings.mode()));
        reserveLess.active = settings.reserve() > 0;
        reserveMore.active = settings.reserve() < 64;
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        WindowParts.window(graphics, left(), top(), WINDOW_WIDTH, WINDOW_HEIGHT);
        WindowParts.centered(graphics, font, title, width / 2, top() + 8, WindowParts.TEXT_COLOR);
        if (minecraft.player != null) {
            var settings = UtilityUpgrades.settings(minecraft.player.getMainHandItem());
            if (settings != null) WindowParts.centered(graphics, font, text("reserve", settings.reserve()), width / 2, top() + 80, WindowParts.TEXT_COLOR);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
