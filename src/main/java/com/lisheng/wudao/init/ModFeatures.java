package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.herb.HerbPatchFeature;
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

    private ModFeatures() {
    }
}