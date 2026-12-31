package com.dhtdesign.toolleveling.network.rocketpouch;

import com.dhtdesign.toolleveling.rocketpouch.RocketPouches;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = "toolleveling")
public record RocketPouchSelectPayload(int flight) implements CustomPacketPayload {
    public static final Type<RocketPouchSelectPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "rocket_pouch_select"));
    public static final StreamCodec<ByteBuf, RocketPouchSelectPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(RocketPouchSelectPayload::new, RocketPouchSelectPayload::flight);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> RocketPouches.choose(context.player(), payload.flight()));
    }
}
