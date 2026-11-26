package com.lisheng.wudao.herb;

import com.lisheng.wudao.init.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class HerbPatchFeature extends Feature<NoneFeatureConfiguration> {
    private static final float[] AGE_CHANCES = {0.40F, 0.70F, 0.88F, 0.97F, 1.0F};

    private static final SpeciesPool SNOW = new SpeciesPool(
            new HerbSpecies[]{HerbSpecies.XUELIAN, HerbSpecies.XUESHEN}, new int[]{9, 1});
    private static final SpeciesPool JUNGLE = new SpeciesPool(
            new HerbSpecies[]{HerbSpecies.LINGZHI, HerbSpecies.HESHOUWU, HerbSpecies.RENSHEN, HerbSpecies.GOUQI},
            new int[]{5, 4, 3, 2});
    private static final SpeciesPool SWAMP = new SpeciesPool(
            new HerbSpecies[]{HerbSpecies.HESHOUWU, HerbSpecies.LINGZHI, HerbSpecies.DANGGUI},
            new int[]{5, 3, 2});
    private static final SpeciesPool MOUNTAIN = new SpeciesPool(
            new HerbSpecies[]{HerbSpecies.XUELIAN, HerbSpecies.RENSHEN, HerbSpecies.LINGZHI, HerbSpecies.HUANGQI},
            new int[]{4, 3, 2, 1});
    private static final SpeciesPool SAVANNA = new SpeciesPool(
            new HerbSpecies[]{HerbSpecies.GOUQI, HerbSpecies.HUANGQI, HerbSpecies.DANGGUI},
            new int[]{5, 3, 1});
    private static final SpeciesPool COMMON = new SpeciesPool(
            new HerbSpecies[]{HerbSpecies.HUANGQI, HerbSpecies.DANGGUI, HerbSpecies.GOUQI,
                    HerbSpecies.RENSHEN, HerbSpecies.HESHOUWU},
            new int[]{5, 4, 4, 2, 1});

    public HerbPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        SpeciesPool pool = pickPool(level, origin);
        if (pool == null) {
            return false;
        }
        HerbSpecies species = pickSpecies(random, pool);
        int count = 2 + random.nextInt(3);
        boolean placed = false;

        for (int i = 0; i < count; i++) {
            BlockPos pos = origin.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            if (!level.isEmptyBlock(pos)) {
                continue;
            }
            int age = pickAge(random);
            BlockState state = ModBlocks.WILD_HERBS.get(species).get().state(age);
            if (state.canSurvive(level, pos)) {
                level.setBlock(pos, state, 2);
                placed = true;
            }
        }
        return placed;
    }

    private static SpeciesPool pickPool(WorldGenLevel level, BlockPos origin) {
        String biome = level.getBiome(origin).unwrapKey()
                .map(key -> key.location().getPath())
                .orElse("");
        if (biome.contains("desert") || biome.contains("badlands") || biome.contains("mesa")
                || biome.contains("beach") || biome.contains("ocean") || biome.contains("river")) {
            return null;
        }
        if (biome.contains("snow") || biome.contains("frozen") || biome.contains("ice")
                || biome.equals("grove") || biome.contains("jagged_peaks")) {
            return SNOW;
        }
        if (biome.contains("jungle")) {
            return JUNGLE;
        }
        if (biome.contains("swamp") || biome.contains("mangrove")) {
            return SWAMP;
        }
        if (biome.contains("mountain") || biome.contains("peaks") || biome.contains("slopes")
                || biome.contains("hills") || biome.contains("stony") || biome.contains("windswept")) {
            return MOUNTAIN;
        }
        if (biome.contains("savanna")) {
            return SAVANNA;
        }
        return COMMON;
    }

    private static HerbSpecies pickSpecies(RandomSource random, SpeciesPool pool) {
        int total = 0;
        for (int weight : pool.weights()) {
            total += weight;
        }
        int roll = random.nextInt(total);
        for (int i = 0; i < pool.species().length; i++) {
            roll -= pool.weights()[i];
            if (roll < 0) {
                return pool.species()[i];
            }
        }
        return pool.species()[0];
    }

    private static int pickAge(RandomSource random) {
        float roll = random.nextFloat();
        for (int age = 0; age < AGE_CHANCES.length; age++) {
            if (roll <= AGE_CHANCES[age]) {
                return age;
            }
        }
        return 4;
    }

    private record SpeciesPool(HerbSpecies[] species, int[] weights) {
    }
}