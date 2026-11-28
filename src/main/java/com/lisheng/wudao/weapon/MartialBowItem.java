package com.lisheng.wudao.weapon;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class MartialBowItem extends BowItem implements MartialWeapon {
    private final WeaponCategory category;
    private final WeaponTier tier;

    public MartialBowItem(WeaponCategory category, WeaponTier tier, Properties properties) {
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
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return tier.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return tier.getRepairIngredient().test(repair);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return tier.getUses();
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity,
                                   float inaccuracy, float angle, @Nullable LivingEntity target) {
        double intendedSpeed = velocity * WeaponTable.arrowVelocityMultiplier(tier);
        double cappedSpeed = WeaponTable.capArrowSpeed(intendedSpeed);
        super.shootProjectile(shooter, projectile, index, (float) cappedSpeed, inaccuracy, angle, target);
        if (projectile instanceof AbstractArrow arrow) {
            arrow.setBaseDamage(WeaponTable.VANILLA_ARROW_BASE_DAMAGE
                    * intendedSpeed / cappedSpeed);
            arrow.setCritArrow(false);
        }
    }
}
