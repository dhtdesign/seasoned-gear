package com.dhtdesign.toolleveling.network.quiver;

import com.dhtdesign.toolleveling.quiver.QuiverEvents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent to the server when the player picks an arrow in the radial menu of the quiver.
 * The server checks that this kind really is in a quiver, and only remembers the choice.
 */
@EventBusSubscriber(modid = "toolleveling")
public record QuiverPayload(ItemStack arrow) implements CustomPacketPayload {

    public static final Type<QuiverPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "quiver"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuiverPayload> STREAM_CODEC =
            ItemStack.STREAM_CODEC.map(QuiverPayload::new, QuiverPayload::arrow);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) ->
                QuiverEvents.choose(context.player(), payload.arrow()));
    }
}
