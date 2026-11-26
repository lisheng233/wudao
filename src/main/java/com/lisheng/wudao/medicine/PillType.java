package com.lisheng.wudao.medicine;

import net.minecraft.network.chat.Component;

public enum PillType {
    LIAOSHANG("liaoshang_dan"),
    HUICHUN("huichun_dan"),
    JUQI("juqi_dan"),
    PEIYUAN("peiyuan_dan"),
    POJING("pojing_dan"),
    CUIGU("cuigu_dan"),
    LIANTI("lianti_dan"),
    XISUI("xisui_dan");

    private final String id;

    PillType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public Component displayName() {
        return Component.translatable("item.wudao." + id);
    }

    public String descriptionKey() {
        return "wudao.pill.effect." + id;
    }
}