package com.davadelux.arachnophobia.client;

import com.davadelux.arachnophobia.ArachnophobiaMod;
import com.davadelux.arachnophobia.ModEntities;
import com.davadelux.arachnophobia.SpiderKind;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArachnophobiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HorrorSpiderModel.LAYER_LOCATION, HorrorSpiderModel::createBodyLayer);
        event.registerLayerDefinition(CaveAnacondaModel.LAYER_LOCATION, CaveAnacondaModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HOUSE_SPIDER.get(), ctx -> new HorrorSpiderRenderer<>(ctx, SpiderKind.HOUSE));
        event.registerEntityRenderer(ModEntities.WOLF_SPIDER.get(), ctx -> new HorrorSpiderRenderer<>(ctx, SpiderKind.WOLF));
        event.registerEntityRenderer(ModEntities.BLACK_WIDOW.get(), ctx -> new HorrorSpiderRenderer<>(ctx, SpiderKind.WIDOW));
        event.registerEntityRenderer(ModEntities.TARANTULA.get(), ctx -> new HorrorSpiderRenderer<>(ctx, SpiderKind.TARANTULA));
        event.registerEntityRenderer(ModEntities.WEAVER_SPIDER.get(), ctx -> new HorrorSpiderRenderer<>(ctx, SpiderKind.WEAVER));
        event.registerEntityRenderer(ModEntities.JUMPER_SPIDER.get(), ctx -> new HorrorSpiderRenderer<>(ctx, SpiderKind.JUMPER));
        event.registerEntityRenderer(ModEntities.TANK_SPIDER.get(), ctx -> new HorrorSpiderRenderer<>(ctx, SpiderKind.TANK));
        event.registerEntityRenderer(ModEntities.CAVE_ANACONDA.get(), CaveAnacondaRenderer::new);
    }
}
