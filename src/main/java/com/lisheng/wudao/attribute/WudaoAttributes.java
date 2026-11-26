package com.lisheng.wudao.attribute;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

public final class WudaoAttributes {
    public static double value(LivingEntity entity, Holder<Attribute> attribute) {
        AttributeInstance instance = entity.getAttribute(attribute);
        return instance == null ? 0.0D : instance.getValue();
    }

    public static void setBase(LivingEntity entity, Holder<Attribute> attribute, double value) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    public static double getNeiliMax(LivingEntity entity) {
        return value(entity, ModAttributes.NEILI_MAX);
    }

    public static double getNeiliRegen(LivingEntity entity) {
        return value(entity, ModAttributes.NEILI_REGEN);
    }

    public static double getNeiliPower(LivingEntity entity) {
        return value(entity, ModAttributes.NEILI_POWER);
    }

    public static double getComprehension(LivingEntity entity) {
        return value(entity, ModAttributes.COMPREHENSION);
    }

    public static double getTrainingGain(LivingEntity entity) {
        return value(entity, ModAttributes.TRAINING_GAIN);
    }

    private WudaoAttributes() {
    }
}