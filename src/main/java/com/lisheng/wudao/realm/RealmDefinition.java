package com.lisheng.wudao.realm;

import org.jetbrains.annotations.Nullable;

public record RealmDefinition(RealmIdentity identity, double neiliMax, double neiliRegen,
                              double comprehension, double trainingGain,
                              @Nullable Breakthrough breakthrough) {
    public record Breakthrough(double cultivation, double chance, double neiliCost) {
    }

    public int stage() {
        return identity.stage();
    }

    public boolean canBreakthrough() {
        return breakthrough != null;
    }

    public double breakthroughCultivation() {
        return breakthrough == null ? 0.0D : breakthrough.cultivation();
    }
}