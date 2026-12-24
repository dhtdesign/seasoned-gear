package com.dhtdesign.toolleveling.network.pick;

import com.dhtdesign.toolleveling.tools.pick.VeinMiner;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the client to the server whenever the player starts or stops holding the Vein Miner key.
 * Keys only exist on the client, but mining happens on the server, so the server needs to be told.
 */
@EventBusSubscriber(modid = "toolleveling")
public record VeinKeyPayload(boolean held) implements CustomPacketPayload {

    public static final Type<VeinKeyPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "vein_key"));

    public static final StreamCodec<ByteBuf, VeinKeyPayload> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(VeinKeyPayload::new, VeinKeyPayload::held);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Tells NeoForge about the packet and what the server does when it arrives. */
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                VeinMiner.setKeyHeld(player, payload.held());
            }
        });
    }
}
