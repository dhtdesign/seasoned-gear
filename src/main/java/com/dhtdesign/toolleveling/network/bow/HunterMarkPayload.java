package com.dhtdesign.toolleveling.network.bow;

import com.dhtdesign.toolleveling.client.bow.HunterMarkOutline;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the server to the archer only: outline this mob for `ticks` ticks (Hunter's Mark). A new one restarts the time.
 */
@EventBusSubscriber(modid = "toolleveling")
public record HunterMarkPayload(int entityId, int ticks) implements CustomPacketPayload {

    public static final Type<HunterMarkPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "hunter_mark"));

    public static final StreamCodec<ByteBuf, HunterMarkPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, HunterMarkPayload::entityId,
            ByteBufCodecs.VAR_INT, HunterMarkPayload::ticks,
            HunterMarkPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        // The client class is only loaded when the message arrives, so never on a dedicated server.
        event.registrar("1").playToClient(TYPE, STREAM_CODEC,
                (payload, context) -> HunterMarkOutline.mark(payload.entityId(), payload.ticks()));
    }
}
