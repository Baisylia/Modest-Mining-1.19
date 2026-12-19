package com.baisylia.modestmining.entity.renderer;

import com.baisylia.modestmining.ModestMining;
import com.baisylia.modestmining.entity.custom.LeadGolemEntity;
import com.baisylia.modestmining.entity.model.LeadGolemModel;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Crackiness;

import java.util.Map;

public class LeadGolemRenderer extends MobRenderer<LeadGolemEntity, LeadGolemModel> {
    private static final ResourceLocation TEXTURE = texture("lead_golem");
    private static final RenderType GLOW = RenderType.eyes(texture("lead_golem_glow"));
    private static final Map<Crackiness.Level, ResourceLocation> CRACKS = ImmutableMap.of(
            Crackiness.Level.LOW, texture("lead_golem_crackiness_low"),
            Crackiness.Level.MEDIUM, texture("lead_golem_crackiness_medium"),
            Crackiness.Level.HIGH, texture("lead_golem_crackiness_high"));

    public LeadGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new LeadGolemModel(context.bakeLayer(LeadGolemModel.LAYER_LOCATION)), 0.5F);
        this.addLayer(new CrackinessLayer(this));
        this.addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(ModestMining.MOD_ID, "textures/entity/lead_golem/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(LeadGolemEntity entity) {
        return TEXTURE;
    }

    private static class CrackinessLayer extends RenderLayer<LeadGolemEntity, LeadGolemModel> {
        CrackinessLayer(RenderLayerParent<LeadGolemEntity, LeadGolemModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LeadGolemEntity entity,
                           float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            if (!entity.isInvisible()) {
                Crackiness.Level level = entity.getCrackiness();
                if (level != Crackiness.Level.NONE) {
                    renderColoredCutoutModel(this.getParentModel(), CRACKS.get(level), poseStack, buffer, packedLight, entity, -1);
                }
            }
        }
    }
}
