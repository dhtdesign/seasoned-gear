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
 * Sent to the server when the player picks something in the radial menu of the Tool Belt, or opens the
 * basket or the Advanced Repair Kit in its window.
 * The server finds the active belt itself and checks everything again.
 *
 * @param choice a belt slot (0-8), ToolBelts.EMPTY_HAND, OPEN_BELT, OPEN_BASKET or OPEN_KIT
 */
@EventBusSubscriber(modid = "toolleveling")
public record ToolBeltPayload(int choice) implements CustomPacketPayload {

    /** Open the belt's window. */
    public static final int OPEN_BELT = -2;
    /** Open the Picnic Basket that is in the belt. Only while the belt's window is open. */
    public static final int OPEN_BASKET = -3;
    /** Open the Advanced Repair Kit that is in the belt. Only while the belt's window is open. */
    public static final int OPEN_KIT = -4;
    /** Switch the hotbar counter of the Advanced Repair Kit in the belt on or off. Only while the belt's window is open. */
    public static final int SWITCH_KIT_COUNTER = -5;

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
            if (payload.choice >= ToolBelts.EMPTY_HAND) {
                ToolBelts.select(player, payload.choice);
            } else if (payload.choice == OPEN_BASKET) {
                if (player.isAlive() && player.containerMenu instanceof ToolBeltMenu menu) menu.openBasket(player);
            } else if (payload.choice == OPEN_KIT) {
                if (player.isAlive() && player.containerMenu instanceof ToolBeltMenu menu) menu.openKit(player);
            } else if (payload.choice == SWITCH_KIT_COUNTER) {
                if (player.isAlive() && player.containerMenu instanceof ToolBeltMenu menu) menu.switchKitCounter(player);
            } else if (payload.choice == OPEN_BELT && player.isAlive() && player.containerMenu == player.inventoryMenu) {
                ToolBeltMenu.open(player, ToolBelts.active(player));
            }
        });
    }
}
