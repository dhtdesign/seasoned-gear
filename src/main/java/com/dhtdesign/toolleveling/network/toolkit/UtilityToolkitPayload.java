package com.dhtdesign.toolleveling.network.toolkit;

import com.dhtdesign.toolleveling.toolkit.UtilityToolkitItem;
import com.dhtdesign.toolleveling.toolkit.Workstation;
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
 * Sent to the server when the player selects a workstation: in the selection window, or by scrolling over a Utility Toolkit.
 * The server looks the Toolkit up itself and checks that it really has this workstation.
 *
 * @param inInventory true = slot is a place in the player's own inventory, false = a slot of the open screen (a chest)
 */
@EventBusSubscriber(modid = "toolleveling")
public record UtilityToolkitPayload(boolean inInventory, int slot, Workstation station) implements CustomPacketPayload {

    public static final Type<UtilityToolkitPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "utility_toolkit"));

    public static final StreamCodec<ByteBuf, UtilityToolkitPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, UtilityToolkitPayload::inInventory,
            ByteBufCodecs.VAR_INT, UtilityToolkitPayload::slot,
            Workstation.STREAM_CODEC, UtilityToolkitPayload::station,
            UtilityToolkitPayload::new);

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
        if (slot < 0) return;
        if (inInventory) {
            if (slot < player.getInventory().getContainerSize()) {
                UtilityToolkitItem.select(player.getInventory().getItem(slot), station);
            }
            return;
        }
        if (slot >= player.containerMenu.slots.size() || !player.containerMenu.stillValid(player)) return;
        Slot menuSlot = player.containerMenu.getSlot(slot);
        ItemStack toolkit = menuSlot.getItem();
        if (!UtilityToolkitItem.isToolkit(toolkit) || !menuSlot.mayPickup(player)) return;
        UtilityToolkitItem.select(toolkit, station);
        menuSlot.setChanged();
    }
}
