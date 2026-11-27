package com.lisheng.wudao.weapon;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class MartialArmorItem extends ArmorItem {
    private final String materialId;
    private final int defaultDurability;

    public MartialArmorItem(Holder<ArmorMaterial> material, ArmorItem.Type type, String materialId,
                            int defaultDurability, Properties properties) {
        super(material, type, properties);
        this.materialId = materialId;
        this.defaultDurability = defaultDurability;
    }

    public String materialId() {
        return materialId;
    }

    @Override
    public int getDefense() {
        return ArmorTable.defense(materialId, getType(), super.getDefense());
    }

    @Override
    public float getToughness() {
        return ArmorTable.toughness(materialId, getType(), super.getToughness());
    }

    @Override
    public int getEnchantmentValue() {
        return ArmorTable.enchantmentValue(materialId, super.getEnchantmentValue());
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return ArmorTable.repairIngredient(materialId,
                () -> material.value().repairIngredient().get()).test(repair);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return ArmorTable.durability(materialId, getType(), defaultDurability);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return getDefaultAttributeModifiers();
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(getEquipmentSlot());
        int defense = getDefense();
        if (defense != 0) {
            builder.add(Attributes.ARMOR, modifier("armor", defense), slot);
        }
        float toughness = getToughness();
        if (toughness != 0.0F) {
            builder.add(Attributes.ARMOR_TOUGHNESS, modifier("toughness", toughness), slot);
        }
        float knockback = ArmorTable.knockbackResistance(materialId, getType(),
                material.value().knockbackResistance());
        if (knockback != 0.0F) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE, modifier("knockback", knockback), slot);
        }
        return builder.build();
    }

    private AttributeModifier modifier(String kind, double value) {
        return new AttributeModifier(WudaoMod.id("armor_" + materialId + "_" + getType().getName() + "_" + kind),
                value, AttributeModifier.Operation.ADD_VALUE);
    }
}