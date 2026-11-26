package com.lisheng.wudao.gongfa;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum GongfaType {
    INTERNAL("internal", 0xFF4FC3F7),
    EXTERNAL("external", 0xFFFFB74D),
    MARTIAL("martial", 0xFFFF6B6B);

    private final String id;
    private final int color;

    GongfaType(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String id() {
        return id;
    }

    public int color() {
        return color;
    }

    public Component displayName() {
        return Component.translatable("wudao.gongfa.type." + id);
    }

    @Nullable
    public static GongfaType byId(String id) {
        for (GongfaType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}