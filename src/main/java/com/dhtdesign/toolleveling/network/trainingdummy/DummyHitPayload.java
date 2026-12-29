package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.client.trainingdummy.DummyClient;
import com.dhtdesign.toolleveling.trainingdummy.DummyStats;
import com.dhtdesign.toolleveling.trainingdummy.DummyWeapons;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent to the player who hit a Training Dummy: the number to show above it, and their new statistics.
 *
 * @param damage     0 = no new hit, only the statistics
 * @param perkDamage the part of damage that special perks added
 * @param shieldDamage the part of damage that an energy shield on custom armor took
 * @param lucky      a critical hit without jumping
 * @param before     the session before this one, only with the first hit of a new session
 * @param weapons    only when they changed
 */
@EventBusSubscriber(modid = "toolleveling")
public record DummyHitPayload(int entityId, float damage, float perkDamage, float shieldDamage, boolean critical, boolean lucky, DummyStats stats,
                              Optional<DummyStats> before, Optional<DummyWeapons> weapons) implements CustomPacketPayload {

    public static final Type<DummyHitPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_hit"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DummyHitPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DummyHitPayload::entityId,
            ByteBufCodecs.FLOAT, DummyHitPayload::damage,
            ByteBufCodecs.FLOAT, DummyHitPayload::perkDamage,
            ByteBufCodecs.FLOAT, DummyHitPayload::shieldDamage,
            ByteBufCodecs.BOOL, DummyHitPayload::critical,
            ByteBufCodecs.BOOL, DummyHitPayload::lucky,
            DummyStats.STREAM_CODEC, DummyHitPayload::stats,
            ByteBufCodecs.optional(DummyStats.STREAM_CODEC), DummyHitPayload::before,
            ByteBufCodecs.optional(DummyWeapons.STREAM_CODEC), DummyHitPayload::weapons,
            DummyHitPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        // The client class is only loaded when the message arrives, so never on a dedicated server.
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (payload, context) -> DummyClient.onHit(payload));
    }
}
