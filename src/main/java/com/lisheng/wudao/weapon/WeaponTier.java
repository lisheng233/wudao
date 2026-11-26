package com.lisheng.wudao.weapon;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public enum WeaponTier implements Tier {
    FAN_TIE("fan_tie", 250, 5.0F, 2.0F, 14, 1.00D),
    JING_GANG("jing_gang", 600, 6.0F, 4.0F, 18, 1.25D),
    XUAN_TIE("xuan_tie", 1200, 7.0F, 6.0F, 22, 1.50D),
    HAN_TIE("han_tie", 1800, 8.0F, 8.0F, 25, 1.75D),
    YUN_TIE("yun_tie", 2400, 9.0F, 10.0F, 30, 2.00D);

    private final String id;
    private final int uses;
    private final float speed;
    private final float attackDamageBonus;
    private final int enchantmentValue;
    private final double skillMultiplier;
    private final Supplier<Ingredient> repairIngredient = () -> Ingredient.of(Items.IRON_INGOT);

    WeaponTier(String id, int uses, float speed, float attackDamageBonus, int enchantmentValue,
               double skillMultiplier) {
        this.id = id;
        this.uses = uses;
        this.speed = speed;
        this.attackDamageBonus = attackDamageBonus;
        this.enchantmentValue = enchantmentValue;
        this.skillMultiplier = skillMultiplier;
    }

    public String id() {
        return id;
    }

    public double skillMultiplier() {
        return skillMultiplier;
    }

    public Component displayName() {
        return Component.translatable("wudao.weapon.tier." + id);
    }

    @Override
    public int getUses() {
        return uses;
    }

    @Override
    public float getSpeed() {
        return speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return attackDamageBonus;
    }

    @Override
    public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
        return BlockTags.INCORRECT_FOR_IRON_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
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