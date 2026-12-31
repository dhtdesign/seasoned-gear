package com.dhtdesign.toolleveling.network.utilityupgrade;

import com.dhtdesign.toolleveling.utilityupgrade.UtilityUpgrades;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The held utility settings screen can only edit the player's current main-hand utility. */
@EventBusSubscriber(modid = "toolleveling")
public record RestockSettingsPayload(int slot, int action) implements CustomPacketPayload {
    public static final Type<RestockSettingsPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "restock_settings"));
    public static final StreamCodec<ByteBuf, RestockSettingsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RestockSettingsPayload::slot,
            ByteBufCodecs.VAR_INT, RestockSettingsPayload::action,
            RestockSettingsPayload::new);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()
                    && player.containerMenu == player.inventoryMenu
                    && player.getInventory().getSelectedSlot() == payload.slot
                    && UtilityUpgrades.change(player.getMainHandItem(), payload.action)) {
                player.getInventory().setChanged();
                player.containerMenu.broadcastChanges();
            }
        });
    }
}
