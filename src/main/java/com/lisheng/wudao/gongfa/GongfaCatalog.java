package com.lisheng.wudao.gongfa;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class GongfaCatalog {
    private static volatile Map<ResourceLocation, GongfaDefinition> definitions = Map.of();

    public static void setAll(List<GongfaDefinition> list) {
        Map<ResourceLocation, GongfaDefinition> sorted = new TreeMap<>(Comparator.comparing(ResourceLocation::toString));
        for (GongfaDefinition definition : list) {
            sorted.put(definition.id(), definition);
        }
        definitions = Collections.unmodifiableMap(sorted);
        WudaoMod.LOGGER.info("客户端已同步 {} 部功法", sorted.size());
    }

    public static @Nullable GongfaDefinition get(ResourceLocation id) {
        return definitions.get(id);
    }

    public static List<GongfaDefinition> all() {
        return List.copyOf(definitions.values());
    }

    public static Component displayName(ResourceLocation id) {
        GongfaDefinition definition = definitions.get(id);
        String key = definition != null ? definition.nameKey()
                : "gongfa." + id.getNamespace() + "." + id.getPath();
        return Component.translatable(key);
    }

    private GongfaCatalog() {
    }
}