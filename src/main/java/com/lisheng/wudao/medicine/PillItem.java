package com.lisheng.wudao.medicine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class PillItem extends Item {
    private final PillType type;

    public PillItem(PillType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public PillType getType() {
        return type;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }

        int quality = PillStacks.quality(stack);
        PillEffects.apply(serverPlayer, type, quality);
        if (!serverPlayer.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        PillQuality quality = PillQuality.byIndex(PillStacks.quality(stack));
        tooltip.add(Component.translatable("wudao.pill.quality", quality.displayName())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(type.descriptionKey()).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("wudao.pill.use").withStyle(ChatFormatting.AQUA));
    }
}