package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.TrainingGuardItem;
import com.lisheng.wudao.auxiliary.WeightGearItem;
import com.lisheng.wudao.herb.HerbItem;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.item.GongfaManualItem;
import com.lisheng.wudao.item.UpgradeTemplateItem;
import com.lisheng.wudao.item.XuanmingTokenItem;
import com.lisheng.wudao.item.WudaoGuideItem;
import com.lisheng.wudao.medicine.DanFangItem;
import com.lisheng.wudao.medicine.PillItem;
import com.lisheng.wudao.medicine.PillType;
import com.lisheng.wudao.weapon.MartialArmorItem;
import com.lisheng.wudao.weapon.MartialAxeItem;
import com.lisheng.wudao.weapon.MartialBowItem;
import com.lisheng.wudao.weapon.MartialMeleeItem;
import com.lisheng.wudao.weapon.WeaponCategory;
import com.lisheng.wudao.weapon.WeaponTier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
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

    public static final DeferredItem<BlockItem> XUAN_IRON_ORE =
            REGISTRY.registerSimpleBlockItem(ModBlocks.XUAN_IRON_ORE);
    public static final DeferredItem<BlockItem> COLD_IRON_ORE =
            REGISTRY.registerSimpleBlockItem(ModBlocks.COLD_IRON_ORE);
    public static final DeferredItem<BlockItem> METEOR_IRON_ORE =
            REGISTRY.registerSimpleBlockItem(ModBlocks.METEOR_IRON_ORE);
    public static final DeferredItem<Item> RAW_XUAN_IRON = REGISTRY.registerSimpleItem(
            "raw_xuan_iron", new Item.Properties());
    public static final DeferredItem<Item> RAW_COLD_IRON = REGISTRY.registerSimpleItem(
            "raw_cold_iron", new Item.Properties());
    public static final DeferredItem<Item> RAW_METEOR_IRON = REGISTRY.registerSimpleItem(
            "raw_meteor_iron", new Item.Properties());

    public static final Map<HerbSpecies, DeferredItem<HerbItem>> HERBS = new EnumMap<>(HerbSpecies.class);

    static {
        for (HerbSpecies species : HerbSpecies.values()) {
            HERBS.put(species, REGISTRY.registerItem(species.id(), properties -> new HerbItem(species, properties),
                    new Item.Properties()));
        }
    }

    public static final DeferredItem<Item> MEDICINE_SLAG = REGISTRY.registerSimpleItem(
            "medicine_slag", new Item.Properties());

    public static final DeferredItem<XuanmingTokenItem> XUANMING_TOKEN = REGISTRY.registerItem(
            "xuanming_token", XuanmingTokenItem::new,
            new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE));

    public static final DeferredItem<BlockItem> ALCHEMY_FURNACE =
            REGISTRY.registerSimpleBlockItem(ModBlocks.ALCHEMY_FURNACE);
    public static final DeferredItem<BlockItem> HERBAL_BATH =
            REGISTRY.registerSimpleBlockItem(ModBlocks.HERBAL_BATH);
    public static final DeferredItem<BlockItem> XUANMING_COFFIN =
            REGISTRY.registerSimpleBlockItem(ModBlocks.XUANMING_COFFIN);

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
    public static final DeferredItem<TrainingGuardItem> GUARD_HELMET = REGISTRY.registerItem(
            "guard_helmet",
            properties -> new TrainingGuardItem(ModArmorMaterials.GUARD, ArmorItem.Type.HELMET, properties),
            new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15)));
    public static final DeferredItem<TrainingGuardItem> GUARD_CHEST = REGISTRY.registerItem(
            "guard_chest",
            properties -> new TrainingGuardItem(ModArmorMaterials.GUARD, ArmorItem.Type.CHESTPLATE, properties),
            new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(15)));
    public static final DeferredItem<TrainingGuardItem> GUARD_LEGS = REGISTRY.registerItem(
            "guard_legs",
            properties -> new TrainingGuardItem(ModArmorMaterials.GUARD, ArmorItem.Type.LEGGINGS, properties),
            new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(15)));
    public static final DeferredItem<TrainingGuardItem> GUARD_BOOTS = REGISTRY.registerItem(
            "guard_boots",
            properties -> new TrainingGuardItem(ModArmorMaterials.GUARD, ArmorItem.Type.BOOTS, properties),
            new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15)));

    public static final DeferredItem<MartialArmorItem> XUAN_TIE_HELMET = armor("xuan_tie_helmet",
            ModArmorMaterials.XUAN_TIE, ArmorItem.Type.HELMET, 20, "xuan_tie");
    public static final DeferredItem<MartialArmorItem> XUAN_TIE_CHESTPLATE = armor("xuan_tie_chestplate",
            ModArmorMaterials.XUAN_TIE, ArmorItem.Type.CHESTPLATE, 20, "xuan_tie");
    public static final DeferredItem<MartialArmorItem> XUAN_TIE_LEGGINGS = armor("xuan_tie_leggings",
            ModArmorMaterials.XUAN_TIE, ArmorItem.Type.LEGGINGS, 20, "xuan_tie");
    public static final DeferredItem<MartialArmorItem> XUAN_TIE_BOOTS = armor("xuan_tie_boots",
            ModArmorMaterials.XUAN_TIE, ArmorItem.Type.BOOTS, 20, "xuan_tie");
    public static final DeferredItem<MartialArmorItem> COLD_TIE_HELMET = armor("cold_tie_helmet",
            ModArmorMaterials.COLD_TIE, ArmorItem.Type.HELMET, 25, "cold_tie");
    public static final DeferredItem<MartialArmorItem> COLD_TIE_CHESTPLATE = armor("cold_tie_chestplate",
            ModArmorMaterials.COLD_TIE, ArmorItem.Type.CHESTPLATE, 25, "cold_tie");
    public static final DeferredItem<MartialArmorItem> COLD_TIE_LEGGINGS = armor("cold_tie_leggings",
            ModArmorMaterials.COLD_TIE, ArmorItem.Type.LEGGINGS, 25, "cold_tie");
    public static final DeferredItem<MartialArmorItem> COLD_TIE_BOOTS = armor("cold_tie_boots",
            ModArmorMaterials.COLD_TIE, ArmorItem.Type.BOOTS, 25, "cold_tie");
    public static final DeferredItem<MartialArmorItem> YUN_TIE_HELMET = armor("yun_tie_helmet",
            ModArmorMaterials.YUN_TIE, ArmorItem.Type.HELMET, 30, "yun_tie");
    public static final DeferredItem<MartialArmorItem> YUN_TIE_CHESTPLATE = armor("yun_tie_chestplate",
            ModArmorMaterials.YUN_TIE, ArmorItem.Type.CHESTPLATE, 30, "yun_tie");
    public static final DeferredItem<MartialArmorItem> YUN_TIE_LEGGINGS = armor("yun_tie_leggings",
            ModArmorMaterials.YUN_TIE, ArmorItem.Type.LEGGINGS, 30, "yun_tie");
    public static final DeferredItem<MartialArmorItem> YUN_TIE_BOOTS = armor("yun_tie_boots",
            ModArmorMaterials.YUN_TIE, ArmorItem.Type.BOOTS, 30, "yun_tie");

    public static final DeferredItem<UpgradeTemplateItem> XUAN_TIE_UPGRADE_TEMPLATE = template(
            "xuan_tie_upgrade_smithing_template", "wudao.template.xuan_tie");
    public static final DeferredItem<UpgradeTemplateItem> COLD_TIE_UPGRADE_TEMPLATE = template(
            "cold_tie_upgrade_smithing_template", "wudao.template.cold_tie");
    public static final DeferredItem<UpgradeTemplateItem> YUN_TIE_UPGRADE_TEMPLATE = template(
            "yun_tie_upgrade_smithing_template", "wudao.template.yun_tie");

    public static final DeferredItem<DeferredSpawnEggItem> WANDERER_SPAWN_EGG =
            REGISTRY.register("wanderer_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.WANDERER, 0xC9B28B, 0x394B59, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> TRAINER_SPAWN_EGG =
            REGISTRY.register("trainer_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.TRAINER, 0xE8E2D0, 0x8C6B3F, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BANDIT_SPAWN_EGG =
            REGISTRY.register("bandit_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.BANDIT, 0x4A1E1E, 0xB33A2E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> BOSS_SPAWN_EGG =
            REGISTRY.register("boss_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.BOSS, 0x2E1B3A, 0xD4AF37, new Item.Properties()));

    public static final Map<PillType, DeferredItem<PillItem>> PILLS = new EnumMap<>(PillType.class);
    public static final Map<PillType, DeferredItem<DanFangItem>> DAN_FANGS = new EnumMap<>(PillType.class);
    private static final FoodProperties PILL_FOOD = new FoodProperties.Builder()
            .nutrition(0)
            .saturationModifier(0.0F)
            .alwaysEdible()
            .build();

    static {
        for (PillType type : PillType.values()) {
            PILLS.put(type, REGISTRY.registerItem(type.id(), properties -> new PillItem(type, properties),
                    new Item.Properties().stacksTo(16).food(PILL_FOOD)));
            DAN_FANGS.put(type, REGISTRY.registerItem(type.id() + "_fang",
                    properties -> new DanFangItem(type, properties), new Item.Properties().stacksTo(16)));
        }
    }

    public static final Map<String, DeferredItem<? extends Item>> WEAPONS = new LinkedHashMap<>();

    static {
        for (WeaponTier tier : WeaponTier.values()) {
            for (WeaponCategory category : WeaponCategory.values()) {
                if (category.kind() == WeaponCategory.WeaponKind.CROSSBOW) {
                    continue;
                }
                String id = tier.id() + "_" + category.id();
                DeferredItem<? extends Item> item;
                if (category.kind() == WeaponCategory.WeaponKind.MELEE) {
                    Item.Properties properties = new Item.Properties();
                    if (category == WeaponCategory.AXE) {
                        item = REGISTRY.registerItem(id,
                                props -> new MartialAxeItem(category, tier, props), properties);
                    } else {
                        item = REGISTRY.registerItem(id,
                                props -> new MartialMeleeItem(category, tier, props), properties);
                    }
                } else {
                    Item.Properties properties = new Item.Properties().durability(tier.getUses());
                    item = REGISTRY.registerItem(id,
                            props -> new MartialBowItem(category, tier, props), properties);
                }
                WEAPONS.put(id, item);
            }
        }
    }


    private static DeferredItem<MartialArmorItem> armor(String id,
                                                         net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.item.ArmorMaterial, net.minecraft.world.item.ArmorMaterial> material,
                                                         ArmorItem.Type type, int durabilityMultiplier,
                                                         String materialId) {
        int defaultDurability = type.getDurability(durabilityMultiplier);
        return REGISTRY.registerItem(id,
                properties -> new MartialArmorItem(material, type, materialId, defaultDurability, properties),
                new Item.Properties().durability(defaultDurability));
    }

    private static DeferredItem<UpgradeTemplateItem> template(String id, String targetKey) {
        return REGISTRY.registerItem(id,
                properties -> new UpgradeTemplateItem(targetKey, properties),
                new Item.Properties().stacksTo(16));
    }

    private ModItems() {
    }
}
