package com.dhtdesign.toolleveling.tools;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

/**
 * The positions of the placed blocks in one chunk, saved with that chunk. PlacedLogs, PlacedSoil, PlacedOres and PlacedVines each
 * have a list of their own (see ModAttachments) and decide what goes into it.
 *
 * Someone who builds with logs or dirt can have thousands of positions in one chunk. So a change only adds or removes
 * one position, and only that position is sent to the players (see SYNC), never the whole list again.
 */
public class PlacedBlocks {

    /** How the list is saved in the world. Don't change this, or old worlds forget their placed blocks. */
    public static final MapCodec<PlacedBlocks> MAP_CODEC = BlockPos.CODEC.listOf()
            .fieldOf("positions")
            .xmap(list -> new PlacedBlocks(new HashSet<>(list)), blocks -> new ArrayList<>(blocks.positions));

    private static final StreamCodec<RegistryFriendlyByteBuf, Set<BlockPos>> ALL_POSITIONS = BlockPos.STREAM_CODEC
            .<RegistryFriendlyByteBuf>cast()
            .apply(ByteBufCodecs.collection(HashSet::new));

    /** Sends the list to the players' games: everything when a chunk is new to them, after that only what changed. */
    public static final AttachmentSyncHandler<PlacedBlocks> SYNC = new AttachmentSyncHandler<>() {
        @Override
        public void write(RegistryFriendlyByteBuf buf, PlacedBlocks blocks, boolean initialSync) {
            boolean everything = initialSync || blocks.changed == null;
            buf.writeBoolean(everything);
            if (everything) {
                ALL_POSITIONS.encode(buf, blocks.positions);
            } else {
                buf.writeBlockPos(blocks.changed);
                buf.writeBoolean(blocks.positions.contains(blocks.changed)); // true = added, false = removed
            }
        }

        @Override
        public PlacedBlocks read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf, PlacedBlocks previous) {
            if (buf.readBoolean()) return new PlacedBlocks(ALL_POSITIONS.decode(buf));
            PlacedBlocks blocks = previous == null ? new PlacedBlocks() : previous; // null = the first one in this chunk
            BlockPos pos = buf.readBlockPos();
            if (buf.readBoolean()) blocks.positions.add(pos);
            else blocks.positions.remove(pos);
            return blocks;
        }
    };

    private final Set<BlockPos> positions;
    /** The position that is being added or removed right now, for SYNC. */
    private BlockPos changed;

    public PlacedBlocks() {
        this(new HashSet<>());
    }

    private PlacedBlocks(Set<BlockPos> positions) {
        this.positions = positions;
    }

    public boolean isEmpty() {
        return positions.isEmpty();
    }

    /** True if this position is in the chunk's list. Only looks: it never creates a list for a chunk that has none. */
    public static boolean contains(Supplier<AttachmentType<PlacedBlocks>> type, Level level, BlockPos pos) {
        PlacedBlocks blocks = level.getChunkAt(pos).getExistingDataOrNull(type.get());
        return blocks != null && blocks.positions.contains(pos);
    }

    /** The placed blocks at most `radius` blocks away from `center` in every direction. Only looks in chunks that are loaded. */
    public static List<BlockPos> near(Supplier<AttachmentType<PlacedBlocks>> type, ServerLevel level, BlockPos center, int radius) {
        List<BlockPos> found = new ArrayList<>();
        for (int x = (center.getX() - radius) >> 4; x <= (center.getX() + radius) >> 4; x++) {
            for (int z = (center.getZ() - radius) >> 4; z <= (center.getZ() + radius) >> 4; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                PlacedBlocks blocks = chunk == null ? null : chunk.getExistingDataOrNull(type.get());
                if (blocks == null) continue;
                for (BlockPos pos : blocks.positions) {
                    if (Math.abs(pos.getX() - center.getX()) <= radius && Math.abs(pos.getY() - center.getY()) <= radius
                            && Math.abs(pos.getZ() - center.getZ()) <= radius) found.add(pos);
                }
            }
        }
        return found;
    }

    public static void add(Supplier<AttachmentType<PlacedBlocks>> type, ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        PlacedBlocks blocks = chunk.getExistingDataOrNull(type.get());
        if (blocks == null) blocks = new PlacedBlocks();
        if (blocks.positions.add(pos.immutable())) blocks.saveAndSend(type, chunk, pos);
    }

    public static void remove(Supplier<AttachmentType<PlacedBlocks>> type, ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        PlacedBlocks blocks = chunk.getExistingDataOrNull(type.get());
        if (blocks != null && blocks.positions.remove(pos)) blocks.saveAndSend(type, chunk, pos);
    }

    /** setData marks the chunk to be saved, and sends the change to every player who has the chunk loaded. */
    private void saveAndSend(Supplier<AttachmentType<PlacedBlocks>> type, LevelChunk chunk, BlockPos pos) {
        changed = pos.immutable();
        chunk.setData(type.get(), this);
        changed = null;
    }
}
