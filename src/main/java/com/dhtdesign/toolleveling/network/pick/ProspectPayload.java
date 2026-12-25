package com.dhtdesign.toolleveling.network.pick;

import com.dhtdesign.toolleveling.tools.pick.Prospector;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the client to the server when the player presses the Prospecting key. The server does the rest (see Prospector).
 */
@EventBusSubscriber(modid = "toolleveling")
public record ProspectPayload() implements CustomPacketPayload {

    public static final Type<ProspectPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "prospect"));

    public static final StreamCodec<ByteBuf, ProspectPayload> STREAM_CODEC = StreamCodec.unit(new ProspectPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) Prospector.scan(player);
        });
    }
}
