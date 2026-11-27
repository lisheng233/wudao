package com.lisheng.wudao.client;

import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;

public final class JinQiClientEffects {
    public static void tick(LocalPlayer player) {
        if (player == null || player.isSpectator()) {
            return;
        }
        PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.isJinQiShieldActive()) {
            shield(player);
        }
        if (data.isJinQiInfusionActive()) {
            infusion(player);
        }
    }

    private static void shield(LocalPlayer player) {
        if (player.tickCount % 2 != 0) {
            return;
        }
        double angle = player.tickCount * 0.18D;
        for (int i = 0; i < 2; i++) {
            double a = angle + i * Math.PI;
            double x = player.getX() + Math.cos(a) * 0.72D;
            double z = player.getZ() + Math.sin(a) * 0.72D;
            double y = player.getY() + 0.55D + Math.sin(angle * 1.7D + i) * 0.45D;
            player.level().addParticle(ParticleTypes.ENCHANT, x, y, z, 0.0D, 0.015D, 0.0D);
        }
    }

    private static void infusion(LocalPlayer player) {
        if (player.tickCount % 3 != 0) {
            return;
        }
        double angle = player.getYRot() * Math.PI / 180.0D;
        double sideX = Math.cos(angle) * 0.42D;
        double sideZ = Math.sin(angle) * 0.42D;
        double y = player.getY() + 0.9D;
        player.level().addParticle(ParticleTypes.PORTAL,
                player.getX() + sideX, y, player.getZ() + sideZ,
                0.0D, 0.025D, 0.0D);
        player.level().addParticle(ParticleTypes.PORTAL,
                player.getX() - sideX, y, player.getZ() - sideZ,
                0.0D, 0.025D, 0.0D);
    }

    private JinQiClientEffects() {
    }
}