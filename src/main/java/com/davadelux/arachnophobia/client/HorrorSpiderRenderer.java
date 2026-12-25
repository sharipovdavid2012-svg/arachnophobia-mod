package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.HorrorSpiderEntity;
import com.davadelux.arachnophobia.SpiderKind;
import com.davadelux.arachnophobia.TankSpiderEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Spider;

public class HorrorSpiderRenderer<T extends Spider> extends MobRenderer<T, HorrorSpiderModel<T>> {
    private final SpiderKind fixedKind;

    public HorrorSpiderRenderer(EntityRendererProvider.Context ctx, SpiderKind fixedKind) {
        super(ctx, new HorrorSpiderModel<>(ctx.bakeLayer(HorrorSpiderModel.LAYER_LOCATION)), 0.8F);
        this.fixedKind = fixedKind;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        if (entity instanceof HorrorSpiderEntity hs) {
            return ProceduralSpiderTexture.get(hs.getKind());
        }
        return ProceduralSpiderTexture.get(fixedKind);
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        if (entity instanceof TankSpiderEntity tank) {
            float p = tank.getInflationProgress();
            float sXZ = 1.0F + 2.6F * p; // ~5 блоков ширина/длина
            float sY = 1.0F + 3.4F * p;  // ~4 блока высота
            poseStack.scale(sXZ, sY, sXZ);
        } else if (entity instanceof HorrorSpiderEntity hs) {
            float s = hs.getKind().baseScale;
            poseStack.scale(s, s, s);
        }
    }
}
