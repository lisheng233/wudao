package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.gongfa.GongfaIds;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.herb.HerbStacks;
import com.lisheng.wudao.item.ManualStacks;
import com.lisheng.wudao.martial.MartialIds;
import com.lisheng.wudao.medicine.PillStacks;
import com.lisheng.wudao.medicine.PillType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTRY =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WudaoMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = REGISTRY.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.wudao.main"))
                    .icon(() -> new ItemStack(ModItems.WUDAO_MANUAL.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.WUDAO_MANUAL.get());
                        output.accept(ModItems.STEEL_INGOT.get());
                        output.accept(ModItems.XUAN_IRON_INGOT.get());
                        output.accept(ModItems.COLD_IRON_INGOT.get());
                        output.accept(ModItems.METEOR_IRON_INGOT.get());
                        output.accept(ModItems.XUAN_IRON_ORE.get());
                        output.accept(ModItems.COLD_IRON_ORE.get());
                        output.accept(ModItems.METEOR_IRON_ORE.get());
                        output.accept(ModItems.RAW_XUAN_IRON.get());
                        output.accept(ModItems.RAW_COLD_IRON.get());
                        output.accept(ModItems.RAW_METEOR_IRON.get());
                        output.accept(ModItems.ALCHEMY_FURNACE.get());
                        output.accept(ModItems.HERBAL_BATH.get());
                        output.accept(ModItems.XUANMING_COFFIN.get());
                        output.accept(ModItems.WEIGHTED_VEST.get());
                        output.accept(ModItems.WEIGHTED_LEGGINGS.get());
                        output.accept(ModItems.GUARD_HELMET.get());
                        output.accept(ModItems.GUARD_CHEST.get());
                        output.accept(ModItems.GUARD_LEGS.get());
                        output.accept(ModItems.GUARD_BOOTS.get());
                        output.accept(ModItems.XUAN_TIE_HELMET.get());
                        output.accept(ModItems.XUAN_TIE_CHESTPLATE.get());
                        output.accept(ModItems.XUAN_TIE_LEGGINGS.get());
                        output.accept(ModItems.XUAN_TIE_BOOTS.get());
                        output.accept(ModItems.COLD_TIE_HELMET.get());
                        output.accept(ModItems.COLD_TIE_CHESTPLATE.get());
                        output.accept(ModItems.COLD_TIE_LEGGINGS.get());
                        output.accept(ModItems.COLD_TIE_BOOTS.get());
                        output.accept(ModItems.YUN_TIE_HELMET.get());
                        output.accept(ModItems.YUN_TIE_CHESTPLATE.get());
                        output.accept(ModItems.YUN_TIE_LEGGINGS.get());
                        output.accept(ModItems.YUN_TIE_BOOTS.get());
                        output.accept(ModItems.XUAN_TIE_UPGRADE_TEMPLATE.get());
                        output.accept(ModItems.COLD_TIE_UPGRADE_TEMPLATE.get());
                        output.accept(ModItems.YUN_TIE_UPGRADE_TEMPLATE.get());
                        output.accept(ModItems.WANDERER_SPAWN_EGG.get());
                        output.accept(ModItems.TRAINER_SPAWN_EGG.get());
                        output.accept(ModItems.BANDIT_SPAWN_EGG.get());
                        output.accept(ModItems.BOSS_SPAWN_EGG.get());
                        output.accept(ModItems.XUANMING_TOKEN.get());
                        for (var id : GongfaIds.BUILTIN) {
                            output.accept(ManualStacks.create(id));
                        }
                        for (var id : MartialIds.BUILTIN) {
                            output.accept(ManualStacks.create(id));
                        }
                        for (HerbSpecies species : HerbSpecies.values()) {
                            output.accept(HerbStacks.create(species, species.maxYears()));
                        }
                        for (PillType type : PillType.values()) {
                            output.accept(PillStacks.create(type, 2, 1));
                        }
                        for (PillType type : PillType.values()) {
                            output.accept(ModItems.DAN_FANGS.get(type).get());
                        }
                        for (var item : ModItems.WEAPONS.values()) {
                            output.accept(item.get());
                        }
                        output.accept(ModItems.MEDICINE_SLAG.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
