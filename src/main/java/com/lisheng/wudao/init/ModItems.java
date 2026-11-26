package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.TrainingGuardItem;
import com.lisheng.wudao.auxiliary.WeightGearItem;
import com.lisheng.wudao.herb.HerbItem;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.item.GongfaManualItem;
import com.lisheng.wudao.item.WudaoGuideItem;
import com.lisheng.wudao.medicine.PillItem;
import com.lisheng.wudao.medicine.PillType;
import com.lisheng.wudao.weapon.MartialBowItem;
import com.lisheng.wudao.weapon.MartialCrossbowItem;
import com.lisheng.wudao.weapon.MartialMeleeItem;
import com.lisheng.wudao.weapon.WeaponCategory;
import com.lisheng.wudao.weapon.WeaponTier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(WudaoMod.MOD_ID);

    public static final DeferredItem<WudaoGuideItem> WUDAO_MANUAL = REGISTRY.registerItem(
            "wudao_manual", WudaoGuideItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<GongfaManualItem> MANUAL = REGISTRY.registerItem(
            "manual", GongfaManualItem::new, new Item.Properties().stacksTo(16));

    public static final DeferredItem<Item> STEEL_INGOT = REGISTRY.registerSimpleItem(
            "steel_ingot", new Item.Properties());
    public static final DeferredItem<Item> XUAN_IRON_INGOT = REGISTRY.registerSimpleItem(
            "xuan_iron_ingot", new Item.Properties());
    public static final DeferredItem<Item> COLD_IRON_INGOT = REGISTRY.registerSimpleItem(
            "cold_iron_ingot", new Item.Properties());
    public static final DeferredItem<Item> METEOR_IRON_INGOT = REGISTRY.registerSimpleItem(
            "meteor_iron_ingot", new Item.Properties());

    public static final Map<HerbSpecies, DeferredItem<HerbItem>> HERBS = new EnumMap<>(HerbSpecies.class);

    static {
        for (HerbSpecies species : HerbSpecies.values()) {
            HERBS.put(species, REGISTRY.registerItem(species.id(), properties -> new HerbItem(species, properties),
                    new Item.Properties()));
        }
    }

    public static final DeferredItem<Item> MEDICINE_SLAG = REGISTRY.registerSimpleItem(
            "medicine_slag", new Item.Properties());

    public static final DeferredItem<BlockItem> MEDICINE_CAULDRON =
            REGISTRY.registerSimpleBlockItem(ModBlocks.MEDICINE_CAULDRON);
    public static final DeferredItem<BlockItem> HERBAL_BATH =
            REGISTRY.registerSimpleBlockItem(ModBlocks.HERBAL_BATH);

    public static final DeferredItem<WeightGearItem> WEIGHTED_VEST = REGISTRY.registerItem(
            "weighted_vest",
            properties -> new WeightGearItem(ModArmorMaterials.WEIGHTED, ArmorItem.Type.CHESTPLATE,
                    WeightGearItem.Kind.VEST, properties),
            new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(10)));
    public static final DeferredItem<WeightGearItem> WEIGHTED_LEGGINGS = REGISTRY.registerItem(
            "weighted_leggings",
            properties -> new WeightGearItem(ModArmorMaterials.WEIGHTED, ArmorItem.Type.LEGGINGS,
                    WeightGearItem.Kind.LEGGINGS, properties),
            new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(10)));
    public static final DeferredItem<TrainingGuardItem> GUARD_CHEST = REGISTRY.registerItem(
            "guard_chest",
            properties -> new TrainingGuardItem(ModArmorMaterials.GUARD, ArmorItem.Type.CHESTPLATE, properties),
            new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(15)));
    public static final DeferredItem<TrainingGuardItem> GUARD_LEGS = REGISTRY.registerItem(
            "guard_legs",
            properties -> new TrainingGuardItem(ModArmorMaterials.GUARD, ArmorItem.Type.LEGGINGS, properties),
            new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(15)));

    public static final DeferredItem<DeferredSpawnEggItem> WANDERER_SPAWN_EGG =
            REGISTRY.register("wanderer_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.WANDERER, 0xC9B28B, 0x394B59, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TRAINER_SPAWN_EGG =
            REGISTRY.register("trainer_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.TRAINER, 0xE8E2D0, 0x8C6B3F, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BANDIT_SPAWN_EGG =
            REGISTRY.register("bandit_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.BANDIT, 0x4A1E1E, 0xB33A2E, new Item.Properties()));

    public static final Map<PillType, DeferredItem<PillItem>> PILLS = new EnumMap<>(PillType.class);

    static {
        for (PillType type : PillType.values()) {
            PILLS.put(type, REGISTRY.registerItem(type.id(), properties -> new PillItem(type, properties),
                    new Item.Properties().stacksTo(16)));
        }
    }

    public static final Map<String, DeferredItem<? extends Item>> WEAPONS = new LinkedHashMap<>();

    static {
        for (WeaponTier tier : WeaponTier.values()) {
            for (WeaponCategory category : WeaponCategory.values()) {
                String id = tier.id() + "_" + category.id();
                DeferredItem<? extends Item> item;
                if (category.kind() == WeaponCategory.WeaponKind.MELEE) {
                    Item.Properties properties = new Item.Properties().attributes(
                            SwordItem.createAttributes(tier, category.attackDamage(), category.attackSpeed()));
                    item = REGISTRY.registerItem(id,
                            props -> new MartialMeleeItem(category, tier, props), properties);
                } else if (category.kind() == WeaponCategory.WeaponKind.BOW) {
                    Item.Properties properties = new Item.Properties().durability(tier.getUses());
                    item = REGISTRY.registerItem(id,
                            props -> new MartialBowItem(category, tier, props), properties);
                } else {
                    Item.Properties properties = new Item.Properties().durability(tier.getUses());
                    item = REGISTRY.registerItem(id,
                            props -> new MartialCrossbowItem(category, tier, props), properties);
                }
                WEAPONS.put(id, item);
            }
        }
    }

    private ModItems() {
    }
}