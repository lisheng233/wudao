package com.lisheng.wudao.medicine;

import com.lisheng.wudao.config.WudaoConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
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
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return Math.max(1, WudaoConfig.PILL_EAT_TICKS.get());
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer player) {
            PillEffects.apply(player, type, PillStacks.quality(stack));
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        PillQuality quality = PillQuality.byIndex(PillStacks.quality(stack));
        tooltip.add(Component.translatable("wudao.pill.quality", quality.displayName())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(type.descriptionKey()).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("wudao.pill.eat_time",
                        WudaoConfig.PILL_EAT_TICKS.get() / 20.0D)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("wudao.pill.resistance_hint").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("wudao.pill.use").withStyle(ChatFormatting.AQUA));
    }
}