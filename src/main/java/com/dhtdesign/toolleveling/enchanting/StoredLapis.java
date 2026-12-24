package com.dhtdesign.toolleveling.enchanting;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * The lapis lying in enchanting tables, saved per chunk (like PlacedLogs): the position of each table and its lapis.
 * The window itself is LapisEnchantmentMenu. Turn it off with enchantingTableKeepsLapis in ToolConfig: then the table opens
 * TomeEnchantmentMenu, which only adds the Mastery Tome.
 */
@EventBusSubscriber(modid = "toolleveling")
public record StoredLapis(Map<BlockPos, ItemStack> tables) {

    public static final StoredLapis EMPTY = new StoredLapis(Map.of());

    private record Entry(BlockPos pos, ItemStack lapis) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos),
                ItemStack.CODEC.fieldOf("lapis").forGetter(Entry::lapis)
        ).apply(instance, Entry::new));
    }

    public static final MapCodec<StoredLapis> MAP_CODEC = Entry.CODEC.listOf().fieldOf("tables")
            .xmap(StoredLapis::fromEntries, StoredLapis::toEntries);

    private static StoredLapis fromEntries(List<Entry> entries) {
        Map<BlockPos, ItemStack> map = new HashMap<>();
        for (Entry entry : entries) map.put(entry.pos(), entry.lapis());
        return new StoredLapis(map);
    }

    private List<Entry> toEntries() {
        List<Entry> entries = new ArrayList<>();
        tables.forEach((pos, lapis) -> entries.add(new Entry(pos, lapis)));
        return entries;
    }

    /** The lapis stored at this position, or EMPTY. Don't change the stack you get: copy it, then use set. */
    static ItemStack get(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4); // never loads a chunk
        if (chunk == null) return ItemStack.EMPTY;
        StoredLapis stored = chunk.getExistingDataOrNull(ModAttachments.STORED_LAPIS.get());
        return stored == null ? ItemStack.EMPTY : stored.tables().getOrDefault(pos, ItemStack.EMPTY);
    }

    static void set(ServerLevel level, BlockPos pos, ItemStack lapis) {
        LevelChunk chunk = level.getChunkAt(pos);
        Map<BlockPos, ItemStack> copy = new HashMap<>(chunk.getData(ModAttachments.STORED_LAPIS.get()).tables());
        if (lapis.isEmpty()) copy.remove(pos);
        else copy.put(pos.immutable(), lapis.copy());
        chunk.setData(ModAttachments.STORED_LAPIS.get(), new StoredLapis(copy)); // setData also marks the chunk to be saved
    }

    /**
     * Someone right-clicks an enchanting table: open our window instead of the normal one. This event comes at the moment
     * Minecraft would open the table, so sneaking, claimed land and so on work as always.
     */
    @SubscribeEvent
    public static void onUseTable(UseItemOnBlockEvent event) {
        if (event.isCanceled() || event.getUsePhase() != UseItemOnBlockEvent.UsePhase.BLOCK) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) return;
        BlockPos pos = event.getPos().immutable();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.ENCHANTING_TABLE)) return;
        // Turned off: no lapis window, except when there is still lapis inside. Then it opens once more to give it back.
        boolean lapisWindow = ToolConfig.ENCHANTING_TABLE_KEEPS_LAPIS.get() || !get(level, pos).isEmpty();
        if (!lapisWindow && !ToolConfig.MASTERY_TOME_ENABLED.get()) return; // nothing of ours to add: the normal window

        MenuProvider normal = state.getMenuProvider(level, pos);
        if (normal == null) return;
        player.openMenu(new SimpleMenuProvider((id, inventory, opener) -> {
            AbstractContainerMenu menu = normal.createMenu(id, inventory, opener);
            // Another mod gave the table its own window: leave that alone.
            if (menu == null || menu.getClass() != EnchantmentMenu.class) return menu;
            return lapisWindow ? new LapisEnchantmentMenu(id, inventory, level, pos) : new TomeEnchantmentMenu(id, inventory, level, pos);
        }, normal.getDisplayName()));
        CriteriaTriggers.DEFAULT_BLOCK_USE.trigger(player, pos); // Minecraft does this too when a block is opened
        event.cancelWithResult(InteractionResult.SUCCESS);
    }

    /**
     * Minecraft sends this after every block change, however it happened (mined, blown up, a command ...).
     * If the table is gone, its lapis drops, like the contents of a chest.
     */
    @SubscribeEvent(receiveCanceled = true)
    public static void onBlockChanged(BlockEvent.NeighborNotifyEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        ItemStack lapis = get(level, pos);
        if (lapis.isEmpty() || level.getBlockState(pos).is(Blocks.ENCHANTING_TABLE)) return;
        ItemStack dropped = lapis.copy();
        set(level, pos, ItemStack.EMPTY); // first, so it can never drop twice
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), dropped);
    }
}
