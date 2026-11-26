package com.lisheng.wudao.effect;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.ModAttributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class HerbalBathBacklashEffect extends MobEffect {
    public HerbalBathBacklashEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A1F1F);
        addAttributeModifier(ModAttributes.TRAINING_GAIN, WudaoMod.id("effect.bath_backlash.training"),
                AttributeModifier.Operation.ADD_VALUE, amplifier -> -(0.25D + amplifier * 0.15D));
        addAttributeModifier(Attributes.ATTACK_DAMAGE, WudaoMod.id("effect.bath_backlash.attack"),
                AttributeModifier.Operation.ADD_VALUE, amplifier -> -(1.0D + amplifier * 0.5D));
    }
}