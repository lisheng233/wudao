package com.lisheng.wudao.weapon;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import org.jetbrains.annotations.Nullable;

public class MartialCrossbowItem extends CrossbowItem implements MartialWeapon {
    private final WeaponCategory category;
    private final WeaponTier tier;

    public MartialCrossbowItem(WeaponCategory category, WeaponTier tier, Properties properties) {
        super(properties);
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
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity,
                                   float inaccuracy, float angle, @Nullable LivingEntity target) {
        super.shootProjectile(shooter, projectile, index, velocity, inaccuracy, angle, target);
        if (projectile instanceof AbstractArrow arrow) {
            arrow.setBaseDamage(arrow.getBaseDamage() + WeaponTable.rangedDamage(tier));
        }
    }
}