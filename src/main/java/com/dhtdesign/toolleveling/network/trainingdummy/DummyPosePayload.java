package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.trainingdummy.DummyPose;
import com.dhtdesign.toolleveling.trainingdummy.DummyPosture;
import com.dhtdesign.toolleveling.trainingdummy.DummyShape;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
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
 * @param shape   new numbers for the custom pose, if they changed
 * @param slot    the slot of my inventory with the item to hold, or one of those below
 * @param offhand which hand that is for. Only the custom pose has something in its left hand
 */
@EventBusSubscriber(modid = "toolleveling")
public record DummyPosePayload(int entityId, DummyPose pose, Optional<DummyShape> shape, int slot, boolean offhand) implements CustomPacketPayload {

    /** It holds what it held. */
    public static final int SAME_ITEM = -1;
    public static final int NO_ITEM = -2;
    /** The items change hands. */
    public static final int SWAP_HANDS = -3;

    public static final Type<DummyPosePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_pose"));

    public static final StreamCodec<ByteBuf, DummyPosePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DummyPosePayload::entityId,
            DummyPose.STREAM_CODEC, DummyPosePayload::pose,
            ByteBufCodecs.optional(DummyShape.STREAM_CODEC), DummyPosePayload::shape,
            ByteBufCodecs.VAR_INT, DummyPosePayload::slot,
            ByteBufCodecs.BOOL, DummyPosePayload::offhand,
            DummyPosePayload::new);

    /** One of the poses without sliders. */
    public DummyPosePayload(int entityId, DummyPose pose, int slot) {
        this(entityId, pose, Optional.empty(), slot, false);
    }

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
        if (shape.isPresent()) posture = posture.withShape(shape.get());
        if (slot == SWAP_HANDS) posture = posture.swapped();
        ItemStack stack = slot >= 0 && slot < player.getInventory().getContainerSize() ? player.getInventory().getItem(slot) : ItemStack.EMPTY;
        if (slot == NO_ITEM || !stack.isEmpty()) posture = offhand ? posture.withOffhand(stack) : posture.withHeld(stack);
        dummy.change(player, dummy.settings().withPosture(posture));
    }
}
