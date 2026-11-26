package com.lisheng.wudao.medicine;

import net.minecraft.network.chat.Component;

public enum PillQuality {
    INFERIOR("inferior", 0, 0xFF9E9E9E),
    NORMAL("normal", 1, 0xFF66BB6A),
    FINE("fine", 2, 0xFF42A5F5),
    SUPREME("supreme", 3, 0xFFFFB300);

    private final String id;
    private final int index;
    private final int color;

    PillQuality(String id, int index, int color) {
        this.id = id;
        this.index = index;
        this.color = color;
    }

    public String id() {
        return id;
    }

    public int index() {
        return index;
    }

    public int color() {
        return color;
    }

    public Component displayName() {
        return Component.translatable("wudao.quality." + id);
    }

    public static PillQuality byIndex(int index) {
        int clamped = Math.max(0, Math.min(3, index));
        return values()[clamped];
    }
}