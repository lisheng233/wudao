package com.lisheng.wudao.realm;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class RealmTable {
    public static final int STAGE_COUNT = 36;
    public static final int MAX_STAGE = STAGE_COUNT - 1;

    private static final String[] COMMON_SUBS = {"chukui", "rumen", "xiaocheng", "dacheng", "yuanman"};
    private static final String[] JIANSHEN_SUBS = {"banbu", "churu", "xiaocheng", "dacheng", "yuanman"};

    public static final RealmIdentity[] IDENTITIES = createIdentities();
    private static volatile RealmDefinition[] stages = fallbackDefinitions();

    public static final SimpleJsonResourceReloadListener LISTENER = new Listener();

    public static RealmDefinition get(int stage) {
        return stages[clamp(stage)];
    }

    public static RealmIdentity identity(int stage) {
        return IDENTITIES[clamp(stage)];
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
            if (definition.neiliMax() <= 0.0D) {
                issues.add("第 " + i + " 阶劲气上限必须大于 0");
            }
            if (definition.neiliRegen() < 0.0D) {
                issues.add("第 " + i + " 阶劲气恢复速度不能为负");
            }
            if (definition.comprehension() < 0.0D || definition.trainingGain() < 0.0D) {
                issues.add("第 " + i + " 阶悟性/练功效率不能为负");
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
                if (breakthrough.neiliCost() < 0.0D) {
                    issues.add("第 " + i + " 阶突破劲气消耗不能为负");
                }
            }
        }
        return issues;
    }

    static void load(Map<ResourceLocation, JsonElement> resources) {
        JsonElement element = resources.get(WudaoMod.id("realms"));
        if (element == null || !element.isJsonObject()) {
            WudaoMod.LOGGER.error("缺少 data/wudao/wudao/realms.json，使用内置兜底境界表");
            stages = fallbackDefinitions();
            return;
        }

        JsonArray array = element.getAsJsonObject().getAsJsonArray("stages");
        if (array == null) {
            WudaoMod.LOGGER.error("realms.json 缺少 stages 数组，使用内置兜底境界表");
            stages = fallbackDefinitions();
            return;
        }

        RealmDefinition[] fallback = fallbackDefinitions();
        RealmDefinition[] loaded = new RealmDefinition[STAGE_COUNT];
        int parsed = 0;

        for (JsonElement entry : array) {
            if (!entry.isJsonObject()) {
                continue;
            }
            JsonObject object = entry.getAsJsonObject();
            int stage = getInt(object, "stage", -1);
            if (stage < 0 || stage >= STAGE_COUNT) {
                WudaoMod.LOGGER.warn("realms.json 中出现非法阶位 {}", stage);
                continue;
            }

            RealmIdentity identity = IDENTITIES[stage];
            String tier = getString(object, "tier", identity.tier().id());
            String sub = getString(object, "sub", identity.sub());
            if (!tier.equals(identity.tier().id()) || !sub.equals(identity.sub())) {
                WudaoMod.LOGGER.warn("第 {} 阶的 tier/sub 与内置身份不一致，以内置身份为准", stage);
            }

            double neiliMax = Math.max(1.0D, getDouble(object, "neili_max", fallback[stage].neiliMax()));
            double neiliRegen = Math.max(0.0D, getDouble(object, "neili_regen", fallback[stage].neiliRegen()));
            double comprehension = Math.max(0.0D, getDouble(object, "comprehension", 1.0D));
            double trainingGain = Math.max(0.0D, getDouble(object, "training_gain", 1.0D));

            RealmDefinition.Breakthrough breakthrough = null;
            JsonElement breakthroughElement = object.get("breakthrough");
            if (breakthroughElement != null && breakthroughElement.isJsonObject()) {
                JsonObject breakthroughObject = breakthroughElement.getAsJsonObject();
                double cultivation = Math.max(0.0D, getDouble(breakthroughObject, "cultivation", 0.0D));
                double chance = clamp(getDouble(breakthroughObject, "chance", 0.9D), 0.0D, 1.0D);
                double neiliCost = Math.max(0.0D, getDouble(breakthroughObject, "neili_cost", 0.0D));
                breakthrough = new RealmDefinition.Breakthrough(cultivation, chance, neiliCost);
            }

            loaded[stage] = new RealmDefinition(identity, neiliMax, neiliRegen, comprehension, trainingGain,
                    stage == MAX_STAGE ? null : breakthrough);
            parsed++;
        }

        for (int i = 0; i < STAGE_COUNT; i++) {
            if (loaded[i] == null) {
                WudaoMod.LOGGER.error("realms.json 缺少第 {} 阶，使用兜底数值", i);
                loaded[i] = fallback[i];
            }
        }

        stages = loaded;
        WudaoMod.LOGGER.info("已加载 {} 阶境界数据", parsed);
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
                    : new RealmDefinition.Breakthrough(100.0D + i * 100.0D, 0.9D, 50.0D + i * 50.0D);
            definitions[i] = new RealmDefinition(IDENTITIES[i], 100.0D + i * 50.0D, 1.0D + i * 0.5D,
                    1.0D + i * 0.01D, 1.0D + i * 0.005D, breakthrough);
        }
        return definitions;
    }

    private static int getInt(JsonObject object, String key, int fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsInt() : fallback;
    }

    private static double getDouble(JsonObject object, String key, double fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsDouble() : fallback;
    }

    private static String getString(JsonObject object, String key, String fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final class Listener extends SimpleJsonResourceReloadListener {
        private Listener() {
            super(new Gson(), "wudao");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager,
                             ProfilerFiller profiler) {
            load(object);
        }
    }

    private RealmTable() {
    }
}