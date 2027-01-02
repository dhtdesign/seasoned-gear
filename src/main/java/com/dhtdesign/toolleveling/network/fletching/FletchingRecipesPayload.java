package com.dhtdesign.toolleveling.network.fletching;

import com.dhtdesign.toolleveling.ToolLeveling;
import com.dhtdesign.toolleveling.fletching.FletchingEntry;
import com.dhtdesign.toolleveling.fletching.FletchingRecipeList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Tells a player what the Fletching Table can make, when they join and after a reload, because the player's game doesn't get
 * the recipes. NeoForge sends its own recipe message right after this event, and JEI and EMI only start with that one,
 * so the list is always there when they ask for it.
 */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record FletchingRecipesPayload(List<FletchingEntry> entries) implements CustomPacketPayload {

    public static final Type<FletchingRecipesPayload> TYPE = new Type<>(ToolLeveling.id("fletching_recipes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FletchingRecipesPayload> STREAM_CODEC =
            FletchingEntry.STREAM_CODEC.apply(ByteBufCodecs.list()).map(FletchingRecipesPayload::new, FletchingRecipesPayload::entries);

    /** What this player's game received. EMI reads it from its own thread. */
    private static volatile List<FletchingEntry> received = List.of();

    public static List<FletchingEntry> received() {
        return received;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC, (payload, context) -> received = List.copyOf(payload.entries()));
    }

    @SubscribeEvent
    public static void sync(OnDatapackSyncEvent event) {
        var payload = new FletchingRecipesPayload(FletchingRecipeList.get(event.getPlayerList().getServer().overworld()));
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }
}
