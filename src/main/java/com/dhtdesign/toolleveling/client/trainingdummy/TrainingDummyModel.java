package com.dhtdesign.toolleveling.client.trainingdummy;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * The shape of the Training Dummy: a straw body and a sack head on a wooden post. 16 units are one block, y counts down and 24 is
 * the ground, the front is at negative z. The texture is textures/entity/training_dummy.png, 128 x 64 pixels.
 *
 * whole = everything, turns when it falls over. upper = all but the base plate, turns when it wobbles. Both turn around the ground.
 */
public class TrainingDummyModel extends EntityModel<TrainingDummyRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("toolleveling", "training_dummy"), "main");

    /** Half the width of the base plate. */
    private static final float BASE = 7;

    private final ModelPart whole;
    private final ModelPart upper;

    public TrainingDummyModel(ModelPart root) {
        super(root);
        whole = root.getChild("whole");
        upper = whole.getChild("upper");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition whole = mesh.getRoot().addOrReplaceChild("whole", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-BASE, -2, -BASE, 2 * BASE, 2, 2 * BASE), PartPose.offset(0, 24, 0));
        whole.addOrReplaceChild("upper", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -33, -4.5F, 9, 9, 9) // head
                .texOffs(0, 18).addBox(-6, -24, -3.5F, 12, 13, 7) // body
                .texOffs(38, 0).addBox(-6, -15, -3.5F, 12, 2, 7, new CubeDeformation(0.3F)) // belt
                .texOffs(0, 38).addBox(-13, -22, -1.5F, 26, 3, 3) // arms
                .texOffs(38, 18).addBox(-15, -23, -2.5F, 5, 5, 5) // hands
                .texOffs(38, 18).mirror().addBox(10, -23, -2.5F, 5, 5, 5).mirror(false)
                .texOffs(76, 0).addBox(-2, -11, -2, 4, 9, 4), PartPose.ZERO); // post
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(TrainingDummyRenderState state) {
        super.setupAnim(state);
        whole.xRot = state.fallX;
        whole.zRot = state.fallZ;
        // Lying down it rests on the edge of its base plate, not half in the ground.
        whole.y = 24 - BASE * Mth.sin(Math.min(Mth.HALF_PI, (float) Math.hypot(state.fallX, state.fallZ)));
        upper.xRot = state.leanX;
        upper.zRot = state.leanZ;
    }
}
