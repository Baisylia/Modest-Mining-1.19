package com.baisylia.modestmining.entity.model;

import com.baisylia.modestmining.ModestMining;
import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class LeadGolemModel extends HierarchicalModel<LeadGolemEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "lead_golem"), "main");

    private final ModelPart root;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public LeadGolemModel(ModelPart root) {
        this.root = root;
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.5F, -18.0F, -7.0F, 13.0F, 15.0F, 13.0F)
                        .texOffs(32, 28).addBox(-2.5F, -11.0F, -9.0F, 5.0F, 5.0F, 2.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-1.5F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offset(-6.0F, 21.0F, -6.0F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-1.5F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offset(-6.0F, 21.0F, 5.0F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
                        .texOffs(16, 28).addBox(-1.5F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offset(5.0F, 21.0F, -6.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
                        .texOffs(16, 28).addBox(-1.5F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.offset(5.0F, 21.0F, 5.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(LeadGolemEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float swing = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        this.rightHindLeg.xRot = swing;
        this.leftHindLeg.xRot = -swing;
        this.rightFrontLeg.xRot = -swing;
        this.leftFrontLeg.xRot = swing;
    }
}
