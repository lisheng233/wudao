package com.lisheng.wudao.npc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaGrade;
import com.lisheng.wudao.gongfa.GongfaProficiencyConfig;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class TrainerConfig {
    private static final int DEFAULT_INITIAL_FAVOR = 10;
    private static final int DEFAULT_ATTACK_PENALTY = 2;
    private static final int DEFAULT_HERO_BONUS = 15;
    private static final Map<GongfaGrade, Integer> DEFAULT_GRADE_FAVOR = defaultsGradeFavor();
    private static final List<Gift> DEFAULT_GIFTS = List.of(
            new Gift(Items.GOLD_INGOT, 1),
            new Gift(Items.NETHERITE_INGOT, 6),
            new Gift(Items.EMERALD, 2),
            new Gift(Items.DIAMOND, 2),
            new Gift(Items.GOLD_BLOCK, 6),
            new Gift(Items.DIAMOND_BLOCK, 16),
            new Gift(Items.EMERALD_BLOCK, 16),
            new Gift(Items.NETHERITE_BLOCK, 48),
            new Gift(Items.HEART_OF_THE_SEA, 20),
            new Gift(Items.CONDUIT, 24),
            new Gift(Items.NETHER_STAR, 20));
    private static final List<TeachingQuota> DEFAULT_TEACHING_QUOTAS = List.of(
            quota(0, 3, 1, 0, 0, 0, 0),
            quota(6, 3, 2, 1, 0, 0, 0),
            quota(11, 2, 2, 2, 1, 0, 0),
            quota(16, 2, 2, 2, 2, 0, 0),
            quota(21, 1, 2, 2, 2, 1, 0),
            quota(26, 1, 1, 2, 2, 2, 0),
            quota(31, 1, 1, 2, 2, 3, 0));

    private static volatile int initialFavor = DEFAULT_INITIAL_FAVOR;
    private static volatile int attackPenalty = DEFAULT_ATTACK_PENALTY;
    private static volatile int heroBonus = DEFAULT_HERO_BONUS;
    private static volatile int minFavorToTrade = 0;
    private static volatile boolean attackNegativeFavor = true;
    private static volatile double discountPerFavor = 0.01D;
    private static volatile double maxDiscount = 0.5D;
    private static volatile double markupPerNegativeFavor = 0.05D;
    private static volatile double maxMarkup = 1.0D;
    private static volatile double learnFavorPerEmerald = 0.5D;
    private static volatile double learnFavorPerExperience = 0.01D;
    private static volatile double consultCostMultiplier = 0.35D;
    private static volatile double consultExpMultiplier = 2.0D;
    private static volatile int consultDailyLimit = 1;
    private static volatile Map<GongfaGrade, Integer> gradeFavor = DEFAULT_GRADE_FAVOR;
    private static volatile List<Gift> gifts = DEFAULT_GIFTS;
    private static volatile List<TeachingQuota> teachingQuotas = DEFAULT_TEACHING_QUOTAS;
    private static volatile List<String> issues = List.of();
    private static volatile int revision;

    public static int revision() {
        return revision;
    }

    public static int initialFavor() {
        return initialFavor;
    }

    public static int attackPenalty() {
        return attackPenalty;
    }

    public static int heroBonus() {
        return heroBonus;
    }

    public static int minFavorToTrade() {
        return minFavorToTrade;
    }

    public static boolean attackNegativeFavor() {
        return attackNegativeFavor;
    }

    public static int gradeFavor(GongfaGrade grade) {
        Integer value = gradeFavor.get(grade);
        return value != null ? value : 0;
    }

    public static int requiredFavor(GongfaGrade grade) {
        return Math.max(minFavorToTrade, gradeFavor(grade));
    }

    public static double consultCostMultiplier() {
        return consultCostMultiplier;
    }

    public static double consultExpMultiplier() {
        return consultExpMultiplier;
    }

    public static int consultDailyLimit() {
        return consultDailyLimit;
    }

    public static GongfaDefinition.TeachCost consultCost(GongfaDefinition definition, int favor) {
        double multiplier = Math.max(0.0D, consultCostMultiplier) * priceMultiplier(favor);
        return new GongfaDefinition.TeachCost(
                (int) Math.ceil(definition.teachCost().experience() * multiplier),
                (int) Math.ceil(definition.teachCost().emeralds() * multiplier));
    }

    public static double consultExp(GongfaGrade grade) {
        return GongfaProficiencyConfig.manualStudyExp(grade) * Math.max(0.0D, consultExpMultiplier);
    }

    public static int quotaFor(int realmStage, GongfaGrade grade) {
        int realm = Math.max(0, realmStage);
        TeachingQuota selected = null;
        for (TeachingQuota quota : teachingQuotas) {
            if (quota.minRealm() <= realm
                    && (selected == null || quota.minRealm() > selected.minRealm())) {
                selected = quota;
            }
        }
        if (selected == null) {
            return 0;
        }
        return selected.quotas().getOrDefault(grade, 0);
    }

    public static double priceMultiplier(int favor) {
        double multiplier;
        if (favor >= 0) {
            multiplier = 1.0D - Math.min(maxDiscount, favor * discountPerFavor);
        } else {
            multiplier = 1.0D + Math.min(maxMarkup, -favor * markupPerNegativeFavor);
        }
        return Math.max(0.05D, multiplier);
    }

    public static GongfaDefinition.TeachCost discountedCost(GongfaDefinition.TeachCost base, int favor) {
        double multiplier = priceMultiplier(favor);
        return new GongfaDefinition.TeachCost(
                (int) Math.ceil(base.experience() * multiplier),
                (int) Math.ceil(base.emeralds() * multiplier));
    }

    public static int favorGain(int experience, int emeralds) {
        double gain = experience * learnFavorPerExperience + emeralds * learnFavorPerEmerald;
        int rounded = (int) Math.round(gain);
        if (gain > 0.0D && rounded == 0) {
            rounded = 1;
        }
        return Math.max(0, rounded);
    }

    public static List<Gift> gifts() {
        return gifts;
    }

    public static Gift giftFor(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (Gift gift : gifts) {
            if (stack.is(gift.item())) {
                return gift;
            }
        }
        return null;
    }

    public static List<String> issues() {
        return issues;
    }

    public static void reset() {
        initialFavor = DEFAULT_INITIAL_FAVOR;
        attackPenalty = DEFAULT_ATTACK_PENALTY;
        heroBonus = DEFAULT_HERO_BONUS;
        minFavorToTrade = 0;
        attackNegativeFavor = true;
        discountPerFavor = 0.01D;
        maxDiscount = 0.5D;
        markupPerNegativeFavor = 0.05D;
        maxMarkup = 1.0D;
        learnFavorPerEmerald = 0.5D;
        learnFavorPerExperience = 0.01D;
        consultCostMultiplier = 0.35D;
        consultExpMultiplier = 2.0D;
        consultDailyLimit = 1;
        gradeFavor = DEFAULT_GRADE_FAVOR;
        gifts = DEFAULT_GIFTS;
        teachingQuotas = DEFAULT_TEACHING_QUOTAS;
        issues = List.of();
        revision++;
    }

    public static List<String> load(JsonElement element) {
        List<String> problems = new ArrayList<>();
        if (element == null || !element.isJsonObject()) {
            reset();
            issues = List.of("trainer.json 必须是 JSON 对象");
            return issues;
        }
        JsonObject object = element.getAsJsonObject();
        initialFavor = getInt(object, "initial_favor", DEFAULT_INITIAL_FAVOR);
        attackPenalty = Math.max(0, getInt(object, "attack_penalty", DEFAULT_ATTACK_PENALTY));
        heroBonus = Math.max(0, getInt(object, "hero_of_village_bonus", DEFAULT_HERO_BONUS));
        minFavorToTrade = getInt(object, "min_favor_to_trade", 0);
        attackNegativeFavor = getBoolean(object, "attack_negative_favor", true);
        discountPerFavor = Math.max(0.0D, getDouble(object, "discount_per_favor", 0.01D));
        maxDiscount = clamp(getDouble(object, "max_discount", 0.5D), 0.0D, 1.0D);
        markupPerNegativeFavor = Math.max(0.0D, getDouble(object, "markup_per_negative_favor", 0.05D));
        maxMarkup = Math.max(0.0D, getDouble(object, "max_markup", 1.0D));
        learnFavorPerEmerald = Math.max(0.0D, getDouble(object, "learn_favor_per_emerald", 0.5D));
        learnFavorPerExperience = Math.max(0.0D, getDouble(object, "learn_favor_per_experience", 0.01D));
        consultCostMultiplier = Math.max(0.0D, getDouble(object, "consult_cost_multiplier", 0.35D));
        consultExpMultiplier = Math.max(0.0D, getDouble(object, "consult_exp_multiplier", 2.0D));
        consultDailyLimit = Math.max(0, getInt(object, "consult_daily_limit", 1));

        Map<GongfaGrade, Integer> loadedGradeFavor = new EnumMap<>(GongfaGrade.class);
        loadedGradeFavor.putAll(DEFAULT_GRADE_FAVOR);
        JsonElement gradeElement = object.get("grade_favor");
        if (gradeElement != null && gradeElement.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : gradeElement.getAsJsonObject().entrySet()) {
                GongfaGrade grade = GongfaGrade.byId(entry.getKey());
                if (grade == null || !entry.getValue().isJsonPrimitive()) {
                    problems.add("grade_favor 含无效品阶：" + entry.getKey());
                    continue;
                }
                loadedGradeFavor.put(grade, entry.getValue().getAsInt());
            }
        }
        gradeFavor = Collections.unmodifiableMap(loadedGradeFavor);

        List<Gift> loadedGifts = new ArrayList<>();
        JsonElement giftElement = object.get("gifts");
        if (giftElement != null && giftElement.isJsonArray()) {
            for (JsonElement entry : giftElement.getAsJsonArray()) {
                if (!entry.isJsonObject()) {
                    continue;
                }
                JsonObject gift = entry.getAsJsonObject();
                ResourceLocation id = ResourceLocation.tryParse(getString(gift, "item", ""));
                if (id == null) {
                    problems.add("gifts 含无效物品 ID");
                    continue;
                }
                Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
                if (item == null) {
                    problems.add("gifts 引用了不存在的物品：" + id);
                    continue;
                }
                loadedGifts.add(new Gift(item, Math.max(0, getInt(gift, "points", 0))));
            }
        } else {
            loadedGifts.addAll(DEFAULT_GIFTS);
        }
        gifts = List.copyOf(loadedGifts);

        List<TeachingQuota> loadedQuotas = new ArrayList<>();
        JsonElement quotaElement = object.get("teaching_quotas");
        if (quotaElement != null && quotaElement.isJsonArray()) {
            for (JsonElement entry : quotaElement.getAsJsonArray()) {
                if (!entry.isJsonObject()) {
                    problems.add("teaching_quotas 含非对象项");
                    continue;
                }
                JsonObject quotaObject = entry.getAsJsonObject();
                int minRealm = Math.max(0, getInt(quotaObject, "min_realm", 0));
                Map<GongfaGrade, Integer> quotas = new EnumMap<>(GongfaGrade.class);
                JsonElement values = quotaObject.get("quotas");
                if (values != null && values.isJsonObject()) {
                    for (Map.Entry<String, JsonElement> value : values.getAsJsonObject().entrySet()) {
                        GongfaGrade grade = GongfaGrade.byId(value.getKey());
                        if (grade == null || !value.getValue().isJsonPrimitive()) {
                            problems.add("teaching_quotas 含无效品阶：" + value.getKey());
                            continue;
                        }
                        quotas.put(grade, Math.max(0, value.getValue().getAsInt()));
                    }
                }
                loadedQuotas.add(new TeachingQuota(minRealm, Collections.unmodifiableMap(quotas)));
            }
        }
        if (loadedQuotas.isEmpty()) {
            loadedQuotas.addAll(DEFAULT_TEACHING_QUOTAS);
        }
        loadedQuotas.sort(java.util.Comparator.comparingInt(TeachingQuota::minRealm));
        teachingQuotas = List.copyOf(loadedQuotas);

        issues = List.copyOf(problems);
        revision++;
        for (String issue : issues) {
            WudaoMod.LOGGER.warn("教习配置：{}", issue);
        }
        return issues;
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

    private static boolean getBoolean(JsonObject object, String key, boolean fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsBoolean() : fallback;
    }

    private static String getString(JsonObject object, String key, String fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static Map<GongfaGrade, Integer> defaultsGradeFavor() {
        Map<GongfaGrade, Integer> map = new EnumMap<>(GongfaGrade.class);
        map.put(GongfaGrade.UNRANKED, 0);
        map.put(GongfaGrade.THIRD, 5);
        map.put(GongfaGrade.SECOND, 15);
        map.put(GongfaGrade.FIRST, 30);
        map.put(GongfaGrade.TOP, 60);
        map.put(GongfaGrade.DIVINE, 80);
        return Collections.unmodifiableMap(map);
    }

    private static TeachingQuota quota(int minRealm, int unranked, int third, int second,
                                       int first, int top, int divine) {
        Map<GongfaGrade, Integer> quotas = new EnumMap<>(GongfaGrade.class);
        quotas.put(GongfaGrade.UNRANKED, unranked);
        quotas.put(GongfaGrade.THIRD, third);
        quotas.put(GongfaGrade.SECOND, second);
        quotas.put(GongfaGrade.FIRST, first);
        quotas.put(GongfaGrade.TOP, top);
        quotas.put(GongfaGrade.DIVINE, divine);
        return new TeachingQuota(minRealm, Collections.unmodifiableMap(quotas));
    }

    public record Gift(Item item, int points) {
    }

    public record TeachingQuota(int minRealm, Map<GongfaGrade, Integer> quotas) {
    }

    private TrainerConfig() {
    }
}