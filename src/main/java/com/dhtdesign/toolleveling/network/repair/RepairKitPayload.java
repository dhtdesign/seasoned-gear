package com.dhtdesign.toolleveling.network.repair;

import com.dhtdesign.toolleveling.repair.RepairKitMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent to the server when the player presses something in the window of an Advanced Repair Kit.
 * The server uses the kit whose window is open and checks everything again.
 *
 * @param setting what to change, like RepairKitMenu.SET_MODE
 * @param place   for the settings of a category: its place in the list, 0 = the top one
 * @param value   the new value
 */
@EventBusSubscriber(modid = "toolleveling")
public record RepairKitPayload(int setting, int place, int value) implements CustomPacketPayload {

    public static final Type<RepairKitPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "repair_kit"));

    public static final StreamCodec<ByteBuf, RepairKitPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RepairKitPayload::setting,
            ByteBufCodecs.VAR_INT, RepairKitPayload::place,
            ByteBufCodecs.VAR_INT, RepairKitPayload::value,
            RepairKitPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()
                    && player.containerMenu instanceof RepairKitMenu menu && menu.stillValid(player)) {
                menu.change(player, payload.setting, payload.place, payload.value);
            }
        });
    }
}
