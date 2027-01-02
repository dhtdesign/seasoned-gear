package com.dhtdesign.toolleveling.network.fletching;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.fletching.FletchingEntry;
import com.dhtdesign.toolleveling.fletching.FletchingMenu;
import com.dhtdesign.toolleveling.fletching.FletchingRecipeList;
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
 * The "+" button of JEI and EMI. It only names a recipe from the server's own list; the server decides which items move.
 *
 * @param window the open window, so a late click can't fill the next one
 * @param recipe the id of a FletchingEntry
 * @param max    as many batches as fit (Shift + click)
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record FletchingFillPayload(int window, Identifier recipe, boolean max) implements CustomPacketPayload {

    public static final Type<FletchingFillPayload> TYPE = new Type<>(ToolLeveling.id("fletching_fill"));

    public static final StreamCodec<ByteBuf, FletchingFillPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.CONTAINER_ID, FletchingFillPayload::window,
            Identifier.STREAM_CODEC, FletchingFillPayload::recipe,
            ByteBufCodecs.BOOL, FletchingFillPayload::max,
            FletchingFillPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) payload.fill(player);
        });
    }

    /** Does nothing unless the player still has that Fletching Table window open. */
    public boolean fill(ServerPlayer player) {
        if (player.isSpectator() || !(player.containerMenu instanceof FletchingMenu menu) || menu.containerId != window) return false;
        FletchingEntry entry = FletchingRecipeList.byId(player.level(), recipe);
        return entry != null && menu.fill(player, entry, max);
    }
}
