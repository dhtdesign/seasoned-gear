package com.dhtdesign.toolleveling.network.trainingdummy;

import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.trainingdummy.TrainingDummy;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Sent to the server to write the pose of a Training Dummy on one of my papers. Another dummy takes the pose when I right-click it with that paper. */
@EventBusSubscriber(modid = "toolleveling")
public record DummyPaperPayload(int entityId, String name) implements CustomPacketPayload {

    public static final int LONGEST_NAME = 30;

    public static final Type<DummyPaperPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy_paper"));

    public static final StreamCodec<ByteBuf, DummyPaperPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DummyPaperPayload::entityId,
            ByteBufCodecs.stringUtf8(LONGEST_NAME), DummyPaperPayload::name,
            DummyPaperPayload::new);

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

    /** Paper without a pose. */
    public static boolean isBlank(ItemStack stack) {
        return stack.is(Items.PAPER) && !stack.has(ModComponents.DUMMY_POSE.get());
    }

    public static int blankPapers(Inventory inventory) {
        int papers = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (isBlank(inventory.getItem(slot))) papers += inventory.getItem(slot).getCount();
        }
        return papers;
    }

    public void apply(ServerPlayer player) {
        TrainingDummy dummy = DummyChangePayload.dummy(player, entityId);
        if (dummy == null || !dummy.canChange(player) || !dummy.settings().decoration() || dummy.settings().player().isEmpty()) return;
        if (!player.hasInfiniteMaterials() && !takePaper(player.getInventory())) return;
        ItemStack paper = write(dummy);
        if (!player.getInventory().add(paper)) player.spawnAtLocation(player.level(), paper);
    }

    private static boolean takePaper(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (!isBlank(inventory.getItem(slot))) continue;
            inventory.removeItem(slot, 1);
            return true;
        }
        return false;
    }

    private ItemStack write(TrainingDummy dummy) {
        String typed = StringUtil.filterText(name).strip();
        // Plain text stays a String: saved and loaded it would be one anyway, and then two equal papers wouldn't stack.
        Object title = typed.isEmpty() ? Component.translatable("toolleveling.training_dummy.pose." + dummy.settings().posture().pose().getSerializedName()) : typed;
        ItemStack paper = new ItemStack(Items.PAPER);
        paper.set(ModComponents.DUMMY_POSE.get(), dummy.settings().posture());
        paper.set(DataComponents.ITEM_NAME, Component.translatable("toolleveling.training_dummy.paper.name", title));
        paper.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        paper.set(DataComponents.LORE, new ItemLore(List.of(
                Component.translatable("toolleveling.training_dummy.paper.use").withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)))));
        return paper;
    }
}
