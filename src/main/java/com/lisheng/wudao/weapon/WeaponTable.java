package com.lisheng.wudao.weapon;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

public final class WeaponTable {
    private static volatile Map<String, Double> tierMultipliers = Map.of();
    private static volatile Map<String, Double> rangedDamage = Map.of();

    public static final SimpleJsonResourceReloadListener LISTENER = new Listener();

    public static double skillMultiplier(WeaponTier tier) {
        Double value = tierMultipliers.get(tier.id());
        return value != null ? value : tier.skillMultiplier();
    }

    public static double rangedDamage(WeaponTier tier) {
        Double value = rangedDamage.get(tier.id());
        return value != null ? value : 3.0D + tier.ordinal() * 2.0D;
    }

    static void load(Map<ResourceLocation, JsonElement> resources) {
        JsonElement element = resources.get(WudaoMod.id("weapons"));
        Map<String, Double> loaded = new HashMap<>();
        Map<String, Double> ranged = new HashMap<>();
        if (element != null && element.isJsonObject()) {
            JsonElement tiers = element.getAsJsonObject().get("tiers");
            if (tiers != null && tiers.isJsonArray()) {
                for (JsonElement entry : tiers.getAsJsonArray()) {
                    if (!entry.isJsonObject()) {
                        continue;
                    }
                    JsonObject object = entry.getAsJsonObject();
                    JsonElement idElement = object.get("id");
                    JsonElement multiplierElement = object.get("skill_multiplier");
                    if (idElement == null || multiplierElement == null) {
                        continue;
                    }
                    loaded.put(idElement.getAsString(), multiplierElement.getAsDouble());
                    JsonElement rangedElement = object.get("ranged_damage");
                    if (rangedElement != null && rangedElement.isJsonPrimitive()) {
                        ranged.put(idElement.getAsString(), rangedElement.getAsDouble());
                    }
                }
            }
        }
        tierMultipliers = Map.copyOf(loaded);
        rangedDamage = Map.copyOf(ranged);
        WudaoMod.LOGGER.info("已加载 {} 档兵器倍率与 {} 档弓弩增伤", loaded.size(), ranged.size());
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

    private WeaponTable() {
    }
}