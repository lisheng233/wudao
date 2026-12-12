package com.lisheng.wudao.auxiliary;

import com.lisheng.wudao.config.WudaoConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class TrainingStructure {
    public enum Variant {
        WOODEN("wooden_dummy", 1.0F),
        SANDBAG("sandbag", 1.6F),
        ADVANCED("advanced_dummy", 0.0F);

        private final String id;
        private final float multiplier;

        Variant(String id, float multiplier) {
            this.id = id;
            this.multiplier = multiplier;
        }

        public String id() {
            return id;
        }

        public float multiplier() {
            return this == ADVANCED
                    ? WudaoConfig.ADVANCED_DUMMY_MULTIPLIER.get().floatValue()
                    : multiplier;
        }

        public int dailyLimit() {
            return listInt(WudaoConfig.TRAINING_DAILY_LIMITS.get(), ordinal(), 30, 0);
        }

        public int maxDurability() {
            return listInt(WudaoConfig.TRAINING_DURABILITY.get(), ordinal(), switch (this) {
                case WOODEN -> 80;
                case SANDBAG -> 100;
                case ADVANCED -> 500;
            }, 1);
        }

        public int regenTicks() {
            return listInt(WudaoConfig.TRAINING_REGEN_TICKS.get(), ordinal(), this == ADVANCED ? 20 : 100, 1);
        }

        public int repairAmount() {
            return listInt(WudaoConfig.TRAINING_REPAIR_AMOUNTS.get(), ordinal(), this == ADVANCED ? 50 : 20, 1);
        }

        public boolean isRepairItem(ItemStack stack) {
            return switch (this) {
                case WOODEN -> stack.is(ItemTags.PLANKS);
                case SANDBAG -> stack.is(ItemTags.SAND);
                case ADVANCED -> stack.is(Items.IRON_INGOT);
            };
        }

        public boolean matches(BlockState state) {
            return switch (this) {
                case WOODEN -> state.is(BlockTags.LOGS);
                case SANDBAG -> state.is(BlockTags.FENCES);
                case ADVANCED -> state.is(Blocks.IRON_BARS);
            };
        }

        public static Variant byIndex(int index) {
            Variant[] values = values();
            return values[Math.max(0, Math.min(values.length - 1, index))];
        }
    }

    public static boolean isComplete(Level level, BlockPos center, Variant variant) {
        return completeAxis(level, center, variant) != null;
    }

    public static Direction.Axis completeAxis(Level level, BlockPos center, Variant variant) {
        if (isCompleteAlong(level, center, variant, 1, 0)) {
            return Direction.Axis.X;
        }
        if (isCompleteAlong(level, center, variant, 0, 1)) {
            return Direction.Axis.Z;
        }
        return null;
    }

    private static boolean isCompleteAlong(Level level, BlockPos center, Variant variant,
                                           int dx, int dz) {
        if (!level.isEmptyBlock(center) || !level.isEmptyBlock(center.above())) {
            return false;
        }
        BlockPos top = center.above(2);
        BlockPos sideA = center.offset(dx, 0, dz);
        BlockPos sideB = center.offset(-dx, 0, -dz);
        return variant.matches(level.getBlockState(sideA))
                && variant.matches(level.getBlockState(sideB))
                && variant.matches(level.getBlockState(sideA.above()))
                && variant.matches(level.getBlockState(sideB.above()))
                && variant.matches(level.getBlockState(top))
                && variant.matches(level.getBlockState(top.offset(dx, 0, dz)))
                && variant.matches(level.getBlockState(top.offset(-dx, 0, -dz)));
    }

    public static boolean trySpawn(ServerLevel level, BlockPos changedPos) {
        BlockState changedState = level.getBlockState(changedPos);
        for (BlockPos center : BlockPos.betweenClosed(changedPos.offset(-2, -2, -2),
                changedPos.offset(2, 2, 2))) {
            BlockPos immutable = center.immutable();
            for (Variant variant : Variant.values()) {
                Direction.Axis axis = completeAxis(level, immutable, variant);
                if (variant.matches(changedState) && axis != null
                        && !hasTrainingEntity(level, immutable)) {
                    spawn(level, immutable, variant, axis);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasTrainingEntity(ServerLevel level, BlockPos center) {
        AABB area = new AABB(center).inflate(1.0D, 1.0D, 1.0D);
        return !level.getEntitiesOfClass(TrainingDummyEntity.class, area,
                entity -> center.equals(entity.getAnchor())).isEmpty();
    }

    private static void spawn(ServerLevel level, BlockPos center, Variant variant,
                              Direction.Axis axis) {
        TrainingDummyEntity entity = new TrainingDummyEntity(
                com.lisheng.wudao.init.ModEntities.TRAINING_DUMMY.get(), level);
        entity.setVariant(variant);
        entity.setAnchor(center);
        entity.resetDurability();
        float yaw = axis == Direction.Axis.Z ? 90.0F : 0.0F;
        entity.moveTo(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D, yaw, 0.0F);
        entity.setCustomName(net.minecraft.network.chat.Component.translatable(
                "entity.wudao.training_dummy." + variant.id()));
        level.addFreshEntity(entity);
        level.playSound(null, center, net.minecraft.sounds.SoundEvents.ARMOR_STAND_PLACE,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 0.8F);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                center.getX() + 0.5D, center.getY() + 0.6D, center.getZ() + 0.5D,
                8, 0.3D, 0.5D, 0.3D, 0.05D);
    }

    public static boolean isFrameBlock(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.FENCES) || state.is(Blocks.IRON_BARS);
    }

    private static int listInt(List<? extends Integer> values, int index, int fallback, int minimum) {
        if (values.isEmpty()) {
            return fallback;
        }
        int clamped = Math.max(0, Math.min(values.size() - 1, index));
        Integer value = values.get(clamped);
        return value == null ? fallback : Math.max(minimum, value);
    }

    private TrainingStructure() {
    }
}