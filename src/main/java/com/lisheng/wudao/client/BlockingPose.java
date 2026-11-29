package com.lisheng.wudao.client;

import com.lisheng.wudao.combat.PlayerBlockService;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public final class BlockingPose {
    public static boolean isBlocking(Player player) {
        if (player.isUsingItem() || player.isSwimming() || player.isFallFlying()) {
            return false;
        }
        return Minecraft.getInstance().player == player
                ? WudaoClientEvents.isBlocking()
                : PlayerBlockService.isBlocking(player);
    }

    public static void apply(PlayerModel<?> model) {
        applyArm(model.rightArm, model.rightSleeve, -0.35F, 0.25F);
        applyArm(model.leftArm, model.leftSleeve, 0.35F, -0.25F);
        model.body.xRot = 0.08F;
        model.jacket.copyFrom(model.body);
        model.rightPants.copyFrom(model.rightLeg);
        model.leftPants.copyFrom(model.leftLeg);
    }

    public static void applyFirstPerson(PoseStack pose, InteractionHand hand) {
        float side = hand == InteractionHand.MAIN_HAND ? 1.0F : -1.0F;
        pose.translate(-side * 0.03D, 0.04D, -0.08D);
        pose.mulPose(Axis.XP.rotationDegrees(-30.0F));
        pose.mulPose(Axis.YP.rotationDegrees(side * 32.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(side * 12.0F));
    }

    private static void applyArm(ModelPart arm, ModelPart sleeve, float yaw, float roll) {
        arm.xRot = -1.00F;
        arm.yRot = yaw;
        arm.zRot = roll;
        sleeve.copyFrom(arm);
    }

    private BlockingPose() {
    }
}
