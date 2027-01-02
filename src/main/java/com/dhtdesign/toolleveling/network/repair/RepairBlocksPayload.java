package com.dhtdesign.toolleveling.network.repair;

import io.netty.buffer.ByteBuf;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Share verified conversions so remote charging previews agree with the server. */
@EventBusSubscriber(modid = "toolleveling")
public record RepairBlocksPayload(List<String> pairs) implements CustomPacketPayload {
    private static final Type<RepairBlocksPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("toolleveling", "repair_blocks"));
    private static final StreamCodec<ByteBuf, RepairBlocksPayload> CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(RepairBlocksPayload::new, RepairBlocksPayload::pairs);
    private static volatile Map<String,String> blocks = Map.of();
    private static java.lang.ref.WeakReference<RecipeMap> loaded = new java.lang.ref.WeakReference<>(null);

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static String ingot(String block) { return blocks.get(block); }

    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (payload, context) -> {
            Map<String,String> received = new HashMap<>();
            for (String pair : payload.pairs()) {
                int split = pair.indexOf('=');
                if (split > 0) received.put(pair.substring(0, split), pair.substring(split + 1));
            }
            blocks = Map.copyOf(received);
        });
    }

    @SubscribeEvent public static void sync(OnDatapackSyncEvent event) {
        ServerLevel level = event.getPlayerList().getServer().overworld();
        RecipeMap recipes = level.recipeAccess().recipeMap();
        if (loaded.get() != recipes || event.getPlayer() == null) {
            Map<String,String> verified = new HashMap<>();
            for (var item : BuiltInRegistries.ITEM) {
                var id = BuiltInRegistries.ITEM.getKey(item);
                if (id.getNamespace().equals("minecraft") || item instanceof BlockItem) continue;
                ItemStack unit = item.getDefaultInstance();
                if (unit.tags().noneMatch(tag -> tag.location().toString().equals("c:ingots"))) continue;
                var packed = craft(level, CraftingInput.of(3, 3, Collections.nCopies(9, unit)));
                if (packed.getCount() != 1 || !(packed.getItem() instanceof BlockItem)
                        || packed.tags().noneMatch(tag -> tag.location().toString().startsWith("c:storage_blocks/"))) continue;
                var unpacked = craft(level, CraftingInput.of(1, 1, List.of(packed)));
                if (unpacked.getCount() == 9 && ItemStack.isSameItemSameComponents(unit, unpacked))
                    verified.put(BuiltInRegistries.ITEM.getKey(packed.getItem()).toString(), id.toString());
            }
            blocks = Map.copyOf(verified);
            loaded = new java.lang.ref.WeakReference<>(recipes);
        }
        var packet = new RepairBlocksPayload(blocks.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, packet));
    }

    private static ItemStack craft(ServerLevel level, CraftingInput input) {
        return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(holder -> holder.value().assemble(input)).orElse(ItemStack.EMPTY);
    }
}
