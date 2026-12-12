package com.lisheng.wudao.npc;

import com.lisheng.wudao.attribute.ModAttributes;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.gongfa.GongfaIds;
import com.lisheng.wudao.gongfa.GongfaTable;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.herb.HerbStacks;
import com.lisheng.wudao.init.ModItems;
import com.lisheng.wudao.item.ManualStacks;
import com.lisheng.wudao.realm.RealmAttributeTable;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.weapon.WeaponCategory;
import com.lisheng.wudao.weapon.WeaponTier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class AbstractMartialArtistEntity extends PathfinderMob {
    private static final String TAG_REALM = "WudaoNpcRealm";
    private static final String TAG_NAME = "WudaoNpcName";
    private static final String TAG_NEILI = "WudaoNpcNeili";
    private static final String TAG_QI_SHIELD = "WudaoNpcQiShield";
    private static final double QI_SHIELD_REACTIVATE_RATIO = 0.2D;

    private static final String[] SURNAMES = {
            "李", "王", "赵", "陈", "刘", "杨", "黄", "周", "吴", "徐", "孙", "胡", "郭", "何", "高", "林"
    };
    private static final String[] GIVEN_NAMES = {
            "长风", "青山", "无极", "归尘", "破军", "沧澜", "问天", "逐月", "惊鸿", "孤影",
            "铁衣", "寒江", "流云", "定山", "止水", "凌霄", "沉舟", "踏雪", "听风", "抱朴"
    };

    private final NpcType npcType;
    private int realmStage;
    private String npcName = "";
    private boolean initialized;
    private double neili;
    private boolean qiShieldActive = true;

    protected AbstractMartialArtistEntity(EntityType<? extends AbstractMartialArtistEntity> type,
                                          Level level, NpcType npcType) {
        super(type, level);
        this.npcType = npcType;
        this.setPersistenceRequired();
        this.setCanPickUpLoot(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.ATTACK_SPEED, 4.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D)
                .add(Attributes.OXYGEN_BONUS, 0.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.0D)
                .add(ModAttributes.NEILI_MAX, 100.0D)
                .add(ModAttributes.NEILI_REGEN, 1.0D)
                .add(ModAttributes.NEILI_POWER, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public NpcType getNpcType() {
        return npcType;
    }

    public int getRealmStage() {
        return realmStage;
    }

    public String getNpcName() {
        return npcName;
    }

    public double npcNeiliMax() {
        double max = WudaoAttributes.getNeiliMax(this);
        if (max <= 0.0D) {
            max = RealmAttributeTable.value("neili_max", realmStage);
        }
        return Math.max(1.0D, max);
    }

    public double getNpcNeili() {
        return neili;
    }

    public void setNpcNeili(double amount) {
        this.neili = Math.max(0.0D, Math.min(npcNeiliMax(), amount));
    }

    public boolean isNpcShieldActive() {
        return qiShieldActive;
    }

    public void setNpcShieldActive(boolean active) {
        this.qiShieldActive = active;
    }

    public void clearNameOnDeath() {
        if (hasCustomName()) {
            setCustomName(null);
            setCustomNameVisible(false);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !isAlive()) {
            return;
        }
        double max = npcNeiliMax();
        if (neili < max) {
            neili = Math.min(max, neili + WudaoAttributes.getNeiliRegen(this) / 20.0D);
        } else if (neili > max) {
            neili = max;
        }
        if (!qiShieldActive && neili >= max * QI_SHIELD_REACTIVATE_RATIO) {
            qiShieldActive = true;
        }
    }

    public void setRealm(int stage) {
        this.realmStage = RealmTable.clamp(stage);
        this.initialized = true;

        RealmAttributeTable.applyToNpc(this, realmStage, attributeMultipliers());
        setHealth(getMaxHealth());
        this.neili = npcNeiliMax();
        this.qiShieldActive = true;

        if (npcName.isEmpty()) {
            npcName = generateName();
        }
        Component realm = RealmTable.identity(realmStage).displayName();
        setCustomName(displayNameForRealm(realm));
        setCustomNameVisible(true);

        if (!level().isClientSide) {
            equipForRealm();
        }
    }

    private void equipForRealm() {
        int tierIndex = Math.min(WeaponTier.values().length - 1, Math.max(0, realmStage / 8));
        WeaponTier tier = WeaponTier.values()[tierIndex];
        WeaponCategory category = switch (npcType) {
            case BANDIT -> (getUUID().getLeastSignificantBits() & 1L) == 0L
                    ? WeaponCategory.AXE : WeaponCategory.SWORD;
            case TRAINER, WANDERER, BOSS -> WeaponCategory.SWORD;
        };
        Item item = ModItems.WEAPONS.get(tier.id() + "_" + category.id()) == null
                ? Items.IRON_SWORD
                : ModItems.WEAPONS.get(tier.id() + "_" + category.id()).get();
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        if (npcType == NpcType.TRAINER) {
            setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.BOOK));
            setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        }
    }

    private String generateName() {
        RandomSource random = getRandom();
        return SURNAMES[random.nextInt(SURNAMES.length)] + GIVEN_NAMES[random.nextInt(GIVEN_NAMES.length)];
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!level().isClientSide && !initialized) {
            setRealm(defaultRealm());
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, spawnData);
        setPersistenceRequired();
        if (!initialized) {
            setRealm(defaultRealm());
        }
        return result;
    }

    protected RealmAttributeTable.NpcMultipliers attributeMultipliers() {
        return switch (npcType) {
            case WANDERER -> new RealmAttributeTable.NpcMultipliers(
                    WudaoConfig.NPC_WANDERER_HEALTH_MULTIPLIER.get(),
                    WudaoConfig.NPC_WANDERER_ARMOR_MULTIPLIER.get(),
                    WudaoConfig.NPC_WANDERER_ARMOR_TOUGHNESS_MULTIPLIER.get(),
                    WudaoConfig.NPC_WANDERER_ATTACK_MULTIPLIER.get());
            case TRAINER -> new RealmAttributeTable.NpcMultipliers(
                    WudaoConfig.NPC_TRAINER_HEALTH_MULTIPLIER.get(),
                    WudaoConfig.NPC_TRAINER_ARMOR_MULTIPLIER.get(),
                    WudaoConfig.NPC_TRAINER_ARMOR_TOUGHNESS_MULTIPLIER.get(),
                    WudaoConfig.NPC_TRAINER_ATTACK_MULTIPLIER.get());
            case BANDIT -> new RealmAttributeTable.NpcMultipliers(
                    WudaoConfig.NPC_BANDIT_HEALTH_MULTIPLIER.get(),
                    WudaoConfig.NPC_BANDIT_ARMOR_MULTIPLIER.get(),
                    WudaoConfig.NPC_BANDIT_ARMOR_TOUGHNESS_MULTIPLIER.get(),
                    WudaoConfig.NPC_BANDIT_ATTACK_MULTIPLIER.get());
            case BOSS -> new RealmAttributeTable.NpcMultipliers(1.0D, 1.0D, 1.0D, 1.0D);
        };
    }

    protected int defaultRealm() {
        return Math.min(20, getRandom().nextInt(13));
    }

    protected Component displayNameForRealm(Component realm) {
        return Component.translatable("wudao.npc.name", npcType.displayName(),
                Component.literal(npcName), realm);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(TAG_REALM, realmStage);
        tag.putString(TAG_NAME, npcName);
        tag.putDouble(TAG_NEILI, neili);
        tag.putBoolean(TAG_QI_SHIELD, qiShieldActive);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(TAG_NAME)) {
            npcName = tag.getString(TAG_NAME);
        }
        if (tag.contains(TAG_REALM)) {
            setRealm(tag.getInt(TAG_REALM));
        } else if (!initialized) {
            setRealm(defaultRealm());
        }
        if (tag.contains(TAG_NEILI)) {
            neili = Math.max(0.0D, Math.min(npcNeiliMax(), tag.getDouble(TAG_NEILI)));
        }
        if (tag.contains(TAG_QI_SHIELD)) {
            qiShieldActive = tag.getBoolean(TAG_QI_SHIELD);
        }
    }

    @Override
    protected int getBaseExperienceReward() {
        return 3 + realmStage * 2;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean hitByPlayer) {
        super.dropCustomDeathLoot(level, source, hitByPlayer);
        RandomSource random = getRandom();

        int realm = realmStage;
        int herbCount = 1 + realm / 8 + random.nextInt(1 + Math.max(1, realm / 12));
        int speciesIndex = Math.min(HerbSpecies.count() - 1,
                Math.max(0, realm / 5 + random.nextInt(2) - (realm < 5 ? 1 : 0)));
        HerbSpecies species = HerbSpecies.byIndex(speciesIndex);
        int age = Math.min(4, 1 + realm / 8 + random.nextInt(2));
        for (int i = 0; i < herbCount; i++) {
            spawnAtLocation(HerbStacks.create(species, species.yearsForAge(age)));
        }

        float manualChance = switch (npcType) {
            case TRAINER -> 1.0F;
            case WANDERER -> Math.min(0.65F, 0.25F + realm * 0.012F);
            case BANDIT -> Math.min(0.50F, 0.12F + realm * 0.012F);
            case BOSS -> 1.0F;
        };
        if (random.nextFloat() < manualChance) {
            ResourceLocation manualId = GongfaTable.randomWeightedForRealm(random, realm);
            if (manualId == null) {
                manualId = GongfaIds.BUILTIN.get(random.nextInt(GongfaIds.BUILTIN.size()));
            }
            spawnAtLocation(ManualStacks.create(manualId));
        }

        float weaponChance = Math.min(0.55F, 0.06F + realm * 0.015F);
        if (random.nextFloat() < weaponChance) {
            ItemStack weapon = getMainHandItem().copy();
            if (!weapon.isEmpty()) {
                spawnAtLocation(weapon);
            }
        }

        if (npcType == NpcType.BANDIT && random.nextFloat() < 0.75F) {
            int emeralds = 1 + realm / 10 + random.nextInt(1 + Math.max(1, realm / 15));
            spawnAtLocation(new ItemStack(Items.EMERALD, emeralds));
        }
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }
}
