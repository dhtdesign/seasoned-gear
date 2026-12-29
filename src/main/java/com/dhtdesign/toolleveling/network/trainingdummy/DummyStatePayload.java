package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.client.trainingdummy.DummyClient;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.trainingdummy.DummyStats;
import com.dhtdesign.toolleveling.trainingdummy.DummyWeapons;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Everything the window of a Training Dummy shows. Sent to a player who right-clicks it, and to players nearby when its settings change.
 *
 * @param oldId     the entity ID the dummy had before: another mob type makes it another entity
 * @param open      true = open the window, false = only update a window that is already open
 * @param canChange whether this player may change the dummy
 * @param isOwner   whether this player may choose who can change it
 * @param before    this player's session before the last one
 */
@EventBusSubscriber(modid = "toolleveling")
public record DummyStatePayload(int entityId, int oldId, boolean open, DummySettings settings, boolean canChange, boolean isOwner, String ownerName,
                                DummyStats stats, DummyStats before, DummyWeapons weapons) implements CustomPacketPayload {

    public static final Type<DummyStatePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DummyStatePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DummyStatePayload::entityId,
            ByteBufCodecs.VAR_INT, DummyStatePayload::oldId,
            ByteBufCodecs.BOOL, DummyStatePayload::open,
            DummySettings.STREAM_CODEC, DummyStatePayload::settings,
            ByteBufCodecs.BOOL, DummyStatePayload::canChange,
            ByteBufCodecs.BOOL, DummyStatePayload::isOwner,
            ByteBufCodecs.STRING_UTF8, DummyStatePayload::ownerName,
            DummyStats.STREAM_CODEC, DummyStatePayload::stats,
            DummyStats.STREAM_CODEC, DummyStatePayload::before,
            DummyWeapons.STREAM_CODEC, DummyStatePayload::weapons,
            DummyStatePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        // The client class is only loaded when the message arrives, so never on a dedicated server.
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (payload, context) -> DummyClient.onState(payload));
    }
}
