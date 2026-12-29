package com.dhtdesign.toolleveling.client.trainingdummy;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Draws the boxes of an arm or a leg with an elbow or a knee: everything below the joint turns around it. The sides of a box are cut in two there.
 * Both halves end on the plane in the middle between them, like the corner of a picture frame, so there is no gap. Because it only uses the boxes
 * themselves, sleeves and any armor that is made of them bend too.
 *
 * @param angle in radians, around x
 * @param joint how far down it is in the part, in pixels of the model
 * @param depth where the middle of the arm or leg is, from front to back
 */
public record DummyBend(float angle, float joint, float depth) {

    private static final int CORNERS = 4;

    /** The same joint, seen from a part inside of this one. */
    public DummyBend from(ModelPart child) {
        return new DummyBend(angle, joint - child.y, depth - child.z);
    }

    /** For something that is attached to the lower half, such as the item in a hand. */
    public void turn(PoseStack poseStack) {
        poseStack.translate(0, joint / 16, depth / 16);
        poseStack.rotate(Axis.XP, angle);
        poseStack.translate(0, -joint / 16, -depth / 16);
    }

    public void draw(ModelPart.Cube cube, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
        for (ModelPart.Polygon side : cube.polygons) {
            draw(side, true, pose, buffer, light, overlay, color);
            draw(side, false, pose, buffer, light, overlay, color);
        }
    }

    private void draw(ModelPart.Polygon side, boolean upper, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
        List<ModelPart.Vertex> corners = cut(side.vertices(), upper);
        if (corners.size() < 3) return;
        while (corners.size() < CORNERS) corners.add(corners.getLast());
        Vector3f normal = new Vector3f(side.normal());
        if (!upper) normal.rotateX(angle);
        pose.transformNormal(normal, normal);
        Vector3f place = new Vector3f();
        for (ModelPart.Vertex corner : corners.subList(0, CORNERS)) {
            place(corner, upper, place);
            pose.pose().transformPosition(place.x / 16, place.y / 16, place.z / 16, place);
            buffer.addVertex(place.x, place.y, place.z, color, corner.u(), corner.v(), overlay, light, normal.x, normal.y, normal.z);
        }
    }

    /** The piece of this side above or below the joint. */
    private List<ModelPart.Vertex> cut(ModelPart.Vertex[] corners, boolean upper) {
        List<ModelPart.Vertex> piece = new ArrayList<>(CORNERS + 1);
        boolean flat = true;
        for (ModelPart.Vertex corner : corners) flat &= corner.y() == joint;
        if (flat) return upper ? new ArrayList<>(List.of(corners)) : piece;
        for (int i = 0; i < corners.length; i++) {
            ModelPart.Vertex from = corners[i];
            ModelPart.Vertex to = corners[(i + 1) % corners.length];
            float before = upper ? joint - from.y() : from.y() - joint;
            float after = upper ? joint - to.y() : to.y() - joint;
            if (before >= 0) piece.add(from);
            if (before > 0 && after < 0 || before < 0 && after > 0) piece.add(between(from, to, before / (before - after)));
        }
        // A side that only touches the joint is part of the other half.
        return piece.stream().allMatch(corner -> corner.y() == joint) ? new ArrayList<>() : piece;
    }

    /** Exactly on the joint: a rounded number would count as a bit above or below it. */
    private ModelPart.Vertex between(ModelPart.Vertex from, ModelPart.Vertex to, float share) {
        return new ModelPart.Vertex(Mth.lerp(share, from.x(), to.x()), joint, Mth.lerp(share, from.z(), to.z()),
                Mth.lerp(share, from.u(), to.u()), Mth.lerp(share, from.v(), to.v()));
    }

    /** Where a corner ends up. Neither half goes through the plane between them. */
    private void place(ModelPart.Vertex corner, boolean upper, Vector3f place) {
        float z = corner.z() - depth;
        float plane = -z * (float) Math.tan(angle / 2);
        float y = corner.y() - joint;
        if (y == 0) y = upper ? plane : -plane;
        place.set(corner.x(), upper ? Math.min(y, plane) : Math.max(y, -plane), z);
        if (!upper) place.rotateX(angle);
        place.add(0, joint, depth);
    }
}
