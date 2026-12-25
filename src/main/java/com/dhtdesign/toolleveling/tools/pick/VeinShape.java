package com.dhtdesign.toolleveling.tools.pick;

import com.dhtdesign.toolleveling.config.ToolConfig;
import com.dhtdesign.toolleveling.registry.ModComponents;
import com.dhtdesign.toolleveling.tools.ToolProgression;
import com.dhtdesign.toolleveling.upgrade.areamining.AreaMiner;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

/**
 * The shapes Vein Miner can mine in, in the order you scroll through them. Saved on each pickaxe and shovel (component vein_shape).
 * Shapeless works from the first Vein Miner level. The tunnels need level 50 (veinMinerShapesLevel), and the 3x3 tunnel also
 * the 3x3 or 5x5 Mining card. Ores are always mined as a vein, whatever the shape (see VeinMiner).
 */
public enum VeinShape implements StringRepresentable {
    SHAPELESS("shapeless", "Shapeless", 0, 0, 0),
    TUNNEL_1X1("1x1", "1x1 Tunnel", 1, 1, 0),
    TUNNEL_1X2("1x2", "1x2 Tunnel", 1, 2, 0),
    MINING_TUNNEL("mining", "Mining Tunnel", 1, 1, -1),
    ESCAPE_TUNNEL("escape", "Escape Tunnel", 1, 1, 1),
    TUNNEL_3X3("3x3", "3x3 Tunnel", 3, 3, 0);

    /** Reads any text: a pickaxe saved with a shape that no longer exists (1x3 and 2x2) becomes Shapeless, instead of failing to load. */
    public static final Codec<VeinShape> CODEC = Codec.STRING.xmap(
            id -> byId(id) == null ? SHAPELESS : byId(id), VeinShape::getSerializedName);
    public static final StreamCodec<ByteBuf, VeinShape> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(number -> values()[Math.floorMod(number, values().length)], VeinShape::ordinal);

    /** The name in the config and in the saved pickaxe. */
    private final String id;
    private final String label;
    /** Size of one slice of the tunnel. 0 = no tunnel. */
    private final int width;
    private final int height;
    /** How far each slice is above the one before: -1 = diagonally down, 1 = diagonally up, 0 = straight. */
    private final int climb;

    VeinShape(String id, String label, int width, int height, int climb) {
        this.id = id;
        this.label = label;
        this.width = width;
        this.height = height;
        this.climb = climb;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public boolean isTunnel() {
        return this != SHAPELESS;
    }

    /** Mining Tunnel and Escape Tunnel: one diagonal line of blocks. The player digs out the rest to make stairs of it. */
    public boolean isDiagonal() {
        return climb != 0;
    }

    public String label() {
        return label;
    }

    /** The shape with this name, or null. */
    public static VeinShape byId(String id) {
        for (VeinShape shape : values()) {
            if (shape.id.equals(id.trim())) return shape;
        }
        return null;
    }

    public static boolean isId(Object value) {
        return value instanceof String text && byId(text) != null;
    }

    /** The shape this tool mines with now. Shapeless if the chosen one isn't available (level, card or config). */
    public static VeinShape of(ItemStack tool) {
        VeinShape chosen = tool.get(ModComponents.VEIN_SHAPE.get());
        if (chosen == null) chosen = byId(ToolConfig.VEIN_MINER_DEFAULT_SHAPE.get());
        return chosen != null && chosen.isAvailable(tool) ? chosen : SHAPELESS;
    }

    /** Can this tool choose this shape? */
    public boolean isAvailable(ItemStack tool) {
        if (!isTunnel()) return true;
        return ToolProgression.veinSize(tool) > 1
                && ToolConfig.VEIN_MINER_TUNNELS_ENABLED.get()
                && (ToolProgression.isShovel(tool) || ToolProgression.getLevel(tool) >= ToolConfig.VEIN_MINER_SHAPES_LEVEL.get())
                && ToolConfig.VEIN_MINER_TUNNEL_SHAPES.get().stream().anyMatch(name -> byId(name) == this)
                && (this != TUNNEL_3X3 || AreaMiner.hasUpgrade(tool));
    }

    /** The shapes this tool can choose from. Only Shapeless = there is nothing to choose. */
    public static List<VeinShape> available(ItemStack tool) {
        return Arrays.stream(values()).filter(shape -> shape.isAvailable(tool)).toList();
    }

    /** Called when the player scrolls (see ToolSettingPayload): goes `steps` shapes further, and around at the end. */
    public static void scroll(ServerPlayer player, int steps) {
        ItemStack tool = player.getMainHandItem();
        if (!ToolProgression.veinMinerOn(tool) || !ToolConfig.VEIN_MINER_SCROLLING.get()) return;
        List<VeinShape> shapes = available(tool);
        if (shapes.size() < 2) return;
        int next = Math.floorMod(shapes.indexOf(of(tool)) + steps, shapes.size());
        tool.set(ModComponents.VEIN_SHAPE.get(), shapes.get(next));
    }

    /** How many slices the tunnel can have, when everything is solid. Never less than the first one. */
    public int depth(int blocks) {
        return isTunnel() ? Math.max(1, blocks / (width * height)) : 1;
    }

    /**
     * One slice of the tunnel, as steps away from the targeted block. Slice 0 has the targeted block in it, nearest blocks first.
     *
     * Tunnels go straight into the side you hit. On a wall, 1x2 is the targeted block (at eye level) and the one below it, and
     * 3x3 has it in the middle. In a floor or ceiling they are shafts, and 1x2 adds the block in front of the player.
     *
     * Diagonal tunnels start at the targeted block and go into the side you hit too, one block forward and one down or up for
     * each slice. A floor or ceiling has no forward, so there they go the way the player is facing.
     */
    public List<BlockPos> slice(int number, Direction digging, Direction playerFacing) {
        boolean shaft = digging.getAxis() == Direction.Axis.Y;
        if (isDiagonal()) return List.of(BlockPos.ZERO.relative(shaft ? playerFacing : digging, number).above(number * climb));
        Direction down = shaft ? playerFacing : Direction.DOWN;
        Direction side = (shaft ? playerFacing : digging).getClockWise();
        int start = this == TUNNEL_3X3 ? -1 : 0;
        List<BlockPos> slice = new ArrayList<>();
        for (int a = start; a < start + width; a++) {
            for (int b = start; b < start + height; b++) {
                slice.add(BlockPos.ZERO.relative(side, a).relative(down, b).relative(digging, number));
            }
        }
        return nearestFirst(slice);
    }

    private static List<BlockPos> nearestFirst(List<BlockPos> steps) {
        return steps.stream().sorted(Comparator.comparingInt(step -> step.distManhattan(BlockPos.ZERO))).toList();
    }
}
