package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.effect.HerbalBathBacklashEffect;
import com.lisheng.wudao.effect.HerbalBathEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMobEffects {
    public static final DeferredRegister<MobEffect> REGISTRY =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, WudaoMod.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> HERBAL_BATH =
            REGISTRY.register("herbal_bath", HerbalBathEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> HERBAL_BATH_BACKLASH =
            REGISTRY.register("herbal_bath_backlash", HerbalBathBacklashEffect::new);

    private ModMobEffects() {
    }
}