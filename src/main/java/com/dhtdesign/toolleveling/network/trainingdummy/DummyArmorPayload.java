package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyArmor;
import com.dhtdesign.toolleveling.trainingdummy.DummyMob;
import com.dhtdesign.toolleveling.trainingdummy.DummySettings;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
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
 * Sent to the server from the custom armor page of a Training Dummy. It only says which slot was clicked: the server makes the copy from the
 * player's real item, so nobody can make up armor.
 *
 * @param copy true = put a copy of what is in this slot of my inventory on the dummy, false = take off one of its pieces
 * @param slot the inventory slot, or the place in DummyArmor.SLOTS. ALL = take off everything, WEARER = change between a zombie and a player
 */
@EventBusSubscriber(modid = "toolleveling")
public record DummyArmorPayload(int entityId, boolean copy, int slot) implements CustomPacketPayload {

    public static final int ALL = -1;
    public static final int WEARER = -2;

    public static final Type<DummyArmorPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_armor"));

    public static final StreamCodec<ByteBuf, DummyArmorPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DummyArmorPayload::entityId,
            ByteBufCodecs.BOOL, DummyArmorPayload::copy,
            ByteBufCodecs.VAR_INT, DummyArmorPayload::slot,
            DummyArmorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()) payload.apply(player);
        });
    }

    public void apply(ServerPlayer player) {
        TrainingDummy dummy = DummyChangePayload.dummy(player, entityId);
        if (dummy == null) return;
        DummySettings settings = dummy.settings();
        String name = player.getGameProfile().name();
        if (!copy && slot == WEARER) {
            dummy.change(player, settings.player().isPresent() ? settings.withZombie() : settings.withDefaultPlayer(name));
            return;
        }
        DummyArmor worn = settings.worn();
        boolean first = worn.isEmpty();
        if (copy) {
            if (slot < 0 || slot >= player.getInventory().getContainerSize()) return;
            worn = worn.with(player.getInventory().getItem(slot));
        } else if (slot == ALL) {
            worn = DummyArmor.EMPTY;
        } else if (slot >= 0 && slot < DummyArmor.SLOTS.size()) {
            worn = worn.without(DummyArmor.SLOTS.get(slot));
        }
        settings = settings.withCustomArmor(worn);
        // A set is made for players, and some shields only work on one. Unless the server doesn't want players as a target.
        if (first && !DummyMob.player().isBlacklisted()) settings = settings.withDefaultPlayer(name);
        dummy.change(player, settings);
    }
}
