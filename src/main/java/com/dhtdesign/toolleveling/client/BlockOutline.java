package com.dhtdesign.toolleveling.client;

import com.dhtdesign.toolleveling.config.ToolConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/**
 * One outline around a group of blocks, used for Vein Miner (VeinOutline), logs (BarkStripperOutline) and leaves (HedgeTrimmerOutline).
 * ArchaeologistsEye uses only its lines.
 *
 * The lines must be drawn every frame, but finding the blocks is slow. So the search only runs again when a game tick has
 * passed (20 times a second) or when you look at something else, and the frames in between draw the same lines again.
 */
public class BlockOutline {

    /** Line thickness. The color is a gray: how light it is comes from outlineBrightness in the config. */
    private static final float LINE_WIDTH = 3.0f;

    public record Line(Vec3 from, Vec3 to) {}

    private List<Line> lines = List.of();

    // What the lines were made for.
    private int tick = -1;
    private BlockPos target;
    private Direction face;
    private ItemStack held;
    private boolean keyHeld;

    /** Draws the outline. `search` finds the blocks to go around (an empty list = no outline). */
    public void draw(ExtractBlockOutlineRenderStateEvent event, ItemStack heldNow, boolean keyHeldNow, boolean throughBlocks,
                     Supplier<? extends Collection<BlockPos>> search) {
        Direction faceNow = event.getHitResult().getDirection();
        if (tick != ClientEvents.ticks() || !event.getBlockPos().equals(target) || faceNow != face
                || heldNow != held || keyHeldNow != keyHeld) {
            tick = ClientEvents.ticks();
            target = event.getBlockPos().immutable();
            face = faceNow;
            held = heldNow;
            keyHeld = keyHeldNow;
            lines = findLines(new HashSet<>(search.get()));
        }
        if (lines.isEmpty()) return;

        int gray = Math.round(ToolConfig.OUTLINE_BRIGHTNESS.get() * 255 / 100f);
        int color = 0xFF000000 | gray << 16 | gray << 8 | gray; // alpha, red, green, blue
        drawLines(lines, color, throughBlocks);
    }

    public static void drawLines(List<Line> lines, int color, boolean throughBlocks) {
        for (Line line : lines) {
            GizmoProperties drawn = Gizmos.line(line.from(), line.to(), color, LINE_WIDTH);
            if (throughBlocks) drawn.setAlwaysOnTop();
        }
    }

    /** The lines around the whole group: lines between two blocks that lie flat against each other are left out. */
    public static List<Line> findLines(Set<BlockPos> blocks) {
        List<Line> lines = new ArrayList<>();
        if (blocks.isEmpty()) return lines;
        for (Direction.Axis axis : Direction.Axis.values()) {
            Direction along = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
            // The two directions sideways from a line along this axis.
            Direction sideA = Direction.fromAxisAndDirection(
                    axis == Direction.Axis.X ? Direction.Axis.Y : Direction.Axis.X, Direction.AxisDirection.POSITIVE);
            Direction sideB = Direction.fromAxisAndDirection(
                    axis == Direction.Axis.Z ? Direction.Axis.Y : Direction.Axis.Z, Direction.AxisDirection.POSITIVE);

            // Every block has 4 lines along this axis. Blocks share them, so collect them in a set first.
            Set<BlockPos> starts = new HashSet<>();
            for (BlockPos pos : blocks) {
                starts.add(pos);
                starts.add(pos.relative(sideA));
                starts.add(pos.relative(sideB));
                starts.add(pos.relative(sideA).relative(sideB));
            }
            Set<BlockPos> edges = new HashSet<>();
            for (BlockPos start : starts) {
                // The 4 blocks around the line.
                boolean here = blocks.contains(start);
                boolean a = blocks.contains(start.relative(sideA.getOpposite()));
                boolean b = blocks.contains(start.relative(sideB.getOpposite()));
                boolean ab = blocks.contains(start.relative(sideA.getOpposite()).relative(sideB.getOpposite()));
                // Same on both sides = a flat surface or the inside of the group, so there is no edge here.
                if ((here == a && b == ab) || (here == b && a == ab)) continue;
                edges.add(start);
            }
            // Edges in a row become one long line: a tall kelp needs 4 lines instead of 4 for every block.
            for (BlockPos start : edges) {
                if (edges.contains(start.relative(along.getOpposite()))) continue; // not the first one of its row
                BlockPos end = start.relative(along);
                while (edges.contains(end)) end = end.relative(along);
                lines.add(new Line(Vec3.atLowerCornerOf(start), Vec3.atLowerCornerOf(end)));
            }
        }
        return lines;
    }
}
