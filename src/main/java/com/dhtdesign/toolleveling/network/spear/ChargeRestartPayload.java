package com.dhtdesign.toolleveling.network.spear;

import com.dhtdesign.toolleveling.tools.spear.SpearEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the server to the players nearby when Relentless Charge restarts someone's spear charge,
 * so the spear is held up again on their screens. entityId is the charging player.
 */
@EventBusSubscriber(modid = "toolleveling")
public record ChargeRestartPayload(int entityId) implements CustomPacketPayload {

    public static final Type<ChargeRestartPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "charge_restart"));

    public static final StreamCodec<ByteBuf, ChargeRestartPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(ChargeRestartPayload::new, ChargeRestartPayload::entityId);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC,
                (payload, context) -> SpearEvents.onChargeRestarted(payload.entityId()));
    }
}
