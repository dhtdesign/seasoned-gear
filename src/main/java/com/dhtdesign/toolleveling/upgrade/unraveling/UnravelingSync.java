package com.dhtdesign.toolleveling.upgrade.unraveling;

import com.dhtdesign.toolleveling.ToolLeveling;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Special recipes have no vanilla recipe book display. Send the actual loaded definitions on login and reload. */
@EventBusSubscriber(modid = ToolLeveling.MODID)
public record UnravelingSync(List<RecipeHolder<?>> recipes) implements CustomPacketPayload {
    private static final Type<UnravelingSync> TYPE =
            new Type<>(ToolLeveling.id("unraveling_recipes"));
    private static final StreamCodec<RegistryFriendlyByteBuf, UnravelingSync> CODEC =
            RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.list()).map(UnravelingSync::new, UnravelingSync::recipes);
    private static volatile List<RecipeHolder<?>> clientRecipes = List.of();

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    @SubscribeEvent public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (packet, context) -> clientRecipes = List.copyOf(packet.recipes()));
    }

    @SubscribeEvent public static void sync(OnDatapackSyncEvent event) {
        var map = event.getPlayerList().getServer().overworld().recipeAccess().recipeMap();
        List<RecipeHolder<?>> recipes = new ArrayList<>();
        for (var holder : map.byType(RecipeType.CRAFTING)) {
            if (holder.value() instanceof UnravelingRecipe) recipes.add(holder);
        }
        var packet = new UnravelingSync(List.copyOf(recipes));
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, packet));
    }

    public record Example(Identifier id, List<ItemStack> materials, int count, ItemStack result, int wear) {}

    public static List<Example> examples() {
        var rows = new ArrayList<Example>();
        for (var holder : clientRecipes) {
            if (!(holder.value() instanceof UnravelingRecipe recipe)) continue;
            var materials = recipe.examples();
            if (materials.isEmpty()) continue;
            var grid = new ArrayList<ItemStack>();
            grid.add(UnravelingRecipe.shears());
            for (int i = 0; i < recipe.count(); i++) grid.add(materials.getFirst());
            while (grid.size() % 3 != 0) grid.add(ItemStack.EMPTY);
            var result = recipe.assemble(CraftingInput.of(3, grid.size() / 3, grid));
            if (!result.isEmpty()) rows.add(new Example(holder.id().identifier(), materials,
                    recipe.count(), result, recipe.wear(1)));
        }
        return rows;
    }

    /** Only suppress loss for the returned tool, and only for a matching grid and result. */
    public static boolean returnsShears(List<ItemStack> grid, ItemStack result) {
        if (grid.stream().noneMatch(UnravelingRecipe::installed)) return false;
        int width = grid.size() == 4 ? 2 : 3;
        if (grid.size() % width != 0) return false;
        var input = CraftingInput.of(width, grid.size() / width, grid);
        for (var holder : clientRecipes) {
            if (holder.value() instanceof UnravelingRecipe recipe) {
                var out = recipe.assemble(input);
                if (!out.isEmpty() && out.getCount() == result.getCount() && ItemStack.isSameItemSameComponents(out, result))
                    return true;
            }
        }
        return false;
    }
}
