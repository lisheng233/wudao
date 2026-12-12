package com.lisheng.wudao.gongfa;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GongfaSchoolConfig {
    private static volatile Map<String, School> schools = defaults();
    private static volatile List<String> issues = List.of();

    public static Map<String, Double> bonus(String school, int count) {
        School definition = schools.get(school);
        if (definition == null || count < 2) {
            return Map.of();
        }
        return count >= 3 ? definition.three() : definition.two();
    }

    public static boolean contains(String school) {
        return schools.containsKey(school);
    }

    public static boolean isValidId(String id) {
        if (id == null || id.isEmpty() || id.length() > 64) {
            return false;
        }
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (c != '_' && c != '-' && c != '.'
                    && !(c >= 'a' && c <= 'z')
                    && !(c >= '0' && c <= '9')) {
                return false;
            }
        }
        return true;
    }

    public static List<String> ids() {
        return List.copyOf(schools.keySet());
    }

    public static List<String> issues() {
        return issues;
    }

    public static void reset() {
        schools = defaults();
        issues = List.of();
    }

    public static List<String> load(JsonElement element) {
        List<String> problems = new ArrayList<>();
        if (element == null || !element.isJsonObject()) {
            schools = defaults();
            issues = List.of("schools.json 必须是 JSON 对象");
            return issues;
        }

        JsonElement array = element.getAsJsonObject().get("schools");
        if (array == null || !array.isJsonArray()) {
            schools = defaults();
            issues = List.of("schools.json 缺少 schools 数组");
            return issues;
        }

        Map<String, School> loaded = new LinkedHashMap<>();
        for (JsonElement entry : array.getAsJsonArray()) {
            if (!entry.isJsonObject()) {
                problems.add("schools 含非对象条目");
                continue;
            }
            JsonObject object = entry.getAsJsonObject();
            String id = getString(object, "id", "");
            if (id.isBlank()) {
                problems.add("schools 含空 id");
                continue;
            }
            if (!isValidId(id)) {
                problems.add("schools 含非法 id：" + id);
                continue;
            }
            String nameKey = getString(object, "name_key", "wudao.school." + id);
            Map<String, Double> two = parseBonuses(object.get("two"), id + ".two", problems);
            Map<String, Double> three = parseBonuses(object.get("three"), id + ".three", problems);
            loaded.put(id, new School(id, nameKey, two, three));
        }
        if (loaded.isEmpty()) {
            problems.add("schools 为空，已使用内置流派");
            schools = defaults();
            issues = List.copyOf(problems);
            return issues;
        }

        schools = Collections.unmodifiableMap(loaded);
        issues = List.copyOf(problems);
        for (String issue : issues) {
            WudaoMod.LOGGER.warn("流派配置：{}", issue);
        }
        return issues;
    }

    private static Map<String, Double> parseBonuses(JsonElement element, String label,
                                                    List<String> problems) {
        if (element == null || !element.isJsonObject()) {
            return Map.of();
        }
        Map<String, Double> bonuses = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> bonus : element.getAsJsonObject().entrySet()) {
            if (GongfaBonuses.attribute(bonus.getKey()) == null) {
                problems.add(label + " 引用了未知属性 " + bonus.getKey());
                continue;
            }
            if (!bonus.getValue().isJsonPrimitive()) {
                problems.add(label + " 的属性 " + bonus.getKey() + " 不是数字");
                continue;
            }
            double value = bonus.getValue().getAsDouble();
            if (Double.isFinite(value) && value != 0.0D) {
                bonuses.put(bonus.getKey(), value);
            }
        }
        return Map.copyOf(bonuses);
    }

    private static Map<String, School> defaults() {
        Map<String, School> map = new LinkedHashMap<>();
        map.put("body", new School("body", "wudao.school.body",
                Map.of("max_health", 8.0D, "armor", 2.0D),
                Map.of("max_health", 18.0D, "armor", 5.0D,
                        "armor_toughness", 2.0D, "attack_damage", 2.0D)));
        map.put("qi", new School("qi", "wudao.school.qi",
                Map.of("neili_max", 120.0D, "neili_regen", 1.0D),
                Map.of("neili_max", 300.0D, "neili_regen", 2.5D,
                        "neili_power", 0.08D, "comprehension", 0.03D)));
        map.put("sword", new School("sword", "wudao.school.sword",
                Map.of("attack_damage", 2.0D),
                Map.of("attack_damage", 5.0D, "attack_speed", 0.10D,
                        "knockback_resistance", 0.05D)));
        map.put("bow", new School("bow", "wudao.school.bow",
                Map.of("attack_damage", 1.0D, "comprehension", 0.02D),
                Map.of("attack_damage", 3.0D, "comprehension", 0.05D,
                        "attack_speed", 0.08D)));
        map.put("fist", new School("fist", "wudao.school.fist",
                Map.of("max_health", 5.0D, "attack_damage", 1.0D),
                Map.of("max_health", 12.0D, "attack_damage", 3.0D,
                        "attack_speed", 0.12D)));
        return Collections.unmodifiableMap(map);
    }

    private static String getString(JsonObject object, String key, String fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
    }

    public record School(String id, String nameKey,
                         Map<String, Double> two, Map<String, Double> three) {
    }

    private GongfaSchoolConfig() {
    }
}
