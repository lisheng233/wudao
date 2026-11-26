package com.lisheng.wudao.martial;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum MartialEffect {
    STRIKE("strike"),
    SWEEP("sweep"),
    PROJECTILE("projectile"),
    PIERCE("pierce"),
    SMASH("smash");

    private final String id;

    MartialEffect(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public Component displayName() {
        return Component.translatable("wudao.martial.effect." + id);
    }

    @Nullable
    public static MartialEffect byId(String id) {
        for (MartialEffect effect : values()) {
            if (effect.id.equals(id)) {
                return effect;
            }
        }
        return null;
    }
}