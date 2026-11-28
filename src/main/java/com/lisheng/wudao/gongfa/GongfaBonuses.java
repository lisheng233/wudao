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
    private static final Map<String, Holder<Attribute>> ATTRIBUTES = Map.ofEntries(
            Map.entry("neili_max", ModAttributes.NEILI_MAX),
            Map.entry("neili_regen", ModAttributes.NEILI_REGEN),
            Map.entry("neili_power", ModAttributes.NEILI_POWER),
            Map.entry("comprehension", ModAttributes.COMPREHENSION),
            Map.entry("training_gain", ModAttributes.TRAINING_GAIN),
            Map.entry("max_health", Attributes.MAX_HEALTH),
            Map.entry("armor", Attributes.ARMOR),
            Map.entry("armor_toughness", Attributes.ARMOR_TOUGHNESS),
            Map.entry("attack_damage", Attributes.ATTACK_DAMAGE),
            Map.entry("attack_speed", Attributes.ATTACK_SPEED),
            Map.entry("jump_strength", Attributes.JUMP_STRENGTH),
            Map.entry("knockback_resistance", Attributes.KNOCKBACK_RESISTANCE)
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
