package com.lisheng.wudao.effect;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.ModAttributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class HerbalBathEffect extends MobEffect {
    public HerbalBathEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x4E9F72);
        addAttributeModifier(ModAttributes.TRAINING_GAIN, WudaoMod.id("effect.herbal_bath"),
                AttributeModifier.Operation.ADD_VALUE, amplifier -> 0.15D + amplifier * 0.10D);
    }
}