package com.lisheng.wudao.gongfa;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum GongfaGrade {
    UNRANKED("unranked", 0xFF9E9E9E, ChatFormatting.GRAY),
    THIRD("third", 0xFF66BB6A, ChatFormatting.GREEN),
    SECOND("second", 0xFF42A5F5, ChatFormatting.BLUE),
    FIRST("first", 0xFFAB47BC, ChatFormatting.LIGHT_PURPLE),
    TOP("top", 0xFFFFA726, ChatFormatting.GOLD),
    DIVINE("divine", 0xFFFF5252, ChatFormatting.RED);

    private final String id;
    private final int color;
    private final ChatFormatting formatting;

    GongfaGrade(String id, int color, ChatFormatting formatting) {
        this.id = id;
        this.color = color;
        this.formatting = formatting;
    }

    public String id() {
        return id;
    }

    public int color() {
        return color;
    }

    public ChatFormatting formatting() {
        return formatting;
    }

    public Component displayName() {
        return Component.translatable("wudao.grade." + id);
    }

    @Nullable
    public static GongfaGrade byId(String id) {
        for (GongfaGrade grade : values()) {
            if (grade.id.equals(id)) {
                return grade;
            }
        }
        return null;
    }
}