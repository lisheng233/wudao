package com.lisheng.wudao.realm;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.ModAttributes;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RealmAttributeTable {
    public static final List<String> KEYS = List.of(
            "max_health", "attack_damage", "attack_speed", "armor", "armor_toughness",
            "knockback_resistance", "oxygen_bonus", "step_height", "movement_speed",
            "jump_strength",
            "water_movement_efficiency", "neili_max", "neili_power", "neili_regen",
            "comprehension", "training_gain");

    private static final Map<String, Holder<Attribute>> ATTRIBUTES;

    static {
        Map<String, Holder<Attribute>> attributes = new LinkedHashMap<>();
        attributes.put("max_health", Attributes.MAX_HEALTH);
        attributes.put("attack_damage", Attributes.ATTACK_DAMAGE);
        attributes.put("attack_speed", Attributes.ATTACK_SPEED);
        attributes.put("armor", Attributes.ARMOR);
        attributes.put("armor_toughness", Attributes.ARMOR_TOUGHNESS);
        attributes.put("knockback_resistance", Attributes.KNOCKBACK_RESISTANCE);
        attributes.put("oxygen_bonus", Attributes.OXYGEN_BONUS);
        attributes.put("step_height", Attributes.STEP_HEIGHT);
        attributes.put("movement_speed", Attributes.MOVEMENT_SPEED);
        attributes.put("jump_strength", Attributes.JUMP_STRENGTH);
        attributes.put("water_movement_efficiency", Attributes.WATER_MOVEMENT_EFFICIENCY);
        attributes.put("neili_max", ModAttributes.NEILI_MAX);
        attributes.put("neili_power", ModAttributes.NEILI_POWER);
        attributes.put("neili_regen", ModAttributes.NEILI_REGEN);
        attributes.put("comprehension", ModAttributes.COMPREHENSION);
        attributes.put("training_gain", ModAttributes.TRAINING_GAIN);
        ATTRIBUTES = Map.copyOf(attributes);
    }

    private static volatile double[][] cumulative = fallback();

    public static double value(String key, int stage) {
        int index = KEYS.indexOf(key);
        if (index < 0) {
            return 0.0D;
        }
        double[][] snapshot = cumulative;
        return snapshot[index][RealmTable.clamp(stage)];
    }

    public static void applyToPlayer(ServerPlayer player, int stage) {
        double[][] snapshot = cumulative;
        int clamped = RealmTable.clamp(stage);
        for (int i = 0; i < KEYS.size(); i++) {
            String key = KEYS.get(i);
            AttributeInstance instance = player.getAttribute(ATTRIBUTES.get(key));
            if (instance == null) {
                continue;
            }
            instance.setBaseValue(snapshot[i][0]);
            ResourceLocation modifierId = WudaoMod.id("realm_" + key);
            double bonus = snapshot[i][clamped] - snapshot[i][0];
            if (Math.abs(bonus) <= 1.0E-6D) {
                instance.removeModifier(modifierId);
            } else {
                instance.addOrUpdateTransientModifier(new AttributeModifier(
                        modifierId, bonus, AttributeModifier.Operation.ADD_VALUE));
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void applyToNpc(LivingEntity entity, int stage, NpcMultipliers multipliers) {
        double[][] snapshot = cumulative;
        int clamped = RealmTable.clamp(stage);
        for (int i = 0; i < KEYS.size(); i++) {
            String key = KEYS.get(i);
            AttributeInstance instance = entity.getAttribute(ATTRIBUTES.get(key));
            if (instance == null) {
                continue;
            }
            double value = snapshot[i][clamped] * switch (key) {
                case "max_health" -> multipliers.health();
                case "armor" -> multipliers.armor();
                case "armor_toughness" -> multipliers.armorToughness();
                case "attack_damage" -> multipliers.attack();
                default -> 1.0D;
            };
            instance.setBaseValue(value);
        }
        entity.setHealth(entity.getMaxHealth());
    }

    public record NpcMultipliers(double health, double armor, double armorToughness,
                                 double attack) {
        public NpcMultipliers {
            health = Math.max(0.0D, health);
            armor = Math.max(0.0D, armor);
            armorToughness = Math.max(0.0D, armorToughness);
            attack = Math.max(0.0D, attack);
        }
    }

    public static List<String> validate() {
        List<String> issues = new ArrayList<>();
        double[][] snapshot = cumulative;
        if (snapshot.length != KEYS.size()) {
            issues.add("境界属性表列数不正确");
            return issues;
        }
        for (double[] values : snapshot) {
            if (values.length != RealmTable.STAGE_COUNT) {
                issues.add("境界属性表阶数不正确");
                return issues;
            }
            for (double value : values) {
                if (!Double.isFinite(value) || value < 0.0D) {
                    issues.add("境界属性表存在非法数值");
                    return issues;
                }
            }
        }
        return issues;
    }

    public static List<String> load(JsonElement element) {
        List<String> issues = new ArrayList<>();
        if (element == null || !element.isJsonObject()) {
            issues.add("境界属性表不是有效 JSON 对象");
            return issues;
        }
        JsonArray stages = element.getAsJsonObject().getAsJsonArray("stages");
        if (stages == null) {
            issues.add("境界属性表缺少 stages 数组");
            return issues;
        }
        double[][] increments = new double[KEYS.size()][RealmTable.STAGE_COUNT];
        boolean[] seen = new boolean[RealmTable.STAGE_COUNT];
        for (JsonElement entry : stages) {
            if (!entry.isJsonObject()) {
                issues.add("境界属性表存在非对象条目");
                continue;
            }
            JsonObject object = entry.getAsJsonObject();
            int stage = getInt(object, "stage", -1);
            if (stage < 0 || stage >= RealmTable.STAGE_COUNT) {
                issues.add("境界属性表出现非法阶位 " + stage);
                continue;
            }
            JsonObject attributes = object.getAsJsonObject("attributes");
            if (attributes == null) {
                issues.add("境界属性表第 " + stage + " 阶缺少 attributes");
                continue;
            }
            for (int i = 0; i < KEYS.size(); i++) {
                String key = KEYS.get(i);
                double fallback = "jump_strength".equals(key) && stage == 0 ? 0.42D : 0.0D;
                increments[i][stage] = Math.max(0.0D,
                        getDouble(attributes, key, fallback));
            }
            seen[stage] = true;
        }
        for (int stage = 0; stage < RealmTable.STAGE_COUNT; stage++) {
            if (!seen[stage]) {
                issues.add("境界属性表缺少第 " + stage + " 阶");
            }
        }
        if (!issues.isEmpty()) {
            return issues;
        }

        double[][] loaded = new double[KEYS.size()][RealmTable.STAGE_COUNT];
        for (int i = 0; i < KEYS.size(); i++) {
            double total = 0.0D;
            for (int stage = 0; stage < RealmTable.STAGE_COUNT; stage++) {
                total += increments[i][stage];
                loaded[i][stage] = total;
            }
        }
        cumulative = loaded;
        WudaoMod.LOGGER.info("已加载 {} 阶境界属性表（config/wudao/realm_attributes.json）",
                RealmTable.STAGE_COUNT);
        return issues;
    }

    private static double[][] fallback() {
        double[][] increments = new double[KEYS.size()][RealmTable.STAGE_COUNT];
        for (int stage = 0; stage < RealmTable.STAGE_COUNT; stage++) {
            increments[index("max_health")][stage] = stage == 0 ? 20.0D : 2.0D;
            increments[index("attack_damage")][stage] = stage == 0 ? 1.0D : 0.5D;
            increments[index("attack_speed")][stage] = stage == 0 ? 4.0D : 0.02D;
            increments[index("armor")][stage] = stage == 0 ? 0.0D : 0.4D;
            increments[index("armor_toughness")][stage] = stage == 0 ? 0.0D : 0.2D;
            increments[index("knockback_resistance")][stage] = stage == 0 ? 0.0D : 0.005D;
            increments[index("oxygen_bonus")][stage] = stage == 0 ? 0.0D : 2.0D;
            increments[index("step_height")][stage] = stage == 0 ? 0.6D : 0.01D;
            increments[index("movement_speed")][stage] = stage == 0 ? 0.1D : 0.002D;
            increments[index("jump_strength")][stage] = stage == 0 ? 0.42D : jumpIncrement(stage);
            increments[index("water_movement_efficiency")][stage] = stage == 0 ? 0.0D : 0.01D;
            increments[index("neili_max")][stage] = stage == 0 ? 100.0D : 50.0D + stage * 10.0D;
            increments[index("neili_power")][stage] = stage == 0 ? 1.0D : 0.02D;
            increments[index("neili_regen")][stage] = stage == 0 ? 1.0D : 0.2D + stage * 0.05D;
            increments[index("comprehension")][stage] = stage == 0 ? 1.0D : 0.02D;
            increments[index("training_gain")][stage] = stage == 0 ? 1.0D : 0.01D;
        }
        double[][] loaded = new double[KEYS.size()][RealmTable.STAGE_COUNT];
        for (int i = 0; i < KEYS.size(); i++) {
            double total = 0.0D;
            for (int stage = 0; stage < RealmTable.STAGE_COUNT; stage++) {
                total += Math.max(0.0D, increments[i][stage]);
                loaded[i][stage] = total;
            }
        }
        return loaded;
    }

    private static double jumpIncrement(int stage) {
        if (stage <= 5) {
            return 0.002D;
        }
        if (stage <= 10) {
            return 0.003D;
        }
        if (stage <= 15) {
            return 0.004D;
        }
        if (stage <= 20) {
            return 0.006D;
        }
        if (stage <= 25) {
            return 0.008D;
        }
        if (stage <= 30) {
            return 0.012D;
        }
        return 0.018D;
    }

    private static int index(String key) {
        return KEYS.indexOf(key);
    }

    private static int getInt(JsonObject object, String key, int fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsInt() : fallback;
    }

    private static double getDouble(JsonObject object, String key, double fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive()
                ? WudaoNumbers.finite(element.getAsDouble(), fallback) : fallback;
    }

    private RealmAttributeTable() {
    }
}
