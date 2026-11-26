package com.lisheng.wudao.realm;

import net.minecraft.network.chat.Component;

public record RealmIdentity(int stage, RealmTier tier, String sub, String nameKey) {
    public Component displayName() {
        return Component.translatable(nameKey);
    }
}