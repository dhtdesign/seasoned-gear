package com.dhtdesign.toolleveling.network.voidfilter;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.upgrade.voidfilter.VoidFilter;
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
 * Sent from the Void Filter screen to the server: put this item in the filter (add = true) or take it out.
 * The server checks the held tool again before changing anything.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record VoidFilterPayload(Identifier item, boolean add) implements CustomPacketPayload {

    public static final Type<VoidFilterPayload> TYPE =
            new Type<>(ToolLeveling.id("void_filter"));

    public static final StreamCodec<ByteBuf, VoidFilterPayload> STREAM_CODEC =
            StreamCodec.composite(
                    Identifier.STREAM_CODEC, VoidFilterPayload::item,
                    ByteBufCodecs.BOOL, VoidFilterPayload::add,
                    VoidFilterPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) VoidFilter.changeItem(player, payload.item(), payload.add());
        });
    }
}
