package com.davadelux.arachnophobia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CrystalPedestalBlock extends Block {
    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");
    private static final VoxelShape SHAPE = Shapes.box(-1.0, 0.0, -1.0, 2.0, 3.0, 2.0);

    public CrystalPedestalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVATED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVATED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                   InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (state.getValue(ACTIVATED)) {
            player.sendSystemMessage(Component.literal("На этом пока всё, спасибо за игру")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            return InteractionResult.SUCCESS;
        }

        boolean has2Essence = countItem(player, ModItems.SPIDER_ESSENCE.get()) >= 2;
        boolean hasGoldNugget = countItem(player, Items.GOLD_NUGGET) >= 1;
        boolean hasEye = countItem(player, Items.SPIDER_EYE) >= 1;

        if (!has2Essence || !hasGoldNugget || !hasEye) {
            player.sendSystemMessage(Component.literal("Нужно для активации: 2 паучьи эссенции, 1 золотой самородок, 1 паучий глаз")
                    .withStyle(ChatFormatting.RED));
            return InteractionResult.CONSUME;
        }

        removeItem(player, ModItems.SPIDER_ESSENCE.get(), 2);
        removeItem(player, Items.GOLD_NUGGET, 1);
        removeItem(player, Items.SPIDER_EYE, 1);

        level.setBlock(pos, state.setValue(ACTIVATED, true), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.5F, 1.0F);

        giveRewards(player);
        if (player instanceof ServerPlayer sp) {
            QuestManager.completeQuest(sp);
        }
        player.sendSystemMessage(Component.literal("На этом пока всё, спасибо за игру")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        return InteractionResult.SUCCESS;
    }

    private int countItem(Player player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private void removeItem(Player player, net.minecraft.world.item.Item item, int amount) {
        int left = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item) && left > 0) {
                int take = Math.min(stack.getCount(), left);
                stack.shrink(take);
                left -= take;
            }
        }
    }

    private void giveRewards(Player player) {
        ItemStack[] rewards = {
                new ItemStack(Items.DIAMOND_HELMET),
                new ItemStack(Items.DIAMOND_CHESTPLATE),
                new ItemStack(Items.DIAMOND_LEGGINGS),
                new ItemStack(Items.DIAMOND_BOOTS),
                new ItemStack(Items.DIAMOND_SWORD),
                new ItemStack(Items.DIAMOND_AXE),
                new ItemStack(Items.DIAMOND_PICKAXE),
                new ItemStack(Items.TOTEM_OF_UNDYING),
                new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 5)
        };
        for (ItemStack stack : rewards) {
            if (!player.getInventory().add(stack)) {
                ItemEntity drop = new ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), stack);
                player.level().addFreshEntity(drop);
            }
        }
    }
}
