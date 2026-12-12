package com.lisheng.wudao.jinqi;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.npc.AbstractMartialArtistEntity;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import com.lisheng.wudao.realm.RealmTable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class JinQiAbilityService {
    private static final ResourceLocation JUMP_MODIFIER = WudaoMod.id("jinqi_infusion_jump");
    private static final ResourceLocation BLOCK_REACH_MODIFIER = WudaoMod.id("jinqi_infusion_block_reach");
    private static final ResourceLocation ENTITY_REACH_MODIFIER = WudaoMod.id("jinqi_infusion_entity_reach");
    private static final ResourceLocation KNOCKBACK_MODIFIER = WudaoMod.id("jinqi_shield_knockback");
    private static final ResourceLocation EXPLOSION_KNOCKBACK_MODIFIER = WudaoMod.id("jinqi_shield_explosion_knockback");
    private static final double EPSILON = 1.0E-6D;

    private static double powerCurve(double power) {
        return Math.pow(Math.max(0.0D, power - 1.0D),
                Math.max(1.0D, WudaoConfig.JINQI_POWER_FACTOR.get()));
    }

    public static void toggleShield(ServerPlayer player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        JinQiAbilityTable.Settings settings = JinQiAbilityTable.settings();
        int stage = data.getRealmStage();
        if (stage < settings.shield().unlockStage()) {
            player.displayClientMessage(Component.translatable("wudao.message.jinqi.shield.locked",
                    RealmTable.get(settings.shield().unlockStage()).identity().displayName()), false);
            return;
        }

        boolean active = !data.isJinQiShieldActive();
        data.setJinQiShieldActive(active);
        updateShieldModifiers(player, data);
        player.displayClientMessage(Component.translatable(active
                ? "wudao.message.jinqi.shield.on"
                : "wudao.message.jinqi.shield.off"), true);
        sync(player);
    }

    public static void toggleInfusion(ServerPlayer player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        JinQiAbilityTable.Settings settings = JinQiAbilityTable.settings();
        int stage = data.getRealmStage();
        if (stage < settings.infusion().unlockStage()) {
            player.displayClientMessage(Component.translatable("wudao.message.jinqi.infusion.locked",
                    RealmTable.get(settings.infusion().unlockStage()).identity().displayName()), false);
            return;
        }

        boolean active = !data.isJinQiInfusionActive();
        data.setJinQiInfusionActive(active);
        updateInfusionModifiers(player, data);
        player.displayClientMessage(Component.translatable(active
                ? "wudao.message.jinqi.infusion.on"
                : "wudao.message.jinqi.infusion.off"), true);
        sync(player);
    }

    public static void onPlayerInitialized(ServerPlayer player) {
        onRealmChanged(player);
    }

    public static void onRealmChanged(ServerPlayer player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        JinQiAbilityTable.Settings settings = JinQiAbilityTable.settings();
        int stage = data.getRealmStage();
        boolean changed = false;

        if (data.isJinQiShieldActive() && stage < settings.shield().unlockStage()) {
            data.setJinQiShieldActive(false);
            changed = true;
        }
        if (data.isJinQiInfusionActive() && stage < settings.infusion().unlockStage()) {
            data.setJinQiInfusionActive(false);
            player.displayClientMessage(Component.translatable("wudao.message.jinqi.infusion.locked",
                    RealmTable.get(settings.infusion().unlockStage()).identity().displayName()), false);
            changed = true;
        }

        updateShieldModifiers(player, data);
        updateInfusionModifiers(player, data);
        applyFlight(player);
        if (changed) {
            sync(player);
        }
    }

    public static void tick(ServerPlayer player, PlayerWudaoData data) {
        if (data.isJinQiShieldActive() && data.getNeili() <= EPSILON) {
            data.setJinQiShieldActive(false);
            player.displayClientMessage(Component.translatable("wudao.message.jinqi.shield.depleted"), true);
            sync(player);
        }
        updateShieldModifiers(player, data);
        tickInnate(player, data);
        tickSustenance(player, data);
        if (!data.isJinQiInfusionActive()) {
            updateInfusionModifiers(player, data);
            return;
        }

        JinQiAbilityTable.Infusion infusion = JinQiAbilityTable.settings().infusion();
        double max = WudaoPlayerService.neiliMax(player);
        double drainPerSecond = infusion.drainFlatPerSecond()
                + max * infusion.drainPercentPerSecond() / 100.0D;
        double cost = drainPerSecond / 20.0D;
        if (data.getNeili() + EPSILON < cost) {
            data.setNeili(0.0D);
            data.setJinQiInfusionActive(false);
            updateInfusionModifiers(player, data);
            player.displayClientMessage(Component.translatable("wudao.message.jinqi.infusion.depleted")
                    .withStyle(ChatFormatting.GRAY), true);
            sync(player);
            return;
        }

        data.setNeili(Math.max(0.0D, data.getNeili() - cost));
        updateInfusionModifiers(player, data);
    }

    public static void tickInnatePre(ServerPlayer player) {
        int stage = WudaoPlayerService.data(player).getRealmStage();
        JinQiAbilityTable.Settings settings = JinQiAbilityTable.settings();
        if (stage >= settings.innate().powderSnowUnlockStage()) {
            player.setIsInPowderSnow(false);
        }
        if (stage >= settings.innate().coldUnlockStage()) {
            player.setTicksFrozen(0);
        }
    }

    private static void tickInnate(ServerPlayer player, PlayerWudaoData data) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        int stage = data.getRealmStage();
        JinQiAbilityTable.Settings settings = JinQiAbilityTable.settings();
        JinQiAbilityTable.Innate innate = settings.innate();
        JinQiAbilityTable.Breath breath = settings.breath();

        if (stage >= breath.unlockStage()
                && player.getAirSupply() < player.getMaxAirSupply() * breath.triggerAirRatio()
                && player.tickCount % breath.intervalTicks() == 0
                && data.getNeili() + EPSILON >= breath.qiCost()) {
            data.setNeili(Math.max(0.0D, data.getNeili() - breath.qiCost()));
            player.setAirSupply(Math.min(player.getMaxAirSupply(),
                    player.getAirSupply() + breath.airPerInterval()));
            sync(player);
        }
        if (stage >= innate.nightVisionUnlockStage()
                && player.tickCount % Math.max(20, innate.nightVisionRefreshTicks()) == 0) {
            MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
            if (current == null || current.getDuration() <= innate.nightVisionSkipTicks()) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                        innate.nightVisionDurationTicks(), 0, true, false, false));
            }
        }
    }

    public static void cancelInnateImmuneDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int stage = WudaoPlayerService.data(player).getRealmStage();
        if (stage < JinQiAbilityTable.settings().innate().lavaCactusUnlockStage()) {
            return;
        }
        if (event.getSource().is(DamageTypes.HOT_FLOOR)
                || event.getSource().is(DamageTypes.CACTUS)) {
            event.setCanceled(true);
        }
    }

    public static void applyBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!data.isJinQiInfusionActive()) {
            return;
        }
        JinQiAbilityTable.Infusion infusion = JinQiAbilityTable.settings().infusion();
        if (data.getRealmStage() < infusion.unlockStage()) {
            return;
        }

        double power = Math.max(0.1D, WudaoAttributes.getNeiliPower(player));
        double multiplier = 1.0D + powerCurve(power) * infusion.breakSpeedPerPower();
        event.setNewSpeed((float) Math.max(0.0D, event.getNewSpeed() * Math.min(20.0D, multiplier)));
    }

    public static void applyShield(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!data.isJinQiShieldActive()) {
            return;
        }

        JinQiAbilityTable.Shield shield = JinQiAbilityTable.settings().shield();
        if (data.getRealmStage() < shield.unlockStage() || JinQiAbilityTable.isExcluded(event.getSource())) {
            return;
        }

        float damage = event.getNewDamage();
        if (damage <= 0.0F) {
            return;
        }

        double power = Math.max(0.1D, WudaoAttributes.getNeiliPower(player));
        double maxAbsorb = Math.max(0.0D, shield.baseAbsorption()
                + powerCurve(power) * shield.absorptionPerPower());
        double qiPerDamage = Math.max(0.001D, shield.qiCostPerDamage() / power);
        double available = data.getNeili() / qiPerDamage;
        double absorbed = Math.min(damage, Math.min(maxAbsorb, available));
        if (absorbed <= 0.01D) {
            return;
        }

        double cost = absorbed * qiPerDamage;
        data.setNeili(Math.max(0.0D, data.getNeili() - cost));
        event.setNewDamage(Math.max(0.0F, damage - (float) absorbed));
        sync(player);

        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0D, player.getZ(),
                    8, 0.45D, 0.55D, 0.45D, 0.02D);
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.55F, 1.45F);
    }

    public static void applyNpcShield(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractMartialArtistEntity npc)
                || npc.level().isClientSide) {
            return;
        }
        JinQiAbilityTable.Shield shield = JinQiAbilityTable.settings().shield();
        if (npc.getRealmStage() < shield.unlockStage()
                || !npc.isNpcShieldActive()
                || JinQiAbilityTable.isExcluded(event.getSource())) {
            return;
        }

        float damage = event.getNewDamage();
        if (damage <= 0.0F) {
            return;
        }

        double power = Math.max(0.1D, WudaoAttributes.getNeiliPower(npc));
        double maxAbsorb = Math.max(0.0D, shield.baseAbsorption()
                + powerCurve(power) * shield.absorptionPerPower());
        double qiPerDamage = Math.max(0.001D, shield.qiCostPerDamage() / power);
        double available = npc.getNpcNeili() / qiPerDamage;
        double absorbed = Math.min(damage, Math.min(maxAbsorb, available));
        if (absorbed <= 0.01D) {
            if (npc.getNpcNeili() <= EPSILON) {
                npc.setNpcShieldActive(false);
            }
            return;
        }

        double cost = absorbed * qiPerDamage;
        npc.setNpcNeili(npc.getNpcNeili() - cost);
        event.setNewDamage(Math.max(0.0F, damage - (float) absorbed));
        if (npc.getNpcNeili() <= EPSILON) {
            npc.setNpcShieldActive(false);
        }
    }

    public static void applyInfusionAttack(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getEntity() instanceof LivingEntity target)
                || target == player
                || !target.isAlive()) {
            return;
        }

        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!data.isJinQiInfusionActive()) {
            return;
        }

        JinQiAbilityTable.Infusion infusion = JinQiAbilityTable.settings().infusion();
        if (data.getRealmStage() < infusion.unlockStage() || event.getNewDamage() <= 0.0F) {
            return;
        }

        double power = Math.max(0.1D, WudaoAttributes.getNeiliPower(player));
        double raw = infusion.attackBaseDamage()
                + powerCurve(power) * infusion.attackDamagePerPower();
        if (event.getSource().getDirectEntity() == player) {
            double attack = Math.max(1.0D, player.getAttributeValue(Attributes.ATTACK_DAMAGE));
            double charge = Math.max(0.2D, Math.min(1.0D, event.getOriginalDamage() / attack));
            raw *= charge;
        }
        if (raw <= 0.01D) {
            return;
        }

        double cost = infusion.attackQiCostBase() + raw * infusion.attackQiCostPerDamage();
        if (data.getNeili() + EPSILON < cost) {
            return;
        }

        double penetration = Math.min(infusion.maxArmorPenetration(),
                powerCurve(power) * infusion.armorPenetrationPerPower());
        double armor = target.getArmorValue() * (1.0D - penetration);
        double toughness = target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * (1.0D - penetration);
        float extra = CombatRules.getDamageAfterAbsorb(target, (float) raw, event.getSource(),
                (float) armor, (float) toughness);
        if (extra <= 0.01F) {
            return;
        }

        data.setNeili(Math.max(0.0D, data.getNeili() - cost));
        event.setNewDamage(event.getNewDamage() + extra);
        sync(player);

        if (target.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.ENCHANTED_HIT,
                    target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                    8, 0.35D, 0.35D, 0.35D, 0.08D);
        }
        target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.45F, 1.5F);
    }

    public static void applyFlight(ServerPlayer player) {
        int stage = WudaoPlayerService.data(player).getRealmStage();
        JinQiAbilityTable.Flight flight = JinQiAbilityTable.settings().flight();
        boolean unlocked = stage >= flight.unlockStage();
        boolean mayFly = unlocked || player.isCreative() || player.isSpectator();
        boolean changed = false;
        if (player.getAbilities().mayfly != mayFly) {
            player.getAbilities().mayfly = mayFly;
            changed = true;
        }
        if (!mayFly && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            changed = true;
        }
        float targetSpeed;
        if (unlocked) {
            targetSpeed = (float) (player.getAbilities().getWalkingSpeed() * flight.speedMultiplier());
        } else if (!player.isCreative() && !player.isSpectator()) {
            targetSpeed = 0.05F;
        } else {
            targetSpeed = player.getAbilities().getFlyingSpeed();
        }
        if (Math.abs(player.getAbilities().getFlyingSpeed() - targetSpeed) > 1.0E-4F) {
            player.getAbilities().setFlyingSpeed(targetSpeed);
            changed = true;
        }
        if (changed) {
            player.onUpdateAbilities();
        }
    }

    public static boolean isShieldUnlocked(Player player) {
        return WudaoPlayerService.data(player).getRealmStage()
                >= JinQiAbilityTable.settings().shield().unlockStage();
    }

    public static boolean isInfusionUnlocked(Player player) {
        return WudaoPlayerService.data(player).getRealmStage()
                >= JinQiAbilityTable.settings().infusion().unlockStage();
    }

    public static boolean isReachUnlocked(Player player) {
        return WudaoPlayerService.data(player).getRealmStage()
                >= JinQiAbilityTable.settings().infusion().reachUnlockStage();
    }

    public static boolean isFlightUnlocked(Player player) {
        return WudaoPlayerService.data(player).getRealmStage()
                >= JinQiAbilityTable.settings().flight().unlockStage();
    }

    private static void updateShieldModifiers(ServerPlayer player, PlayerWudaoData data) {
        JinQiAbilityTable.Shield shield = JinQiAbilityTable.settings().shield();
        boolean active = data.isJinQiShieldActive()
                && data.getRealmStage() >= shield.unlockStage()
                && data.getNeili() > EPSILON;
        if (!active) {
            setModifier(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_MODIFIER, 0.0D);
            setModifier(player, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, EXPLOSION_KNOCKBACK_MODIFIER, 0.0D);
            return;
        }

        double power = Math.max(0.1D, WudaoAttributes.getNeiliPower(player));
        double ratio = shieldRatio(shield, power);

        setModifier(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_MODIFIER,
                ratio * shield.knockbackResistanceAtFull());
        setModifier(player, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, EXPLOSION_KNOCKBACK_MODIFIER,
                ratio * shield.explosionKnockbackResistanceAtFull());

        double span = shield.maxFireTicks() - shield.fireTicksAtFull();
        double cap = shield.maxFireTicks() - span * ratio;
        int fireCap = Math.max((int) Math.ceil(shield.fireTicksAtFull()), (int) Math.round(cap));
        if (player.getRemainingFireTicks() > fireCap) {
            player.setRemainingFireTicks(fireCap);
        }
    }

    private static void tickSustenance(ServerPlayer player, PlayerWudaoData data) {
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            return;
        }
        JinQiAbilityTable.Sustenance sustenance = JinQiAbilityTable.settings().sustenance();
        int stage = data.getRealmStage();
        if (stage < sustenance.foodUnlockStage()
                || player.tickCount % Math.max(1, sustenance.intervalTicks()) != 0) {
            return;
        }

        FoodData food = player.getFoodData();
        double qi = data.getNeili();
        boolean changed = false;
        if (food.getFoodLevel() < 20 && qi + EPSILON >= sustenance.qiCostPerFood()) {
            int restored = Math.min(20, food.getFoodLevel() + Math.max(0, sustenance.foodPerInterval()));
            if (restored > food.getFoodLevel()) {
                food.setFoodLevel(restored);
                qi -= sustenance.qiCostPerFood();
                changed = true;
            }
        }

        if (stage >= sustenance.saturationUnlockStage()
                && qi + EPSILON >= sustenance.qiCostPerSaturation()) {
            float maximum = Math.min(20.0F, (float) food.getFoodLevel());
            float saturation = food.getSaturationLevel();
            if (saturation + 1.0E-4F < maximum) {
                food.setSaturation(Math.min(maximum,
                        saturation + (float) sustenance.saturationPerInterval()));
                qi -= sustenance.qiCostPerSaturation();
                changed = true;
            }
        }

        if (changed) {
            data.setNeili(Math.max(0.0D, qi));
            sync(player);
        }
    }

    private static double shieldRatio(JinQiAbilityTable.Shield shield, double power) {
        double span = Math.max(1.0E-6D, shield.fullEffectPower() - 1.0D);
        return Math.max(0.0D, Math.min(1.0D, (power - 1.0D) / span));
    }

    private static void updateInfusionModifiers(Player player, PlayerWudaoData data) {
        JinQiAbilityTable.Infusion infusion = JinQiAbilityTable.settings().infusion();
        boolean active = data.isJinQiInfusionActive()
                && data.getRealmStage() >= infusion.unlockStage();
        if (!active) {
            setModifier(player, Attributes.JUMP_STRENGTH, JUMP_MODIFIER, 0.0D);
            setModifier(player, Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH_MODIFIER, 0.0D);
            setModifier(player, Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH_MODIFIER, 0.0D);
            return;
        }

        double power = Math.max(0.1D, WudaoAttributes.getNeiliPower(player));
        double above = Math.max(0.0D, power - 1.0D);

        double jump = above * infusion.jumpStrengthPerPower();
        setModifier(player, Attributes.JUMP_STRENGTH, JUMP_MODIFIER, jump);

        boolean reach = data.getRealmStage() >= infusion.reachUnlockStage();
        double blockReach = reach
                ? infusion.blockReachBase() + above * infusion.blockReachPerPower()
                : 0.0D;
        double entityReach = reach
                ? infusion.entityReachBase() + above * infusion.entityReachPerPower()
                : 0.0D;
        setModifier(player, Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH_MODIFIER, blockReach);
        setModifier(player, Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH_MODIFIER, entityReach);
    }

    private static void setModifier(Player player, Holder<Attribute> attribute, ResourceLocation id,
                                    double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier current = instance.getModifier(id);
        if (amount <= EPSILON) {
            if (current != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (current != null
                && current.operation() == AttributeModifier.Operation.ADD_VALUE
                && Math.abs(current.amount() - amount) <= EPSILON) {
            return;
        }
        instance.addOrUpdateTransientModifier(new AttributeModifier(
                id, amount, AttributeModifier.Operation.ADD_VALUE));
    }

    private static void sync(ServerPlayer player) {
        WudaoPlayerService.sync(player);
    }

    private JinQiAbilityService() {
    }
}
