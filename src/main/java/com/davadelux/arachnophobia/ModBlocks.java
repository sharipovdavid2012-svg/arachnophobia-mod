package com.davadelux.arachnophobia;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ArachnophobiaMod.MOD_ID);

    public static final RegistryObject<Block> CRYSTAL_PEDESTAL = BLOCKS.register("crystal_pedestal",
            () -> new CrystalPedestalBlock(BlockBehaviour.Properties.copy(Blocks.OBSIDIAN)
                    .strength(25.0F, 1200.0F)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(CrystalPedestalBlock.ACTIVATED) ? 15 : 7)));
}
