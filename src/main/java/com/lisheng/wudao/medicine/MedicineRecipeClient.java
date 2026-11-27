package com.lisheng.wudao.medicine;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class MedicineRecipeClient {
    private static volatile Map<net.minecraft.resources.ResourceLocation, MedicineRecipe> recipes = Map.of();

    public static void setAll(List<MedicineRecipe> list) {
        Map<net.minecraft.resources.ResourceLocation, MedicineRecipe> loaded = new TreeMap<>();
        for (MedicineRecipe recipe : list) {
            loaded.put(recipe.id(), recipe);
        }
        recipes = Map.copyOf(loaded);
        WudaoMod.LOGGER.info("客户端已同步 {} 个丹方", loaded.size());
    }

    public static @Nullable MedicineRecipe forOutput(Item output) {
        for (MedicineRecipe recipe : recipes.values()) {
            if (recipe.output() == output) {
                return recipe;
            }
        }
        return null;
    }

    private MedicineRecipeClient() {
    }
}