package com.lisheng.wudao.auxiliary;

import com.lisheng.wudao.config.WudaoConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import com.lisheng.wudao.weapon.MartialArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class WeightGearItem extends MartialArmorItem {
    public enum Kind {
        VEST,
        LEGGINGS
    }

    private final Kind kind;

    public WeightGearItem(Holder<ArmorMaterial> material, ArmorItem.Type type, Kind kind, Item.Properties properties) {
        super(material, type, "weighted", type.getDurability(10), properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        double gain = kind == Kind.VEST
                ? WudaoConfig.WEIGHTED_VEST_TRAINING_GAIN.get()
                : WudaoConfig.WEIGHTED_LEGGINGS_TRAINING_GAIN.get();
        double penalty = kind == Kind.VEST
                ? WudaoConfig.WEIGHTED_VEST_SPEED_PENALTY.get()
                : WudaoConfig.WEIGHTED_LEGGINGS_SPEED_PENALTY.get();
        tooltip.add(Component.translatable("wudao.tooltip.weight",
                Math.round(gain * 100.0D), Math.round(penalty * 100.0D)).withStyle(ChatFormatting.GRAY));
    }
}