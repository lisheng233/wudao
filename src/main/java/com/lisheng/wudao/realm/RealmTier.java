package com.lisheng.wudao.realm;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum RealmTier {
    ORDINARY("ordinary", 0xFF9E9E9E),
    MINGJIN("mingjin", 0xFFFFFFFF),
    ANJIN("anjin", 0xFFF7D774),
    HUAJIN("huajin", 0xFFFFB74D),
    BAODAN("baodan", 0xFF4FC3F7),
    NEIGANG("neigang", 0xFFBA68C8),
    WAIGANG("waigang", 0xFFE57373),
    JIANSHEN("jianshen", 0xFFFFD700);

    private final String id;
    private final int color;

    RealmTier(String id, int color) {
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
        return Component.translatable("wudao.realm.tier." + id);
    }

    @Nullable
    public static RealmTier byId(String id) {
        for (RealmTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return null;
    }
}