package com.dhtdesign.toolleveling.network.shield;

import com.dhtdesign.toolleveling.tools.shield.ShieldBash;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the client to the server when the player clicks attack while blocking. The server does the rest (see ShieldBash).
 */
@EventBusSubscriber(modid = "toolleveling")
public record ShieldBashPayload() implements CustomPacketPayload {

    public static final Type<ShieldBashPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "shield_bash"));

    public static final StreamCodec<ByteBuf, ShieldBashPayload> STREAM_CODEC = StreamCodec.unit(new ShieldBashPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) ShieldBash.bash(player);
        });
    }
}
