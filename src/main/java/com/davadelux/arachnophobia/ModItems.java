package com.davadelux.arachnophobia;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ArachnophobiaMod.MOD_ID);

    public static final RegistryObject<Item> SPIDER_ESSENCE =
            ITEMS.register("spider_essence", () -> new SpiderEssenceItem(new Item.Properties()));

    public static final RegistryObject<Item> SPIDER_COMPASS =
            ITEMS.register("spider_compass", () -> new SpiderCompassItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CRYSTAL_PEDESTAL_ITEM =
            ITEMS.register("crystal_pedestal", () -> new BlockItem(ModBlocks.CRYSTAL_PEDESTAL.get(), new Item.Properties()));
}
