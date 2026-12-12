package com.lisheng.wudao.util;

import net.neoforged.fml.ModList;

public final class AttributeFixSupport {
    public static final String MOD_ID = "attributefix";

    public static boolean isInstalled() {
        return ModList.get().isLoaded(MOD_ID);
    }

    private AttributeFixSupport() {
    }
}
