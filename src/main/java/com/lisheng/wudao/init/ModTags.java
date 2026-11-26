package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    public static final class Items {
        public static final TagKey<Item> MEDICINE_FUEL =
                TagKey.create(Registries.ITEM, WudaoMod.id("medicine_fuel"));

        private Items() {
        }
    }

    private ModTags() {
    }
}