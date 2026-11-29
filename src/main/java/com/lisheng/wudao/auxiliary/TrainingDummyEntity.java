package com.lisheng.wudao.auxiliary;

import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.martial.MartialSkillService;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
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
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
    private static final String TAG_DURABILITY = "WudaoTrainingDurability";

    private final Map<UUID, Integer> lastHits = new HashMap<>();
    private BlockPos anchor = BlockPos.ZERO;
    private boolean frameAnchored;
    private boolean structureDummy;
    private int durability;

    public TrainingDummyEntity(EntityType<? extends TrainingDummyEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        durability = getVariant().maxDurability();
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
        if (level().isClientSide) {
            return;
        }
        if (tickCount % 20 == 0 && frameAnchored && !structureDummy
                && !TrainingStructure.isComplete(level(), anchor, getVariant())) {
            discard();
            return;
        }
        int maxDurability = getVariant().maxDurability();
        if (durability < maxDurability && tickCount % getVariant().regenTicks() == 0) {
            durability++;
        }
        if (tickCount % 600 == 0) {
            lastHits.entrySet().removeIf(entry -> tickCount - entry.getValue() > 2400);
        }
    }

    public int getDurability() {
        return durability;
    }

    public int maxDurability() {
        return getVariant().maxDurability();
    }

    public void resetDurability() {
        durability = maxDurability();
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
        TrainingStructure.Variant variant = getVariant();
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && !variant.isRepairItem(stack)) {
            return InteractionResult.PASS;
        }
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer server)) {
            return InteractionResult.PASS;
        }
        if (stack.isEmpty()) {
            server.displayClientMessage(Component.translatable("wudao.message.training.durability",
                    durability, variant.maxDurability()), true);
            return InteractionResult.SUCCESS;
        }
        int max = variant.maxDurability();
        if (durability >= max) {
            server.displayClientMessage(Component.translatable("wudao.message.training.repair_full"), true);
            return InteractionResult.SUCCESS;
        }

        int repaired = Math.min(variant.repairAmount(), max - durability);
        durability += repaired;
        if (!server.isCreative()) {
            stack.shrink(1);
        }
        server.displayClientMessage(Component.translatable("wudao.message.training.repaired",
                repaired, durability, max), true);
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    getX(), getY() + 1.0D, getZ(), 8, 0.3D, 0.4D, 0.3D, 0.02D);
        }
        level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.2F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(0.8F, 2.0F);
    }

    public void onTrainingHit(ServerPlayer player) {
        if (level().isClientSide || player.distanceToSqr(this) > 64.0D) {
            return;
        }
        if (durability <= 0) {
            breakDummy(player);
            return;
        }
        int now = player.tickCount;
        int last = lastHits.getOrDefault(player.getUUID(), -100);
        if (now - last < 5) {
            return;
        }
        lastHits.put(player.getUUID(), now);

        TrainingStructure.Variant variant = getVariant();
        PlayerWudaoData data = WudaoPlayerService.data(player);
        long day = level().getGameTime() / 24000L;
        if (data.getTrainingDay() != day) {
            data.setTrainingDay(day);
            data.getTrainingCounts().clear();
        }
        int used = data.getTrainingCount(variant.id());
        if (used >= variant.dailyLimit()) {
            player.displayClientMessage(Component.translatable("wudao.message.training.daily_limit",
                    variant.dailyLimit()), true);
            return;
        }

        if (!MartialSkillService.trainAtDummy(player, variant.multiplier())) {
            return;
        }

        data.incrementTrainingCount(variant.id());
        data.setTrainingDay(day);
        WudaoPlayerService.sync(player);
        durability = Math.max(0, durability - WudaoConfig.TRAINING_DURABILITY_LOSS.get());
        if (durability <= 0) {
            breakDummy(player);
            return;
        }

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

    private void breakDummy(ServerPlayer player) {
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.POOF,
                    getX(), getY() + 0.8D, getZ(), 16, 0.35D, 0.45D, 0.35D, 0.02D);
        }
        level().playSound(null, blockPosition(), SoundEvents.ITEM_BREAK,
                SoundSource.BLOCKS, 0.9F, 0.8F);
        player.displayClientMessage(Component.translatable("wudao.message.training.broken"), true);
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt(TAG_VARIANT, getVariant().ordinal());
        tag.putInt(TAG_DURABILITY, durability);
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
        durability = tag.contains(TAG_DURABILITY)
                ? Math.max(1, Math.min(maxDurability(), tag.getInt(TAG_DURABILITY)))
                : maxDurability();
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