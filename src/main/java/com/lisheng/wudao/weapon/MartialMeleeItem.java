package com.lisheng.wudao.weapon;

import net.minecraft.world.item.SwordItem;

public class MartialMeleeItem extends SwordItem implements MartialWeapon {
    private final WeaponCategory category;
    private final WeaponTier tier;

    public MartialMeleeItem(WeaponCategory category, WeaponTier tier, Properties properties) {
        super(tier, properties);
        this.category = category;
        this.tier = tier;
    }

    @Override
    public WeaponCategory weaponCategory() {
        return category;
    }

    @Override
    public WeaponTier weaponTier() {
        return tier;
    }
}