package com.lisheng.wudao.martial;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum MartialWeaponType {
    UNARMED("unarmed"),
    AXE("axe"),
    SWORD("sword"),
    MACE("mace"),
    TRIDENT("trident"),
    RANGED("ranged");

    private final String id;

    MartialWeaponType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public Component displayName() {
        return Component.translatable("wudao.martial.weapon." + id);
    }

    @Nullable
    public static MartialWeaponType byId(String id) {
        for (MartialWeaponType type : values()) {
            if (type.id.equals(id)) {
                return type;
            }
        }
        return null;
    }
}