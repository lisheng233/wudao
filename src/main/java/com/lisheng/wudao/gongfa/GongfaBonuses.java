package com.lisheng.wudao.gongfa;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.ModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;

public final class GongfaBonuses {
    private static final Map<String, Holder<Attribute>> ATTRIBUTES = Map.of(
            "neili_max", ModAttributes.NEILI_MAX,
            "neili_regen", ModAttributes.NEILI_REGEN,
            "neili_power", ModAttributes.NEILI_POWER,
            "comprehension", ModAttributes.COMPREHENSION,
            "training_gain", ModAttributes.TRAINING_GAIN,
            "max_health", Attributes.MAX_HEALTH,
            "armor", Attributes.ARMOR,
            "armor_toughness", Attributes.ARMOR_TOUGHNESS,
            "attack_damage", Attributes.ATTACK_DAMAGE
    );

    public static @Nullable Holder<Attribute> attribute(String key) {
        return ATTRIBUTES.get(key);
    }

    public static Set<String> keys() {
        return ATTRIBUTES.keySet();
    }

    public static ResourceLocation modifierId(String slot, String key) {
        return WudaoMod.id("gongfa_" + slot + "_" + key);
    }

    private GongfaBonuses() {
    }
}