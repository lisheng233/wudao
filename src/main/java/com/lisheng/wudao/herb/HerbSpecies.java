package com.lisheng.wudao.herb;

import org.jetbrains.annotations.Nullable;

public enum HerbSpecies {
    HUANGQI("huangqi", 10, 100),
    DANGGUI("danggui", 10, 100),
    GOUQI("gouqi", 10, 100),
    RENSHEN("renshen", 50, 500),
    HESHOUWU("heshouwu", 50, 500),
    LINGZHI("lingzhi", 100, 1000),
    XUELIAN("xuelian", 300, 1500),
    XUESHEN("xueshen", 500, 2000);

    private final String id;
    private final int baseYears;
    private final int maxYears;

    HerbSpecies(String id, int baseYears, int maxYears) {
        this.id = id;
        this.baseYears = baseYears;
        this.maxYears = maxYears;
    }

    public String id() {
        return id;
    }

    public int baseYears() {
        return baseYears;
    }

    public int maxYears() {
        return maxYears;
    }

    public String nameKey() {
        return "item.wudao." + id;
    }

    public int yearsForAge(int age) {
        int clamped = Math.max(0, Math.min(4, age));
        double raw = baseYears + (maxYears - baseYears) * clamped / 4.0D;
        return Math.max(baseYears, (int) Math.round(raw / 10.0D) * 10);
    }

    @Nullable
    public static HerbSpecies byId(String id) {
        for (HerbSpecies species : values()) {
            if (species.id.equals(id)) {
                return species;
            }
        }
        return null;
    }

    public static HerbSpecies byIndex(int index) {
        int clamped = Math.max(0, Math.min(values().length - 1, index));
        return values()[clamped];
    }

    public static int count() {
        return values().length;
    }
}