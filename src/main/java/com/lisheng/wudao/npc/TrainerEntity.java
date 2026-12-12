package com.lisheng.wudao.npc;

import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaGrade;
import com.lisheng.wudao.gongfa.GongfaProficiency;
import com.lisheng.wudao.gongfa.GongfaProgress;
import com.lisheng.wudao.gongfa.GongfaService;
import com.lisheng.wudao.gongfa.GongfaTable;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.network.TrainerOfferPayload;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TrainerEntity extends AbstractMartialArtistEntity {
    private static final String TAG_FAVORS = "WudaoTrainerFavor";
    private static final int MIN_FAVOR = -100;
    private static final int MAX_FAVOR = 100;
    private static final String TAG_TEACHING = "WudaoTrainerTeaching";

    private final Map<UUID, Integer> favors = new HashMap<>();
    private final List<ResourceLocation> teachingPool = new ArrayList<>();
    private int teachingRevision = -1;

    public TrainerEntity(EntityType<? extends TrainerEntity> type, Level level) {
        super(type, level, NpcType.TRAINER);
    }

    @Override
    public void setRealm(int stage) {
        int previous = getRealmStage();
        super.setRealm(Math.max(1, stage));
        if (previous != getRealmStage()) {
            teachingPool.clear();
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10,
                true, false, entity -> entity instanceof Player player && shouldAttackPlayer(player)));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (tryGift(serverPlayer)) {
                return InteractionResult.CONSUME;
            }
            sendOffers(serverPlayer);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    public int baseFavor(Player player) {
        return clampFavor(favors.getOrDefault(player.getUUID(), TrainerConfig.initialFavor()));
    }

    public int favor(Player player) {
        int favor = baseFavor(player);
        if (player.hasEffect(MobEffects.HERO_OF_THE_VILLAGE)) {
            favor += TrainerConfig.heroBonus();
        }
        return clampFavor(favor);
    }

    private boolean shouldAttackPlayer(Player player) {
        return TrainerConfig.attackNegativeFavor()
                && !player.isCreative()
                && !player.isSpectator()
                && favor(player) < 0;
    }

    private int addFavor(Player player, int delta) {
        if (delta == 0) {
            return baseFavor(player);
        }
        int updated = clampFavor(baseFavor(player) + delta);
        favors.put(player.getUUID(), updated);
        if (getTarget() == player && favor(player) >= 0) {
            setTarget(null);
        }
        return updated;
    }

    private static int clampFavor(int favor) {
        return Math.max(MIN_FAVOR, Math.min(MAX_FAVOR, favor));
    }

    private boolean tryGift(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        TrainerConfig.Gift gift = TrainerConfig.giftFor(stack);
        if (gift == null) {
            return false;
        }
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        int favor = addFavor(player, gift.points());
        player.displayClientMessage(Component.translatable("wudao.message.trainer.gift",
                stack.getHoverName(), gift.points(), favor), false);
        return true;
    }

    private void sendOffers(ServerPlayer player) {
        ensureTeachingPool();
        int favor = favor(player);
        PlayerWudaoData data = WudaoPlayerService.data(player);
        Set<ResourceLocation> ids = new LinkedHashSet<>(teachingPool);
        ids.addAll(data.getLearned().keySet());
        List<TrainerOfferPayload.Offer> offers = new ArrayList<>();
        for (ResourceLocation id : ids) {
            GongfaDefinition definition = GongfaTable.get(id);
            if (definition == null) {
                continue;
            }
            GongfaDefinition.TeachCost cost = TrainerConfig.discountedCost(definition.teachCost(), favor);
            GongfaDefinition.TeachCost consult = TrainerConfig.consultCost(definition, favor);
            int requiredFavor = TrainerConfig.requiredFavor(definition.grade());
            boolean unlocked = favor >= requiredFavor;
            boolean consultAvailable = data.getLearned().containsKey(id)
                    && consultAvailable(player, data, id);
            offers.add(new TrainerOfferPayload.Offer(id, cost.experience(), cost.emeralds(),
                    unlocked, requiredFavor, consult.experience(), consult.emeralds(),
                    consultAvailable));
        }
        PacketDistributor.sendToPlayer(player, new TrainerOfferPayload(getId(), favor, offers));
    }

    private static boolean consultAvailable(ServerPlayer player, PlayerWudaoData data,
                                            ResourceLocation id) {
        long day = player.level().getGameTime() / 24000L;
        if (data.getTrainingDay() != day) {
            return true;
        }
        return data.getTrainingCount("consult:" + id) < TrainerConfig.consultDailyLimit();
    }

    private void ensureTeachingPool() {
        int revision = TrainerConfig.revision();
        if (!teachingPool.isEmpty() && teachingRevision == revision) {
            return;
        }
        if (teachingRevision != revision) {
            teachingPool.clear();
            teachingRevision = revision;
        }
        RandomSource random = RandomSource.create(
                getUUID().getMostSignificantBits() ^ getUUID().getLeastSignificantBits()
                        ^ ((long) getRealmStage() * 0x9E3779B97F4A7C15L));
        Map<GongfaGrade, List<GongfaDefinition>> byGrade = new EnumMap<>(GongfaGrade.class);
        for (GongfaGrade grade : GongfaGrade.values()) {
            byGrade.put(grade, new ArrayList<>());
        }
        int cap = getRealmStage();
        for (GongfaDefinition definition : GongfaTable.all()) {
            if (definition.requirements().realm() <= cap) {
                byGrade.get(definition.grade()).add(definition);
            }
        }
        for (GongfaGrade grade : GongfaGrade.values()) {
            int quota = TrainerConfig.quotaFor(getRealmStage(), grade);
            List<GongfaDefinition> candidates = byGrade.get(grade);
            for (int i = 0; i < quota && !candidates.isEmpty(); i++) {
                teachingPool.add(candidates.remove(random.nextInt(candidates.size())).id());
            }
        }
    }

    public void resetTeachingPool() {
        teachingPool.clear();
        teachingRevision = -1;
    }

    public boolean teach(ServerPlayer player, ResourceLocation id) {
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null) {
            player.displayClientMessage(Component.translatable("wudao.message.gongfa.unknown",
                    id.toString()), true);
            return false;
        }
        if (definition.requirements().realm() > getRealmStage()) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.too_advanced"), true);
            return false;
        }
        ensureTeachingPool();
        if (!teachingPool.contains(id)) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.not_taught"), true);
            return false;
        }

        int favor = favor(player);
        int required = TrainerConfig.requiredFavor(definition.grade());
        if (favor < required) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.favor_locked",
                    required, favor), true);
            sendOffers(player);
            return false;
        }

        GongfaDefinition.TeachCost cost = TrainerConfig.discountedCost(definition.teachCost(), favor);
        if (!canAfford(player, cost)) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.no_funds",
                    cost.experience(), cost.emeralds()), true);
            return false;
        }

        if (!GongfaService.learn(player, id)) {
            return false;
        }

        if (cost.experience() > 0) {
            player.giveExperiencePoints(-cost.experience());
        }
        consumeEmeralds(player, cost.emeralds());
        int gained = TrainerConfig.favorGain(cost.experience(), cost.emeralds());
        int updatedFavor = addFavor(player, gained);
        if (gained > 0) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.favor_gain",
                    gained, updatedFavor), false);
        }
        sendOffers(player);
        return true;
    }

    public boolean consult(ServerPlayer player, ResourceLocation id) {
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null) {
            player.displayClientMessage(Component.translatable("wudao.message.gongfa.unknown",
                    id.toString()), true);
            return false;
        }
        PlayerWudaoData data = WudaoPlayerService.data(player);
        GongfaProgress progress = data.getLearned().get(id);
        if (progress == null) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.not_learned",
                    Component.translatable(definition.nameKey())), true);
            return false;
        }

        int favor = favor(player);
        int required = TrainerConfig.requiredFavor(definition.grade());
        if (favor < required) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.favor_locked",
                    required, favor), true);
            sendOffers(player);
            return false;
        }

        long day = player.level().getGameTime() / 24000L;
        if (data.getTrainingDay() != day) {
            data.setTrainingDay(day);
            data.getTrainingCounts().clear();
        }
        String key = "consult:" + id;
        if (data.getTrainingCount(key) >= TrainerConfig.consultDailyLimit()) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.consult_limit"), true);
            return false;
        }

        double cap = definition.threshold(GongfaProficiency.MAX_INDEX);
        if (progress.proficiency() >= GongfaProficiency.MAX_INDEX
                && progress.exp() + 1.0E-6D >= cap) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.consult_max",
                    Component.translatable(definition.nameKey())), true);
            return false;
        }

        GongfaDefinition.TeachCost cost = TrainerConfig.consultCost(definition, favor);
        if (!canAfford(player, cost)) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.no_funds",
                    cost.experience(), cost.emeralds()), true);
            return false;
        }
        double exp = TrainerConfig.consultExp(definition.grade());
        if (exp <= 0.0D) {
            player.displayClientMessage(Component.translatable("wudao.message.trainer.consult_disabled"), true);
            return false;
        }

        GongfaService.addExp(player, id, exp);
        if (cost.experience() > 0) {
            player.giveExperiencePoints(-cost.experience());
        }
        consumeEmeralds(player, cost.emeralds());
        data.setTrainingDay(day);
        data.incrementTrainingCount(key);
        WudaoPlayerService.sync(player);
        player.displayClientMessage(Component.translatable("wudao.message.trainer.consulted",
                Component.translatable(definition.nameKey()),
                com.lisheng.wudao.util.WudaoNumbers.format(exp)), false);
        sendOffers(player);
        return true;
    }

    private static boolean canAfford(ServerPlayer player, GongfaDefinition.TeachCost cost) {
        return player.totalExperience >= cost.experience()
                && countEmeralds(player) >= cost.emeralds();
    }

    private static int countEmeralds(ServerPlayer player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.EMERALD)) {
                count += stack.getCount();
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(Items.EMERALD)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void consumeEmeralds(ServerPlayer player, int amount) {
        int remaining = amount;
        if (remaining <= 0) {
            return;
        }
        for (ItemStack stack : player.getInventory().items) {
            remaining = consumeFrom(stack, remaining);
            if (remaining <= 0) {
                return;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            remaining = consumeFrom(stack, remaining);
            if (remaining <= 0) {
                return;
            }
        }
    }

    private static int consumeFrom(ItemStack stack, int amount) {
        if (amount <= 0 || !stack.is(Items.EMERALD)) {
            return amount;
        }
        int taken = Math.min(amount, stack.getCount());
        stack.shrink(taken);
        return amount - taken;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !level().isClientSide && amount > 0.0F
                && source.getEntity() instanceof ServerPlayer player) {
            int penalty = TrainerConfig.attackPenalty();
            if (penalty > 0) {
                int favor = addFavor(player, -penalty);
                player.displayClientMessage(Component.translatable("wudao.message.trainer.attack_penalty",
                        penalty, favor), false);
            }
            if (TrainerConfig.attackNegativeFavor() && favor(player) < 0
                    && !player.isCreative() && !player.isSpectator()) {
                setTarget(player);
            }
        }
        return damaged;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        CompoundTag favorTag = new CompoundTag();
        for (Map.Entry<UUID, Integer> entry : favors.entrySet()) {
            favorTag.putInt(entry.getKey().toString(), entry.getValue());
        }
        tag.put(TAG_FAVORS, favorTag);
        ListTag teaching = new ListTag();
        for (ResourceLocation id : teachingPool) {
            teaching.add(StringTag.valueOf(id.toString()));
        }
        tag.put(TAG_TEACHING, teaching);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        favors.clear();
        if (tag.contains(TAG_FAVORS)) {
            CompoundTag favorTag = tag.getCompound(TAG_FAVORS);
            for (String key : favorTag.getAllKeys()) {
                try {
                    favors.put(UUID.fromString(key), favorTag.getInt(key));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        teachingPool.clear();
        if (tag.contains(TAG_TEACHING)) {
            ListTag teaching = tag.getList(TAG_TEACHING, Tag.TAG_STRING);
            for (int i = 0; i < teaching.size(); i++) {
                ResourceLocation id = ResourceLocation.tryParse(teaching.getString(i));
                if (id != null) {
                    teachingPool.add(id);
                }
            }
        }
        teachingRevision = TrainerConfig.revision();
    }
}