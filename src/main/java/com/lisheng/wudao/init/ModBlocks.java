package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.HerbalBathBlock;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.herb.WildHerbBlock;
import com.lisheng.wudao.medicine.MedicineCauldronBlock;
import com.lisheng.wudao.npc.XuanmingCoffinBlock;
import net.minecraft.world.level.block.Block;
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

    public static final DeferredBlock<MedicineCauldronBlock> ALCHEMY_FURNACE = REGISTRY.registerBlock(
            "alchemy_furnace",
            MedicineCauldronBlock::new,
            BlockBehaviour.Properties.of().strength(3.5F).requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> 7));

    public static final DeferredBlock<HerbalBathBlock> HERBAL_BATH = REGISTRY.registerBlock(
            "herbal_bath",
            HerbalBathBlock::new,
            BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion());

    public static final DeferredBlock<XuanmingCoffinBlock> XUANMING_COFFIN =
            REGISTRY.registerBlock("xuanming_coffin", XuanmingCoffinBlock::new,
                    BlockBehaviour.Properties.of().strength(5.0F, 1200.0F)
                            .sound(SoundType.WOOD).noOcclusion()
                            .lightLevel(state -> 4));

    public static final DeferredBlock<Block> XUAN_IRON_ORE = registerOre("xuan_iron_ore");
    public static final DeferredBlock<Block> COLD_IRON_ORE = registerOre("cold_iron_ore");
    public static final DeferredBlock<Block> METEOR_IRON_ORE = registerOre("meteor_iron_ore");

    private static DeferredBlock<Block> registerOre(String name) {
        return REGISTRY.registerBlock(name, Block::new,
                BlockBehaviour.Properties.of()
                        .strength(3.0F, 3.0F)
                        .requiresCorrectToolForDrops()
                        .sound(SoundType.STONE));
    }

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