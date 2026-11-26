package com.lisheng.wudao.item;

import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.init.ModComponents;
import com.lisheng.wudao.init.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class ManualStacks {
    public static ItemStack create(ResourceLocation id) {
        return create(id, 1);
    }

    public static ItemStack create(ResourceLocation id, int count) {
        ItemStack stack = new ItemStack(ModItems.MANUAL.get(), clampCount(count));
        stack.set(ModComponents.GONGFA_ID.get(), id);
        stack.set(DataComponents.ITEM_NAME,
                Component.translatable("gongfa." + id.getNamespace() + "." + id.getPath()));
        return stack;
    }

    public static ItemStack create(GongfaDefinition definition, int count) {
        ItemStack stack = new ItemStack(ModItems.MANUAL.get(), clampCount(count));
        stack.set(ModComponents.GONGFA_ID.get(), definition.id());
        stack.set(DataComponents.ITEM_NAME, Component.translatable(definition.nameKey()));
        return stack;
    }

    private static int clampCount(int count) {
        return Math.max(1, Math.min(64, count));
    }

    private ManualStacks() {
    }
}