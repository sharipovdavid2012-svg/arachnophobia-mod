package com.davadelux.arachnophobia;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class SpiderCompassItem extends Item {
    public SpiderCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return;
        }
        QuestManager.ensureCrystalSpawned(player);
        BlockPos target = QuestManager.getCrystalPos(player);
        if (target != null) {
            stack.getOrCreateTag().putInt("TargetX", target.getX());
            stack.getOrCreateTag().putInt("TargetY", target.getY());
            stack.getOrCreateTag().putInt("TargetZ", target.getZ());
            stack.getOrCreateTag().putBoolean("HasTarget", true);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            QuestManager.ensureCrystalSpawned(sp);
            BlockPos target = QuestManager.getCrystalPos(sp);
            if (target != null) {
                int dist = (int) Math.sqrt(player.blockPosition().distSqr(target));
                sp.sendSystemMessage(Component.literal("Кристалл: " + target.getX() + ", " + target.getY() + ", " + target.getZ() + " (" + dist + " м)")
                        .withStyle(ChatFormatting.RED));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.hasTag() && stack.getTag().getBoolean("HasTarget")) {
            int x = stack.getTag().getInt("TargetX");
            int y = stack.getTag().getInt("TargetY");
            int z = stack.getTag().getInt("TargetZ");
            tooltip.add(Component.literal("Красная стрелка -> " + x + ", " + y + ", " + z).withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.literal("Указывает на кристалл").withStyle(ChatFormatting.GRAY));
        }
    }
}
