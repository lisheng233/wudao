package com.lisheng.wudao.gongfa;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.config.WudaoConfigFiles;
import com.lisheng.wudao.martial.MartialData;
import com.lisheng.wudao.martial.MartialEffect;
import com.lisheng.wudao.martial.MartialWeaponType;
import com.lisheng.wudao.realm.RealmTable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

public final class GongfaTable {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private static volatile Map<ResourceLocation, JsonElement> dataPackResources = Map.of();
    private static volatile Map<ResourceLocation, GongfaDefinition> definitions = Map.of();
    private static volatile List<String> configIssues = List.of();

    public static final SimpleJsonResourceReloadListener LISTENER = new Listener();

    public static @Nullable GongfaDefinition get(ResourceLocation id) {
        return definitions.get(id);
    }

    public static boolean contains(ResourceLocation id) {
        return definitions.containsKey(id);
    }

    public static List<GongfaDefinition> all() {
        return List.copyOf(definitions.values());
    }

    public static List<ResourceLocation> ids() {
        return List.copyOf(definitions.keySet());
    }

    public static List<String> configIssues() {
        return configIssues;
    }

    public static List<ResourceLocation> teachable(int realmStage) {
        List<ResourceLocation> ids = new ArrayList<>();
        int clamped = RealmTable.clamp(realmStage);
        for (GongfaDefinition definition : definitions.values()) {
            if (definition.requirements().realm() <= clamped) {
                ids.add(definition.id());
            }
        }
        return List.copyOf(ids);
    }

    public static @Nullable ResourceLocation randomWeighted(RandomSource random) {
        return randomWeighted(random, all());
    }

    public static @Nullable ResourceLocation randomWeightedForRealm(RandomSource random, int realmStage) {
        int maxRealm = RealmTable.clamp(realmStage + 2);
        int minRealm = Math.max(0, RealmTable.clamp(realmStage) - 8);
        List<GongfaDefinition> pool = definitions.values().stream()
                .filter(definition -> definition.requirements().realm() <= maxRealm
                        && definition.requirements().realm() >= minRealm)
                .toList();
        if (pool.isEmpty()) {
            pool = definitions.values().stream()
                    .filter(definition -> definition.requirements().realm() <= maxRealm)
                    .toList();
        }
        if (pool.isEmpty()) {
            return randomWeighted(random);
        }
        return randomWeighted(random, pool);
    }

    private static @Nullable ResourceLocation randomWeighted(RandomSource random,
                                                              List<GongfaDefinition> definitions) {
        if (definitions.isEmpty()) {
            return null;
        }
        int total = 0;
        for (GongfaDefinition definition : definitions) {
            total += lootWeight(definition.grade());
        }
        int roll = random.nextInt(Math.max(1, total));
        for (GongfaDefinition definition : definitions) {
            roll -= lootWeight(definition.grade());
            if (roll < 0) {
                return definition.id();
            }
        }
        return definitions.get(random.nextInt(definitions.size())).id();
    }

    private static int lootWeight(GongfaGrade grade) {
        return switch (grade) {
            case UNRANKED -> 80;
            case THIRD -> 45;
            case SECOND -> 20;
            case FIRST -> 8;
            case TOP -> 3;
            case DIVINE -> 1;
        };
    }

    public static int size() {
        return definitions.size();
    }

    static void load(Map<ResourceLocation, JsonElement> resources) {
        dataPackResources = Map.copyOf(resources);
        exportMissingDefinitions(resources);
        rebuild();
    }

    public static List<String> reloadConfig() {
        exportMissingDefinitions(dataPackResources);
        return rebuild();
    }

    private static List<String> rebuild() {
        Map<ResourceLocation, GongfaDefinition> loaded =
                new TreeMap<>(Comparator.comparing(ResourceLocation::toString));
        int failures = 0;

        for (Map.Entry<ResourceLocation, JsonElement> entry : dataPackResources.entrySet()) {
            JsonElement element = entry.getValue();
            if (!element.isJsonObject()) {
                WudaoMod.LOGGER.warn("功法文件 {} 不是 JSON 对象", entry.getKey());
                failures++;
                continue;
            }
            GongfaDefinition definition = parse(entry.getKey(), element.getAsJsonObject());
            if (definition == null) {
                failures++;
            } else {
                loaded.put(definition.id(), definition);
            }
        }
        int dataPackCount = loaded.size();

        List<String> issues = new ArrayList<>();
        int overrides = 0;
        int custom = 0;
        if (Files.notExists(WudaoConfigFiles.GONGFA_DIR)) {
            try {
                Files.createDirectories(WudaoConfigFiles.GONGFA_DIR);
            } catch (IOException exception) {
                issues.add("无法创建功法配置目录：" + exception.getMessage());
            }
        }
        if (Files.isDirectory(WudaoConfigFiles.GONGFA_DIR)) {
            List<Path> files;
            try (Stream<Path> stream = Files.list(WudaoConfigFiles.GONGFA_DIR)) {
                files = stream
                        .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".json"))
                        .sorted()
                        .toList();
            } catch (IOException exception) {
                files = List.of();
                issues.add("无法读取功法配置目录：" + exception.getMessage());
            }

