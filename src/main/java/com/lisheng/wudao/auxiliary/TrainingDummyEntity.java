package com.lisheng.wudao.auxiliary;

import com.lisheng.wudao.gongfa.GongfaService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class TrainingDummyEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(TrainingDummyEntity.class, EntityDataSerializers.INT);
    private static final String TAG_VARIANT = "WudaoTrainingVariant";
    private static final String TAG_ANCHOR = "WudaoTrainingAnchor";

    private BlockPos anchor = BlockPos.ZERO;

    public TrainingDummyEntity(EntityType<? extends TrainingDummyEntity> type, Level level) {
        super(type, level);
        setNoAi(true);
        setPersistenceRequired();
        setNoGravity(true);
        setCanPickUpLoot(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, 0);
    }

    public TrainingStructure.Variant getVariant() {
        return TrainingStructure.Variant.byIndex(entityData.get(DATA_VARIANT));
    }

    public void setVariant(TrainingStructure.Variant variant) {
        entityData.set(DATA_VARIANT, variant.ordinal());
    }

    public BlockPos getAnchor() {
        return anchor;
    }

    public void setAnchor(BlockPos anchor) {
        this.anchor = anchor.immutable();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && anchor.equals(BlockPos.ZERO)) {
            setAnchor(blockPosition());
        }
        if (!level().isClientSide && tickCount % 20 == 0
                && !TrainingStructure.isComplete(level(), anchor, getVariant())) {
            discard();
        }
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (level().isClientSide) {
            return false;
        }
        if (source.getDirectEntity() instanceof ServerPlayer player
                && player.distanceToSqr(this) <= 64.0D) {
            TrainingStructure.Variant variant = getVariant();
            GongfaService.onTrainingHit(player, variant.multiplier());
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        variant == TrainingStructure.Variant.ADVANCED
                                ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CRIT,
                        getX(), getY() + 1.0D, getZ(),
                        variant == TrainingStructure.Variant.ADVANCED ? 9 : 6,
                        0.25D, 0.35D, 0.25D, 0.05D);
            }
            level().playSound(null, blockPosition(), SoundEvents.ARMOR_STAND_HIT,
                    SoundSource.PLAYERS, 0.5F, variant == TrainingStructure.Variant.ADVANCED ? 1.4F : 1.0F);
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public void knockback(double strength, double x, double z) {
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(TAG_VARIANT, getVariant().ordinal());
        tag.putLong(TAG_ANCHOR, anchor.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVariant(TrainingStructure.Variant.byIndex(tag.getInt(TAG_VARIANT)));
        setCustomName(net.minecraft.network.chat.Component.translatable(
                "entity.wudao.training_dummy." + getVariant().id()));
        setCustomNameVisible(true);
        if (tag.contains(TAG_ANCHOR)) {
            setAnchor(BlockPos.of(tag.getLong(TAG_ANCHOR)));
        }
    }

    @Override
    public Vec3 getPassengerRidingPosition(net.minecraft.world.entity.Entity passenger) {
        return position();
    }

    @Override
    public boolean canChangeDimensions(Level from, Level to) {
        return false;
    }
}