package com.lisheng.wudao.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.gongfa.GongfaProficiencyConfig;
import com.lisheng.wudao.gongfa.GongfaSchoolConfig;
import com.lisheng.wudao.npc.BossConfig;
import com.lisheng.wudao.npc.TrainerConfig;
import com.lisheng.wudao.realm.RealmAttributeTable;
import com.lisheng.wudao.realm.RealmTable;
import net.neoforged.fml.loading.FMLPaths;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class WudaoConfigFiles {
    private static final String DEFAULT_REALM_ATTRIBUTES = "/wudao_defaults/realm_attributes.json";
    private static final String DEFAULT_GONGFA_PROFICIENCY = "/wudao_defaults/gongfa_proficiency.json";
    private static final String DEFAULT_TRAINER = "/wudao_defaults/trainer.json";
    private static final String DEFAULT_SCHOOLS = "/wudao_defaults/schools.json";
    private static final String DEFAULT_BOSSES = "/wudao_defaults/bosses.json";

    public static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve(WudaoMod.MOD_ID);
    public static final Path REALM_ATTRIBUTES = CONFIG_DIR.resolve("realm_attributes.json");
    public static final Path GONGFA_DIR = CONFIG_DIR.resolve("gongfa");
    public static final Path GONGFA_PROFICIENCY = CONFIG_DIR.resolve("gongfa_proficiency.json");
    public static final Path TRAINER_CONFIG = CONFIG_DIR.resolve("trainer.json");
    public static final Path SCHOOLS_CONFIG = CONFIG_DIR.resolve("schools.json");
    public static final Path BOSSES_CONFIG = CONFIG_DIR.resolve("bosses.json");
    public static final Path COMMON_CONFIG = FMLPaths.CONFIGDIR.get().resolve("wudao-common.toml");

    public static void initialize() {
        try {
            Files.createDirectories(GONGFA_DIR);
            if (Files.notExists(REALM_ATTRIBUTES)) {
                copyDefault(DEFAULT_REALM_ATTRIBUTES, REALM_ATTRIBUTES);
            }
            if (Files.notExists(GONGFA_PROFICIENCY)) {
                copyDefault(DEFAULT_GONGFA_PROFICIENCY, GONGFA_PROFICIENCY);
            }
            if (Files.notExists(TRAINER_CONFIG)) {
                copyDefault(DEFAULT_TRAINER, TRAINER_CONFIG);
            }
            if (Files.notExists(SCHOOLS_CONFIG)) {
                copyDefault(DEFAULT_SCHOOLS, SCHOOLS_CONFIG);
            }
            if (Files.notExists(BOSSES_CONFIG)) {
                copyDefault(DEFAULT_BOSSES, BOSSES_CONFIG);
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("无法创建武道配置目录 {}", CONFIG_DIR, exception);
            return;
        }
        List<String> issues = reloadRealmAttributes();
        for (String issue : issues) {
            WudaoMod.LOGGER.error("境界表：{}", issue);
        }
        issues = reloadGongfaProficiency();
        for (String issue : issues) {
            WudaoMod.LOGGER.error("功法熟练度配置：{}", issue);
        }
        issues = reloadTrainerConfig();
        for (String issue : issues) {
            WudaoMod.LOGGER.error("教习配置：{}", issue);
        }
        issues = reloadSchoolConfig();
        for (String issue : issues) {
            WudaoMod.LOGGER.error("流派配置：{}", issue);
        }
        issues = reloadBossConfig();
        for (String issue : issues) {
            WudaoMod.LOGGER.error("Boss 配置：{}", issue);
        }
    }

    public static List<String> reloadRealmAttributes() {
        try {
            if (Files.notExists(REALM_ATTRIBUTES)) {
                Files.createDirectories(CONFIG_DIR);
                copyDefault(DEFAULT_REALM_ATTRIBUTES, REALM_ATTRIBUTES);
            }
            if (Files.notExists(REALM_ATTRIBUTES)) {
                return List.of("找不到 " + REALM_ATTRIBUTES);
            }
            try (Reader reader = Files.newBufferedReader(REALM_ATTRIBUTES, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                List<String> issues = new ArrayList<>(RealmTable.load(element));
                issues.addAll(RealmAttributeTable.load(element));
                return issues;
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("读取境界表失败", exception);
            return List.of("读取 " + REALM_ATTRIBUTES + " 失败：" + exception.getMessage());
        }
    }

    public static List<String> reloadGongfaProficiency() {
        try {
            if (Files.notExists(GONGFA_PROFICIENCY)) {
                Files.createDirectories(CONFIG_DIR);
                copyDefault(DEFAULT_GONGFA_PROFICIENCY, GONGFA_PROFICIENCY);
            }
            if (Files.notExists(GONGFA_PROFICIENCY)) {
                GongfaProficiencyConfig.reset();
                return List.of("找不到 " + GONGFA_PROFICIENCY);
            }
            try (Reader reader = Files.newBufferedReader(GONGFA_PROFICIENCY, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                return GongfaProficiencyConfig.load(element);
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("读取功法熟练度配置失败", exception);
            GongfaProficiencyConfig.reset();
            return List.of("读取 " + GONGFA_PROFICIENCY + " 失败：" + exception.getMessage());
        }
    }

    public static List<String> reloadTrainerConfig() {
        try {
            if (Files.notExists(TRAINER_CONFIG)) {
                Files.createDirectories(CONFIG_DIR);
                copyDefault(DEFAULT_TRAINER, TRAINER_CONFIG);
            }
            if (Files.notExists(TRAINER_CONFIG)) {
                TrainerConfig.reset();
                return List.of("找不到 " + TRAINER_CONFIG);
            }
            try (Reader reader = Files.newBufferedReader(TRAINER_CONFIG, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                return TrainerConfig.load(element);
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("读取教习配置失败", exception);
            TrainerConfig.reset();
            return List.of("读取 " + TRAINER_CONFIG + " 失败：" + exception.getMessage());
        }
    }

    public static List<String> reloadSchoolConfig() {
        try {
            if (Files.notExists(SCHOOLS_CONFIG)) {
                Files.createDirectories(CONFIG_DIR);
                copyDefault(DEFAULT_SCHOOLS, SCHOOLS_CONFIG);
            }
            if (Files.notExists(SCHOOLS_CONFIG)) {
                GongfaSchoolConfig.reset();
                return List.of("找不到 " + SCHOOLS_CONFIG);
            }
            try (Reader reader = Files.newBufferedReader(SCHOOLS_CONFIG, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                return GongfaSchoolConfig.load(element);
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("读取流派配置失败", exception);
            GongfaSchoolConfig.reset();
            return List.of("读取 " + SCHOOLS_CONFIG + " 失败：" + exception.getMessage());
        }
    }

    public static List<String> reloadBossConfig() {
        try {
            if (Files.notExists(BOSSES_CONFIG)) {
                Files.createDirectories(CONFIG_DIR);
                copyDefault(DEFAULT_BOSSES, BOSSES_CONFIG);
            }
            if (Files.notExists(BOSSES_CONFIG)) {
                BossConfig.reset();
                return List.of("找不到 " + BOSSES_CONFIG);
            }
            try (Reader reader = Files.newBufferedReader(BOSSES_CONFIG, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                return BossConfig.load(element);
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("读取 Boss 配置失败", exception);
            BossConfig.reset();
            return List.of("读取 " + BOSSES_CONFIG + " 失败：" + exception.getMessage());
        }
    }

    public static List<String> legacyConfigIssues() {
        List<String> issues = new ArrayList<>();
        try {
            if (Files.exists(COMMON_CONFIG)) {
                String text = Files.readString(COMMON_CONFIG, StandardCharsets.UTF_8);
                if (text.contains("powerExponent")) {
                    issues.add("wudao-common.toml 仍包含旧键 powerExponent；该键已改名为 jinqi.powerFactor，当前版本不会读取旧值。");
                }
                if (text.matches("(?s).*damageMultiplier\\s*=\\s*1\\.0.*")) {
                    issues.add("wudao-common.toml 的 block.damageMultiplier 仍为旧默认值 1.0；新默认值为 0.8，请手动确认。");
                }
            }
            if (Files.exists(REALM_ATTRIBUTES)) {
                String text = Files.readString(REALM_ATTRIBUTES, StandardCharsets.UTF_8);
                if (!text.contains("\"jump_strength\"")) {
                    issues.add("realm_attributes.json 缺少 jump_strength；旧表不会自动迁移到新的跳跃梯度，请手动合并。");
                }
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.warn("检查旧版配置失败", exception);
        }
        return issues;
    }

    private static void copyDefault(String resource, Path target) throws Exception {
        try (InputStream input = WudaoConfigFiles.class.getResourceAsStream(resource)) {
            if (input == null) {
                WudaoMod.LOGGER.error("缺少内置配置 {}", resource);
                return;
            }
            Files.copy(input, target);
            WudaoMod.LOGGER.info("已生成默认配置 {}", target);
        }
    }

    private WudaoConfigFiles() {
    }
}
