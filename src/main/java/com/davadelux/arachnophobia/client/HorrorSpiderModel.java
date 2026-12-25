package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ArachnophobiaMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Spider;

public class HorrorSpiderModel<T extends Spider> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(ArachnophobiaMod.MOD_ID, "horror_spider"), "main");

    private final ModelPart root;
    private final ModelPart[] legs = new ModelPart[8];

    public HorrorSpiderModel(ModelPart root) {
        this.root = root;
        for (int i = 0; i < 8; i++) {
            this.legs[i] = root.getChild("leg" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        PartDefinition head = part.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 16.0F, -3.0F));
        head.addOrReplaceChild("fang_left", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.0F, 0.0F, -10.5F, 2.0F, 4.0F, 3.0F),
                PartPose.rotation(0.25F, 0.0F, -0.15F));
        head.addOrReplaceChild("fang_right", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(1.0F, 0.0F, -10.5F, 2.0F, 4.0F, 3.0F),
                PartPose.rotation(0.25F, 0.0F, 0.15F));

        part.addOrReplaceChild("neck", CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, 16.5F, 0.0F));

        part.addOrReplaceChild("abdomen", CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-6.5F, -6.0F, -1.0F, 13.0F, 10.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 15.0F, 3.0F, 0.12F, 0.0F, 0.0F));

        float[] zOffsets = {-1.5F, 0.0F, 1.5F, 3.0F};
        for (int i = 0; i < 4; i++) {
            float z = zOffsets[i];
            float yRot = (1.5F - i) * 0.45F;

            PartDefinition leftLeg = part.addOrReplaceChild("leg" + (i * 2), CubeListBuilder.create()
                            .texOffs(18, 0).addBox(0.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F),
                    PartPose.offsetAndRotation(3.0F, 16.0F, z, 0.0F, yRot, -0.55F));
            leftLeg.addOrReplaceChild("lower", CubeListBuilder.create()
                            .texOffs(18, 6).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                    PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.15F));

            PartDefinition rightLeg = part.addOrReplaceChild("leg" + (i * 2 + 1), CubeListBuilder.create()
                            .texOffs(18, 0).addBox(-10.0F, -1.5F, -1.5F, 10.0F, 3.0F, 3.0F),
                    PartPose.offsetAndRotation(-3.0F, 16.0F, z, 0.0F, -yRot, 0.55F));
            rightLeg.addOrReplaceChild("lower", CubeListBuilder.create()
                            .texOffs(18, 6).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F),
                    PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.15F));
        }

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        for (int i = 0; i < 8; i++) {
            float dir = (i % 2 == 0) ? 1.0F : -1.0F;
            float wave = Mth.cos(limbSwing * 0.9F + i * 1.1F) * 0.45F * limbSwingAmount;
            this.legs[i].zRot = dir * (-0.55F + wave * 0.5F);
            this.legs[i].yRot = dir * ((1.5F - (i / 2)) * 0.45F + wave);
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        root.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
