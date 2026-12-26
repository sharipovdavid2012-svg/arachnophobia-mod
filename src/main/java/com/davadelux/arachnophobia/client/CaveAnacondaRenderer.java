package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.CaveAnacondaEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class CaveAnacondaRenderer extends MobRenderer<CaveAnacondaEntity, CaveAnacondaModel> {
    public CaveAnacondaRenderer(EntityRendererProvider.Context context) {
        super(context, new CaveAnacondaModel(context.bakeLayer(CaveAnacondaModel.LAYER_LOCATION)), 1.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(CaveAnacondaEntity entity) {
        return AnacondaTextureProvider.getOrCreate();
    }

    @Override
    public void render(CaveAnacondaEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);

        List<Vec3> segments = entity.getClientSegments();
        if (segments.isEmpty()) {
            return;
        }

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
        double ex = entity.getX();
        double ey = entity.getY();
        double ez = entity.getZ();

        for (int i = 0; i < segments.size(); i++) {
            Vec3 seg = segments.get(i);
            double dy = seg.y - ey;
            if (Math.abs(dy) > 12.0) {
                continue;
            }
            float scale = Math.max(0.45F, 1.0F - (i * 0.035F));

            poseStack.pushPose();
            poseStack.translate(seg.x - ex, dy, seg.z - ez);
            poseStack.scale(scale, scale, scale);
            this.model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }
    }
}
