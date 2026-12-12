package com.lisheng.wudao.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class WudaoConfig {
    private static final List<String> DEFAULT_EXCLUDED_DAMAGE_TYPES = List.of(
            "minecraft:magic",
            "minecraft:indirect_magic",
            "minecraft:dragon_breath",
            "minecraft:wither",
            "minecraft:sonic_boom",
            "minecraft:starve",
            "minecraft:drown",
            "minecraft:outside_border",
            "minecraft:fell_out_of_world",
            "minecraft:generic_kill");

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue MEDITATION_CULTIVATION_PER_SECOND;
    public static final ModConfigSpec.DoubleValue MEDITATION_NEILI_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue CANCEL_MEDITATION_ON_MOVE;
    public static final ModConfigSpec.DoubleValue MEDITATION_MOVE_THRESHOLD;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MEDITATION_MAX_SECONDS;
    public static final ModConfigSpec.IntValue MEDITATION_SEDIMENTATION_TICKS;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> MEDITATION_INTERNAL_GRADE_MULTIPLIERS;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> MEDITATION_INTERNAL_PROFICIENCY_MULTIPLIERS;
    public static final ModConfigSpec.DoubleValue MEDITATION_INTERNAL_EXP_PER_SECOND;
    public static final ModConfigSpec.DoubleValue BREAKTHROUGH_FAILURE_CULTIVATION_LOSS;
    public static final ModConfigSpec.IntValue BREAKTHROUGH_FAILURE_COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue BREAKTHROUGH_FAILURE_CHANCE_BONUS;
    public static final ModConfigSpec.DoubleValue BREAKTHROUGH_NEILI_RATIO;
    public static final ModConfigSpec.DoubleValue BREAKTHROUGH_HEALTH_RATIO;
    public static final ModConfigSpec.BooleanValue HUD_ENABLED;
    public static final ModConfigSpec.EnumValue<HudAnchor> HUD_ANCHOR;
    public static final ModConfigSpec.IntValue HUD_OFFSET_X;
    public static final ModConfigSpec.IntValue HUD_OFFSET_Y;
    public static final ModConfigSpec.DoubleValue HUD_SCALE;
    public static final ModConfigSpec.DoubleValue HUD_OPACITY;
    public static final ModConfigSpec.BooleanValue DEATH_RESET_WUDAO;
    public static final ModConfigSpec.BooleanValue NPC_SPAWN_ENABLED;
    public static final ModConfigSpec.IntValue NPC_SPAWN_INTERVAL_TICKS;
    public static final ModConfigSpec.DoubleValue NPC_SPAWN_CHANCE;
    public static final ModConfigSpec.DoubleValue NPC_WANDERER_VILLAGE_CHANCE;
    public static final ModConfigSpec.DoubleValue NPC_WANDERER_WILD_CHANCE;
    public static final ModConfigSpec.IntValue NPC_MAX_NEARBY;
    public static final ModConfigSpec.DoubleValue NPC_WANDERER_HEALTH_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_WANDERER_ARMOR_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_WANDERER_ARMOR_TOUGHNESS_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_WANDERER_ATTACK_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_TRAINER_HEALTH_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_TRAINER_ARMOR_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_TRAINER_ARMOR_TOUGHNESS_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_TRAINER_ATTACK_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_BANDIT_HEALTH_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_BANDIT_ARMOR_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_BANDIT_ARMOR_TOUGHNESS_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue NPC_BANDIT_ATTACK_MULTIPLIER;
    public static final ModConfigSpec.IntValue BATH_COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue BATH_BASE_TOLERANCE;
    public static final ModConfigSpec.DoubleValue BATH_TOLERANCE_PER_STAGE;
    public static final ModConfigSpec.DoubleValue BATH_POWER_BASE;
    public static final ModConfigSpec.DoubleValue BATH_POWER_PER_HUNDRED_YEARS;
    public static final ModConfigSpec.IntValue BATH_BACKLASH_BASE_SECONDS;
    public static final ModConfigSpec.IntValue BATH_BACKLASH_MAX_SECONDS;
    public static final ModConfigSpec.IntValue BATH_BASE_SECONDS;
    public static final ModConfigSpec.IntValue BATH_MAX_BONUS_SECONDS;
    public static final ModConfigSpec.IntValue BATH_SECONDS_PER_HUNDRED_YEARS;
    public static final ModConfigSpec.IntValue BATH_EXP_BASE;
    public static final ModConfigSpec.IntValue BATH_EXP_PER_HUNDRED_YEARS;
    public static final ModConfigSpec.IntValue BATH_EXP_MAX;
    public static final ModConfigSpec.DoubleValue BLOCK_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.IntValue BLOCK_HUNGER_COST;
    public static final ModConfigSpec.DoubleValue BLOCK_FRONT_DOT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCK_DAMAGE_TYPES;
    public static final ModConfigSpec.IntValue PILL_EAT_TICKS;
    public static final ModConfigSpec.IntValue PILL_RESISTANCE_WINDOW_TICKS;
    public static final ModConfigSpec.IntValue PILL_RESISTANCE_FREE_USES;
    public static final ModConfigSpec.DoubleValue PILL_RESISTANCE_DECAY_PER_USE;
    public static final ModConfigSpec.DoubleValue PILL_RESISTANCE_MIN_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue PILL_CULTIVATION_INTERNAL_RATIO;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> TRAINING_DURABILITY;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> TRAINING_DAILY_LIMITS;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> TRAINING_REGEN_TICKS;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> TRAINING_REPAIR_AMOUNTS;
    public static final ModConfigSpec.IntValue TRAINING_DURABILITY_LOSS;
    public static final ModConfigSpec.DoubleValue WEIGHTED_VEST_TRAINING_GAIN;
    public static final ModConfigSpec.DoubleValue WEIGHTED_VEST_SPEED_PENALTY;
    public static final ModConfigSpec.DoubleValue WEIGHTED_LEGGINGS_TRAINING_GAIN;
    public static final ModConfigSpec.DoubleValue WEIGHTED_LEGGINGS_SPEED_PENALTY;
    public static final ModConfigSpec.DoubleValue ADVANCED_DUMMY_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue JINQI_POWER_FACTOR;
    public static final ModConfigSpec.IntValue JINQI_SHIELD_UNLOCK_STAGE;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_BASE_ABSORPTION;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_ABSORPTION_PER_POWER;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_QI_COST_PER_DAMAGE;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_FULL_EFFECT_POWER;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_KNOCKBACK_RESISTANCE_AT_FULL;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_EXPLOSION_KNOCKBACK_RESISTANCE_AT_FULL;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_MAX_FIRE_TICKS;
    public static final ModConfigSpec.DoubleValue JINQI_SHIELD_FIRE_TICKS_AT_FULL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> JINQI_SHIELD_EXCLUDED_DAMAGE_TYPES;
    public static final ModConfigSpec.IntValue JINQI_INFUSION_UNLOCK_STAGE;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_DRAIN_FLAT_PER_SECOND;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_DRAIN_PERCENT_PER_SECOND;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_BREAK_SPEED_PER_POWER;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_JUMP_STRENGTH_PER_POWER;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_ATTACK_BASE_DAMAGE;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_ATTACK_DAMAGE_PER_POWER;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_ATTACK_QI_COST_BASE;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_ATTACK_QI_COST_PER_DAMAGE;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_ARMOR_PENETRATION_PER_POWER;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_MAX_ARMOR_PENETRATION;
    public static final ModConfigSpec.IntValue JINQI_INFUSION_REACH_UNLOCK_STAGE;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_BLOCK_REACH_BASE;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_BLOCK_REACH_PER_POWER;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_ENTITY_REACH_BASE;
    public static final ModConfigSpec.DoubleValue JINQI_INFUSION_ENTITY_REACH_PER_POWER;
    public static final ModConfigSpec.IntValue JINQI_SUSTENANCE_FOOD_UNLOCK_STAGE;
    public static final ModConfigSpec.IntValue JINQI_SUSTENANCE_SATURATION_UNLOCK_STAGE;
    public static final ModConfigSpec.IntValue JINQI_SUSTENANCE_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue JINQI_SUSTENANCE_FOOD_PER_INTERVAL;
    public static final ModConfigSpec.DoubleValue JINQI_SUSTENANCE_SATURATION_PER_INTERVAL;
    public static final ModConfigSpec.DoubleValue JINQI_SUSTENANCE_QI_COST_PER_FOOD;
    public static final ModConfigSpec.DoubleValue JINQI_SUSTENANCE_QI_COST_PER_SATURATION;
    public static final ModConfigSpec.IntValue JINQI_FLIGHT_UNLOCK_STAGE;
    public static final ModConfigSpec.DoubleValue JINQI_FLIGHT_SPEED_MULTIPLIER;
    public static final ModConfigSpec.IntValue INNATE_BREATH_UNLOCK_STAGE;
    public static final ModConfigSpec.DoubleValue INNATE_BREATH_AIR_RATIO;
    public static final ModConfigSpec.IntValue INNATE_BREATH_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue INNATE_BREATH_AIR_PER_INTERVAL;
    public static final ModConfigSpec.DoubleValue INNATE_BREATH_QI_COST;
    public static final ModConfigSpec.IntValue INNATE_COLD_UNLOCK_STAGE;
    public static final ModConfigSpec.IntValue INNATE_LAVA_CACTUS_UNLOCK_STAGE;
    public static final ModConfigSpec.IntValue INNATE_POWDER_SNOW_UNLOCK_STAGE;
    public static final ModConfigSpec.IntValue INNATE_NIGHT_VISION_UNLOCK_STAGE;
    public static final ModConfigSpec.IntValue INNATE_NIGHT_VISION_REFRESH_TICKS;
    public static final ModConfigSpec.IntValue INNATE_NIGHT_VISION_SKIP_TICKS;
    public static final ModConfigSpec.IntValue INNATE_NIGHT_VISION_DURATION_TICKS;
    public static final ModConfigSpec.BooleanValue DEBUG_LOGGING;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("打坐与运功").push("cultivation");
        MEDITATION_CULTIVATION_PER_SECOND = builder
                .comment("运功每秒获得的修为，最终再乘悟性、练功效率、内功品质与熟练度")
                .defineInRange("meditationCultivationPerSecond", 5.0D, 0.0D, 10000.0D);
        MEDITATION_NEILI_MULTIPLIER = builder
                .comment("运功时的回灵倍率")
                .defineInRange("meditationNeiliMultiplier", 3.0D, 1.0D, 100.0D);
        CANCEL_MEDITATION_ON_MOVE = builder
                .comment("移动时是否中断运功")
                .define("cancelMeditationOnMove", true);
        MEDITATION_MOVE_THRESHOLD = builder
                .comment("运功允许的最大每 tick 位移（格，默认 0.01）")
                .defineInRange("meditationMoveThreshold", 0.01D, 0.001D, 1.0D);
        MEDITATION_MAX_SECONDS = builder
                .comment("单次运功最长秒数，按内功熟练度 0~3 取对应值")
                .defineList("maxSecondsByProficiency", List.of(120, 180, 240, 300),
                        value -> value instanceof Integer seconds && seconds > 0);
        MEDITATION_SEDIMENTATION_TICKS = builder
                .comment("任意一次运功结束后进入的沉淀期（tick，默认 24000 即 1 游戏日）")
                .defineInRange("sedimentationTicks", 24000, 0, 168000);
        MEDITATION_INTERNAL_GRADE_MULTIPLIERS = builder
                .comment("内功品阶对运功修为速率的倍率，按未入流~神话排列")
                .defineList("internalGradeMultipliers",
                        List.of(1.0D, 1.15D, 1.30D, 1.50D, 1.75D, 2.0D),
                        value -> value instanceof Double multiplier && multiplier >= 0.0D);
        MEDITATION_INTERNAL_PROFICIENCY_MULTIPLIERS = builder
                .comment("内功熟练度对运功修为速率的倍率，按 0~3 排列")
                .defineList("internalProficiencyMultipliers",
                        List.of(1.0D, 1.15D, 1.30D, 1.50D),
                        value -> value instanceof Double multiplier && multiplier >= 0.0D);
        MEDITATION_INTERNAL_EXP_PER_SECOND = builder
                .comment("运功每秒给予当前内功的熟练经验，再乘悟性与练功效率")
                .defineInRange("internalExpPerSecond", 5.0D, 0.0D, 10000.0D);
        builder.pop();

        builder.comment("突破").push("breakthrough");
        BREAKTHROUGH_FAILURE_CULTIVATION_LOSS = builder
                .comment("突破失败损失的当前修为比例")
                .defineInRange("failureCultivationLoss", 0.3D, 0.0D, 1.0D);
        BREAKTHROUGH_FAILURE_COOLDOWN_TICKS = builder
                .comment("突破失败后的冷却时间（tick）")
                .defineInRange("failureCooldownTicks", 1200, 0, 72000);
        BREAKTHROUGH_FAILURE_CHANCE_BONUS = builder
                .comment("每次突破失败后累积到下一次突破的基础成功率加成")
                .defineInRange("failureChanceBonus", 0.02D, 0.0D, 1.0D);
        BREAKTHROUGH_NEILI_RATIO = builder
                .comment("突破所需劲气比例（当前劲气/总劲气，默认 0.9）")
                .defineInRange("neiliRatio", 0.9D, 0.0D, 1.0D);
        BREAKTHROUGH_HEALTH_RATIO = builder
                .comment("突破所需最低生命比例（当前生命/最大生命，默认 0.9）")
                .defineInRange("healthRatio", 0.9D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("客户端显示").push("client");
        HUD_ENABLED = builder
                .comment("是否显示境界/劲气/修为 HUD")
                .define("hudEnabled", true);
        HUD_ANCHOR = builder
                .comment("HUD 锚点：TOP_LEFT / TOP_RIGHT / BOTTOM_LEFT / BOTTOM_RIGHT")
                .defineEnum("hudAnchor", HudAnchor.BOTTOM_LEFT);
        HUD_OFFSET_X = builder
                .comment("HUD 距离锚点的水平偏移（像素）")
                .defineInRange("hudOffsetX", 8, 0, 3840);
        HUD_OFFSET_Y = builder
                .comment("HUD 距离锚点的垂直偏移（像素）")
                .defineInRange("hudOffsetY", 26, 0, 2160);
        HUD_SCALE = builder
                .comment("HUD 缩放倍率")
                .defineInRange("hudScale", 1.0D, 0.5D, 2.5D);
        HUD_OPACITY = builder
                .comment("HUD 整体不透明度（0.05~1.0）")
                .defineInRange("hudOpacity", 1.0D, 0.05D, 1.0D);
        builder.pop();

        builder.comment("死亡与重置").push("death");
        DEATH_RESET_WUDAO = builder
                .comment("死亡后是否清空境界、修为、劲气、已学功法及武道物品并重新开始（默认否）")
                .define("deathResetsWudao", false);
        builder.pop();

        builder.comment("武者 NPC").push("npc");
        NPC_SPAWN_ENABLED = builder
                .comment("是否按玩家境界动态生成武者 NPC")
                .define("spawnEnabled", true);
        NPC_SPAWN_INTERVAL_TICKS = builder
                .comment("检查生成的间隔（tick）")
                .defineInRange("spawnIntervalTicks", 2400, 20, 72000);
        NPC_SPAWN_CHANCE = builder
                .comment("每次检查生成的概率")
                .defineInRange("spawnChance", 0.35D, 0.0D, 1.0D);
        NPC_WANDERER_VILLAGE_CHANCE = builder
                .comment("附近有村庄时刷出散修的概率（教习不参与随机刷新）")
                .defineInRange("wandererVillageChance", 0.85D, 0.0D, 1.0D);
        NPC_WANDERER_WILD_CHANCE = builder
                .comment("野外随机刷出散修的概率")
                .defineInRange("wandererWildChance", 0.20D, 0.0D, 1.0D);
        NPC_MAX_NEARBY = builder
                .comment("玩家附近允许的 NPC 上限")
                .defineInRange("maxNearby", 6, 0, 64);
        NPC_WANDERER_HEALTH_MULTIPLIER = npcHealthMultiplier(builder,
                "wandererHealthMultiplier", "散修生命倍率");
        NPC_WANDERER_ARMOR_MULTIPLIER = npcMultiplier(builder,
                "wandererArmorMultiplier", "散修护甲倍率");
        NPC_WANDERER_ARMOR_TOUGHNESS_MULTIPLIER = npcMultiplier(builder,
                "wandererArmorToughnessMultiplier", "散修护甲韧性倍率");
        NPC_WANDERER_ATTACK_MULTIPLIER = npcMultiplier(builder,
                "wandererAttackMultiplier", "散修攻击倍率");
        NPC_TRAINER_HEALTH_MULTIPLIER = npcHealthMultiplier(builder,
                "trainerHealthMultiplier", "武馆教习生命倍率");
        NPC_TRAINER_ARMOR_MULTIPLIER = npcMultiplier(builder,
                "trainerArmorMultiplier", "武馆教习护甲倍率");
        NPC_TRAINER_ARMOR_TOUGHNESS_MULTIPLIER = npcMultiplier(builder,
                "trainerArmorToughnessMultiplier", "武馆教习护甲韧性倍率");
        NPC_TRAINER_ATTACK_MULTIPLIER = npcMultiplier(builder,
                "trainerAttackMultiplier", "武馆教习攻击倍率");
        NPC_BANDIT_HEALTH_MULTIPLIER = npcHealthMultiplier(builder,
                "banditHealthMultiplier", "山匪生命倍率");
        NPC_BANDIT_ARMOR_MULTIPLIER = npcMultiplier(builder,
                "banditArmorMultiplier", "山匪护甲倍率");
        NPC_BANDIT_ARMOR_TOUGHNESS_MULTIPLIER = npcMultiplier(builder,
                "banditArmorToughnessMultiplier", "山匪护甲韧性倍率");
        NPC_BANDIT_ATTACK_MULTIPLIER = npcMultiplier(builder,
                "banditAttackMultiplier", "山匪攻击倍率");
        builder.pop();

        builder.comment("辅助修炼").push("auxiliary");
        BATH_COOLDOWN_TICKS = builder
                .comment("药浴冷却（tick），默认 24000 即 1 游戏日")
                .defineInRange("bathCooldownTicks", 24000, 0, 168000);
        BATH_BASE_TOLERANCE = builder
                .comment("凡人可承受的基础药力")
                .defineInRange("bathBaseTolerance", 5.0D, 0.0D, 1000.0D);
        BATH_TOLERANCE_PER_STAGE = builder
                .comment("每提升一阶境界增加的可承受药力")
                .defineInRange("bathTolerancePerStage", 1.5D, 0.0D, 100.0D);
        BATH_POWER_BASE = builder
                .comment("每株药材提供的基础药力")
                .defineInRange("bathPowerBase", 0.5D, 0.0D, 100.0D);
        BATH_POWER_PER_HUNDRED_YEARS = builder
                .comment("每 100 年年份增加的药力")
                .defineInRange("bathPowerPerHundredYears", 1.0D, 0.0D, 100.0D);
        BATH_BACKLASH_BASE_SECONDS = builder
                .comment("药力过猛时减益的基础持续时间（秒）")
                .defineInRange("bathBacklashBaseSeconds", 30, 1, 600);
        BATH_BACKLASH_MAX_SECONDS = builder
                .comment("药力过猛时减益的持续时间上限（秒）")
                .defineInRange("bathBacklashMaxSeconds", 180, 1, 3600);
        BATH_BASE_SECONDS = builder
                .comment("药浴效果的基础持续时间（秒）")
                .defineInRange("bathBaseSeconds", 45, 1, 600);
        BATH_MAX_BONUS_SECONDS = builder
                .comment("药材年份额外提供的药浴时间上限（秒）")
                .defineInRange("bathMaxBonusSeconds", 90, 0, 600);
        BATH_SECONDS_PER_HUNDRED_YEARS = builder
                .comment("每 100 年药材额外增加的药浴时间（秒）")
                .defineInRange("bathSecondsPerHundredYears", 10, 0, 60);
        BATH_EXP_BASE = builder
                .comment("药浴给予外功的基础经验")
                .defineInRange("bathExpBase", 25, 0, 100000);
        BATH_EXP_PER_HUNDRED_YEARS = builder
                .comment("每 100 年药材额外给予的外功经验")
                .defineInRange("bathExpPerHundredYears", 20, 0, 100000);
        BATH_EXP_MAX = builder
                .comment("一次药浴给予外功经验的上限")
                .defineInRange("bathExpMax", 300, 0, 1000000);
        WEIGHTED_VEST_TRAINING_GAIN = builder
                .comment("负重衣提供的练功效率加成")
                .defineInRange("weightedVestTrainingGain", 0.35D, 0.0D, 10.0D);
        WEIGHTED_VEST_SPEED_PENALTY = builder
                .comment("负重衣造成的移动速度惩罚（比例）")
                .defineInRange("weightedVestSpeedPenalty", 0.12D, 0.0D, 0.8D);
        WEIGHTED_LEGGINGS_TRAINING_GAIN = builder
                .comment("负重绑腿提供的练功效率加成")
                .defineInRange("weightedLeggingsTrainingGain", 0.25D, 0.0D, 10.0D);
        WEIGHTED_LEGGINGS_SPEED_PENALTY = builder
                .comment("负重绑腿造成的移动速度惩罚（比例）")
                .defineInRange("weightedLeggingsSpeedPenalty", 0.08D, 0.0D, 0.8D);
        ADVANCED_DUMMY_MULTIPLIER = builder
                .comment("高级练功实体相对普通木人桩的经验倍率")
                .defineInRange("advancedDummyMultiplier", 3.0D, 1.0D, 20.0D);
        TRAINING_DURABILITY = builder
                .comment("练功设施耐久上限，按木人桩/沙袋/高级练功桩排列")
                .defineList("trainingDurability", List.of(80, 100, 500),
                        value -> value instanceof Integer amount && amount > 0);
        TRAINING_DAILY_LIMITS = builder
                .comment("每个游戏日每名玩家的提升次数上限，按木人桩/沙袋/高级练功桩排列")
                .defineList("trainingDailyLimits", List.of(30, 20, 50),
                        value -> value instanceof Integer amount && amount >= 0);
        TRAINING_REGEN_TICKS = builder
                .comment("练功设施自然恢复 1 点耐久的间隔（tick），按木人桩/沙袋/高级练功桩排列")
                .defineList("trainingRegenTicks", List.of(100, 100, 20),
                        value -> value instanceof Integer ticks && ticks > 0);
        TRAINING_REPAIR_AMOUNTS = builder
                .comment("右键修复一次恢复的耐久，按木人桩/沙袋/高级练功桩排列")
                .defineList("trainingRepairAmounts", List.of(20, 20, 50),
                        value -> value instanceof Integer amount && amount > 0);
        TRAINING_DURABILITY_LOSS = builder
                .comment("每次成功练功消耗的设施耐久")
                .defineInRange("trainingDurabilityLoss", 1, 1, 1000);
        builder.pop();

        builder.comment("格挡。按住鼠标侧键4正面格挡近战伤害，消耗饥饿度。").push("block");
        BLOCK_DAMAGE_MULTIPLIER = builder
                .comment("每点自身攻击力转化为的格挡减伤量")
                .defineInRange("damageMultiplier", 0.8D, 0.0D, 1000.0D);
        BLOCK_HUNGER_COST = builder
                .comment("成功格挡一次消耗的饥饿度")
                .defineInRange("hungerCost", 1, 0, 20);
        BLOCK_FRONT_DOT = builder
                .comment("允许格挡的正面夹角余弦阈值，0 为正面半圆，1 为完全正对")
                .defineInRange("frontDot", 0.0D, -1.0D, 1.0D);
        BLOCK_DAMAGE_TYPES = builder
                .comment("允许格挡的伤害类型 ID；默认包含 generic 与普通近战攻击")
                .defineList("damageTypes",
                        List.of("minecraft:generic", "minecraft:player_attack",
                                "minecraft:mob_attack", "minecraft:mob_attack_no_aggro"),
                        value -> value instanceof String string
                                && ResourceLocation.tryParse(string) != null);
        builder.pop();

        builder.comment("丹药").push("pill");
        PILL_EAT_TICKS = builder
                .comment("服用一颗丹药所需时间（tick，默认 20）")
                .defineInRange("eatTicks", 20, 1, 200);
        PILL_RESISTANCE_WINDOW_TICKS = builder
                .comment("抗药性统计窗口（tick，默认 2400 即 2 分钟）")
                .defineInRange("resistanceWindowTicks", 2400, 1, 168000);
        PILL_RESISTANCE_FREE_USES = builder
                .comment("窗口内同种丹药不衰减的服用次数")
                .defineInRange("resistanceFreeUses", 1, 0, 100);
        PILL_RESISTANCE_DECAY_PER_USE = builder
                .comment("超过免费次数后每颗额外服用的效果衰减比例")
                .defineInRange("resistanceDecayPerUse", 0.2D, 0.0D, 1.0D);
        PILL_RESISTANCE_MIN_MULTIPLIER = builder
                .comment("抗药性衰减后的最低效果倍率")
                .defineInRange("resistanceMinMultiplier", 0.1D, 0.01D, 1.0D);
        PILL_CULTIVATION_INTERNAL_RATIO = builder
                .comment("培元丹增加修为时，按此比例同时增加当前内功熟练经验")
                .defineInRange("cultivationInternalExpRatio", 0.6D, 0.0D, 100.0D);
        builder.pop();

        builder.comment("劲气护体与附着。修改后执行 /wudao reload 重新应用。")
                .push("jinqi");

        JINQI_POWER_FACTOR = builder
                .comment("劲气影响因子：指数作用于劲气强度超过 1 的部分；1.0 线性，1.5 默认，2.0 平方（跳跃力度固定线性）")
                .defineInRange("powerFactor", 1.5D, 1.0D, 3.0D);

        builder.comment("劲气护体：化劲后解锁，在护甲结算之后抵消物理伤害").push("shield");
        JINQI_SHIELD_UNLOCK_STAGE = builder
                .comment("护体解锁阶位（0 凡人，11 化劲初窥）")
                .defineInRange("unlockStage", 11, 0, 35);
        JINQI_SHIELD_BASE_ABSORPTION = builder
                .comment("每击基础抵消伤害")
                .defineInRange("baseAbsorption", 10.0D, 0.0D, 1000.0D);
        JINQI_SHIELD_ABSORPTION_PER_POWER = builder
                .comment("每点劲气强度增加的抵消伤害")
                .defineInRange("absorptionPerPower", 30.0D, 0.0D, 1000.0D);
        JINQI_SHIELD_QI_COST_PER_DAMAGE = builder
                .comment("抵消 1 点伤害消耗的劲气（会按劲气强度折算）")
                .defineInRange("qiCostPerDamage", 5.0D, 0.001D, 1000.0D);
        JINQI_SHIELD_FULL_EFFECT_POWER = builder
                .comment("护体击退抗性与着火减免达到满值的劲气强度")
                .defineInRange("fullEffectPower", 2.00D, 1.01D, 10.0D);
        JINQI_SHIELD_KNOCKBACK_RESISTANCE_AT_FULL = builder
                .comment("满效时的击退抗性")
                .defineInRange("knockbackResistanceAtFull", 1.0D, 0.0D, 1.0D);
        JINQI_SHIELD_EXPLOSION_KNOCKBACK_RESISTANCE_AT_FULL = builder
                .comment("满效时的爆炸击退抗性")
                .defineInRange("explosionKnockbackResistanceAtFull", 1.0D, 0.0D, 1.0D);
        JINQI_SHIELD_MAX_FIRE_TICKS = builder
                .comment("未受护体保护时的最大着火 tick")
                .defineInRange("maxFireTicks", 200.0D, 0.0D, 7200.0D);
        JINQI_SHIELD_FIRE_TICKS_AT_FULL = builder
                .comment("满效时允许保留的着火 tick")
                .defineInRange("fireTicksAtFull", 1.0D, 0.0D, 7200.0D);
        JINQI_SHIELD_EXCLUDED_DAMAGE_TYPES = builder
                .comment("护体不生效的伤害类型 ID")
                .defineList("excludedDamageTypes", DEFAULT_EXCLUDED_DAMAGE_TYPES,
                        value -> value instanceof String string
                                && ResourceLocation.tryParse(string) != null);
        builder.pop();

        builder.comment("劲气附着：暗劲后解锁，持续耗气增幅攻击、挖掘、跳跃与触及").push("infusion");
        JINQI_INFUSION_UNLOCK_STAGE = builder
                .comment("附着解锁阶位（6 暗劲初窥）")
                .defineInRange("unlockStage", 6, 0, 35);
        JINQI_INFUSION_DRAIN_FLAT_PER_SECOND = builder
                .comment("每秒固定消耗劲气")
                .defineInRange("drainFlatPerSecond", 1.0D, 0.0D, 1000.0D);
        JINQI_INFUSION_DRAIN_PERCENT_PER_SECOND = builder
                .comment("每秒按劲气上限消耗的百分比")
                .defineInRange("drainPercentPerSecond", 0.35D, 0.0D, 100.0D);
        JINQI_INFUSION_BREAK_SPEED_PER_POWER = builder
                .comment("每点劲气强度增加的挖掘速度倍率")
                .defineInRange("breakSpeedPerPower", 2.5D, 0.0D, 100.0D);
        JINQI_INFUSION_JUMP_STRENGTH_PER_POWER = builder
                .comment("每点劲气强度增加的跳跃强度（线性，不使用平方曲线）")
                .defineInRange("jumpStrengthPerPower", 0.15D, 0.0D, 10.0D);
        JINQI_INFUSION_ATTACK_BASE_DAMAGE = builder
                .comment("附着攻击的基础附伤")
                .defineInRange("attackBaseDamage", 2.0D, 0.0D, 1000.0D);
        JINQI_INFUSION_ATTACK_DAMAGE_PER_POWER = builder
                .comment("每点劲气强度增加的附伤")
                .defineInRange("attackDamagePerPower", 20.0D, 0.0D, 10000.0D);
        JINQI_INFUSION_ATTACK_QI_COST_BASE = builder
                .comment("每次附着攻击的基础耗气")
                .defineInRange("attackQiCostBase", 3.0D, 0.0D, 10000.0D);
        JINQI_INFUSION_ATTACK_QI_COST_PER_DAMAGE = builder
                .comment("每点附伤额外消耗的劲气")
                .defineInRange("attackQiCostPerDamage", 2.0D, 0.0D, 1000.0D);
        JINQI_INFUSION_ARMOR_PENETRATION_PER_POWER = builder
                .comment("每点劲气强度增加的破甲比例")
                .defineInRange("armorPenetrationPerPower", 0.9D, 0.0D, 10.0D);
        JINQI_INFUSION_MAX_ARMOR_PENETRATION = builder
                .comment("最大破甲比例")
                .defineInRange("maxArmorPenetration", 0.75D, 0.0D, 1.0D);
        JINQI_INFUSION_REACH_UNLOCK_STAGE = builder
                .comment("附着触及加成解锁阶位（26 外罡初窥）")
                .defineInRange("reachUnlockStage", 26, 0, 35);
        JINQI_INFUSION_BLOCK_REACH_BASE = builder
                .comment("方块触及基础加成")
                .defineInRange("blockReachBase", 0.5D, 0.0D, 100.0D);
        JINQI_INFUSION_BLOCK_REACH_PER_POWER = builder
                .comment("每点劲气强度增加的方块触及")
                .defineInRange("blockReachPerPower", 0.8D, 0.0D, 100.0D);
        JINQI_INFUSION_ENTITY_REACH_BASE = builder
                .comment("实体触及基础加成")
                .defineInRange("entityReachBase", 0.5D, 0.0D, 100.0D);
        JINQI_INFUSION_ENTITY_REACH_PER_POWER = builder
                .comment("每点劲气强度增加的实体触及")
                .defineInRange("entityReachPerPower", 0.8D, 0.0D, 100.0D);
        builder.pop();

        builder.comment("辟谷：抱丹后以劲气补饱食度，内罡后补饱和度").push("sustenance");
        JINQI_SUSTENANCE_FOOD_UNLOCK_STAGE = builder
                .comment("辟谷解锁阶位（16 抱丹初窥）")
                .defineInRange("foodUnlockStage", 16, 0, 35);
        JINQI_SUSTENANCE_SATURATION_UNLOCK_STAGE = builder
                .comment("补充饱和度解锁阶位（21 内罡初窥）")
                .defineInRange("saturationUnlockStage", 21, 0, 35);
        JINQI_SUSTENANCE_INTERVAL_TICKS = builder
                .comment("触发间隔（tick）")
                .defineInRange("intervalTicks", 20, 1, 7200);
        JINQI_SUSTENANCE_FOOD_PER_INTERVAL = builder
                .comment("每次回复的饱食度")
                .defineInRange("foodPerInterval", 1, 0, 20);
        JINQI_SUSTENANCE_SATURATION_PER_INTERVAL = builder
                .comment("每次回复的饱和度")
                .defineInRange("saturationPerInterval", 1.0D, 0.0D, 20.0D);
        JINQI_SUSTENANCE_QI_COST_PER_FOOD = builder
                .comment("每点饱食度消耗的劲气")
                .defineInRange("qiCostPerFood", 12.0D, 0.0D, 1000.0D);
        JINQI_SUSTENANCE_QI_COST_PER_SATURATION = builder
                .comment("每点饱和度消耗的劲气")
                .defineInRange("qiCostPerSaturation", 18.0D, 0.0D, 1000.0D);
        builder.pop();

        builder.comment("飞行").push("flight");
        JINQI_FLIGHT_UNLOCK_STAGE = builder
                .comment("飞行解锁阶位（32 见神初入）")
                .defineInRange("unlockStage", 32, 0, 35);
        JINQI_FLIGHT_SPEED_MULTIPLIER = builder
                .comment("飞行速度相对基础步行速度的倍率（默认 2.0）")
                .defineInRange("speedMultiplier", 2.0D, 0.1D, 20.0D);
        builder.pop();
        builder.pop();

        builder.comment("境界被动特性").push("innate");
        INNATE_BREATH_UNLOCK_STAGE = builder
                .comment("以劲气补氧解锁阶位（默认 16 抱丹初窥）")
                .defineInRange("breathUnlockStage", 16, 0, 35);
        INNATE_BREATH_AIR_RATIO = builder
                .comment("氧气低于最大值的比例时触发补氧")
                .defineInRange("breathTriggerAirRatio", 0.35D, 0.01D, 1.0D);
        INNATE_BREATH_INTERVAL_TICKS = builder
                .comment("补氧结算间隔（tick）")
                .defineInRange("breathIntervalTicks", 20, 1, 7200);
        INNATE_BREATH_AIR_PER_INTERVAL = builder
                .comment("每次补氧量（tick）")
                .defineInRange("breathAirPerInterval", 40, 1, 1200);
        INNATE_BREATH_QI_COST = builder
                .comment("每次补氧消耗的劲气")
                .defineInRange("breathQiCost", 5.0D, 0.0D, 10000.0D);
        INNATE_COLD_UNLOCK_STAGE = builder
                .comment("极寒免疫/霜冻归零解锁阶位（默认 16 抱丹初窥）")
                .defineInRange("coldUnlockStage", 16, 0, 35);
        INNATE_LAVA_CACTUS_UNLOCK_STAGE = builder
                .comment("岩浆块与仙人掌伤害免疫解锁阶位（默认 11 化劲初窥）")
                .defineInRange("lavaCactusUnlockStage", 11, 0, 35);
        INNATE_POWDER_SNOW_UNLOCK_STAGE = builder
                .comment("踏雪无痕解锁阶位（默认 11 化劲初窥）")
                .defineInRange("powderSnowUnlockStage", 11, 0, 35);
        INNATE_NIGHT_VISION_UNLOCK_STAGE = builder
                .comment("夜视解锁阶位（默认 32 见神初入）")
                .defineInRange("nightVisionUnlockStage", 32, 0, 35);
        INNATE_NIGHT_VISION_REFRESH_TICKS = builder
                .comment("夜视刷新检查间隔（tick，默认 100 即 5 秒）")
                .defineInRange("nightVisionRefreshTicks", 100, 20, 1200);
        INNATE_NIGHT_VISION_SKIP_TICKS = builder
                .comment("剩余夜视时长超过此值时跳过刷新（tick，默认 300 即 15 秒）")
                .defineInRange("nightVisionSkipTicks", 300, 0, 72000);
        INNATE_NIGHT_VISION_DURATION_TICKS = builder
                .comment("每次刷新时给予的夜视时长（tick，默认 600 即 30 秒）")
                .defineInRange("nightVisionDurationTicks", 600, 20, 72000);
        builder.pop();

        DEBUG_LOGGING = builder
                .comment("输出修炼调试日志")
                .define("debugLogging", false);

        SPEC = builder.build();
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
    }

    private static ModConfigSpec.DoubleValue npcMultiplier(ModConfigSpec.Builder builder,
                                                            String path, String comment) {
        return builder.comment(comment + "（从境界属性表累加值乘算）")
                .defineInRange(path, 1.5D, 0.1D, 20.0D);
    }

    private static ModConfigSpec.DoubleValue npcHealthMultiplier(ModConfigSpec.Builder builder,
                                                                  String path, String comment) {
        return builder.comment(comment + "（从境界属性表累加值乘算）")
                .defineInRange(path, 2.0D, 0.1D, 20.0D);
    }

    private WudaoConfig() {
    }
}
