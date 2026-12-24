package com.dhtdesign.toolleveling.network.lunchbox;

import com.dhtdesign.toolleveling.lunchbox.LunchBoxItem;
import com.dhtdesign.toolleveling.lunchbox.LunchBoxMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent to the server when the player changes a setting of a Lunch Box: in its window, or by scrolling over it.
 * The server looks the box up itself and checks everything again.
 *
 * @param place   which box: OPEN_BOX, INVENTORY or MENU_SLOT
 * @param slot    the slot the box is in (not used for OPEN_BOX)
 * @param setting one of the settings in LunchBoxItem, like LunchBoxItem.SET_MODE
 * @param value   the new value
 */
@EventBusSubscriber(modid = "toolleveling")
public record LunchBoxPayload(int place, int slot, int setting, int value) implements CustomPacketPayload {

    /** The box whose window is open. */
    public static final int OPEN_BOX = 0;
    /** A box in the player's own inventory. */
    public static final int INVENTORY = 1;
    /** A box in another slot of the open screen: a chest or a Curios slot. */
    public static final int MENU_SLOT = 2;

    public static final Type<LunchBoxPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "lunch_box"));

    public static final StreamCodec<ByteBuf, LunchBoxPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LunchBoxPayload::place,
            ByteBufCodecs.VAR_INT, LunchBoxPayload::slot,
            ByteBufCodecs.VAR_INT, LunchBoxPayload::setting,
            ByteBufCodecs.VAR_INT, LunchBoxPayload::value,
            LunchBoxPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()) payload.apply(player);
        });
    }

    private void apply(ServerPlayer player) {
        switch (place) {
            case OPEN_BOX -> {
                if (player.containerMenu instanceof LunchBoxMenu menu && menu.stillValid(player)) {
                    LunchBoxItem.change(menu.box(), setting, value);
                }
            }
            case INVENTORY -> {
                if (slot >= 0 && slot < player.getInventory().getContainerSize()) {
                    LunchBoxItem.change(player.getInventory().getItem(slot), setting, value);
                }
            }
            case MENU_SLOT -> {
                if (slot < 0 || slot >= player.containerMenu.slots.size() || !player.containerMenu.stillValid(player)) return;
                Slot menuSlot = player.containerMenu.getSlot(slot);
                ItemStack box = menuSlot.getItem();
                if (!LunchBoxItem.isLunchBox(box) || !menuSlot.mayPickup(player)) return;
                LunchBoxItem.change(box, setting, value);
                menuSlot.set(box); // Curios slots hand out a copy
            }
            default -> { }
        }
    }
}
