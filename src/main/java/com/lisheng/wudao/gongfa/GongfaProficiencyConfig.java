package com.lisheng.wudao.gongfa;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.util.WudaoNumbers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class GongfaProficiencyConfig {
    private static final double DEFAULT_MANUAL_STUDY_BASE = 20.0D;
    private static final List<Double> FALLBACK = List.of(0.0D, 100.0D, 500.0D, 2000.0D);
    private static final List<Double> DEFAULT_BREAKTHROUGH_GRADE =
            List.of(0.0D, 0.02D, 0.04D, 0.07D, 0.10D, 0.14D);
    private static final List<Double> DEFAULT_BREAKTHROUGH_PROFICIENCY =
            List.of(0.0D, 0.03D, 0.06D, 0.10D);
    private static final List<Double> DEFAULT_COMPREHENSION_INTERNAL =
            List.of(0.0D, 0.06D, 0.14D, 0.25D);
    private static final List<Double> DEFAULT_COMPREHENSION_MARTIAL =
            List.of(0.0D, 0.05D, 0.12D, 0.22D);
    private static final double DEFAULT_LEARNING_PER_COMPREHENSION = 10.0D;
    private static final double DEFAULT_LEARNING_OFFSET = -8.0D;
    private static final Map<GongfaType, Map<GongfaGrade, List<Double>>> DEFAULTS = defaults();
    private static volatile Map<GongfaType, Map<GongfaGrade, List<Double>>> thresholds = DEFAULTS;
    private static volatile double manualStudyBase = DEFAULT_MANUAL_STUDY_BASE;
    private static volatile List<Double> breakthroughGrade = DEFAULT_BREAKTHROUGH_GRADE;
    private static volatile List<Double> breakthroughProficiency = DEFAULT_BREAKTHROUGH_PROFICIENCY;
    private static volatile List<Double> comprehensionInternal = DEFAULT_COMPREHENSION_INTERNAL;
    private static volatile List<Double> comprehensionMartial = DEFAULT_COMPREHENSION_MARTIAL;
    private static volatile double learningPerComprehension = DEFAULT_LEARNING_PER_COMPREHENSION;
    private static volatile double learningOffset = DEFAULT_LEARNING_OFFSET;
    private static volatile List<String> issues = List.of();

    public static List<Double> thresholds(GongfaType type, GongfaGrade grade) {
        List<Double> value = thresholds.get(type).get(grade);
        return value != null ? value : FALLBACK;
    }

    public static double manualStudyBase() {
        return manualStudyBase;
    }

    public static double manualStudyExp(GongfaGrade grade) {
        return manualStudyBase * (grade.ordinal() + 1);
    }

    public static double breakthroughGradeBonus(GongfaGrade grade) {
        return valueAt(breakthroughGrade, grade.ordinal(), 0.0D);
    }

    public static double breakthroughProficiencyBonus(int proficiency) {
        return valueAt(breakthroughProficiency, proficiency, 0.0D);
    }

    public static double proficiencyComprehensionBonus(GongfaType type, int targetLevel) {
        if (type == GongfaType.EXTERNAL) {
            return 0.0D;
        }
        List<Double> values = type == GongfaType.INTERNAL ? comprehensionInternal : comprehensionMartial;
        return valueAt(values, targetLevel, 0.0D);
    }

    public static List<Double> comprehensionRequirements(GongfaType type, double base) {
        if (type == GongfaType.EXTERNAL) {
            return List.of(0.0D, 0.0D, 0.0D, 0.0D);
        }
        List<Double> values = type == GongfaType.INTERNAL ? comprehensionInternal : comprehensionMartial;
        List<Double> result = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            result.add(Math.max(0.0D, base + valueAt(values, i, 0.0D)));
        }
        return List.copyOf(result);
    }

    public static int learningLimit(double comprehension) {
        double value = comprehension * learningPerComprehension + learningOffset;
        if (!Double.isFinite(value) || value <= 0.0D) {
            return 0;
        }
        return (int) Math.floor(value);
    }

    private static double valueAt(List<Double> values, int index, double fallback) {
        if (values.isEmpty()) {
            return fallback;
        }
        int clamped = Math.max(0, Math.min(values.size() - 1, index));
        Double value = values.get(clamped);
        return value == null ? fallback : Math.max(0.0D, value);
    }

    public static List<String> issues() {
        return issues;
    }

    public static void reset() {
        thresholds = DEFAULTS;
        manualStudyBase = DEFAULT_MANUAL_STUDY_BASE;
        breakthroughGrade = DEFAULT_BREAKTHROUGH_GRADE;
        breakthroughProficiency = DEFAULT_BREAKTHROUGH_PROFICIENCY;
        comprehensionInternal = DEFAULT_COMPREHENSION_INTERNAL;
        comprehensionMartial = DEFAULT_COMPREHENSION_MARTIAL;
        learningPerComprehension = DEFAULT_LEARNING_PER_COMPREHENSION;
        learningOffset = DEFAULT_LEARNING_OFFSET;
        issues = List.of();
    }

    public static List<String> load(JsonElement element) {
        List<String> problems = new ArrayList<>();
        if (element == null || !element.isJsonObject()) {
            thresholds = DEFAULTS;
            manualStudyBase = DEFAULT_MANUAL_STUDY_BASE;
            breakthroughGrade = DEFAULT_BREAKTHROUGH_GRADE;
            breakthroughProficiency = DEFAULT_BREAKTHROUGH_PROFICIENCY;
            comprehensionInternal = DEFAULT_COMPREHENSION_INTERNAL;
            comprehensionMartial = DEFAULT_COMPREHENSION_MARTIAL;
            learningPerComprehension = DEFAULT_LEARNING_PER_COMPREHENSION;
            learningOffset = DEFAULT_LEARNING_OFFSET;
            issues = List.of("熟练度阈值配置必须是 JSON 对象");
            return issues;
        }

        Map<GongfaType, Map<GongfaGrade, List<Double>>> loaded = empty();
        JsonObject root = element.getAsJsonObject();
        JsonElement studyBaseElement = root.get("manual_study_base");
        double loadedStudyBase = DEFAULT_MANUAL_STUDY_BASE;
        if (studyBaseElement != null) {
            if (studyBaseElement.isJsonPrimitive()) {
                loadedStudyBase = Math.max(0.0D,
                        WudaoNumbers.finite(studyBaseElement.getAsDouble(), DEFAULT_MANUAL_STUDY_BASE));
            } else {
                problems.add("manual_study_base 必须是数字，已使用默认值");
            }
        }
        List<Double> loadedGradeBonus = DEFAULT_BREAKTHROUGH_GRADE;
        List<Double> loadedProficiencyBonus = DEFAULT_BREAKTHROUGH_PROFICIENCY;
        JsonElement breakthroughElement = root.get("breakthrough_bonus");
        if (breakthroughElement != null && breakthroughElement.isJsonObject()) {
            JsonObject breakthrough = breakthroughElement.getAsJsonObject();
            loadedGradeBonus = parseBonusList(breakthrough.get("grade"), 6,
                    "breakthrough_bonus.grade", problems, DEFAULT_BREAKTHROUGH_GRADE);
            loadedProficiencyBonus = parseBonusList(breakthrough.get("proficiency"), 4,
                    "breakthrough_bonus.proficiency", problems, DEFAULT_BREAKTHROUGH_PROFICIENCY);
        }

        List<Double> loadedComprehensionInternal = DEFAULT_COMPREHENSION_INTERNAL;
        List<Double> loadedComprehensionMartial = DEFAULT_COMPREHENSION_MARTIAL;
        JsonElement comprehensionElement = root.get("proficiency_comprehension");
        if (comprehensionElement != null && comprehensionElement.isJsonObject()) {
            JsonObject comprehension = comprehensionElement.getAsJsonObject();
            loadedComprehensionInternal = parseBonusList(comprehension.get("internal"), 4,
                    "proficiency_comprehension.internal", problems, DEFAULT_COMPREHENSION_INTERNAL);
            loadedComprehensionMartial = parseBonusList(comprehension.get("martial"), 4,
                    "proficiency_comprehension.martial", problems, DEFAULT_COMPREHENSION_MARTIAL);
        }

        double loadedLearningPer = DEFAULT_LEARNING_PER_COMPREHENSION;
        double loadedLearningOffset = DEFAULT_LEARNING_OFFSET;
        JsonElement learningElement = root.get("learning_limit");
        if (learningElement != null && learningElement.isJsonObject()) {
            JsonObject learning = learningElement.getAsJsonObject();
            JsonElement per = learning.get("per_comprehension");
            if (per != null && per.isJsonPrimitive()) {
                loadedLearningPer = Math.max(0.0D,
                        WudaoNumbers.finite(per.getAsDouble(), DEFAULT_LEARNING_PER_COMPREHENSION));
            } else {
                problems.add("learning_limit.per_comprehension 必须是数字，已使用默认值");
            }
            JsonElement offset = learning.get("offset");
            if (offset != null && offset.isJsonPrimitive()) {
                loadedLearningOffset = WudaoNumbers.finite(offset.getAsDouble(), DEFAULT_LEARNING_OFFSET);
            } else {
                problems.add("learning_limit.offset 必须是数字，已使用默认值");
            }
        }
        for (GongfaType type : GongfaType.values()) {
            JsonElement typeElement = root.get(type.id());
            Map<GongfaGrade, List<Double>> typeDefaults = DEFAULTS.get(type);
            if (typeElement == null || !typeElement.isJsonObject()) {
                for (GongfaGrade grade : GongfaGrade.values()) {
                    loaded.get(type).put(grade, typeDefaults.get(grade));
                }
                continue;
            }
            JsonObject typeObject = typeElement.getAsJsonObject();
            for (GongfaGrade grade : GongfaGrade.values()) {
                List<Double> fallback = typeDefaults.get(grade);
                List<Double> parsed = parseThresholds(typeObject.get(grade.id()), type, grade, problems);
                loaded.get(type).put(grade, parsed != null ? parsed : fallback);
            }
        }

        for (Map<GongfaGrade, List<Double>> byGrade : loaded.values()) {
            byGrade.replaceAll((grade, value) -> List.copyOf(value));
        }
        thresholds = freeze(loaded);
        manualStudyBase = loadedStudyBase;
        breakthroughGrade = loadedGradeBonus;
        breakthroughProficiency = loadedProficiencyBonus;
        comprehensionInternal = loadedComprehensionInternal;
        comprehensionMartial = loadedComprehensionMartial;
        learningPerComprehension = loadedLearningPer;
        learningOffset = loadedLearningOffset;
        issues = List.copyOf(problems);
        if (!issues.isEmpty()) {
            for (String issue : issues) {
                WudaoMod.LOGGER.warn("熟练度阈值配置：{}", issue);
            }
        }
        return issues;
    }

    private static List<Double> parseThresholds(JsonElement element, GongfaType type,
                                                GongfaGrade grade, List<String> problems) {
        if (element == null) {
            return null;
        }
        if (!element.isJsonArray()) {
            problems.add(type.id() + "." + grade.id() + " 必须是 4 段数组，已使用默认值");
            return null;
        }
        List<Double> values = new ArrayList<>(4);
        for (JsonElement value : element.getAsJsonArray()) {
            if (!value.isJsonPrimitive()) {
                problems.add(type.id() + "." + grade.id() + " 含非数字项，已使用默认值");
                return null;
            }
            values.add(Math.max(0.0D,
                    WudaoNumbers.finite(value.getAsDouble(), 0.0D)));
        }
        if (values.size() != 4) {
            problems.add(type.id() + "." + grade.id() + " 必须是 4 段，已使用默认值");
            return null;
        }
        values.set(0, 0.0D);
        if (!strictlyIncreasing(values)) {
            problems.add(type.id() + "." + grade.id() + " 必须严格递增，已使用默认值");
            return null;
        }
        return List.copyOf(values);
    }

    private static boolean strictlyIncreasing(List<Double> values) {
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) <= values.get(i - 1)) {
                return false;
            }
        }
        return true;
    }

    private static List<Double> parseBonusList(JsonElement element, int length, String key,
                                               List<String> problems, List<Double> fallback) {
        if (element == null || !element.isJsonArray()) {
            return fallback;
        }
        List<Double> values = new ArrayList<>(length);
        for (JsonElement value : element.getAsJsonArray()) {
            if (!value.isJsonPrimitive()) {
                problems.add(key + " 含非数字项，已使用默认值");
                return fallback;
            }
            values.add(Math.max(0.0D,
                    WudaoNumbers.finite(value.getAsDouble(), 0.0D)));
        }
        if (values.size() != length) {
            problems.add(key + " 必须是 " + length + " 段，已使用默认值");
            return fallback;
        }
        return List.copyOf(values);
    }

    private static Map<GongfaType, Map<GongfaGrade, List<Double>>> empty() {
        Map<GongfaType, Map<GongfaGrade, List<Double>>> map = new EnumMap<>(GongfaType.class);
        for (GongfaType type : GongfaType.values()) {
            map.put(type, new EnumMap<>(GongfaGrade.class));
        }
        return map;
    }

    private static Map<GongfaType, Map<GongfaGrade, List<Double>>> freeze(
            Map<GongfaType, Map<GongfaGrade, List<Double>>> source) {
        Map<GongfaType, Map<GongfaGrade, List<Double>>> frozen = new EnumMap<>(GongfaType.class);
        for (GongfaType type : GongfaType.values()) {
            frozen.put(type, Collections.unmodifiableMap(new EnumMap<>(source.get(type))));
        }
        return Collections.unmodifiableMap(frozen);
    }

    private static Map<GongfaType, Map<GongfaGrade, List<Double>>> defaults() {
        Map<GongfaType, Map<GongfaGrade, List<Double>>> map = empty();
        put(map, GongfaType.INTERNAL,
                thresholds(140, 700, 2800),
                thresholds(200, 1000, 3800),
                thresholds(300, 1500, 5200),
                thresholds(450, 2200, 7500),
                thresholds(650, 3200, 10000),
                thresholds(900, 4500, 14000));
        put(map, GongfaType.EXTERNAL,
                thresholds(100, 500, 2000),
                thresholds(150, 750, 2800),
                thresholds(220, 1100, 4000),
                thresholds(320, 1600, 5500),
                thresholds(480, 2400, 8000),
                thresholds(720, 3600, 12000));
        put(map, GongfaType.MARTIAL,
                thresholds(80, 400, 1600),
                thresholds(120, 600, 2200),
                thresholds(180, 900, 3200),
                thresholds(260, 1300, 4500),
                thresholds(380, 1900, 6500),
                thresholds(560, 2800, 9500));
        return freeze(map);
    }

    private static void put(Map<GongfaType, Map<GongfaGrade, List<Double>>> map, GongfaType type,
                            List<Double> unranked, List<Double> third, List<Double> second,
                            List<Double> first, List<Double> top, List<Double> divine) {
        Map<GongfaGrade, List<Double>> grades = map.get(type);
        grades.put(GongfaGrade.UNRANKED, List.copyOf(unranked));
        grades.put(GongfaGrade.THIRD, List.copyOf(third));
        grades.put(GongfaGrade.SECOND, List.copyOf(second));
        grades.put(GongfaGrade.FIRST, List.copyOf(first));
        grades.put(GongfaGrade.TOP, List.copyOf(top));
        grades.put(GongfaGrade.DIVINE, List.copyOf(divine));
    }

    private static List<Double> thresholds(double second, double third, double fourth) {
        return List.of(0.0D, second, third, fourth);
    }

    private GongfaProficiencyConfig() {
    }
}
