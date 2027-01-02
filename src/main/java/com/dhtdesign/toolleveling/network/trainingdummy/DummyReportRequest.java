package com.dhtdesign.toolleveling.network.trainingdummy;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** A hit arrived while the statistics window was open. Only request the sender's own report. */
@EventBusSubscriber(modid = "toolleveling")
public record DummyReportRequest(int entityId) implements CustomPacketPayload {
    public static final Type<DummyReportRequest> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "dummy_report_request"));
    public static final StreamCodec<ByteBuf, DummyReportRequest> CODEC =
            ByteBufCodecs.VAR_INT.map(DummyReportRequest::new, DummyReportRequest::entityId);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (request, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            var dummy = DummyChangePayload.dummy(player, request.entityId());
            if (dummy != null) dummy.sendReport(player);
        });
    }
}
