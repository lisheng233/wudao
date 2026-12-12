package com.lisheng.wudao.weapon;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ArmorTable {
    private static final List<ArmorItem.Type> PART_TYPES = List.of(
            ArmorItem.Type.HELMET,
            ArmorItem.Type.CHESTPLATE,
            ArmorItem.Type.LEGGINGS,
            ArmorItem.Type.BOOTS);

    private static volatile Map<String, MaterialStats> materials = Map.of();


    public static int defense(String materialId, ArmorItem.Type type, int fallback) {
        PartStats part = part(materialId, type);
        return part == null ? fallback : part.armor();
    }

    public static float toughness(String materialId, ArmorItem.Type type, float fallback) {
        PartStats part = part(materialId, type);
        return part == null ? fallback : part.toughness();
    }

    public static float knockbackResistance(String materialId, ArmorItem.Type type, float fallback) {
        PartStats part = part(materialId, type);
        return part == null ? fallback : part.knockbackResistance();
    }

    public static int durability(String materialId, ArmorItem.Type type, int fallback) {
        PartStats part = part(materialId, type);
        return part == null || part.durability() <= 0 ? fallback : part.durability();
    }

    public static int enchantmentValue(String materialId, int fallback) {
        MaterialStats stats = materials.get(materialId);
        return stats == null ? fallback : stats.enchantmentValue();
    }

    public static Ingredient repairIngredient(String materialId, Supplier<Ingredient> fallback) {
        MaterialStats stats = materials.get(materialId);
        return stats != null && stats.repairItem() != null
                ? Ingredient.of(stats.repairItem()) : fallback.get();
    }

    public static List<String> validate() {
        List<String> issues = new ArrayList<>();
        if (materials.isEmpty()) {
            issues.add("未加载任何护甲材料");
        }
        for (Map.Entry<String, MaterialStats> entry : materials.entrySet()) {
            String label = "护甲材料 " + entry.getKey();
            MaterialStats stats = entry.getValue();
            if (stats.enchantmentValue() < 0) {
                issues.add(label + " 的附魔价值不能为负");
            }
            for (Map.Entry<ArmorItem.Type, PartStats> part : stats.parts().entrySet()) {
                PartStats values = part.getValue();
                if (values.armor() < 0 || values.toughness() < 0.0F
                        || values.knockbackResistance() < 0.0F || values.durability() <= 0) {
                    issues.add(label + " 的 " + part.getKey().getName() + " 数值非法");
                }
            }
        }
        return issues;
    }

    private static PartStats part(String materialId, ArmorItem.Type type) {
        MaterialStats stats = materials.get(materialId);
        return stats == null ? null : stats.parts().get(type);
    }

    static void load(Map<ResourceLocation, JsonElement> resources) {
        JsonElement element = resources.get(WudaoMod.id("armor"));
        Map<String, MaterialStats> loaded = new HashMap<>();
        if (element != null && element.isJsonObject()) {
            JsonElement materialsElement = element.getAsJsonObject().get("materials");
            if (materialsElement != null && materialsElement.isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : materialsElement.getAsJsonObject().entrySet()) {
                    if (!entry.getValue().isJsonObject()) {
                        continue;
                    }
                    JsonObject object = entry.getValue().getAsJsonObject();
                    Item repairItem = null;
                    JsonElement repair = object.get("repair_item");
                    if (repair != null && repair.isJsonPrimitive()) {
                        ResourceLocation id = ResourceLocation.tryParse(repair.getAsString());
                        if (id != null) {
                            repairItem = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
                        }
                    }

                    float legacyToughness = decimal(object, "toughness", 0.0F);
                    float legacyKnockback = decimal(object, "knockback_resistance", 0.0F);
                    int legacyDurabilityMultiplier = integer(object, "durability_multiplier", 15);
                    Map<ArmorItem.Type, PartStats> parts = new EnumMap<>(ArmorItem.Type.class);
                    for (ArmorItem.Type type : PART_TYPES) {
                        JsonElement partElement = object.get(type.getName());
                        int armor;
                        float toughness;
                        float knockback;
                        int durability;
                        if (partElement != null && partElement.isJsonObject()) {
                            JsonObject part = partElement.getAsJsonObject();
                            armor = integer(part, "armor", integer(object, type.getName(), 0));
                            toughness = decimal(part, "toughness", legacyToughness);
                            knockback = decimal(part, "knockback_resistance", legacyKnockback);
                            durability = integer(part, "durability", 0);
                        } else if (partElement != null && partElement.isJsonPrimitive()) {
                            armor = partElement.getAsInt();
                            toughness = legacyToughness;
                            knockback = legacyKnockback;
                            durability = 0;
                        } else {
                            armor = integer(object, type.getName(), 0);
                            toughness = legacyToughness;
                            knockback = legacyKnockback;
                            durability = 0;
                        }
                        if (durability <= 0) {
                            durability = type.getDurability(legacyDurabilityMultiplier);
                        }
                        parts.put(type, new PartStats(armor,
                                Math.max(0.0F, toughness),
                                Math.max(0.0F, knockback),
                                Math.max(1, durability)));
                    }
                    loaded.put(entry.getKey(), new MaterialStats(parts,
                            integer(object, "enchantment_value", 0), repairItem));
                }
            }
        }
        materials = Map.copyOf(loaded);
        WudaoMod.LOGGER.info("已加载 {} 套护甲逐部位数值配置", loaded.size());
    }

    private static int integer(JsonObject object, String key, int fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsInt() : fallback;
    }

    private static float decimal(JsonObject object, String key, float fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive()
                ? (float) WudaoNumbers.finite(element.getAsDouble(), fallback) : fallback;
    }

    public record PartStats(int armor, float toughness, float knockbackResistance, int durability) {
    }

    public record MaterialStats(Map<ArmorItem.Type, PartStats> parts, int enchantmentValue, Item repairItem) {
        public MaterialStats {
            parts = Map.copyOf(parts);
        }
    }

    private ArmorTable() {
    }
}