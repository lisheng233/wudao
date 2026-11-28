package com.lisheng.wudao.npc;

import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.martial.MartialData;
import com.lisheng.wudao.martial.MartialEffect;
import com.lisheng.wudao.martial.MartialWeaponType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public final class BossMartialService {
    public static boolean cast(ServerLevel level, BossEntity boss, LivingEntity target,
                               GongfaDefinition definition,
                               BossConfig.BossDefinition config) {
        MartialData skill = definition.martial();
        if (skill == null || target == null || !target.isAlive()) {
            return false;
        }
        double damage = boss.getAttributeValue(Attributes.ATTACK_DAMAGE) * skill.power()
                * Math.max(0.0D, config.skillDamageMultiplier());
        if (damage <= 0.5D) {
            return false;
        }

        boss.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        return switch (skill.effect()) {
            case STRIKE -> strike(level, boss, target, skill, damage);
            case SWEEP -> sweep(level, boss, skill, damage);
            case PROJECTILE -> projectile(level, boss, target, config, damage);
            case PIERCE -> pierce(level, boss, target, skill, damage);
            case SMASH -> smash(level, boss, target, skill, damage);
        };
    }

    private static boolean strike(ServerLevel level, BossEntity boss, LivingEntity target,
                                  MartialData skill, double damage) {
        if (boss.distanceToSqr(target) > (skill.range() + 1.0D) * (skill.range() + 1.0D)) {
            return false;
        }
        hurt(boss, target, damage, skill.knockback());
        level.sendParticles(ParticleTypes.CRIT,
                target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(),
                10, 0.3D, 0.3D, 0.3D, 0.04D);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.0F, 0.8F);
        return true;
    }

    private static boolean sweep(ServerLevel level, BossEntity boss, MartialData skill, double damage) {
        double radius = skill.range();
        AABB area = boss.getBoundingBox().inflate(radius, 2.0D, radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != boss && entity.isAlive() && !entity.isSpectator()
                        && entity.distanceToSqr(boss) <= radius * radius);
        if (targets.isEmpty()) {
            return false;
        }
        for (LivingEntity target : targets) {
            hurt(boss, target, damage, skill.knockback());
        }
        Vec3 center = boss.position().add(0.0D, 0.8D, 0.0D);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.2F, 0.8F);
        return true;
    }

    private static boolean projectile(ServerLevel level, BossEntity boss, LivingEntity target,
                                      BossConfig.BossDefinition config, double damage) {
        double speed = Math.max(0.1D, config.projectileSpeed());
        Arrow arrow = new Arrow(level, boss, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
        arrow.setBaseDamage(damage / speed);
        arrow.setCritArrow(false);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        Vec3 direction = target.getEyePosition().subtract(arrow.position()).normalize();
        arrow.shoot(direction.x, direction.y, direction.z, (float) speed, 1.0F);
        level.addFreshEntity(arrow);
        level.sendParticles(ParticleTypes.ENCHANT,
                boss.getX(), boss.getY() + boss.getBbHeight() * 0.75D, boss.getZ(),
                8, 0.3D, 0.3D, 0.3D, 0.02D);
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 1.2F, 0.7F);
        return true;
    }

    private static boolean pierce(ServerLevel level, BossEntity boss, LivingEntity target,
                                  MartialData skill, double damage) {
        Vec3 look = target.getEyePosition().subtract(boss.getEyePosition()).normalize();
        AABB area = boss.getBoundingBox().inflate(skill.range(), 2.0D, skill.range());
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != boss && entity.isAlive() && !entity.isSpectator()
                        && entity.distanceToSqr(boss) <= skill.range() * skill.range()
                        && entity.getEyePosition().subtract(boss.getEyePosition())
                        .normalize().dot(look) >= 0.72D);
        if (targets.isEmpty()) {
            return false;
        }
        targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(boss)));
        int hits = Math.min(4, targets.size());
        for (int i = 0; i < hits; i++) {
            LivingEntity hit = targets.get(i);
            hurt(boss, hit, damage, skill.knockback());
            level.sendParticles(ParticleTypes.ENCHANTED_HIT,
                    hit.getX(), hit.getY() + hit.getBbHeight() * 0.5D, hit.getZ(),
                    6, 0.25D, 0.25D, 0.25D, 0.03D);
        }
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(),
                SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 1.1F, 0.8F);
        return true;
    }

    private static boolean smash(ServerLevel level, BossEntity boss, LivingEntity target,
                                 MartialData skill, double damage) {
        Vec3 center = target.position();
        AABB area = target.getBoundingBox().inflate(skill.range(), 2.0D, skill.range());
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != boss && entity.isAlive() && !entity.isSpectator()
                        && entity.distanceToSqr(center) <= skill.range() * skill.range());
        if (targets.isEmpty()) {
            return false;
        }
        for (LivingEntity hit : targets) {
            hurt(boss, hit, damage, skill.knockback());
        }
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.35D, center.z,
                1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.8D, center.z,
                18, 0.45D, 0.35D, 0.45D, 0.08D);
        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.MACE_SMASH_GROUND, SoundSource.HOSTILE, 1.2F, 0.7F);
        return true;
    }

    private static void hurt(BossEntity boss, LivingEntity target, double damage, double knockback) {
        target.hurt(boss.damageSources().mobAttack(boss), (float) damage);
        if (knockback > 0.0D) {
            target.knockback(knockback, boss.getX() - target.getX(), boss.getZ() - target.getZ());
        }
    }

    public static boolean isRanged(MartialData skill) {
        return skill.weapon() == MartialWeaponType.RANGED
                || skill.effect() == MartialEffect.PROJECTILE;
    }

    private BossMartialService() {
    }
}
