package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.HerbalBathBlock;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.herb.WildHerbBlock;
import com.lisheng.wudao.medicine.MedicineCauldronBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModBlocks {
    public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(WudaoMod.MOD_ID);

    public static final Map<HerbSpecies, DeferredBlock<WildHerbBlock>> WILD_HERBS =
            new EnumMap<>(HerbSpecies.class);

    static {
        for (HerbSpecies species : HerbSpecies.values()) {
            WILD_HERBS.put(species, REGISTRY.registerBlock("wild_herb_" + species.id(),
                    properties -> new WildHerbBlock(species, properties), wildHerbProperties()));
        }
    }

    public static final DeferredBlock<MedicineCauldronBlock> MEDICINE_CAULDRON = REGISTRY.registerBlock(
            "medicine_cauldron",
            MedicineCauldronBlock::new,
            BlockBehaviour.Properties.of().strength(3.5F).requiresCorrectToolForDrops());

    public static final DeferredBlock<HerbalBathBlock> HERBAL_BATH = REGISTRY.registerBlock(
            "herbal_bath",
            HerbalBathBlock::new,
            BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion());

    private static BlockBehaviour.Properties wildHerbProperties() {
        return BlockBehaviour.Properties.of()
                .noCollission()
                .instabreak()
                .noOcclusion()
                .offsetType(BlockBehaviour.OffsetType.XZ)
                .sound(SoundType.GRASS)
                .randomTicks();
    }

    private ModBlocks() {
    }
}