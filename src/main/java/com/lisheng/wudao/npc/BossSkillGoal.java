package com.lisheng.wudao.npc;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public final class BossSkillGoal extends Goal {
    private final BossEntity boss;

    public BossSkillGoal(BossEntity boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = boss.getTarget();
        return target != null && target.isAlive() && boss.canCastSkill(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = boss.getTarget();
        return target != null && target.isAlive() && boss.canCastSkill(target);
    }

    @Override
    public void tick() {
        LivingEntity target = boss.getTarget();
        if (target == null) {
            return;
        }
        boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
        boss.tryCastSkill(target);
    }

    @Override
    public void stop() {
        boss.getNavigation().stop();
    }
}
