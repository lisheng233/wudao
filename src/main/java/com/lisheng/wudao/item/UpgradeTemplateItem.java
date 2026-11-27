package com.lisheng.wudao.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class UpgradeTemplateItem extends Item {
    private final String targetKey;

    public UpgradeTemplateItem(String targetKey, Properties properties) {
        super(properties);
        this.targetKey = targetKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("wudao.template.upgrade_target",
                Component.translatable(targetKey)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("wudao.template.upgrade_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}