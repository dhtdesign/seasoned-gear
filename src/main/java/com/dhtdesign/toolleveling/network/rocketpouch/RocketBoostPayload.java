package com.dhtdesign.toolleveling.network.rocketpouch;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.rocketpouch.RocketBoost;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the client to the server when the player presses the Rocket Boost key while gliding. The server does the rest (see RocketBoost).
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record RocketBoostPayload() implements CustomPacketPayload {

    public static final Type<RocketBoostPayload> TYPE =
            new Type<>(ToolLeveling.id("rocket_boost"));

    public static final StreamCodec<ByteBuf, RocketBoostPayload> STREAM_CODEC = StreamCodec.unit(new RocketBoostPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) RocketBoost.boost(player);
        });
    }
}
