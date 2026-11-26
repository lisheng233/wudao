package com.lisheng.wudao.medicine;

import com.lisheng.wudao.init.ModComponents;
import com.lisheng.wudao.init.ModItems;
import net.minecraft.world.item.ItemStack;

public final class PillStacks {
    public static ItemStack create(PillType type, int quality, int count) {
        ItemStack stack = new ItemStack(ModItems.PILLS.get(type).get(), Math.max(1, Math.min(64, count)));
        stack.set(ModComponents.PILL_QUALITY.get(), Math.max(0, Math.min(3, quality)));
        return stack;
    }

    public static int quality(ItemStack stack) {
        return Math.max(0, Math.min(3, stack.getOrDefault(ModComponents.PILL_QUALITY.get(), 0)));
    }

    private PillStacks() {
    }
}