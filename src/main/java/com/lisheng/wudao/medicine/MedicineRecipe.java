package com.lisheng.wudao.medicine;

import com.lisheng.wudao.herb.HerbSpecies;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record MedicineRecipe(ResourceLocation id, Item output, int outputCount, List<Ingredient> ingredients,
                             int time, double failureChance, List<Double> qualityThresholds) {
    public record Ingredient(HerbSpecies herb, int minYears) {
    }

    public MedicineRecipe {
        ingredients = List.copyOf(ingredients);
        qualityThresholds = List.copyOf(qualityThresholds);
    }

    public int qualityFor(int minExcess) {
        int quality = 0;
        for (double threshold : qualityThresholds) {
            if (minExcess >= threshold) {
                quality++;
            }
        }
        return Math.min(3, quality);
    }

    public double failureChanceFor(int minExcess) {
        return Math.max(0.02D, failureChance - minExcess * 0.0002D);
    }

    public ItemStack createOutput(int quality) {
        if (output instanceof PillItem pillItem) {
            return PillStacks.create(pillItem.getType(), quality, outputCount);
        }
        return new ItemStack(output, outputCount);
    }
}