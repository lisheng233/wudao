package com.lisheng.wudao.weapon;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class WeaponTable {
    public static final double VANILLA_ARROW_BASE_DAMAGE = 2.0D;
    public static final double VANILLA_BOW_FULL_DRAW_SPEED = 3.0D;

    private static volatile Map<String, Double> arrowVelocityMultipliers = Map.of();
    private static volatile Map<String, Double> durability = Map.of();
    private static volatile Map<String, Double> miningSpeed = Map.of();
    private static volatile Map<String, Double> attackDamageBonus = Map.of();
    private static volatile Map<String, Double> enchantmentValue = Map.of();
    private static volatile Map<String, Double> categoryDamage = Map.of();
    private static volatile Map<String, Double> categorySpeed = Map.of();
    private static volatile Map<String, Item> repairItems = Map.of();
    private static volatile double rangedCooldownMultiplier = 2.0D;
    private static volatile double rangedMinDrawPower = 0.9D;
    private static volatile double maxArrowSpeed = 6.0D;

    public static double arrowVelocityMultiplier(WeaponTier tier) {
        Double value = arrowVelocityMultipliers.get(tier.id());
        return value != null ? value : switch (tier) {
            case JING_GANG -> 1.4D;
            case XUAN_TIE -> 1.8D;
            case HAN_TIE -> 2.2D;
            case YUN_TIE -> 2.8D;
        };
    }

    public static double rangedShotSpeed(@Nullable WeaponTier tier, double charge) {
        double multiplier = tier == null ? 1.0D : arrowVelocityMultiplier(tier);
        return VANILLA_BOW_FULL_DRAW_SPEED * multiplier * Math.max(0.0D, charge);
    }

    public static double capArrowSpeed(double speed) {
        return Math.max(0.1D, Math.min(Math.max(0.5D, maxArrowSpeed), speed));
    }

    public static double maxArrowSpeed() {
        return Math.max(0.5D, maxArrowSpeed);
    }

    public static double rangedProjectileDamage(@Nullable WeaponTier tier, double charge) {
        return VANILLA_ARROW_BASE_DAMAGE * rangedShotSpeed(tier, charge);
    }

    public static double rangedCooldownMultiplier() {
        return rangedCooldownMultiplier;
    }

    public static double rangedMinDrawPower() {
        return rangedMinDrawPower;
    }

    public static List<String> validate() {
        List<String> issues = new ArrayList<>();
        if (rangedCooldownMultiplier <= 0.0D) {
            issues.add("远程武技冷却倍率必须大于 0");
        }
        if (maxArrowSpeed < 0.5D) {
            issues.add("箭矢速度上限必须至少为 0.5");
        }
        for (WeaponTier tier : WeaponTier.values()) {
            if (tier.getUses() <= 0) {
                issues.add("兵器档位 " + tier.id() + " 的耐久必须大于 0");
            }
            if (tier.getAttackDamageBonus() < 0.0F) {
                issues.add("兵器档位 " + tier.id() + " 的攻击加成不能为负");
            }
            if (tier.getSpeed() < 0.0F) {
                issues.add("兵器档位 " + tier.id() + " 的挖掘速度不能为负");
            }
        }
        for (Map.Entry<String, Double> entry : arrowVelocityMultipliers.entrySet()) {
            if (entry.getValue() == null || !Double.isFinite(entry.getValue())
                    || entry.getValue() <= 0.0D) {
                issues.add("弓箭档位 " + entry.getKey() + " 的射速倍率必须大于 0");
            }
        }
        return issues;
    }

    public static double durability(String tierId, double fallback) {
        return doubleValue(durability, tierId, fallback);
    }

    public static double miningSpeed(String tierId, double fallback) {
        return doubleValue(miningSpeed, tierId, fallback);
    }

    public static double attackDamageBonus(String tierId, double fallback) {
        return doubleValue(attackDamageBonus, tierId, fallback);
    }

    public static double enchantmentValue(String tierId, double fallback) {
        return doubleValue(enchantmentValue, tierId, fallback);
    }

    public static double categoryDamage(String categoryId, double fallback) {
        return doubleValue(categoryDamage, categoryId, fallback);
    }

    public static double categorySpeed(String categoryId, double fallback) {
        return doubleValue(categorySpeed, categoryId, fallback);
    }

    public static Ingredient repairIngredient(String tierId, Supplier<Ingredient> fallback) {
        Item item = repairItems.get(tierId);
        return item != null ? Ingredient.of(item) : fallback.get();
    }

    private static double doubleValue(Map<String, Double> values, String key, double fallback) {
        Double value = values.get(key);
        return value != null ? value : fallback;
    }

    static void load(Map<ResourceLocation, JsonElement> resources) {
        JsonElement element = resources.get(WudaoMod.id("weapons"));
        Map<String, Double> loadedSpeeds = new HashMap<>();
        Map<String, Double> loadedDurability = new HashMap<>();
        Map<String, Double> loadedMiningSpeed = new HashMap<>();
        Map<String, Double> loadedAttackBonus = new HashMap<>();
        Map<String, Double> loadedEnchantment = new HashMap<>();
        Map<String, Double> loadedCategoryDamage = new HashMap<>();
        Map<String, Double> loadedCategorySpeed = new HashMap<>();
        Map<String, Item> loadedRepairItems = new HashMap<>();
        double loadedRangedCooldown = 2.0D;
        double loadedRangedDraw = 0.9D;
        double loadedMaxArrowSpeed = 6.0D;

        if (element != null && element.isJsonObject()) {
            JsonObject root = element.getAsJsonObject();
            JsonElement tiers = root.get("tiers");
            if (tiers != null && tiers.isJsonArray()) {
                for (JsonElement entry : tiers.getAsJsonArray()) {
                    if (!entry.isJsonObject()) {
                        continue;
                    }
                    JsonObject object = entry.getAsJsonObject();
                    JsonElement idElement = object.get("id");
                    if (idElement == null || !idElement.isJsonPrimitive()) {
                        continue;
                    }
                    String id = idElement.getAsString();
                    put(object, "durability", id, loadedDurability);
                    put(object, "arrow_velocity", id, loadedSpeeds);
                    put(object, "mining_speed", id, loadedMiningSpeed);
                    put(object, "attack_damage_bonus", id, loadedAttackBonus);
                    put(object, "enchantment_value", id, loadedEnchantment);
                    JsonElement repair = object.get("repair_item");
                    if (repair != null && repair.isJsonPrimitive()) {
                        ResourceLocation itemId = ResourceLocation.tryParse(repair.getAsString());
                        if (itemId != null) {
                            BuiltInRegistries.ITEM.getOptional(itemId)
                                    .ifPresent(item -> loadedRepairItems.put(id, item));
                        }
                    }
                }
            }
            JsonElement categories = root.get("categories");
            if (categories != null && categories.isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : categories.getAsJsonObject().entrySet()) {
                    if (!entry.getValue().isJsonObject()) {
                        continue;
                    }
                    JsonObject object = entry.getValue().getAsJsonObject();
                    put(object, "attack_damage", entry.getKey(), loadedCategoryDamage);
                    put(object, "attack_speed", entry.getKey(), loadedCategorySpeed);
                }
            }
            JsonElement ranged = root.get("ranged_skill");
            if (ranged != null && ranged.isJsonObject()) {
                JsonObject object = ranged.getAsJsonObject();
                loadedRangedCooldown = positive(object, "cooldown_multiplier", loadedRangedCooldown);
                loadedRangedDraw = clampDraw(positive(object, "min_draw_power", loadedRangedDraw));
                loadedMaxArrowSpeed = Math.max(0.5D,
                        positive(object, "max_arrow_speed", loadedMaxArrowSpeed));
            }
        }

        arrowVelocityMultipliers = Map.copyOf(loadedSpeeds);
        durability = Map.copyOf(loadedDurability);
        miningSpeed = Map.copyOf(loadedMiningSpeed);
        attackDamageBonus = Map.copyOf(loadedAttackBonus);
        enchantmentValue = Map.copyOf(loadedEnchantment);
        categoryDamage = Map.copyOf(loadedCategoryDamage);
        categorySpeed = Map.copyOf(loadedCategorySpeed);
        repairItems = Map.copyOf(loadedRepairItems);
        rangedCooldownMultiplier = loadedRangedCooldown;
        rangedMinDrawPower = loadedRangedDraw;
        maxArrowSpeed = loadedMaxArrowSpeed;
        WudaoMod.LOGGER.info("已加载 {} 档弓弩射速倍率、箭矢速度上限 {} 与 {} 项修复材料",
                loadedSpeeds.size(), loadedMaxArrowSpeed, loadedRepairItems.size());
    }

    private static void put(JsonObject object, String key, String id, Map<String, Double> target) {
        JsonElement element = object.get(key);
        if (element != null && element.isJsonPrimitive()) {
            double value = WudaoNumbers.finite(element.getAsDouble(), Double.NaN);
            if (Double.isFinite(value)) {
                target.put(id, value);
            }
        }
    }

    private static double positive(JsonObject object, String key, double fallback) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive()) {
            return fallback;
        }
        return Math.max(0.0D, WudaoNumbers.finite(element.getAsDouble(), fallback));
    }

    private static double clampDraw(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }

    private WeaponTable() {
    }
}
