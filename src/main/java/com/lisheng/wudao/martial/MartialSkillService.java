package com.lisheng.wudao.martial;

import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaProgress;
import com.lisheng.wudao.gongfa.GongfaService;
import com.lisheng.wudao.gongfa.GongfaTable;
import com.lisheng.wudao.gongfa.GongfaType;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import com.lisheng.wudao.weapon.MartialWeapon;
import com.lisheng.wudao.weapon.WeaponCategory;
import com.lisheng.wudao.weapon.WeaponTable;
import com.lisheng.wudao.weapon.WeaponTier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class MartialSkillService {
    private static final double EPSILON = 1.0E-6D;

    public static boolean cast(ServerPlayer player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        ResourceLocation skillId = data.getSelectedMartialId();
        if (skillId == null) {
            message(player, "wudao.message.martial.none");
            return false;
        }

        GongfaDefinition definition = GongfaTable.get(skillId);
        if (definition == null || definition.type() != GongfaType.MARTIAL || definition.martial() == null) {
            message(player, "wudao.message.martial.unknown");
            return false;
        }
        GongfaProgress progress = data.getLearned().get(skillId);
        if (progress == null) {
            message(player, "wudao.message.martial.not_learned", name(definition));
            return false;
        }
        if (data.getMartialCooldown() > 0) {
            int seconds = (int) Math.ceil(data.getMartialCooldown() / 20.0D);
            message(player, "wudao.message.martial.cooldown", seconds);
            return false;
        }

        MartialData skill = definition.martial();
        ItemStack weapon = player.getMainHandItem();
        WeaponCategory category = weaponCategory(weapon);
        if (!matches(skill.weapon(), category, weapon)) {
            message(player, "wudao.message.martial.weapon", skill.weapon().displayName());
            return false;
        }
        if (data.getNeili() + EPSILON < skill.qiCost()) {
            message(player, "wudao.message.martial.no_neili", skill.qiCost());
            return false;
        }

        WeaponTier tier = weaponTier(weapon);
        double tierMultiplier = tier == null ? 1.0D : WeaponTable.skillMultiplier(tier);
        double proficiencyMultiplier = 1.0D + progress.proficiency() * 0.15D;
        double baseDamage = skill.weapon() == MartialWeaponType.RANGED
                ? 4.0D + (tier == null ? 0.0D : WeaponTable.rangedDamage(tier))
                : player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double damage = Math.max(0.5D, baseDamage * skill.power() * proficiencyMultiplier
                * tierMultiplier * Math.max(0.1D, WudaoAttributes.getNeiliPower(player)));

        data.setNeili(Math.max(0.0D, data.getNeili() - skill.qiCost()));
        data.setMartialCooldown(skill.cooldown());
        player.syncData(ModAttachments.PLAYER_DATA);

        boolean hit = switch (skill.effect()) {
            case STRIKE -> strike(player, skill, damage);
            case SWEEP -> sweep(player, skill, damage);
            case PROJECTILE -> projectile(player, skill, damage, weapon);
            case PIERCE -> pierce(player, skill, damage);
            case SMASH -> smash(player, skill, damage);
        };

        GongfaService.addExp(player, skillId, hit ? 6.0D : 2.0D);
        player.swing(InteractionHand.MAIN_HAND, true);
        player.displayClientMessage(Component.translatable("wudao.message.martial.cast",
                name(definition)), true);
        return true;
    }

    private static boolean strike(ServerPlayer player, MartialData skill, double damage) {
        HitResult hit = player.pick(skill.range(), 0.0F, false);
        if (hit.getType() == HitResult.Type.ENTITY
                && hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity target
                && target != player
                && target.isAlive()
                && !target.isSpectator()) {
            applyStrike(player, target, damage);
            return true;
        }

        LivingEntity fallback = findStrikeTarget(player, skill.range());
        if (fallback != null) {
            applyStrike(player, fallback, damage);
            return true;
        }
        return false;
    }

    private static void applyStrike(ServerPlayer player, LivingEntity target, double damage) {
        target.hurt(player.damageSources().playerAttack(player), (float) damage);
        target.knockback(0.35D, player.getX() - target.getX(), player.getZ() - target.getZ());
        particles(player, target.position(), ParticleTypes.CRIT, 12);
    }

    private static @Nullable LivingEntity findStrikeTarget(ServerPlayer player, double range) {
        Vec3 look = player.getLookAngle();
        AABB area = player.getBoundingBox().inflate(range, 2.0D, range);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                target -> target != player && target.isAlive() && !target.isSpectator()
                        && target.distanceToSqr(player) <= range * range);
        LivingEntity best = null;
        double bestDot = 0.55D;
        for (LivingEntity target : targets) {
            Vec3 center = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
            Vec3 direction = center.subtract(player.getEyePosition()).normalize();
            double dot = direction.dot(look);
            if (dot > bestDot) {
                best = target;
                bestDot = dot;
            }
        }
        return best;
    }

    private static boolean sweep(ServerPlayer player, MartialData skill, double damage) {
        Vec3 center = player.position().add(player.getLookAngle().scale(Math.min(2.0D, skill.range())));
        AABB area = player.getBoundingBox().inflate(skill.range(), 2.0D, skill.range());
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                target -> target != player && target.isAlive() && !target.isSpectator()
                        && target.distanceToSqr(center) <= skill.range() * skill.range());
        if (targets.isEmpty()) {
            return false;
        }
        for (LivingEntity target : targets) {
            double falloff = 1.0D - Math.min(0.3D, target.distanceTo(player) / (skill.range() * 3.0D));
            target.hurt(player.damageSources().playerAttack(player), (float) (damage * falloff));
            target.knockback(0.4D, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
        particles(player, center, ParticleTypes.SWEEP_ATTACK, 1);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.0F);
        return true;
    }

    private static boolean projectile(ServerPlayer player, MartialData skill, double damage, ItemStack weapon) {
        Arrow arrow = new Arrow(player.level(), player, new ItemStack(Items.ARROW), weapon.copy());
        arrow.setBaseDamage(damage);
        arrow.setCritArrow(true);
        arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.8F, 0.5F);
        player.level().addFreshEntity(arrow);
        particles(player, player.getEyePosition().add(player.getLookAngle().scale(1.0D)),
                ParticleTypes.ENCHANT, 8);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.9F, 1.0F);
        return true;
    }

    private static boolean pierce(ServerPlayer player, MartialData skill, double damage) {
        Vec3 look = player.getLookAngle();
        AABB area = player.getBoundingBox().inflate(skill.range(), 2.0D, skill.range());
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                target -> target != player && target.isAlive() && !target.isSpectator()
                        && target.distanceToSqr(player) <= skill.range() * skill.range()
                        && target.getEyePosition().subtract(player.getEyePosition())
                        .normalize().dot(look) >= 0.72D);
        if (targets.isEmpty()) {
            return false;
        }
        targets.sort((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player)));
        int hits = Math.min(4, targets.size());
        for (int i = 0; i < hits; i++) {
            LivingEntity target = targets.get(i);
            target.hurt(player.damageSources().playerAttack(player), (float) damage);
            target.knockback(0.45D, look.x, look.z);
            particles(player, target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D),
                    ParticleTypes.ENCHANTED_HIT, 6);
        }
        particles(player, player.getEyePosition().add(look.scale(skill.range())),
                ParticleTypes.ENCHANTED_HIT, 10);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1.0F, 1.1F);
        return true;
    }

    private static boolean smash(ServerPlayer player, MartialData skill, double damage) {
        double radius = skill.range();
        AABB area = player.getBoundingBox().inflate(radius, 2.0D, radius);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                target -> target != player && target.isAlive() && !target.isSpectator()
                        && target.distanceToSqr(player) <= radius * radius);
        double fallBonus = 1.0D + Math.min(1.5D, player.fallDistance * 0.25D);
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().playerAttack(player), (float) (damage * fallBonus));
            target.knockback(0.6D, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
        particles(player, player.position().add(0.0D, 0.35D, 0.0D), ParticleTypes.EXPLOSION, 1);
        particles(player, player.position().add(0.0D, 0.8D, 0.0D), ParticleTypes.CRIT, 16);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                player.onGround() ? SoundEvents.MACE_SMASH_GROUND : SoundEvents.MACE_SMASH_AIR,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        player.resetFallDistance();
        return !targets.isEmpty();
    }

    private static boolean matches(MartialWeaponType required, @Nullable WeaponCategory category,
                                   ItemStack weapon) {
        if (required == MartialWeaponType.UNARMED) {
            return weapon.isEmpty();
        }
        if (required == MartialWeaponType.TRIDENT) {
            return weapon.is(Items.TRIDENT);
        }
        if (required == MartialWeaponType.MACE) {
            return weapon.is(Items.MACE);
        }
        if (category == null) {
            return false;
        }
        if (required == MartialWeaponType.RANGED) {
            return category == WeaponCategory.BOW || category == WeaponCategory.CROSSBOW;
        }
        return category.martialType() == required;
    }

    private static @Nullable WeaponCategory weaponCategory(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof MartialWeapon martialWeapon) {
            return martialWeapon.weaponCategory();
        }
        if (stack.getItem() instanceof AxeItem) {
            return WeaponCategory.AXE;
        }
        if (stack.getItem() instanceof SwordItem) {
            return WeaponCategory.SWORD;
        }
        if (stack.getItem() instanceof BowItem) {
            return WeaponCategory.BOW;
        }
        if (stack.getItem() instanceof CrossbowItem) {
            return WeaponCategory.CROSSBOW;
        }
        return null;
    }

    private static @Nullable WeaponTier weaponTier(ItemStack stack) {
        return stack.getItem() instanceof MartialWeapon martialWeapon ? martialWeapon.weaponTier() : null;
    }

    private static void particles(ServerPlayer player, Vec3 position, net.minecraft.core.particles.SimpleParticleType type,
                                  int count) {
        if (player.level() instanceof ServerLevel level) {
            level.sendParticles(type, position.x, position.y, position.z, count,
                    0.35D, 0.35D, 0.35D, 0.02D);
        }
    }

    private static Component name(GongfaDefinition definition) {
        return Component.translatable(definition.nameKey());
    }

    private static void message(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }

    private MartialSkillService() {
    }
}