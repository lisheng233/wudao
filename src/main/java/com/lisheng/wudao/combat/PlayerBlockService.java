package com.lisheng.wudao.combat;

import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class PlayerBlockService {
    private static volatile List<? extends String> cachedTypeSource = List.of();
    private static volatile Set<ResourceLocation> cachedTypes = Set.of();

    public static void setBlocking(ServerPlayer player, boolean blocking) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!blocking) {
            if (data.isBlocking()) {
                data.setBlocking(false);
                WudaoPlayerService.sync(player);
            }
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            if (data.isBlocking()) {
                data.setBlocking(false);
                WudaoPlayerService.sync(player);
            }
            return;
        }
        if (!player.isCreative() && WudaoConfig.BLOCK_HUNGER_COST.get() > 0
                && player.getFoodData().getFoodLevel() < WudaoConfig.BLOCK_HUNGER_COST.get()) {
            player.displayClientMessage(Component.translatable("wudao.message.block.no_hunger"), true);
        }
        if (!data.isBlocking()) {
            data.setBlocking(true);
            WudaoPlayerService.sync(player);
        }
    }

    public static boolean isBlocking(Player player) {
        return WudaoPlayerService.data(player).isBlocking();
    }

    public static void clear(Player player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!data.isBlocking()) {
            return;
        }
        data.setBlocking(false);
        if (player instanceof ServerPlayer serverPlayer) {
            WudaoPlayerService.sync(serverPlayer);
        }
    }

    public static void applyBlock(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isBlocking(player)) {
            return;
        }
        DamageSource source = event.getSource();
        if (!isBlockableDamage(player, source)) {
            return;
        }
        float damage = event.getNewDamage();
        if (damage <= 0.0F) {
            return;
        }

        FoodData food = player.getFoodData();
        int hungerCost = WudaoConfig.BLOCK_HUNGER_COST.get();
        if (!player.isCreative() && hungerCost > 0 && food.getFoodLevel() < hungerCost) {
            if (player.tickCount % 20 == 0) {
                player.displayClientMessage(Component.translatable("wudao.message.block.no_hunger"), true);
            }
            return;
        }

        double reduction = player.getAttributeValue(Attributes.ATTACK_DAMAGE)
                * Math.max(0.0D, WudaoConfig.BLOCK_DAMAGE_MULTIPLIER.get());
        if (reduction <= 0.0D) {
            return;
        }

        float blocked = (float) Math.min(damage, reduction);
        event.setNewDamage(Math.max(0.0F, damage - blocked));
        if (!player.isCreative() && hungerCost > 0) {
            food.setFoodLevel(Math.max(0, food.getFoodLevel() - hungerCost));
        }

        if (player.level() instanceof ServerLevel level) {
            Vec3 look = player.getLookAngle();
            level.sendParticles(ParticleTypes.ENCHANTED_HIT,
                    player.getX() + look.x * 0.7D,
                    player.getY() + 1.0D + look.y * 0.35D,
                    player.getZ() + look.z * 0.7D,
                    6, 0.2D, 0.25D, 0.2D, 0.02D);
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.8F, 1.15F);
    }

    private static boolean isBlockableDamage(Player player, DamageSource source) {
        if (source.is(DamageTypeTags.IS_PROJECTILE)
                || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (!isConfiguredDamageType(source)) {
            return false;
        }

        Entity attacker = source.getEntity() != null ? source.getEntity() : source.getDirectEntity();
        if (attacker == null || attacker == player) {
            return false;
        }

        Vec3 sourcePos = source.getSourcePosition();
        if (sourcePos == null) {
            sourcePos = attacker.position();
        }
        Vec3 toSource = sourcePos.subtract(player.getEyePosition());
        toSource = new Vec3(toSource.x, 0.0D, toSource.z);
        Vec3 look = player.getLookAngle();
        look = new Vec3(look.x, 0.0D, look.z);
        if (toSource.lengthSqr() < 1.0E-4D || look.lengthSqr() < 1.0E-4D) {
            return false;
        }
        return look.normalize().dot(toSource.normalize()) >= WudaoConfig.BLOCK_FRONT_DOT.get();
    }

    private static boolean isConfiguredDamageType(DamageSource source) {
        ResourceLocation type = source.typeHolder().unwrapKey()
                .map(key -> key.location())
                .orElse(null);
        return type != null && configuredTypes().contains(type);
    }

    private static Set<ResourceLocation> configuredTypes() {
        List<? extends String> configured = WudaoConfig.BLOCK_DAMAGE_TYPES.get();
        if (configured == cachedTypeSource) {
            return cachedTypes;
        }
        synchronized (PlayerBlockService.class) {
            if (configured != cachedTypeSource) {
                Set<ResourceLocation> parsed = new LinkedHashSet<>();
                for (String value : configured) {
                    ResourceLocation id = ResourceLocation.tryParse(value);
                    if (id != null) {
                        parsed.add(id);
                    }
                }
                cachedTypes = Set.copyOf(parsed);
                cachedTypeSource = configured;
            }
            return cachedTypes;
        }
    }

    private PlayerBlockService() {
    }
}
