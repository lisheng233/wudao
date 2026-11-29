package com.lisheng.wudao.npc;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public final class BossSkillGoal extends Goal {
    private final BossEntity boss;
    private LivingEntity checkedTarget;
    private int checkedTick = -1;
    private boolean checkedResult;

    public BossSkillGoal(BossEntity boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = boss.getTarget();
        return target != null && target.isAlive() && canCastCached(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = boss.getTarget();
        return target != null && target.isAlive() && canCastCached(target);
    }

    private boolean canCastCached(LivingEntity target) {
        if (checkedTick != boss.tickCount || checkedTarget != target) {
            checkedTarget = target;
            checkedTick = boss.tickCount;
            checkedResult = boss.canCastSkill(target);
        }
        return checkedResult;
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