            for (Path file : files) {
                JsonElement element;
                try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    element = JsonParser.parseReader(reader);
                } catch (Exception exception) {
                    WudaoMod.LOGGER.warn("读取功法配置 {} 失败", file, exception);
                    issues.add("读取 " + file.getFileName() + " 失败：" + exception.getMessage());
                    failures++;
                    continue;
                }
                if (!element.isJsonObject()) {
                    issues.add(file.getFileName() + " 不是 JSON 对象");
                    failures++;
                    continue;
                }
                JsonObject object = element.getAsJsonObject();
                if (object.has("enabled") && object.get("enabled").isJsonPrimitive()
                        && !object.get("enabled").getAsBoolean()) {
                    continue;
                }
                ResourceLocation id = configId(file, object);
                if (id == null) {
                    issues.add(file.getFileName() + " 的 id 无效");
                    failures++;
                    continue;
                }
                GongfaDefinition definition = parse(id, object);
                if (definition == null) {
                    issues.add(file.getFileName() + " 解析失败");
                    failures++;
                    continue;
                }
                if (loaded.containsKey(id)) {
                    overrides++;
                } else {
                    custom++;
                }
                loaded.put(id, definition);
            }
        }

        definitions = Collections.unmodifiableMap(loaded);
        configIssues = List.copyOf(issues);
        WudaoMod.LOGGER.info("已加载 {} 部功法（数据包 {}，配置覆盖 {}，配置新增 {}，失败 {}）",
                loaded.size(), dataPackCount, overrides, custom, failures);
        for (String issue : issues) {
            WudaoMod.LOGGER.warn("功法配置：{}", issue);
        }
        return configIssues;
    }

    private static void exportMissingDefinitions(Map<ResourceLocation, JsonElement> resources) {
        if (resources.isEmpty()) {
            return;
        }
        try {
            Files.createDirectories(WudaoConfigFiles.GONGFA_DIR);
        } catch (IOException exception) {
            WudaoMod.LOGGER.error("无法创建功法配置目录 {}", WudaoConfigFiles.GONGFA_DIR, exception);
            return;
        }
        int written = 0;
        for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            Path file = WudaoConfigFiles.GONGFA_DIR.resolve(fileName(entry.getKey()));
            if (Files.exists(file)) {
                continue;
            }
            JsonObject copy = entry.getValue().getAsJsonObject().deepCopy();
            copy.addProperty("id", entry.getKey().toString());
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(copy, writer);
                written++;
            } catch (IOException exception) {
                WudaoMod.LOGGER.error("写入功法配置 {} 失败", file, exception);
            }
        }
        if (written > 0) {
            WudaoMod.LOGGER.info("已导出 {} 部内置功法到 {}", written, WudaoConfigFiles.GONGFA_DIR);
        }
    }

    private static String fileName(ResourceLocation id) {
        if (id.getNamespace().equals(WudaoMod.MOD_ID)) {
            return id.getPath() + ".json";
        }
        return id.getNamespace() + "__" + id.getPath() + ".json";
    }

    private static @Nullable ResourceLocation configId(Path file, JsonObject object) {
        JsonElement element = object.get("id");
        if (element != null && element.isJsonPrimitive()) {
            ResourceLocation declared = ResourceLocation.tryParse(element.getAsString());
            if (declared != null) {
                return declared;
            }
        }
        String name = file.getFileName().toString();
        String path = name.substring(0, name.length() - ".json".length());
        return ResourceLocation.tryParse(WudaoMod.MOD_ID + ":" + path);
    }

    private static @Nullable GongfaDefinition parse(ResourceLocation id, JsonObject object) {
        if (object.has("id") && object.get("id").isJsonPrimitive()) {
            String declared = object.get("id").getAsString();
            if (!declared.equals(id.toString())) {
                WudaoMod.LOGGER.warn("功法 {} 声明的 id {} 与文件 id 不一致，以实际 id 为准", id, declared);
            }
        }

        GongfaType type = GongfaType.byId(getString(object, "type", "internal"));
        if (type == null) {
            WudaoMod.LOGGER.warn("功法 {} 的 type 无效", id);
            return null;
        }

        GongfaGrade grade = GongfaGrade.byId(getString(object, "grade", "unranked"));
        if (grade == null) {
            WudaoMod.LOGGER.warn("功法 {} 的 grade 无效", id);
            return null;
        }

        String name = getString(object, "name", "");
        String nameKey = getString(object, "name_key",
                name.isEmpty() ? "gongfa." + id.getNamespace() + "." + id.getPath() : name);
        String description = getString(object, "description", "");
        String descriptionKey = getString(object, "description_key",
                description.isEmpty() ? nameKey + ".desc" : description);
        GongfaDefinition.GongfaRequirements requirements = parseRequirements(object.get("requirements"), id);
        double expRate = Math.max(0.0D, getDouble(object, "exp_rate", 1.0D));
        GongfaDefinition.TeachCost teachCost = parseTeachCost(object, type, grade);
        List<Double> thresholds = parseThresholds(object, id);
        List<Map<String, Double>> bonuses = parseBonuses(object, id);

        ResourceLocation prerequisite = null;
        JsonElement prerequisiteElement = object.get("prerequisite");
        if (prerequisiteElement != null && prerequisiteElement.isJsonPrimitive()) {
            prerequisite = ResourceLocation.tryParse(prerequisiteElement.getAsString());
            if (prerequisite == null) {
                WudaoMod.LOGGER.warn("功法 {} 的 prerequisite 无效，已忽略", id);
            }
        }

        MartialData martial = null;
        if (type == GongfaType.MARTIAL) {
            MartialWeaponType weapon = MartialWeaponType.byId(getString(object, "weapon", "unarmed"));
            if (weapon == null) {
                WudaoMod.LOGGER.warn("武技 {} 的 weapon 无效", id);
                return null;
            }
            MartialEffect effect = MartialEffect.byId(getString(object, "effect", "strike"));
            if (effect == null) {
                WudaoMod.LOGGER.warn("武技 {} 的 effect 无效", id);
                return null;
            }
            double power = Math.max(0.1D, getDouble(object, "power", 1.0D));
            double qiCost = Math.max(0.0D, getDouble(object, "qi_cost", 10.0D));
            int cooldown = Math.max(0, getInt(object, "cooldown", 40));
            double range = Math.max(1.0D, getDouble(object, "range", 3.0D));
            double knockback = Math.max(0.0D, getDouble(object, "knockback", 0.35D));
            double proficiencyPower = Math.max(0.0D, getDouble(object, "proficiency_power", 0.15D));
            double hitExp = Math.max(0.0D, getDouble(object, "hit_exp", 6.0D));
            double missExp = Math.max(0.0D, getDouble(object, "miss_exp", 2.0D));
            martial = new MartialData(weapon, power, qiCost, cooldown, range, effect,
                    knockback, proficiencyPower, hitExp, missExp);
        }

        return new GongfaDefinition(id, type, grade, nameKey, descriptionKey, requirements,
                expRate, teachCost, thresholds, bonuses, prerequisite, martial);
    }

    private static GongfaDefinition.TeachCost parseTeachCost(JsonObject object, GongfaType type,
                                                              GongfaGrade grade) {
        GongfaDefinition.TeachCost defaults = GongfaDefinition.TeachCost.defaults(type, grade);
        JsonElement element = object.get("teach_cost");
        if (element == null || !element.isJsonObject()) {
            return defaults;
        }
        JsonObject cost = element.getAsJsonObject();
        int experience = Math.max(0, getInt(cost, "experience", defaults.experience()));
        int emeralds = Math.max(0, getInt(cost, "emeralds", defaults.emeralds()));
        return new GongfaDefinition.TeachCost(experience, emeralds);
    }

    private static GongfaDefinition.GongfaRequirements parseRequirements(@Nullable JsonElement element,
                                                                          ResourceLocation id) {
        if (element == null || !element.isJsonObject()) {
            return new GongfaDefinition.GongfaRequirements(0, 0.0D);
        }
        JsonObject object = element.getAsJsonObject();
        int realm = getInt(object, "realm", 0);
        if (realm < 0 || realm > RealmTable.MAX_STAGE) {
            WudaoMod.LOGGER.warn("功法 {} 的需求境界 {} 越界，已钳制", id, realm);
            realm = RealmTable.clamp(realm);
        }
        double comprehension = Math.max(0.0D, getDouble(object, "comprehension", 0.0D));
        return new GongfaDefinition.GongfaRequirements(realm, comprehension);
    }

    private static @Nullable List<Double> parseThresholds(JsonObject object, ResourceLocation id) {
        JsonElement element = object.get("proficiency_exp");
        if (element == null) {
            return null;
        }
        if (!element.isJsonArray()) {
            WudaoMod.LOGGER.warn("功法 {} 的 proficiency_exp 必须是 4 段数组，改用类型/品阶默认值", id);
            return null;
        }
        JsonArray array = element.getAsJsonArray();
        if (array.size() != 4) {
            WudaoMod.LOGGER.warn("功法 {} 的 proficiency_exp 必须是 4 段，改用类型/品阶默认值", id);
            return null;
        }

        List<Double> thresholds = new ArrayList<>(4);
        for (JsonElement value : array) {
            if (!value.isJsonPrimitive()) {
                WudaoMod.LOGGER.warn("功法 {} 的 proficiency_exp 含非数字项，改用类型/品阶默认值", id);
                return null;
            }
            thresholds.add(Math.max(0.0D, value.getAsDouble()));
        }
        thresholds.set(0, 0.0D);
        if (!strictlyIncreasing(thresholds)) {
            WudaoMod.LOGGER.warn("功法 {} 的 proficiency_exp 必须递增，改用类型/品阶默认值", id);
            return null;
        }
        return List.copyOf(thresholds);
    }

    private static List<Map<String, Double>> parseBonuses(JsonObject object, ResourceLocation id) {
        List<Map<String, Double>> bonuses = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            bonuses.add(Map.of());
        }

        JsonElement element = object.get("bonuses");
        if (element == null || !element.isJsonArray()) {
            return List.copyOf(bonuses);
        }

        JsonArray array = element.getAsJsonArray();
        for (int i = 0; i < Math.min(4, array.size()); i++) {
            JsonElement levelElement = array.get(i);
            if (!levelElement.isJsonObject()) {
                WudaoMod.LOGGER.warn("功法 {} 的第 {} 段 bonuses 不是对象", id, i);
                continue;
            }
            Map<String, Double> levelBonuses = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> bonus : levelElement.getAsJsonObject().entrySet()) {
                if (GongfaBonuses.attribute(bonus.getKey()) == null) {
                    WudaoMod.LOGGER.warn("功法 {} 引用了未知属性 {}", id, bonus.getKey());
                    continue;
                }
                if (!bonus.getValue().isJsonPrimitive()) {
                    continue;
                }
                double value = bonus.getValue().getAsDouble();
                if (value != 0.0D) {
                    levelBonuses.put(bonus.getKey(), value);
                }
            }
            bonuses.set(i, Map.copyOf(levelBonuses));
        }
        return List.copyOf(bonuses);
    }

    private static boolean strictlyIncreasing(List<Double> values) {
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) <= values.get(i - 1)) {
                return false;
            }
        }
        return true;
    }

    public static List<String> validate() {
        List<String> issues = new ArrayList<>(GongfaProficiencyConfig.issues());
        if (definitions.isEmpty()) {
            issues.add("未加载任何功法定义");
        }
        for (GongfaDefinition definition : definitions.values()) {
            String label = "功法 " + definition.id();
            List<Double> thresholds = definition.thresholds();
            if (thresholds.size() != 4) {
                issues.add(label + " 的熟练度阈值不是 4 段");
            } else if (!strictlyIncreasing(thresholds)) {
                issues.add(label + " 的熟练度阈值未严格递增");
            }
            if (definition.expRate() < 0.0D) {
                issues.add(label + " 的 exp_rate 不能为负");
            }
            if (definition.requirements().realm() < 0 || definition.requirements().realm() > RealmTable.MAX_STAGE) {
                issues.add(label + " 的需求境界越界");
            }
            if (definition.type() == GongfaType.MARTIAL && definition.martial() == null) {
                issues.add(label + " 是武技但缺少 martial 数据");
            }
            if (definition.type() != GongfaType.MARTIAL && definition.martial() != null) {
                issues.add(label + " 非武技却包含 martial 数据");
            }
            if (definition.requirements().comprehension() < 0.0D) {
                issues.add(label + " 的悟性需求不能为负");
            }
            if (definition.bonuses().size() > 4) {
                issues.add(label + " 的 bonuses 超过 4 段");
            }
            for (Map<String, Double> bonuses : definition.bonuses()) {
                for (String key : bonuses.keySet()) {
                    if (GongfaBonuses.attribute(key) == null) {
                        issues.add(label + " 引用了未知属性 " + key);
                    }
                }
            }
            if (definition.prerequisite() != null && !definitions.containsKey(definition.prerequisite())) {
                issues.add(label + " 的前置功法不存在：" + definition.prerequisite());
            }
        }
        return issues;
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

    private static final class Listener extends SimpleJsonResourceReloadListener {
        private Listener() {
            super(new Gson(), "wudao/gongfa");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager,
                             ProfilerFiller profiler) {
            load(object);
        }
    }

    private GongfaTable() {
    }
}