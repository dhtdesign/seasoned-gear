package com.dhtdesign.toolleveling.network.boots;

import com.dhtdesign.toolleveling.armor.boots.BootsMoves;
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
 * Tells the server that the player used one of the boots moves: dash = true for Windrunner, false for Air Step.
 */
@EventBusSubscriber(modid = "toolleveling")
public record BootsMovePayload(boolean dash) implements CustomPacketPayload {

    public static final Type<BootsMovePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "boots_move"));

    public static final StreamCodec<ByteBuf, BootsMovePayload> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(BootsMovePayload::new, BootsMovePayload::dash);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.dash()) BootsMoves.windrunner(player);
            else BootsMoves.airStep(player);
        });
    }
}
