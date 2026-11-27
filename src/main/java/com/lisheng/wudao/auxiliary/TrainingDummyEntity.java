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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TrainingDummyEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_VARIANT =
            SynchedEntityData.defineId(TrainingDummyEntity.class, EntityDataSerializers.INT);
    private static final String TAG_VARIANT = "WudaoTrainingVariant";
    private static final String TAG_ANCHOR = "WudaoTrainingAnchor";
    private static final String TAG_STRUCTURE_DUMMY = "WudaoStructureDummy";

    private final Map<UUID, Integer> lastHits = new HashMap<>();
    private BlockPos anchor = BlockPos.ZERO;
    private boolean frameAnchored;
    private boolean structureDummy;

    public TrainingDummyEntity(EntityType<? extends TrainingDummyEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_VARIANT, 0);
    }

    public TrainingStructure.Variant getVariant() {
        return TrainingStructure.Variant.byIndex(entityData.get(DATA_VARIANT));
    }

    public void setVariant(TrainingStructure.Variant variant) {
        entityData.set(DATA_VARIANT, variant.ordinal());
        refreshDimensions();
    }

    public BlockPos getAnchor() {
        return anchor;
    }

    public void setAnchor(BlockPos anchor) {
        this.anchor = anchor.immutable();
        this.frameAnchored = true;
    }

    public void setStructureDummy(boolean structureDummy) {
        this.structureDummy = structureDummy;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 20 == 0 && frameAnchored && !structureDummy
                && !TrainingStructure.isComplete(level(), anchor, getVariant())) {
            discard();
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(0.8F, 2.0F);
    }

    public void onTrainingHit(ServerPlayer player) {
        if (level().isClientSide || player.distanceToSqr(this) > 64.0D) {
            return;
        }
        int now = player.tickCount;
        int last = lastHits.getOrDefault(player.getUUID(), -100);
        if (now - last < 5) {
            return;
        }
        lastHits.put(player.getUUID(), now);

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
                SoundSource.PLAYERS, 0.5F,
                variant == TrainingStructure.Variant.ADVANCED ? 1.4F : 1.0F);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt(TAG_VARIANT, getVariant().ordinal());
        if (frameAnchored) {
            tag.putLong(TAG_ANCHOR, anchor.asLong());
        }
        if (structureDummy) {
            tag.putBoolean(TAG_STRUCTURE_DUMMY, true);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setVariant(TrainingStructure.Variant.byIndex(tag.getInt(TAG_VARIANT)));
        structureDummy = tag.getBoolean(TAG_STRUCTURE_DUMMY);
        if (tag.contains(TAG_ANCHOR) && !structureDummy && tag.getLong(TAG_ANCHOR) != 0L) {
            setAnchor(BlockPos.of(tag.getLong(TAG_ANCHOR)));
        }
        setCustomName(net.minecraft.network.chat.Component.translatable(
                "entity.wudao.training_dummy." + getVariant().id()));
        setCustomNameVisible(true);
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        return position();
    }

    @Override
    public boolean canChangeDimensions(Level from, Level to) {
        return false;
    }
}