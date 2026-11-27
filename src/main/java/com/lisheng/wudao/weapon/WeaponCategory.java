package com.lisheng.wudao.weapon;

import com.lisheng.wudao.martial.MartialWeaponType;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum WeaponCategory {
    AXE("axe", WeaponKind.MELEE, 7.0F, -2.6F, MartialWeaponType.AXE),
    SWORD("sword", WeaponKind.MELEE, 6.0F, -2.0F, MartialWeaponType.SWORD),
    BOW("bow", WeaponKind.BOW, 0.0F, 0.0F, MartialWeaponType.RANGED),
    CROSSBOW("crossbow", WeaponKind.CROSSBOW, 0.0F, 0.0F, MartialWeaponType.RANGED);

    private final String id;
    private final WeaponKind kind;
    private final float attackDamage;
    private final float attackSpeed;
    private final MartialWeaponType martialType;

    WeaponCategory(String id, WeaponKind kind, float attackDamage, float attackSpeed,
                   MartialWeaponType martialType) {
        this.id = id;
        this.kind = kind;
        this.attackDamage = attackDamage;
        this.attackSpeed = attackSpeed;
        this.martialType = martialType;
    }

    public String id() {
        return id;
    }

    public WeaponKind kind() {
        return kind;
    }

    public float attackDamage() {
        return (float) WeaponTable.categoryDamage(id, attackDamage);
    }

    public float attackSpeed() {
        return (float) WeaponTable.categorySpeed(id, attackSpeed);
    }

    public MartialWeaponType martialType() {
        return martialType;
    }

    public Component displayName() {
        return Component.translatable("wudao.weapon.category." + id);
    }

    @Nullable
    public static WeaponCategory byId(String id) {
        for (WeaponCategory category : values()) {
            if (category.id.equals(id)) {
                return category;
            }
        }
        return null;
    }

    public enum WeaponKind {
        MELEE,
        BOW,
        CROSSBOW
    }
}