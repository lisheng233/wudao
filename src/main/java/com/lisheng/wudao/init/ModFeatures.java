package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.herb.HerbPatchFeature;
import com.lisheng.wudao.worldgen.StructureCleanupFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> REGISTRY =
            DeferredRegister.create(Registries.FEATURE, WudaoMod.MOD_ID);

    public static final DeferredHolder<Feature<?>, HerbPatchFeature> HERB_PATCH =
            REGISTRY.register("herb_patch", () -> new HerbPatchFeature(NoneFeatureConfiguration.CODEC));

    /** 结构收尾清理：top_layer_modification 步把邻区块更晚写进结构包围盒的树叶/草/花清掉。 */
    public static final DeferredHolder<Feature<?>, StructureCleanupFeature> STRUCTURE_CLEANUP =
            REGISTRY.register("structure_cleanup", () -> new StructureCleanupFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }
}
