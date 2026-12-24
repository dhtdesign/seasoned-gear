package com.dhtdesign.toolleveling.network.stepassist;

import com.dhtdesign.toolleveling.upgrade.stepassist.StepAssist;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent from the client to the server when the player presses the "Toggle Step Assist" key.
 */
@EventBusSubscriber(modid = "toolleveling")
public record ToggleStepAssistPayload() implements CustomPacketPayload {

    public static final Type<ToggleStepAssistPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "toggle_step_assist"));

    // The packet carries no data, so it's always the same value.
    public static final StreamCodec<ByteBuf, ToggleStepAssistPayload> STREAM_CODEC =
            StreamCodec.unit(new ToggleStepAssistPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                StepAssist.toggle(player);
            }
        });
    }
}
