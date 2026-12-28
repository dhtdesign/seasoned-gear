package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent to the server from the window of a Training Dummy. The server checks the distance and whether this player may change it.
 *
 * @param settings the new settings, or empty = reset my statistics
 */
@EventBusSubscriber(modid = "toolleveling")
public record DummyChangePayload(int entityId, Optional<DummySettings> settings) implements CustomPacketPayload {

    /** The window stays open while you walk a bit away, but not for another dummy across the world. */
    private static final double MOST_DISTANCE = 32;

    public static final Type<DummyChangePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_change"));

    public static final StreamCodec<ByteBuf, DummyChangePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DummyChangePayload::entityId,
            ByteBufCodecs.optional(DummySettings.STREAM_CODEC), DummyChangePayload::settings,
            DummyChangePayload::new);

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
        if (!(player.level().getEntity(entityId) instanceof TrainingDummy dummy) || player.distanceToSqr(dummy) > MOST_DISTANCE * MOST_DISTANCE) return;
        if (settings.isPresent()) dummy.change(player, settings.get());
        else dummy.resetStatistics(player);
    }
}
