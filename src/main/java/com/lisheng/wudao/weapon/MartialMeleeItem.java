package com.lisheng.wudao.weapon;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;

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

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return getDefaultAttributeModifiers();
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return SwordItem.createAttributes(tier, category.attackDamage(), category.attackSpeed());
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return tier.getUses();
    }
}