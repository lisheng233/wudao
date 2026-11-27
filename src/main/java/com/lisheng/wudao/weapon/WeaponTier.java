package com.lisheng.wudao.weapon;

import com.lisheng.wudao.init.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public enum WeaponTier implements Tier {
    JING_GANG("jing_gang", 600, 6.0F, 4.0F, 18, 1.25D),
    XUAN_TIE("xuan_tie", 1200, 7.0F, 6.0F, 22, 1.50D),
    HAN_TIE("han_tie", 1800, 8.0F, 8.0F, 25, 1.75D),
    YUN_TIE("yun_tie", 2400, 9.0F, 10.0F, 30, 2.00D);

    private final String id;
    private final int uses;
    private final float speed;
    private final float attackDamageBonus;
    private final int enchantmentValue;
    private final double multiplier;
    private final Supplier<Ingredient> repairIngredient = () -> Ingredient.of(switch (this) {
        case JING_GANG -> ModItems.STEEL_INGOT.get();
        case XUAN_TIE -> ModItems.XUAN_IRON_INGOT.get();
        case HAN_TIE -> ModItems.COLD_IRON_INGOT.get();
        case YUN_TIE -> ModItems.METEOR_IRON_INGOT.get();
    });

    WeaponTier(String id, int uses, float speed, float attackDamageBonus, int enchantmentValue,
               double multiplier) {
        this.id = id;
        this.uses = uses;
        this.speed = speed;
        this.attackDamageBonus = attackDamageBonus;
        this.enchantmentValue = enchantmentValue;
        this.multiplier = multiplier;
    }

    public String id() {
        return id;
    }

    public double multiplier() {
        return multiplier;
    }

    public Component displayName() {
        return Component.translatable("wudao.weapon.tier." + id);
    }

    @Override
    public int getUses() {
        return (int) WeaponTable.durability(id(), uses);
    }

    @Override
    public float getSpeed() {
        return (float) WeaponTable.miningSpeed(id(), speed);
    }

    @Override
    public float getAttackDamageBonus() {
        return (float) WeaponTable.attackDamageBonus(id(), attackDamageBonus);
    }

    @Override
    public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
        return BlockTags.INCORRECT_FOR_IRON_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
        return (int) WeaponTable.enchantmentValue(id(), enchantmentValue);
    }

    @Override
    public Ingredient getRepairIngredient() {
        return WeaponTable.repairIngredient(id(), repairIngredient);
    }

    public static WeaponTier byId(String id) {
        for (WeaponTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return null;
    }
}