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
        List<Double> proficiencyExp,
        List<Map<String, Double>> bonuses,
        @Nullable ResourceLocation prerequisite,
        @Nullable MartialData martial
) {
    public GongfaDefinition {
        proficiencyExp = List.copyOf(proficiencyExp);
        bonuses = bonuses.stream().map(Map::copyOf).toList();
    }

    public record GongfaRequirements(int realm, double comprehension) {
    }

    public int maxProficiency() {
        return GongfaProficiency.MAX_INDEX;
    }

    public double threshold(int index) {
        if (proficiencyExp.isEmpty()) {
            return 0.0D;
        }
        int clamped = Math.max(0, Math.min(proficiencyExp.size() - 1, index));
        return proficiencyExp.get(clamped);
    }

    public Map<String, Double> bonusFor(int proficiency) {
        if (proficiency < 0 || proficiency >= bonuses.size()) {
            return Map.of();
        }
        return bonuses.get(proficiency);
    }
}