package com.lisheng.wudao.worldgen;

import com.lisheng.wudao.WudaoMod;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 结构收尾清理（top_layer_modification 步）。
 *
 * <p>结构挪到 {@code top_layer_modification} 之后，同一区块里第 9 步（vegetal_decoration）的树、草先长、
 * 结构后清，所以本区块内是干净的。但相邻区块生成顺序不确定：邻区块更晚运行第 9 步时，树冠/草可以跨区块边界
 * 写进已经生成好的结构范围，留下几个悬空的树叶 / 草方块（实测每个结构 10~22 个，全部距区块边界 ≤3 格）。</p>
 *
 * <p>这个特征挂在 {@code top_layer_modification} 步（特征列表里排在结构之后），每生成一个区块就在 3×3 区块范围里
 * 找 wudao 的结构起点，把落在其包围盒里的「侵入性植被」清成空气。由于每个区块都会在它自己第 9 步植被之后、
 * 第 10 步末尾执行一次，任何越界写进来的树叶/草都会被同一个区块（或覆盖它的邻区块）的收尾清理掉。</p>
 *
 * <p>只在世界生成时执行（不会在区块加载时重复跑），所以玩家之后自己种的树、摆的草不会被删；已经生成过的旧区块也不会被改。</p>
 */
public class StructureCleanupFeature extends Feature<NoneFeatureConfiguration> {
    private static final Set<String> TARGET_STRUCTURES = Set.of(
            "wuguan", "wuguan_large", "shanzhai", "shanzhai_large", "xuanming_shrine");

    public StructureCleanupFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        if (!(level instanceof WorldGenRegion region)) {
            return false;
        }
        ServerLevel serverLevel = region.getLevel();
        BlockPos origin = context.origin();
        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;

        StructureManager structureManager = serverLevel.structureManager();
        var structureRegistry = serverLevel.registryAccess().registryOrThrow(Registries.STRUCTURE);

        List<StructureStart> starts = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                ChunkPos chunkPos = new ChunkPos(chunkX + dx, chunkZ + dz);
                for (StructureStart start : structureManager.startsForStructure(chunkPos, structure -> {
                    ResourceLocation key = structureRegistry.getKey(structure);
                    return key != null && WudaoMod.MOD_ID.equals(key.getNamespace())
                            && TARGET_STRUCTURES.contains(key.getPath());
                })) {
                    if (!starts.contains(start)) {
                        starts.add(start);
                    }
                }
            }
        }
        if (starts.isEmpty()) {
            return false;
        }

        // 只清当前 3×3 区块区域内的部分（WorldGenRegion 只能写这个范围）
        int regionMinX = (chunkX - 1) << 4;
        int regionMaxX = ((chunkX + 1) << 4) + 15;
        int regionMinZ = (chunkZ - 1) << 4;
        int regionMaxZ = ((chunkZ + 1) << 4) + 15;

        boolean changed = false;
        for (StructureStart start : starts) {
            BoundingBox box = start.getBoundingBox();
            int minX = Math.max(box.minX(), regionMinX);
            int maxX = Math.min(box.maxX(), regionMaxX);
            int minZ = Math.max(box.minZ(), regionMinZ);
            int maxZ = Math.min(box.maxZ(), regionMaxZ);
            if (minX > maxX || minZ > maxZ) {
                continue;
            }
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int y = box.minY(); y <= box.maxY(); y++) {
                        pos.set(x, y, z);
                        if (isIntrudingVegetation(level.getBlockState(pos))) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                            changed = true;
                        }
                    }
                }
            }
        }
        return changed;
    }

    /** 只清会被树木 / 草丛 / 花「长进」结构的方块；模板本身不含这些方块，所以不会误删结构内容。 */
    private static boolean isIntrudingVegetation(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        return state.is(BlockTags.LEAVES)
                || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.SMALL_FLOWERS)
                || state.is(BlockTags.TALL_FLOWERS)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.DEAD_BUSH)
                || state.is(Blocks.VINE)
                || state.is(Blocks.GLOW_LICHEN)
                || state.is(Blocks.HANGING_ROOTS)
                || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.BAMBOO)
                || state.is(Blocks.SUGAR_CANE)
                || state.is(Blocks.BROWN_MUSHROOM)
                || state.is(Blocks.RED_MUSHROOM);
    }
}
