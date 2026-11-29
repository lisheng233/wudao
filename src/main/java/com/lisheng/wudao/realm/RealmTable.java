package com.lisheng.wudao.realm;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.util.WudaoNumbers;

import java.util.ArrayList;
import java.util.List;

public final class RealmTable {
    public static final int STAGE_COUNT = 36;
    public static final int MAX_STAGE = STAGE_COUNT - 1;

    private static final String[] COMMON_SUBS = {"chukui", "rumen", "xiaocheng", "dacheng", "yuanman"};
    private static final String[] JIANSHEN_SUBS = {"banbu", "churu", "xiaocheng", "dacheng", "yuanman"};
    private static final double[] FALLBACK_CULTIVATION = {
            100, 180, 300, 450, 650, 900, 1300, 1800, 2500, 3400, 4500, 6000,
            8000, 10500, 13500, 17000, 21000, 26000, 32000, 39000, 47000, 57000,
            69000, 83000, 100000, 120000, 145000, 175000, 210000, 250000, 300000,
            360000, 430000, 520000, 620000
    };
    private static final double[] FALLBACK_CHANCE = {
            0.95, 0.92, 0.90, 0.88, 0.86, 0.85, 0.83, 0.82, 0.80, 0.78, 0.77, 0.75,
            0.74, 0.72, 0.71, 0.70, 0.68, 0.67, 0.65, 0.64, 0.63, 0.61, 0.60, 0.58,
            0.57, 0.56, 0.54, 0.53, 0.51, 0.50, 0.49, 0.47, 0.46, 0.44, 0.43
    };

    public static final RealmIdentity[] IDENTITIES = createIdentities();
    private static volatile RealmDefinition[] stages = fallbackDefinitions();

    public static RealmDefinition get(int stage) {
        return stages[clamp(stage)];
    }

    public static RealmIdentity identity(int stage) {
        return stages[clamp(stage)].identity();
    }

    public static int clamp(int stage) {
        return Math.max(0, Math.min(MAX_STAGE, stage));
    }

    public static List<String> validate() {
        List<String> issues = new ArrayList<>();
        RealmDefinition[] snapshot = stages;
        if (snapshot.length != STAGE_COUNT) {
            issues.add("境界数量应为 " + STAGE_COUNT + "，实际为 " + snapshot.length);
        }
        for (int i = 0; i < STAGE_COUNT; i++) {
            RealmDefinition definition = snapshot[i];
            if (definition == null) {
                issues.add("第 " + i + " 阶缺失");
                continue;
            }
            if (definition.stage() != i) {
                issues.add("第 " + i + " 阶的 identity 阶位为 " + definition.stage());
            }
            if (definition.identity().tier() == null || definition.identity().sub().isBlank()) {
                issues.add("第 " + i + " 阶缺少 tier 或 sub");
            }
            if (i < MAX_STAGE && definition.breakthrough() == null) {
                issues.add("第 " + i + " 阶缺少 breakthrough");
            }
            if (i == MAX_STAGE && definition.breakthrough() != null) {
                issues.add("第 " + MAX_STAGE + " 阶不应再有 breakthrough");
            }
            RealmDefinition.Breakthrough breakthrough = definition.breakthrough();
            if (breakthrough != null) {
                if (breakthrough.cultivation() <= 0.0D) {
                    issues.add("第 " + i + " 阶突破所需修为必须大于 0");
                }
                if (breakthrough.chance() < 0.0D || breakthrough.chance() > 1.0D) {
                    issues.add("第 " + i + " 阶突破概率必须在 0~1 之间");
                }
            }
        }
        return issues;
    }

