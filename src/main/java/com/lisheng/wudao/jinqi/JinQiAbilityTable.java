package com.lisheng.wudao.jinqi;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.realm.RealmTable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.fml.event.config.ModConfigEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class JinQiAbilityTable {
    public record Shield(int unlockStage, double baseAbsorption, double absorptionPerPower,
                         double qiCostPerDamage, double fullEffectPower,
                         double knockbackResistanceAtFull, double explosionKnockbackResistanceAtFull,
                         double maxFireTicks, double fireTicksAtFull) {
    }

    public record Infusion(int unlockStage, double drainFlatPerSecond, double drainPercentPerSecond,
                           double breakSpeedPerPower, double jumpStrengthPerPower,
                           double attackBaseDamage, double attackDamagePerPower,
                           double attackQiCostBase, double attackQiCostPerDamage,
                           double armorPenetrationPerPower, double maxArmorPenetration,
                           int reachUnlockStage, double blockReachBase, double blockReachPerPower,
                           double entityReachBase, double entityReachPerPower) {
    }

    public record Sustenance(int foodUnlockStage, int saturationUnlockStage, int intervalTicks,
                             int foodPerInterval, double saturationPerInterval,
                             double qiCostPerFood, double qiCostPerSaturation) {
    }

    public record Flight(int unlockStage, double speedMultiplier) {
    }

    public record Breath(int unlockStage, double triggerAirRatio, int intervalTicks,
                         int airPerInterval, double qiCost) {
    }

    public record Innate(int coldUnlockStage, int lavaCactusUnlockStage,
                         int powderSnowUnlockStage, int nightVisionUnlockStage,
                         int nightVisionRefreshTicks, int nightVisionSkipTicks,
                         int nightVisionDurationTicks) {
    }

    public record Settings(Shield shield, Infusion infusion, Sustenance sustenance,
                           Flight flight, Breath breath, Innate innate) {
    }

    private static volatile List<? extends String> excludedSource = List.of();
    private static volatile Set<ResourceKey<DamageType>> excludedCache = Set.of();
    private static volatile Settings cachedSettings;

    public static Settings settings() {
        Settings snapshot = cachedSettings;
        if (snapshot == null) {
            synchronized (JinQiAbilityTable.class) {
                snapshot = cachedSettings;
                if (snapshot == null) {
                    snapshot = buildSettings();
                    cachedSettings = snapshot;
                }
            }
        }
        return snapshot;
    }

    public static void invalidate() {
        cachedSettings = null;
    }

    public static void invalidateOnConfigReload(ModConfigEvent.Reloading event) {
        invalidate();
    }

    private static Settings buildSettings() {
        return new Settings(
                new Shield(
                        WudaoConfig.JINQI_SHIELD_UNLOCK_STAGE.get(),
                        WudaoConfig.JINQI_SHIELD_BASE_ABSORPTION.get(),
                        WudaoConfig.JINQI_SHIELD_ABSORPTION_PER_POWER.get(),
                        WudaoConfig.JINQI_SHIELD_QI_COST_PER_DAMAGE.get(),
                        WudaoConfig.JINQI_SHIELD_FULL_EFFECT_POWER.get(),
                        WudaoConfig.JINQI_SHIELD_KNOCKBACK_RESISTANCE_AT_FULL.get(),
                        WudaoConfig.JINQI_SHIELD_EXPLOSION_KNOCKBACK_RESISTANCE_AT_FULL.get(),
                        WudaoConfig.JINQI_SHIELD_MAX_FIRE_TICKS.get(),
                        WudaoConfig.JINQI_SHIELD_FIRE_TICKS_AT_FULL.get()),
                new Infusion(
                        WudaoConfig.JINQI_INFUSION_UNLOCK_STAGE.get(),
                        WudaoConfig.JINQI_INFUSION_DRAIN_FLAT_PER_SECOND.get(),
                        WudaoConfig.JINQI_INFUSION_DRAIN_PERCENT_PER_SECOND.get(),
                        WudaoConfig.JINQI_INFUSION_BREAK_SPEED_PER_POWER.get(),
                        WudaoConfig.JINQI_INFUSION_JUMP_STRENGTH_PER_POWER.get(),
                        WudaoConfig.JINQI_INFUSION_ATTACK_BASE_DAMAGE.get(),
                        WudaoConfig.JINQI_INFUSION_ATTACK_DAMAGE_PER_POWER.get(),
                        WudaoConfig.JINQI_INFUSION_ATTACK_QI_COST_BASE.get(),
                        WudaoConfig.JINQI_INFUSION_ATTACK_QI_COST_PER_DAMAGE.get(),
                        WudaoConfig.JINQI_INFUSION_ARMOR_PENETRATION_PER_POWER.get(),
                        WudaoConfig.JINQI_INFUSION_MAX_ARMOR_PENETRATION.get(),
                        WudaoConfig.JINQI_INFUSION_REACH_UNLOCK_STAGE.get(),
                        WudaoConfig.JINQI_INFUSION_BLOCK_REACH_BASE.get(),
                        WudaoConfig.JINQI_INFUSION_BLOCK_REACH_PER_POWER.get(),
                        WudaoConfig.JINQI_INFUSION_ENTITY_REACH_BASE.get(),
                        WudaoConfig.JINQI_INFUSION_ENTITY_REACH_PER_POWER.get()),
                new Sustenance(
                        WudaoConfig.JINQI_SUSTENANCE_FOOD_UNLOCK_STAGE.get(),
                        WudaoConfig.JINQI_SUSTENANCE_SATURATION_UNLOCK_STAGE.get(),
                        WudaoConfig.JINQI_SUSTENANCE_INTERVAL_TICKS.get(),
                        WudaoConfig.JINQI_SUSTENANCE_FOOD_PER_INTERVAL.get(),
                        WudaoConfig.JINQI_SUSTENANCE_SATURATION_PER_INTERVAL.get(),
                        WudaoConfig.JINQI_SUSTENANCE_QI_COST_PER_FOOD.get(),
                        WudaoConfig.JINQI_SUSTENANCE_QI_COST_PER_SATURATION.get()),
                new Flight(WudaoConfig.JINQI_FLIGHT_UNLOCK_STAGE.get(),
                        WudaoConfig.JINQI_FLIGHT_SPEED_MULTIPLIER.get()),
                new Breath(
                        WudaoConfig.INNATE_BREATH_UNLOCK_STAGE.get(),
                        WudaoConfig.INNATE_BREATH_AIR_RATIO.get(),
                        WudaoConfig.INNATE_BREATH_INTERVAL_TICKS.get(),
                        WudaoConfig.INNATE_BREATH_AIR_PER_INTERVAL.get(),
                        WudaoConfig.INNATE_BREATH_QI_COST.get()),
                new Innate(
                        WudaoConfig.INNATE_COLD_UNLOCK_STAGE.get(),
                        WudaoConfig.INNATE_LAVA_CACTUS_UNLOCK_STAGE.get(),
                        WudaoConfig.INNATE_POWDER_SNOW_UNLOCK_STAGE.get(),
                        WudaoConfig.INNATE_NIGHT_VISION_UNLOCK_STAGE.get(),
                        WudaoConfig.INNATE_NIGHT_VISION_REFRESH_TICKS.get(),
                        WudaoConfig.INNATE_NIGHT_VISION_SKIP_TICKS.get(),
                        WudaoConfig.INNATE_NIGHT_VISION_DURATION_TICKS.get()));
    }

    public static boolean isExcluded(DamageSource source) {
        for (ResourceKey<DamageType> key : excluded()) {
            if (source.is(key)) {
                return true;
            }
        }
        return false;
    }

    public static List<String> validate() {
        List<String> issues = new ArrayList<>();
        Settings snapshot = settings();
        Shield shield = snapshot.shield();
        Infusion infusion = snapshot.infusion();
        Sustenance sustenance = snapshot.sustenance();
        Flight flight = snapshot.flight();
        Breath breath = snapshot.breath();
        Innate innate = snapshot.innate();

        checkStage(issues, "劲气护体", shield.unlockStage());
        checkStage(issues, "劲气附着", infusion.unlockStage());
        checkStage(issues, "劲气附着触及", infusion.reachUnlockStage());
        checkStage(issues, "辟谷", sustenance.foodUnlockStage());
        checkStage(issues, "补充饱和度", sustenance.saturationUnlockStage());
        checkStage(issues, "飞行", flight.unlockStage());
        checkStage(issues, "以气补氧", breath.unlockStage());
        checkStage(issues, "极寒免疫", innate.coldUnlockStage());
        checkStage(issues, "岩浆/仙人掌免疫", innate.lavaCactusUnlockStage());
        checkStage(issues, "踏雪无痕", innate.powderSnowUnlockStage());
        checkStage(issues, "夜视", innate.nightVisionUnlockStage());
        if (innate.nightVisionRefreshTicks() <= 0) {
            issues.add("夜视刷新间隔必须大于 0");
        }
        if (innate.nightVisionSkipTicks() < 0) {
            issues.add("夜视跳过阈值不能为负");
        }
        if (innate.nightVisionDurationTicks() <= innate.nightVisionSkipTicks()) {
            issues.add("夜视给予时长必须大于跳过阈值");
        }
        checkNonNegative(issues, "飞行速度倍率", flight.speedMultiplier());
        double powerFactor = WudaoConfig.JINQI_POWER_FACTOR.get();
        if (powerFactor < 1.0D || powerFactor > 3.0D) {
            issues.add("劲气影响因子必须在 1~3 之间");
        }
        checkNonNegative(issues, "劲气护体基础抵消", shield.baseAbsorption());
        checkNonNegative(issues, "劲气护体强度系数", shield.absorptionPerPower());
        checkNonNegative(issues, "劲气护体耗气", shield.qiCostPerDamage());
        checkNonNegative(issues, "劲气护体击退抗性", shield.knockbackResistanceAtFull());
        checkNonNegative(issues, "劲气护体爆炸击退抗性", shield.explosionKnockbackResistanceAtFull());
        checkNonNegative(issues, "劲气护体着火上限", shield.maxFireTicks());
        checkNonNegative(issues, "劲气护体满强度着火", shield.fireTicksAtFull());
        checkNonNegative(issues, "辟谷间隔", sustenance.intervalTicks());
        checkNonNegative(issues, "辟谷饱食度", sustenance.foodPerInterval());
        checkNonNegative(issues, "辟谷饱和度", sustenance.saturationPerInterval());
        checkNonNegative(issues, "辟谷耗气", sustenance.qiCostPerFood());
        checkNonNegative(issues, "饱和度耗气", sustenance.qiCostPerSaturation());
        if (shield.fullEffectPower() <= 1.0D) {
            issues.add("劲气护体满强度劲气强度必须大于 1");
        }
        if (shield.maxFireTicks() < shield.fireTicksAtFull()) {
            issues.add("劲气护体着火上限不能小于满强度着火 tick");
        }
        if (sustenance.intervalTicks() <= 0) {
            issues.add("辟谷间隔必须大于 0");
        }
        if (breath.triggerAirRatio() <= 0.0D || breath.triggerAirRatio() > 1.0D) {
            issues.add("以气补氧触发比例必须在 0~1 之间");
        }
        if (breath.intervalTicks() <= 0) {
            issues.add("以气补氧间隔必须大于 0");
        }
        checkNonNegative(issues, "以气补氧量", breath.airPerInterval());
        checkNonNegative(issues, "以气补氧耗气", breath.qiCost());
        checkNonNegative(issues, "劲气附着耗气", infusion.drainFlatPerSecond());
        checkNonNegative(issues, "劲气附着百分比耗气", infusion.drainPercentPerSecond());
        checkNonNegative(issues, "劲气附着挖掘", infusion.breakSpeedPerPower());
        checkNonNegative(issues, "劲气附着跳跃", infusion.jumpStrengthPerPower());
        checkNonNegative(issues, "劲气附着攻击", infusion.attackBaseDamage());
        checkNonNegative(issues, "劲气附着攻击强度", infusion.attackDamagePerPower());
        checkNonNegative(issues, "劲气附着攻击耗气", infusion.attackQiCostBase());
        checkNonNegative(issues, "劲气附着攻击耗气系数", infusion.attackQiCostPerDamage());
        checkNonNegative(issues, "劲气附着破甲", infusion.armorPenetrationPerPower());
        checkNonNegative(issues, "劲气附着触及", infusion.blockReachBase());
        checkNonNegative(issues, "劲气附着触及系数", infusion.blockReachPerPower());
        checkNonNegative(issues, "劲气附着实体触及", infusion.entityReachBase());
        checkNonNegative(issues, "劲气附着实体触及系数", infusion.entityReachPerPower());
        if (infusion.maxArmorPenetration() < 0.0D || infusion.maxArmorPenetration() > 1.0D) {
            issues.add("劲气附着最大破甲必须在 0~1 之间");
        }
        if (infusion.drainPercentPerSecond() > 100.0D) {
            issues.add("劲气附着百分比耗气不能超过 100");
        }
        for (String id : WudaoConfig.JINQI_SHIELD_EXCLUDED_DAMAGE_TYPES.get()) {
            if (ResourceLocation.tryParse(id) == null) {
                issues.add("劲气护体排除伤害类型无效：" + id);
            }
        }
        return issues;
    }

    private static Set<ResourceKey<DamageType>> excluded() {
        List<? extends String> configured = WudaoConfig.JINQI_SHIELD_EXCLUDED_DAMAGE_TYPES.get();
        if (configured == excludedSource) {
            return excludedCache;
        }
        synchronized (JinQiAbilityTable.class) {
            if (configured != excludedSource) {
                Set<ResourceKey<DamageType>> parsed = new LinkedHashSet<>();
                for (String id : configured) {
                    ResourceLocation location = ResourceLocation.tryParse(id);
                    if (location == null) {
                        WudaoMod.LOGGER.warn("劲气护体排除伤害类型无效：{}", id);
                        continue;
                    }
                    parsed.add(ResourceKey.create(Registries.DAMAGE_TYPE, location));
                }
                excludedCache = Set.copyOf(parsed);
                excludedSource = configured;
            }
            return excludedCache;
        }
    }

    private static void checkStage(List<String> issues, String name, int stage) {
        if (stage < 0 || stage > RealmTable.MAX_STAGE) {
            issues.add(name + "解锁阶位必须在 0~" + RealmTable.MAX_STAGE + " 之间");
        }
    }

    private static void checkNonNegative(List<String> issues, String name, double value) {
        if (!Double.isFinite(value) || value < 0.0D) {
            issues.add(name + "必须是非负数");
        }
    }

    private JinQiAbilityTable() {
    }
}
