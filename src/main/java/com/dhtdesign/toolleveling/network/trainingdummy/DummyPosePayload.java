package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Sent to the server from the pose page of a Training Dummy. Like with custom armor, the server makes the copy of the item itself.
 *
 * @param slot the slot of my inventory with the item to hold, or one of the two below
 */
@EventBusSubscriber(modid = "toolleveling")
public record DummyPosePayload(int entityId, DummyPose pose, int slot) implements CustomPacketPayload {

    /** It holds what it held. */
    public static final int SAME_ITEM = -1;
    public static final int NO_ITEM = -2;

    public static final Type<DummyPosePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_pose"));

    public static final StreamCodec<ByteBuf, DummyPosePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DummyPosePayload::entityId,
            DummyPose.STREAM_CODEC, DummyPosePayload::pose,
            ByteBufCodecs.VAR_INT, DummyPosePayload::slot,
            DummyPosePayload::new);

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
        if (dummy == null || !dummy.settings().decoration() || dummy.settings().player().isEmpty()) return;
        DummyPosture posture = dummy.settings().posture().withPose(pose);
        if (slot == NO_ITEM) posture = posture.withHeld(ItemStack.EMPTY);
        else if (slot >= 0 && slot < player.getInventory().getContainerSize()) posture = posture.withHeld(player.getInventory().getItem(slot));
        dummy.change(player, dummy.settings().withPosture(posture));
    }
}
