package com.lisheng.wudao.herb;

import com.lisheng.wudao.init.ModComponents;
import com.lisheng.wudao.init.ModItems;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class HerbStacks {
    public static ItemStack create(HerbSpecies species, int years) {
        ItemStack stack = new ItemStack(ModItems.HERBS.get(species).get());
        stack.set(ModComponents.HERB_YEARS.get(), Math.max(1, years));
        return stack;
    }

    public static int years(ItemStack stack) {
        if (stack.getItem() instanceof HerbItem herbItem) {
            return herbItem.getYears(stack);
        }
        return 0;
    }

    public static @Nullable HerbSpecies species(ItemStack stack) {
        return stack.getItem() instanceof HerbItem herbItem ? herbItem.getSpecies() : null;
    }

    private HerbStacks() {
    }
}