package com.lisheng.wudao.npc;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum NpcType {
    WANDERER("wanderer"),
    TRAINER("trainer"),
    BANDIT("bandit"),
    BOSS("boss");

    private final String id;

    NpcType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public Component displayName() {
        return Component.translatable("wudao.npc.type." + id);
    }

    @Nullable
    public static NpcType byId(String id) {
        for (NpcType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}
