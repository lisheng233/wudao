package com.lisheng.wudao.gongfa;

import org.jetbrains.annotations.Nullable;

public final class BreakthroughChance {
    public static double compute(double baseChance, double comprehension,
                                 @Nullable GongfaDefinition internal, int proficiency,
                                 double extraBonus) {
        double chance = baseChance
                + Math.max(0.0D, comprehension - 1.0D) * 0.02D
                + Math.max(0.0D, extraBonus);
        if (internal != null && internal.type() == GongfaType.INTERNAL) {
            chance += GongfaProficiencyConfig.breakthroughGradeBonus(internal.grade());
            chance += GongfaProficiencyConfig.breakthroughProficiencyBonus(proficiency);
        }
        return Math.max(0.01D, Math.min(1.0D, chance));
    }

    private BreakthroughChance() {
    }
}