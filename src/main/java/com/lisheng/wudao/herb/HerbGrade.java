package com.lisheng.wudao.herb;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public enum HerbGrade {
    FAN("fan", 0, ChatFormatting.GRAY),
    XIA("xia", 50, ChatFormatting.GREEN),
    ZHONG("zhong", 200, ChatFormatting.BLUE),
    SHANG("shang", 500, ChatFormatting.LIGHT_PURPLE),
    JI("ji", 1000, ChatFormatting.GOLD);

    private final String id;
    private final int minYears;
    private final ChatFormatting formatting;

    HerbGrade(String id, int minYears, ChatFormatting formatting) {
        this.id = id;
        this.minYears = minYears;
        this.formatting = formatting;
    }

    public String id() {
        return id;
    }

    public int minYears() {
        return minYears;
    }

    public ChatFormatting formatting() {
        return formatting;
    }

    public Component displayName() {
        return Component.translatable("wudao.herb.grade." + id);
    }

    public static HerbGrade fromYears(int years) {
        HerbGrade result = FAN;
        for (HerbGrade grade : values()) {
            if (years >= grade.minYears) {
                result = grade;
            }
        }
        return result;
    }
}