package com.lisheng.wudao.weapon;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class MartialAxeItem extends AxeItem implements MartialWeapon {
    private final WeaponCategory category;
    private final WeaponTier tier;

    public MartialAxeItem(WeaponCategory category, WeaponTier tier, Properties properties) {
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
        return DiggerItem.createAttributes(tier, category.attackDamage(), category.attackSpeed());
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return tier.getUses();
    }
}