package com.lisheng.wudao.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.realm.RealmAttributeTable;
import net.neoforged.fml.loading.FMLPaths;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class WudaoConfigFiles {
    private static final String DEFAULT_REALM_ATTRIBUTES = "/wudao_defaults/realm_attributes.json";

    public static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve(WudaoMod.MOD_ID);
    public static final Path REALM_ATTRIBUTES = CONFIG_DIR.resolve("realm_attributes.json");
    public static final Path COMMON_CONFIG = FMLPaths.CONFIGDIR.get().resolve("wudao-common.toml");

    public static void initialize() {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (Files.notExists(REALM_ATTRIBUTES)) {
                copyDefault();
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("无法创建武道配置目录 {}", CONFIG_DIR, exception);
            return;
        }
        List<String> issues = reloadRealmAttributes();
        for (String issue : issues) {
            WudaoMod.LOGGER.error("境界属性表：{}", issue);
        }
    }

    public static List<String> reloadRealmAttributes() {
        try {
            if (Files.notExists(REALM_ATTRIBUTES)) {
                Files.createDirectories(CONFIG_DIR);
                copyDefault();
            }
            if (Files.notExists(REALM_ATTRIBUTES)) {
                return List.of("找不到 " + REALM_ATTRIBUTES);
            }
            try (Reader reader = Files.newBufferedReader(REALM_ATTRIBUTES, StandardCharsets.UTF_8)) {
                JsonElement element = JsonParser.parseReader(reader);
                return RealmAttributeTable.load(element);
            }
        } catch (Exception exception) {
            WudaoMod.LOGGER.error("读取境界属性表失败", exception);
            return List.of("读取 " + REALM_ATTRIBUTES + " 失败：" + exception.getMessage());
        }
    }

    private static void copyDefault() throws Exception {
        try (InputStream input = WudaoConfigFiles.class.getResourceAsStream(DEFAULT_REALM_ATTRIBUTES)) {
            if (input == null) {
                WudaoMod.LOGGER.error("缺少内置属性表 {}", DEFAULT_REALM_ATTRIBUTES);
                return;
            }
            Files.copy(input, REALM_ATTRIBUTES);
            WudaoMod.LOGGER.info("已生成默认境界属性表 {}", REALM_ATTRIBUTES);
        }
    }

    private WudaoConfigFiles() {
    }
}