    public static List<String> load(JsonElement element) {
        List<String> issues = new ArrayList<>();
        if (element == null || !element.isJsonObject()) {
            stages = fallbackDefinitions();
            issues.add("境界配置必须是 JSON 对象，已使用内置兜底境界表");
            return issues;
        }
        JsonArray array = element.getAsJsonObject().getAsJsonArray("stages");
        if (array == null) {
            stages = fallbackDefinitions();
            issues.add("境界配置缺少 stages 数组，已使用内置兜底境界表");
            return issues;
        }

        RealmDefinition[] fallback = fallbackDefinitions();
        RealmDefinition[] loaded = new RealmDefinition[STAGE_COUNT];
        int parsed = 0;

        for (JsonElement entry : array) {
            if (!entry.isJsonObject()) {
                issues.add("境界配置存在非对象条目");
                continue;
            }
            JsonObject object = entry.getAsJsonObject();
            int stage = getInt(object, "stage", -1);
            if (stage < 0 || stage >= STAGE_COUNT) {
                issues.add("境界配置出现非法阶位 " + stage);
                continue;
            }

            RealmIdentity fallbackIdentity = fallback[stage].identity();
            String tierId = getString(object, "tier", fallbackIdentity.tier().id());
            RealmTier tier = RealmTier.byId(tierId);
            if (tier == null) {
                issues.add("第 " + stage + " 阶的 tier 无效：" + tierId + "，已使用内置值");
                tier = fallbackIdentity.tier();
            }
            String sub = getString(object, "sub", fallbackIdentity.sub());
            if (sub.isBlank()) {
                issues.add("第 " + stage + " 阶的 sub 为空，已使用内置值");
                sub = fallbackIdentity.sub();
            }
            String nameKey = getString(object, "name_key",
                    "wudao.realm." + tier.id() + "." + sub);
            RealmIdentity identity = new RealmIdentity(stage, tier, sub, nameKey);

            RealmDefinition.Breakthrough breakthrough = null;
            if (stage < MAX_STAGE) {
                JsonElement breakthroughElement = object.get("breakthrough");
                if (breakthroughElement != null && breakthroughElement.isJsonObject()) {
                    JsonObject breakthroughObject = breakthroughElement.getAsJsonObject();
                    double cultivation = Math.max(0.0D,
                            getDouble(breakthroughObject, "cultivation", 0.0D));
                    double chance = clamp(getDouble(breakthroughObject, "chance", 0.9D), 0.0D, 1.0D);
                    breakthrough = new RealmDefinition.Breakthrough(cultivation, chance);
                } else {
                    breakthrough = fallback[stage].breakthrough();
                }
            }

            loaded[stage] = new RealmDefinition(identity, breakthrough);
            parsed++;
        }

        for (int i = 0; i < STAGE_COUNT; i++) {
            if (loaded[i] == null) {
                issues.add("境界配置缺少第 " + i + " 阶，已使用内置兜底值");
                loaded[i] = fallback[i];
            }
        }

        stages = loaded;
        WudaoMod.LOGGER.info("已加载 {} 阶境界身份与突破配置（config/wudao/realm_attributes.json）", parsed);
        return issues;
    }

    private static RealmIdentity[] createIdentities() {
        List<RealmIdentity> identities = new ArrayList<>(STAGE_COUNT);
        identities.add(new RealmIdentity(0, RealmTier.ORDINARY, "fantizi", "wudao.realm.ordinary.fantizi"));

        addTier(identities, RealmTier.MINGJIN, COMMON_SUBS);
        addTier(identities, RealmTier.ANJIN, COMMON_SUBS);
        addTier(identities, RealmTier.HUAJIN, COMMON_SUBS);
        addTier(identities, RealmTier.BAODAN, COMMON_SUBS);
        addTier(identities, RealmTier.NEIGANG, COMMON_SUBS);
        addTier(identities, RealmTier.WAIGANG, COMMON_SUBS);
        addTier(identities, RealmTier.JIANSHEN, JIANSHEN_SUBS);

        return identities.toArray(RealmIdentity[]::new);
    }

    private static void addTier(List<RealmIdentity> identities, RealmTier tier, String[] subs) {
        for (String sub : subs) {
            int stage = identities.size();
            identities.add(new RealmIdentity(stage, tier, sub, "wudao.realm." + tier.id() + "." + sub));
        }
    }

    private static RealmDefinition[] fallbackDefinitions() {
        RealmDefinition[] definitions = new RealmDefinition[STAGE_COUNT];
        for (int i = 0; i < STAGE_COUNT; i++) {
            RealmDefinition.Breakthrough breakthrough = i == MAX_STAGE ? null
                    : new RealmDefinition.Breakthrough(FALLBACK_CULTIVATION[i], FALLBACK_CHANCE[i]);
            definitions[i] = new RealmDefinition(IDENTITIES[i], breakthrough);
        }
        return definitions;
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

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private RealmTable() {
    }
}