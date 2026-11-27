package com.lisheng.wudao.gongfa;

import com.lisheng.wudao.martial.MartialData;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public record GongfaDefinition(
        ResourceLocation id,
        GongfaType type,
        GongfaGrade grade,
        String nameKey,
        String descriptionKey,
        GongfaRequirements requirements,
        double expRate,
        TeachCost teachCost,
        @Nullable List<Double> proficiencyExp,
        List<Map<String, Double>> bonuses,
        @Nullable ResourceLocation prerequisite,
        @Nullable MartialData martial
) {
    public GongfaDefinition {
        if (proficiencyExp != null) {
            proficiencyExp = List.copyOf(proficiencyExp);
        }
        bonuses = bonuses.stream().map(Map::copyOf).toList();
    }

    public record GongfaRequirements(int realm, double comprehension) {
    }

    public record TeachCost(int experience, int emeralds) {
        public TeachCost {
            experience = Math.max(0, experience);
            emeralds = Math.max(0, emeralds);
        }

        public static TeachCost defaults(GongfaType type, GongfaGrade grade) {
            int experience;
            int emeralds;
            switch (grade) {
                case UNRANKED -> {
                    experience = 30;
                    emeralds = 2;
                }
                case THIRD -> {
                    experience = 80;
                    emeralds = 4;
                }
                case SECOND -> {
                    experience = 200;
                    emeralds = 8;
                }
                case FIRST -> {
                    experience = 450;
                    emeralds = 16;
                }
                case TOP -> {
                    experience = 1000;
                    emeralds = 32;
                }
                default -> {
                    experience = 2000;
                    emeralds = 64;
                }
            }
            double experienceMultiplier = switch (type) {
                case INTERNAL -> 1.3D;
                case EXTERNAL -> 1.0D;
                case MARTIAL -> 0.8D;
            };
            double emeraldMultiplier = switch (type) {
                case INTERNAL -> 1.2D;
                case EXTERNAL -> 1.0D;
                case MARTIAL -> 0.8D;
            };
            return new TeachCost(
                    (int) Math.ceil(experience * experienceMultiplier),
                    (int) Math.ceil(emeralds * emeraldMultiplier));
        }
    }

    public int maxProficiency() {
        return GongfaProficiency.MAX_INDEX;
    }

    public List<Double> thresholds() {
        return proficiencyExp != null
                ? proficiencyExp
                : GongfaProficiencyConfig.thresholds(type, grade);
    }

    public double threshold(int index) {
        List<Double> values = thresholds();
        if (values.isEmpty()) {
            return 0.0D;
        }
        int clamped = Math.max(0, Math.min(values.size() - 1, index));
        return values.get(clamped);
    }

    public Map<String, Double> bonusFor(int proficiency) {
        if (proficiency < 0 || proficiency >= bonuses.size()) {
            return Map.of();
        }
        return bonuses.get(proficiency);
    }
}