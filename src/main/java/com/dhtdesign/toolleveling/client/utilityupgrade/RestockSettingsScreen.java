package com.dhtdesign.toolleveling.client.utilityupgrade;

import com.dhtdesign.toolleveling.client.WindowParts;
import com.dhtdesign.toolleveling.client.trainingdummy.Steel;
import com.dhtdesign.toolleveling.network.utilityupgrade.RestockSettingsPayload;
import com.dhtdesign.toolleveling.registry.ModItems;
import com.dhtdesign.toolleveling.utilityupgrade.RestockSettings;
import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** The existing Tool Settings key opens this window when a restocking utility is held. */
public class RestockSettingsScreen extends Screen {
    private static final int WINDOW_WIDTH = 176;
    private static final int WINDOW_HEIGHT = 168;
    private static final int LEFT = 8;
    private static final int INNER = WINDOW_WIDTH - 2 * LEFT;
    private static final int SWITCH_X = 143;
    private static final int LINE_Y = 22;
    private static final int MODES_Y = 28;
    private static final int MODE_HEIGHT = 18;
    private static final int INFO_Y = 88;
    private static final int KEEP_Y = 102;
    private static final int SLIDER_Y = 113;
    private static final int BUTTONS_Y = 138;
    private static final int BUTTON_WIDTH = 78;

    private final int slot;
    private final ItemStack icon = new ItemStack(ModItems.RESTOCKING_UPGRADE.get());
    private final RestockControls controls = new RestockControls(this::settings, this::send);
    private RestockControls.ReserveSlider slider;

    public RestockSettingsScreen(int slot) {
        super(RestockControls.text("title"));
        this.slot = slot;
    }

    private int left() { return (width - WINDOW_WIDTH) / 2; }
    private int top() { return (height - WINDOW_HEIGHT) / 2; }

    private RestockSettings settings() {
        return minecraft.player == null ? null : UtilityUpgrades.settings(minecraft.player.getMainHandItem());
    }

    private void send(int action) {
        ClientPacketDistributor.sendToServer(new RestockSettingsPayload(slot, action));
    }

    @Override protected void init() {
        int x = left() + LEFT;
        addRenderableWidget(controls.new Toggle(left() + SWITCH_X, top() + 6));
        for (int mode = 0; mode < 3; mode++) {
            addRenderableWidget(controls.new ModeRow(mode, x, top() + MODES_Y + mode * MODE_HEIGHT, INNER, MODE_HEIGHT, false));
        }
        slider = addRenderableWidget(controls.new ReserveSlider(x, top() + SLIDER_Y, INNER, 11, true));
        addRenderableWidget(controls.new ForgetButton(x, top() + BUTTONS_Y, BUTTON_WIDTH, 20, RestockControls.text("forget")));
        addRenderableWidget(new Steel.SteelButton(x + INNER - BUTTON_WIDTH, top() + BUTTONS_Y, BUTTON_WIDTH, 20,
                Component.translatable("gui.done"), this::onClose));
    }

    @Override public void tick() {
        if (minecraft.player == null || minecraft.player.getInventory().getSelectedSlot() != slot || settings() == null) onClose();
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = left() + LEFT, y = top();
        WindowParts.window(graphics, left(), y, WINDOW_WIDTH, WINDOW_HEIGHT);
        graphics.item(icon, x, y + 4);
        graphics.text(font, title, x + 20, y + 8, WindowParts.TEXT_COLOR, false);
        RestockControls.line(graphics, x, y + LINE_Y, INNER);
        RestockSettings settings = settings();
        if (settings == null) return;
        graphics.text(font, RestockControls.description(settings.mode()), x, y + INFO_Y, WindowParts.GRAY_TEXT_COLOR, false);
        graphics.text(font, RestockControls.text("keep"), x, y + KEEP_Y, WindowParts.TEXT_COLOR, false);
        String number = Integer.toString(slider.value());
        graphics.text(font, number, x + INNER - font.width(number), y + KEEP_Y, WindowParts.GREEN_TEXT_COLOR, false);
    }

    @Override public boolean isPauseScreen() { return false; }
}
