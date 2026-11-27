package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> REGISTRY =
            DeferredRegister.create(BuiltInRegistries.ARMOR_MATERIAL, WudaoMod.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> WEIGHTED =
            REGISTRY.register("weighted", () -> create(2, 2, 0, 0, 0.0F, 0.0F, 8,
                    SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER), "weighted"));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> GUARD =
            REGISTRY.register("guard", () -> create(5, 4, 1, 2, 1.0F, 0.05F, 12,
                    SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.STEEL_INGOT.get()), "guard"));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> XUAN_TIE =
            REGISTRY.register("xuan_tie", () -> create(6, 5, 2, 2, 2.0F, 0.05F, 15,
                    SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.XUAN_IRON_INGOT.get()), "xuan_tie"));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COLD_TIE =
            REGISTRY.register("cold_tie", () -> create(7, 6, 3, 3, 2.5F, 0.10F, 18,
                    SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.COLD_IRON_INGOT.get()), "cold_tie"));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> YUN_TIE =
            REGISTRY.register("yun_tie", () -> create(8, 7, 3, 3, 3.0F, 0.10F, 25,
                    SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(ModItems.METEOR_IRON_INGOT.get()), "yun_tie"));

    private static ArmorMaterial create(int chest, int legs, int boots, int helmet, float toughness,
                                        float knockbackResistance, int enchantmentValue,
                                        net.minecraft.core.Holder<SoundEvent> equipSound,
                                        Supplier<Ingredient> repairIngredient, String layerName) {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.CHESTPLATE, chest);
        defense.put(ArmorItem.Type.LEGGINGS, legs);
        defense.put(ArmorItem.Type.BOOTS, boots);
        defense.put(ArmorItem.Type.HELMET, helmet);
        defense.put(ArmorItem.Type.BODY, chest);
        return new ArmorMaterial(defense, enchantmentValue, equipSound, repairIngredient,
                List.of(new ArmorMaterial.Layer(WudaoMod.id(layerName))), toughness, knockbackResistance);
    }

    private ModArmorMaterials() {
    }
}