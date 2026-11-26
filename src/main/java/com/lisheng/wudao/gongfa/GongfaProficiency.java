package com.lisheng.wudao.gongfa;

import net.minecraft.network.chat.Component;

public enum GongfaProficiency {
    RUDIMENTARY("rudimentary", 0),
    ADEPT("adept", 1),
    PEAK("peak", 2),
    RETURN_TO_ORIGIN("return_to_origin", 3);

    public static final int MAX_INDEX = 3;

    private final String id;
    private final int index;

    GongfaProficiency(String id, int index) {
        this.id = id;
        this.index = index;
    }

    public String id() {
        return id;
    }

    public int index() {
        return index;
    }

    public Component displayName() {
        return Component.translatable("wudao.proficiency." + id);
    }

    public static GongfaProficiency byIndex(int index) {
        int clamped = Math.max(0, Math.min(MAX_INDEX, index));
        return values()[clamped];
    }
}