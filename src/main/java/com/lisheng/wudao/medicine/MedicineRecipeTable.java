package com.lisheng.wudao.medicine;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.util.WudaoNumbers;
import com.lisheng.wudao.herb.HerbStacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class MedicineRecipeTable {
    private static final List<Double> DEFAULT_QUALITY_THRESHOLDS = List.of(50.0D, 200.0D, 500.0D);
    private static volatile Map<ResourceLocation, MedicineRecipe> recipes = Map.of();
    private static volatile int version;

    public static final SimpleJsonResourceReloadListener LISTENER = new Listener();

    public static int version() {
        return version;
    }

    public static @Nullable MedicineRecipe get(ResourceLocation id) {
        return recipes.get(id);
    }

    public static @Nullable MedicineRecipe forOutput(Item output) {
        for (MedicineRecipe recipe : recipes.values()) {
            if (recipe.output() == output) {
                return recipe;
            }
        }
        return null;
    }

    public static List<MedicineRecipe> all() {
        return List.copyOf(recipes.values());
    }

    public static List<String> validate() {
        List<String> issues = new ArrayList<>();
        if (recipes.isEmpty()) {
            issues.add("未加载任何丹方");
        }
        for (MedicineRecipe recipe : recipes.values()) {
            String label = "丹方 " + recipe.id();
            if (recipe.output() == null || recipe.output() == net.minecraft.world.item.Items.AIR) {
                issues.add(label + " 的输出物品无效");
            }
            if (recipe.ingredients().isEmpty() || recipe.ingredients().size() > 4) {
                issues.add(label + " 的药材数量必须在 1~4");
            }
            for (MedicineRecipe.Ingredient ingredient : recipe.ingredients()) {
                if (ingredient.minYears() > ingredient.herb().maxYears()) {
                    issues.add(label + " 的 " + ingredient.herb().id()
                            + " 要求 " + ingredient.minYears() + " 年，超过该药材上限 "
                            + ingredient.herb().maxYears());
                }
            }
            if (recipe.time() <= 0) {
                issues.add(label + " 的炼制时间必须大于 0");
            }
            if (recipe.failureChance() < 0.0D || recipe.failureChance() > 1.0D) {
                issues.add(label + " 的失败率必须在 0~1");
            }
            if (recipe.qualityThresholds().size() != 3) {
                issues.add(label + " 的品质阈值必须为 3 段");
            }
        }
        return issues;
    }

    public static Match match(ItemStack[] herbs) {
        int count = 0;
        for (ItemStack stack : herbs) {
            if (!stack.isEmpty()) {
                count++;
            }
        }
        if (count == 0) {
            return new Match(null, 0, 0, new int[0], false);
        }

        boolean yearsTooLow = false;
        for (MedicineRecipe recipe : recipes.values()) {
            if (recipe.ingredients().size() != count) {
                continue;
            }
            Assignment assignment = assign(recipe, herbs);
            if (assignment == null) {
                continue;
            }
            if (assignment.yearsLow()) {
                yearsTooLow = true;
                continue;
            }
            return new Match(recipe, recipe.qualityFor(assignment.minExcess()),
                    assignment.minExcess(), assignment.slots(), false);
        }
        return new Match(null, 0, 0, new int[0], yearsTooLow);
    }

    public static Match match(ItemStack[] herbs, MedicineRecipe recipe) {
        int count = 0;
        for (ItemStack stack : herbs) {
            if (!stack.isEmpty()) {
                count++;
            }
        }
        if (count == 0 || count != recipe.ingredients().size()) {
            return new Match(null, 0, 0, new int[0], false);
        }
        Assignment assignment = assign(recipe, herbs);
        if (assignment == null) {
            return new Match(null, 0, 0, new int[0], false);
        }
        if (assignment.yearsLow()) {
            return new Match(null, 0, 0, new int[0], true);
        }
        return new Match(recipe, recipe.qualityFor(assignment.minExcess()),
                assignment.minExcess(), assignment.slots(), false);
    }

    private static @Nullable Assignment assign(MedicineRecipe recipe, ItemStack[] herbs) {
        int[] slots = new int[recipe.ingredients().size()];
        boolean[] used = new boolean[herbs.length];
        boolean yearsLow = false;
        int minExcess = Integer.MAX_VALUE;

        for (int i = 0; i < recipe.ingredients().size(); i++) {
            MedicineRecipe.Ingredient ingredient = recipe.ingredients().get(i);
            int chosen = -1;
            boolean chosenLow = false;
            for (int slot = 0; slot < herbs.length; slot++) {
                if (used[slot] || herbs[slot].isEmpty()) {
                    continue;
                }
                HerbSpecies species = HerbStacks.species(herbs[slot]);
                if (species != ingredient.herb()) {
                    continue;
                }
                if (HerbStacks.years(herbs[slot]) >= ingredient.minYears()) {
                    chosen = slot;
                    chosenLow = false;
                    break;
                }
                if (chosen < 0) {
                    chosen = slot;
                    chosenLow = true;
                }
            }
            if (chosen < 0) {
                return null;
            }
            used[chosen] = true;
            slots[i] = chosen;
            if (chosenLow) {
                yearsLow = true;
            } else {
                minExcess = Math.min(minExcess, HerbStacks.years(herbs[chosen]) - ingredient.minYears());
            }
        }
        return new Assignment(slots, yearsLow, minExcess == Integer.MAX_VALUE ? 0 : minExcess);
    }

    static void load(Map<ResourceLocation, JsonElement> resources) {
        Map<ResourceLocation, MedicineRecipe> loaded =
                new TreeMap<>(Comparator.comparing(ResourceLocation::toString));
        int failures = 0;

        for (Map.Entry<ResourceLocation, JsonElement> entry : resources.entrySet()) {
            if (!entry.getValue().isJsonObject()) {
                WudaoMod.LOGGER.warn("丹方 {} 不是 JSON 对象", entry.getKey());
                failures++;
                continue;
            }
            MedicineRecipe recipe = parse(entry.getKey(), entry.getValue().getAsJsonObject());
            if (recipe == null) {
                failures++;
            } else {
                loaded.put(recipe.id(), recipe);
            }
        }

        recipes = Collections.unmodifiableMap(loaded);
        version++;
        WudaoMod.LOGGER.info("已加载 {} 个丹方（失败 {}）", loaded.size(), failures);
    }

    private static @Nullable MedicineRecipe parse(ResourceLocation id, JsonObject object) {
        String outputId = getString(object, "output", "");
        ResourceLocation outputRl = ResourceLocation.tryParse(outputId);
        if (outputRl == null) {
            WudaoMod.LOGGER.warn("丹方 {} 的 output 无效", id);
            return null;
        }
        Item output = BuiltInRegistries.ITEM.getOptional(outputRl).orElse(null);
        if (output == null) {
            WudaoMod.LOGGER.warn("丹方 {} 的 output 物品不存在：{}", id, outputId);
            return null;
        }

        int outputCount = Math.max(1, Math.min(64, getInt(object, "output_count", 1)));
        int time = Math.max(20, Math.min(72000, getInt(object, "time", 200)));
        double failureChance = Math.max(0.0D, Math.min(1.0D, getDouble(object, "failure_chance", 0.1D)));
        List<Double> qualityThresholds = parseQualityThresholds(object, id);

        JsonElement ingredientsElement = object.get("ingredients");
        if (ingredientsElement == null || !ingredientsElement.isJsonArray()) {
            WudaoMod.LOGGER.warn("丹方 {} 缺少 ingredients 数组", id);
            return null;
        }
        JsonArray array = ingredientsElement.getAsJsonArray();
        if (array.isEmpty() || array.size() > 4) {
            WudaoMod.LOGGER.warn("丹方 {} 的 ingredients 数量必须在 1~4", id);
            return null;
        }

        List<MedicineRecipe.Ingredient> ingredients = new ArrayList<>();
        for (JsonElement element : array) {
            if (!element.isJsonObject()) {
                return null;
            }
            JsonObject ingredientObject = element.getAsJsonObject();
            HerbSpecies herb = HerbSpecies.byId(getString(ingredientObject, "herb", ""));
            if (herb == null) {
                WudaoMod.LOGGER.warn("丹方 {} 引用了未知药材 {}", id, getString(ingredientObject, "herb", ""));
                return null;
            }
            int years = Math.max(1, getInt(ingredientObject, "years", herb.baseYears()));
            ingredients.add(new MedicineRecipe.Ingredient(herb, years));
        }

        return new MedicineRecipe(id, output, outputCount, ingredients, time, failureChance, qualityThresholds);
    }

    private static List<Double> parseQualityThresholds(JsonObject object, ResourceLocation id) {
        JsonElement element = object.get("quality_thresholds");
        if (element == null || !element.isJsonArray()) {
            return DEFAULT_QUALITY_THRESHOLDS;
        }
        JsonArray array = element.getAsJsonArray();
        if (array.size() != 3) {
            WudaoMod.LOGGER.warn("丹方 {} 的 quality_thresholds 必须是 3 段，使用默认值", id);
            return DEFAULT_QUALITY_THRESHOLDS;
        }
        List<Double> values = new ArrayList<>(3);
        for (JsonElement value : array) {
            if (!value.isJsonPrimitive()) {
                WudaoMod.LOGGER.warn("丹方 {} 的 quality_thresholds 含非数字项，使用默认值", id);
                return DEFAULT_QUALITY_THRESHOLDS;
            }
            values.add(Math.max(0.0D,
                    WudaoNumbers.finite(value.getAsDouble(), 0.0D)));
        }
        if (values.get(1) <= values.get(0) || values.get(2) <= values.get(1)) {
            WudaoMod.LOGGER.warn("丹方 {} 的 quality_thresholds 必须递增，使用默认值", id);
            return DEFAULT_QUALITY_THRESHOLDS;
        }
        return List.copyOf(values);
    }

    private static int getInt(JsonObject object, String key, int fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsInt() : fallback;
    }

    private static double getDouble(JsonObject object, String key, double fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive()
                ? WudaoNumbers.finite(element.getAsDouble(), fallback) : fallback;
    }

    private static String getString(JsonObject object, String key, String fallback) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive() ? element.getAsString() : fallback;
    }

    public record Match(@Nullable MedicineRecipe recipe, int quality, int minExcess,
                        int[] slots, boolean yearsTooLow) {
        public Match {
            slots = slots.clone();
        }
    }

    private record Assignment(int[] slots, boolean yearsLow, int minExcess) {
    }

    private static final class Listener extends SimpleJsonResourceReloadListener {
        private Listener() {
            super(new Gson(), "wudao/medicine_recipes");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager,
                             ProfilerFiller profiler) {
            load(object);
        }
    }

    private MedicineRecipeTable() {
    }
}