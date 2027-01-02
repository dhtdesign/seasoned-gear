package com.dhtdesign.toolleveling.client.toolkit;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.client.lunchbox.LunchBoxClient;
import com.dhtdesign.toolleveling.network.toolkit.UtilityToolkitPayload;
import com.dhtdesign.toolleveling.registry.ModMenus;
import com.dhtdesign.toolleveling.toolkit.ToolkitData;
import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
import com.dhtdesign.toolleveling.upgrade.CardTooltip;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.joml.Vector2i;

/** Client side of the Utility Toolkit: opening the selection window, scrolling over it to select, and its tooltip. */
@EventBusSubscriber(modid = ToolLeveling.MODID, value = Dist.CLIENT)
public class UtilityToolkitClient {

    private static final ScrollWheelHandler SCROLLING = new ScrollWheelHandler();

    static MutableComponent text(String key, Object... values) {
        return Component.translatable("toolleveling.utility_toolkit." + key, values);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TRASH_CAN, TrashCanScreen::new);
        event.register(ModMenus.TOOLKIT_SMITHING, ToolkitSmithingScreen::new);
        event.register(ModMenus.TOOLKIT_ANVIL, ToolkitAnvilScreen::new);
    }

    // ---------------- Selecting ----------------

    /** Sneak + right-click: the selection window. The Toolkit has no item slots, so the server doesn't need to open it. */
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getEntity() != mc.player || !event.getEntity().isSecondaryUseActive()) return;
        if (!UtilityToolkitItem.isToolkit(event.getItemStack()) || !Workstation.CRAFTING_TABLE.isEnabled()) return;
        int slot = event.getHand() == InteractionHand.MAIN_HAND
                ? mc.player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
        mc.gui.setScreen(new UtilityToolkitScreen(slot));
    }

    /** Selects a workstation. It shows right away, and the server does the same. */
    static void select(ItemStack toolkit, boolean inInventory, int slot, Workstation station) {
        UtilityToolkitItem.select(toolkit, station);
        ClientPacketDistributor.sendToServer(new UtilityToolkitPayload(inInventory, slot, station));
    }

    /** Scrolling over a Toolkit in any inventory screen goes to the next workstation it has. */
    @SubscribeEvent
    public static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
        Slot slot = screen.getHoveredSlot();
        if (slot == null || !UtilityToolkitItem.isToolkit(slot.getItem())) return;
        ItemStack toolkit = slot.getItem();
        List<Workstation> usable = UtilityToolkitItem.usable(toolkit);
        if (usable.size() < 2) return;
        event.setCanceled(true);

        Vector2i wheel = SCROLLING.onMouseScroll(event.getScrollDeltaX(), event.getScrollDeltaY());
        int direction = wheel.y == 0 ? -wheel.x : wheel.y;
        if (direction == 0) return;
        int next = ScrollWheelHandler.getNextScrollWheelSelection(
                direction, usable.indexOf(UtilityToolkitItem.selected(toolkit)), usable.size());
        boolean ownInventory = slot.container instanceof Inventory;
        select(toolkit, ownInventory, ownInventory ? LunchBoxClient.inventoryIndex(slot) : slot.index, usable.get(next));
    }

    // ---------------- Tooltip ----------------

    /** Called from ClientEvents. Short normally, with Ctrl held it lists every workstation and explains the cards. */
    public static void addTooltip(ItemStack toolkit, List<Component> lines, boolean ctrl) {
        if (!Workstation.CRAFTING_TABLE.isEnabled()) {
            lines.add(text("turned_off").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        ToolkitData data = UtilityToolkitItem.data(toolkit);
        Workstation selected = UtilityToolkitItem.selected(toolkit);
        if (toolkit.has(DataComponents.CUSTOM_NAME)) { // then the name doesn't say it
            lines.add(text("selected_station", selected.displayName()).withStyle(ChatFormatting.GRAY));
        }
        lines.add(text("unlocked", Component.literal(data.count() + "/" + Workstation.values().length)
                .withStyle(ChatFormatting.GREEN)).withStyle(ChatFormatting.GRAY));
        if (!data.templates().isEmpty()) {
            lines.add(text("templates_stored", Component.literal(String.valueOf(data.templates().size()))
                    .withStyle(ChatFormatting.GREEN)).withStyle(ChatFormatting.GRAY));
        }
        if (ctrl) {
            lines.add(Component.empty());
            for (Workstation station : Workstation.values()) lines.add(stationLine(data, station, station == selected));
            List<Component> cards = new ArrayList<>(CardTooltip.lines(toolkit));
            if (!cards.isEmpty()) lines.add(Component.empty());
            lines.addAll(cards);
            lines.add(Component.empty());
        }
        lines.add(text("hint_use").withStyle(ChatFormatting.YELLOW));
        lines.add(text("hint_select").withStyle(ChatFormatting.GRAY));
        if (!ctrl) {
            lines.add(text("hint_ctrl", Component.literal("Ctrl").withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GRAY));
        }
    }

    private static Component stationLine(ToolkitData data, Workstation station, boolean selected) {
        boolean installed = data.has(station);
        MutableComponent line = Component.literal(installed ? "\u2714 " : "\u2718 ").append(nameWithCondition(data, station));
        if (!station.isEnabled()) {
            return line.append(" ").append(text("station_turned_off")).withStyle(ChatFormatting.DARK_GRAY);
        }
        line.withStyle(installed ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
        if (selected) line.append("  ").append(text("selected").withStyle(ChatFormatting.YELLOW));
        return line;
    }

    /** The workstation's name. A worn Anvil has Minecraft's own name for it: Chipped Anvil or Damaged Anvil. */
    static Component nameWithCondition(ToolkitData data, Workstation station) {
        if (station == Workstation.ANVIL && data.has(station)) {
            if (data.anvilDamage() == 1) return Component.translatable("block.minecraft.chipped_anvil");
            if (data.anvilDamage() == 2) return Component.translatable("block.minecraft.damaged_anvil");
        }
        return station.displayName();
    }
}
