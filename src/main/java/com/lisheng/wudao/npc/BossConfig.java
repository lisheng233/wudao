package com.lisheng.wudao.npc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.realm.RealmAttributeTable;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BossConfig {
    private static volatile Map<String, BossDefinition> bosses = defaults();
    private static volatile List<String> issues = List.of();
    private static volatile int revision;

    public static int revision() {
        return revision;
    }

    public static @Nullable BossDefinition get(String id) {
        return bosses.get(id);
    }

    public static BossDefinition defaultBoss() {
        BossDefinition first = bosses.values().stream().findFirst().orElse(null);
        return first != null ? first : defaults().values().iterator().next();
    }

    public static List<BossDefinition> all() {
        return List.copyOf(bosses.values());
    }

    public static List<String> ids() {
        return List.copyOf(bosses.keySet());
    }

    public static List<String> issues() {
        return issues;
    }

    public static void reset() {
        bosses = defaults();
        issues = List.of();
        revision++;
    }

    public static List<String> load(JsonElement element) {
        List<String> problems = new ArrayList<>();
        if (element == null || !element.isJsonObject()) {
            bosses = defaults();
            issues = List.of("bosses.json 必须是 JSON 对象");
            return issues;
        }
        JsonElement array = element.getAsJsonObject().get("bosses");
        if (array == null || !array.isJsonArray()) {
            bosses = defaults();
            issues = List.of("bosses.json 缺少 bosses 数组");
            return issues;
        }

        Map<String, BossDefinition> loaded = new LinkedHashMap<>();
        for (JsonElement entry : array.getAsJsonArray()) {
            if (!entry.isJsonObject()) {
                problems.add("bosses 含非对象条目");
                continue;
            }
            JsonObject object = entry.getAsJsonObject();
            String id = getString(object, "id", "");
            if (id.isBlank()) {
                problems.add("bosses 含空 id");
                continue;
            }
            int stage = RealmTable.clamp(getInt(object, "realm_stage", 35));
            double legacyMultiplier = getDouble(object, "attribute_multiplier", 2.0D);
            double healthMultiplier = Math.max(0.1D,
                    getDouble(object, "health_multiplier", legacyMultiplier));
            double armorMultiplier = Math.max(0.1D,
                    getDouble(object, "armor_multiplier", legacyMultiplier));
            double armorToughnessMultiplier = Math.max(0.1D,
                    getDouble(object, "armor_toughness_multiplier", legacyMultiplier));
            double attackMultiplier = Math.max(0.1D,
                    getDouble(object, "attack_multiplier", legacyMultiplier));
            double regen = Math.max(0.0D, getDouble(object, "health_regen_per_second", 1.0D));
            double skillMultiplier = Math.max(0.0D,
                    getDouble(object, "skill_damage_multiplier", 0.5D));
            double projectileSpeed = Math.max(0.1D,
                    getDouble(object, "projectile_speed", 2.5D));
            List<BossSkill> skills = parseSkills(object.get("skills"), id, problems);
            if (skills.isEmpty()) {
                skills = defaults().values().iterator().next().skills();
                problems.add(id + " 没有有效武技，已使用默认武技");
            }
            List<ResourceLocation> lootGongfa = parseIds(object.get("loot_gongfa"), id, problems);
            int emeralds = Math.max(0, getInt(object, "loot_emeralds", 24));
            loaded.put(id, new BossDefinition(id, getString(object, "name_key",
                            "wudao.boss." + id), stage,
                    healthMultiplier, armorMultiplier, armorToughnessMultiplier, attackMultiplier,
                    regen, skillMultiplier, projectileSpeed, skills, lootGongfa, emeralds));
        }
        if (loaded.isEmpty()) {
            bosses = defaults();
            problems.add("bosses 为空，已使用内置 Boss");
            issues = List.copyOf(problems);
            return issues;
        }

        bosses = Collections.unmodifiableMap(loaded);
        issues = List.copyOf(problems);
        revision++;
        for (String issue : issues) {
            WudaoMod.LOGGER.warn("Boss 配置：{}", issue);
        }
        return issues;
    }

    private static List<BossSkill> parseSkills(@Nullable JsonElement element, String bossId,
                                               List<String> problems) {
        if (element == null || !element.isJsonArray()) {
            return List.of();
        }
        List<BossSkill> skills = new ArrayList<>();
        for (JsonElement entry : element.getAsJsonArray()) {
            ResourceLocation id;
            int cooldown;
            if (entry.isJsonPrimitive()) {
                id = ResourceLocation.tryParse(entry.getAsString());
                cooldown = 0;
            } else if (entry.isJsonObject()) {
                JsonObject object = entry.getAsJsonObject();
                id = ResourceLocation.tryParse(getString(object, "id", ""));
                cooldown = Math.max(0, getInt(object, "cooldown", 0));
            } else {
                problems.add(bossId + " 的武技条目无效");
                continue;
            }
            if (id == null) {
                problems.add(bossId + " 的武技 ID 无效");
                continue;
            }
            skills.add(new BossSkill(id, cooldown));
        }
        return List.copyOf(skills);
    }

    private static List<ResourceLocation> parseIds(@Nullable JsonElement element, String bossId,
                                                   List<String> problems) {
        if (element == null || !element.isJsonArray()) {
            return List.of();
        }
        List<ResourceLocation> ids = new ArrayList<>();
        for (JsonElement entry : element.getAsJsonArray()) {
            if (!entry.isJsonPrimitive()) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(entry.getAsString());
            if (id == null) {
                problems.add(bossId + " 的掉落功法 ID 无效");
                continue;
            }
            ids.add(id);
        }
        return List.copyOf(ids);
    }

    private static Map<String, BossDefinition> defaults() {
        Map<String, BossDefinition> map = new LinkedHashMap<>();
        map.put("xuanming_laozu", new BossDefinition(
                "xuanming_laozu", "wudao.boss.xuanming_laozu",
                35, 5.0D, 2.0D, 2.0D, 1.5D, 2.0D, 0.8D, 2.5D,
                List.of(
                        new BossSkill(WudaoMod.id("beng_quan"), 60),
                        new BossSkill(WudaoMod.id("zhenyue_zhang"), 110),
                        new BossSkill(WudaoMod.id("wanjian_guizong"), 140),
                        new BossSkill(WudaoMod.id("liuxing_gangyue"), 90),
                        new BossSkill(WudaoMod.id("jintian_sheri"), 180)),
                List.of(WudaoMod.id("taiyi_wuji_jing"), WudaoMod.id("bumie_jinshen"),
                        WudaoMod.id("hundun_yijian"), WudaoMod.id("jintian_sheri")),
                24));
        return Collections.unmodifiableMap(map);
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

    private static String getString(JsonObject object, String key, String fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
    }

    public record BossSkill(ResourceLocation id, int cooldownTicks) {
    }

    public record BossDefinition(String id, String nameKey, int realmStage,
                                 double healthMultiplier, double armorMultiplier,
                                 double armorToughnessMultiplier, double attackMultiplier,
                                 double healthRegenPerSecond, double skillDamageMultiplier,
                                 double projectileSpeed, List<BossSkill> skills,
                                 List<ResourceLocation> lootGongfa, int lootEmeralds) {
        public BossDefinition {
            skills = List.copyOf(skills);
            lootGongfa = List.copyOf(lootGongfa);
            healthMultiplier = Math.max(0.1D, WudaoNumbers.finite(healthMultiplier, 2.0D));
            armorMultiplier = Math.max(0.1D, WudaoNumbers.finite(armorMultiplier, 2.0D));
            armorToughnessMultiplier = Math.max(0.1D,
                    WudaoNumbers.finite(armorToughnessMultiplier, 2.0D));
            attackMultiplier = Math.max(0.1D, WudaoNumbers.finite(attackMultiplier, 2.0D));
            healthRegenPerSecond = Math.max(0.0D, WudaoNumbers.finite(healthRegenPerSecond, 1.0D));
            skillDamageMultiplier = Math.max(0.0D,
                    WudaoNumbers.finite(skillDamageMultiplier, 0.5D));
            projectileSpeed = Math.max(0.1D, WudaoNumbers.finite(projectileSpeed, 2.5D));
        }

        public RealmAttributeTable.NpcMultipliers multipliers() {
            return new RealmAttributeTable.NpcMultipliers(healthMultiplier, armorMultiplier,
                    armorToughnessMultiplier, attackMultiplier);
        }
    }

    private BossConfig() {
    }
}
