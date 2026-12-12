package com.lisheng.wudao.npc;

import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaTable;
import com.lisheng.wudao.init.ModItems;
import com.lisheng.wudao.item.ManualStacks;
import com.lisheng.wudao.martial.MartialData;
import com.lisheng.wudao.realm.RealmAttributeTable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class BossEntity extends AbstractMartialArtistEntity {
    private static final String TAG_BOSS_ID = "WudaoBossId";

    private final ServerBossEvent bossEvent = new ServerBossEvent(Component.empty(),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private final Map<ResourceLocation, Integer> skillCooldowns = new HashMap<>();
    private String bossId = "";
    private int configRevision = BossConfig.revision();
    private int globalCooldown;
    private int regenTicks;

    public BossEntity(EntityType<? extends BossEntity> type, Level level) {
        super(type, level, NpcType.BOSS);
        this.setPersistenceRequired();
        this.bossEvent.setDarkenScreen(false).setCreateWorldFog(false);
    }

    @Override
    public void onAddedToLevel() {
        if (!level().isClientSide && bossId.isBlank()) {
            bossId = BossConfig.defaultBoss().id();
        }
        super.onAddedToLevel();
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new BossSkillGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, true));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10,
                true, false, entity -> entity instanceof Player player
                        && !player.isCreative() && !player.isSpectator()));
    }

    @Override
    protected RealmAttributeTable.NpcMultipliers attributeMultipliers() {
        return definition().multipliers();
    }

    @Override
    protected int defaultRealm() {
        return definition().realmStage();
    }

    @Override
    protected Component displayNameForRealm(Component realm) {
        return Component.translatable(definition().nameKey());
    }

    @Override
    public void setRealm(int stage) {
        super.setRealm(stage);
        this.bossEvent.setName(getDisplayName());
        updateBossBar();
    }

    public void setBossId(String id) {
        BossConfig.BossDefinition definition = BossConfig.get(id);
        if (definition == null) {
            definition = BossConfig.defaultBoss();
        }
        this.bossId = definition.id();
        this.configRevision = BossConfig.revision();
        setRealm(definition.realmStage());
    }

    public String getBossId() {
        return bossId;
    }

    public BossConfig.BossDefinition definition() {
        BossConfig.BossDefinition definition = BossConfig.get(bossId);
        return definition != null ? definition : BossConfig.defaultBoss();
    }

    public boolean canCastSkill(LivingEntity target) {
        if (target == null || !target.isAlive() || globalCooldown > 0
                || !getSensing().hasLineOfSight(target)) {
            return false;
        }
        double distance = distanceTo(target);
        for (BossConfig.BossSkill entry : definition().skills()) {
            if (skillCooldowns.getOrDefault(entry.id(), 0) > 0) {
                continue;
            }
            GongfaDefinition gongfa = GongfaTable.get(entry.id());
            if (gongfa == null || gongfa.martial() == null) {
                continue;
            }
            MartialData skill = gongfa.martial();
            double maxRange = skill.range() + (BossMartialService.isRanged(skill) ? 2.0D : 0.5D);
            if (distance <= maxRange) {
                return true;
            }
        }
        return false;
    }

    public boolean tryCastSkill(LivingEntity target) {
        if (!canCastSkill(target)) {
            return false;
        }
        BossConfig.BossSkill chosen = chooseSkill(target);
        if (chosen == null) {
            return false;
        }
        GongfaDefinition gongfa = GongfaTable.get(chosen.id());
        if (gongfa == null || gongfa.martial() == null
                || !(level() instanceof ServerLevel level)
                || !BossMartialService.cast(level, this, target, gongfa, definition())) {
            return false;
        }
        int cooldown = chosen.cooldownTicks() > 0
                ? chosen.cooldownTicks() : gongfa.martial().cooldown();
        skillCooldowns.put(chosen.id(), Math.max(1, cooldown));
        globalCooldown = 12;
        return true;
    }

    private @Nullable BossConfig.BossSkill chooseSkill(LivingEntity target) {
        double distance = distanceTo(target);
        BossConfig.BossSkill melee = null;
        BossConfig.BossSkill ranged = null;
        for (BossConfig.BossSkill entry : definition().skills()) {
            if (skillCooldowns.getOrDefault(entry.id(), 0) > 0) {
                continue;
            }
            GongfaDefinition gongfa = GongfaTable.get(entry.id());
            if (gongfa == null || gongfa.martial() == null) {
                continue;
            }
            MartialData skill = gongfa.martial();
            boolean isRanged = BossMartialService.isRanged(skill);
            double maxRange = skill.range() + (isRanged ? 2.0D : 0.5D);
            if (distance > maxRange) {
                continue;
            }
            if (isRanged) {
                if (ranged == null) {
                    ranged = entry;
                }
            } else if (melee == null) {
                melee = entry;
            }
        }
        if (distance <= 5.0D && melee != null) {
            return melee;
        }
        return ranged != null ? ranged : melee;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (configRevision != BossConfig.revision()) {
            configRevision = BossConfig.revision();
            setBossId(bossId);
        }
        if (globalCooldown > 0) {
            globalCooldown--;
        }
        if (!skillCooldowns.isEmpty()) {
            skillCooldowns.replaceAll((id, cooldown) -> Math.max(0, cooldown - 1));
        }
        regenTicks++;
        if (regenTicks >= 20) {
            regenTicks = 0;
            double regen = definition().healthRegenPerSecond();
            if (regen > 0.0D && getHealth() > 0.0F && getHealth() < getMaxHealth()) {
                heal((float) regen);
            }
        }
        updateBossBar();
    }

    private void updateBossBar() {
        float max = Math.max(1.0F, getMaxHealth());
        bossEvent.setProgress(Math.max(0.0F, Math.min(1.0F, getHealth() / max)));
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public void onRemovedFromLevel() {
        bossEvent.removeAllPlayers();
        super.onRemovedFromLevel();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(TAG_BOSS_ID, bossId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        bossId = tag.getString(TAG_BOSS_ID);
        if (bossId.isBlank()) {
            bossId = BossConfig.defaultBoss().id();
        } else if (BossConfig.get(bossId) == null) {
            bossId = BossConfig.defaultBoss().id();
        }
        super.readAdditionalSaveData(tag);
        configRevision = BossConfig.revision();
        bossEvent.setName(getDisplayName());
        updateBossBar();
    }

    @Override
    protected int getBaseExperienceReward() {
        return 120;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean hitByPlayer) {
        BossConfig.BossDefinition definition = definition();
        RandomSource random = getRandom();
        int emeralds = definition.lootEmeralds();
        if (emeralds > 0) {
            spawnAtLocation(new ItemStack(Items.EMERALD, emeralds));
        }
        if (!definition.lootGongfa().isEmpty()) {
            ResourceLocation id = definition.lootGongfa()
                    .get(random.nextInt(definition.lootGongfa().size()));
            if (GongfaTable.contains(id)) {
                spawnAtLocation(ManualStacks.create(id));
            }
        }
        spawnAtLocation(new ItemStack(ModItems.YUN_TIE_UPGRADE_TEMPLATE.get()));
    }
}
