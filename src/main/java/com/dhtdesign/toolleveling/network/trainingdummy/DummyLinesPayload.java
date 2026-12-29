package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.client.trainingdummy.DummyClient;
import com.dhtdesign.toolleveling.trainingdummy.DummyLines;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Sent to every player who joins, and after /reload: what the server's data packs let Training Dummies say. */
@EventBusSubscriber(modid = "toolleveling")
public record DummyLinesPayload(List<DummyLines> lines) implements CustomPacketPayload {

    public static final Type<DummyLinesPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_lines"));

    public static final StreamCodec<ByteBuf, DummyLinesPayload> STREAM_CODEC = StreamCodec.composite(
            DummyLines.STREAM_CODEC.apply(ByteBufCodecs.list()), DummyLinesPayload::lines,
            DummyLinesPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        // The client class is only loaded when the message arrives, so never on a dedicated server.
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (payload, context) -> DummyClient.onLines(payload));
    }
}
