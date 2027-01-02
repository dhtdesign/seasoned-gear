package com.dhtdesign.toolleveling.network.sword;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.tools.sword.SwordPerkEvents;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the server to a player when Finishing Blow recharges their sword, so the attack indicator on their screen is full too.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record SwordRechargePayload() implements CustomPacketPayload {

    public static final SwordRechargePayload INSTANCE = new SwordRechargePayload();

    public static final Type<SwordRechargePayload> TYPE =
            new Type<>(ToolLeveling.id("sword_recharge"));

    public static final StreamCodec<ByteBuf, SwordRechargePayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC,
                (payload, context) -> SwordPerkEvents.recharge(context.player()));
    }
}
