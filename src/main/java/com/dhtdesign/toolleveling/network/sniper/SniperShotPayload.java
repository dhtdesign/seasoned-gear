package com.dhtdesign.toolleveling.network.sniper;

import com.dhtdesign.toolleveling.upgrade.sniper.Sniper;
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
 * Sent to the server when the player left-clicks with a loaded Sniper crossbow: shoot.
 * It carries where the player looks at that moment (like Minecraft's own right-click message), so the arrow goes exactly there.
 * The server checks the crossbow again before it shoots.
 */
@EventBusSubscriber(modid = "toolleveling")
public record SniperShotPayload(float yRot, float xRot, boolean scoped) implements CustomPacketPayload {

    public static final Type<SniperShotPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "sniper_shot"));

    public static final StreamCodec<ByteBuf, SniperShotPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SniperShotPayload::yRot,
            ByteBufCodecs.FLOAT, SniperShotPayload::xRot,
            ByteBufCodecs.BOOL, SniperShotPayload::scoped,
            SniperShotPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) Sniper.shoot(player, payload.yRot(), payload.xRot(), payload.scoped());
        });
    }
}
