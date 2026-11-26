package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.HerbalBathBlockEntity;
import com.lisheng.wudao.medicine.MedicineCauldronBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WudaoMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MedicineCauldronBlockEntity>> MEDICINE_CAULDRON =
            REGISTRY.register("medicine_cauldron", () -> BlockEntityType.Builder.of(
                    MedicineCauldronBlockEntity::new, ModBlocks.MEDICINE_CAULDRON.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HerbalBathBlockEntity>> HERBAL_BATH =
            REGISTRY.register("herbal_bath", () -> BlockEntityType.Builder.of(
                    HerbalBathBlockEntity::new, ModBlocks.HERBAL_BATH.get()).build(null));

    private ModBlockEntities() {
    }
}