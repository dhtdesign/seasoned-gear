package com.dhtdesign.toolleveling.network.toolbelt;

import com.dhtdesign.toolleveling.toolbelt.ToolBeltMenu;
import com.dhtdesign.toolleveling.toolbelt.ToolBelts;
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
 * Sent to the server when the player picks something in the radial menu of the Tool Belt.
 * The server finds the active belt itself and checks everything again.
 *
 * @param choice a belt slot (0-7), ToolBelts.EMPTY_HAND, or OPEN_BELT
 */
@EventBusSubscriber(modid = "toolleveling")
public record ToolBeltPayload(int choice) implements CustomPacketPayload {

    /** Open the belt's window. */
    public static final int OPEN_BELT = -2;

    public static final Type<ToolBeltPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "tool_belt"));

    public static final StreamCodec<ByteBuf, ToolBeltPayload> STREAM_CODEC =
            ByteBufCodecs.INT.map(ToolBeltPayload::new, ToolBeltPayload::choice);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            if (payload.choice != OPEN_BELT) {
                if (payload.choice >= ToolBelts.EMPTY_HAND) ToolBelts.select(player, payload.choice);
            } else if (player.isAlive() && player.containerMenu == player.inventoryMenu) {
                ToolBeltMenu.open(player, ToolBelts.active(player));
            }
        });
    }
}
