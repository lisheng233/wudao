package com.lisheng.wudao.client;

import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class JinQiHandOverlay {
    public static void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                              AbstractClientPlayer player, ModelPart arm, ModelPart sleeve) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != player
                || minecraft.options.getCameraType() != CameraType.FIRST_PERSON
                || player.isInvisible()) {
            return;
        }
        PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.getNeili() <= 0.0D) {
            return;
        }
        boolean shield = data.isJinQiShieldActive();
        boolean infusion = data.isJinQiInfusionActive();
        if (!shield && !infusion) {
            return;
        }
        double power = Math.max(1.0D, WudaoAttributes.getNeiliPower(player));
        if (shield) {
            renderParts(poseStack, buffer, packedLight, arm, sleeve,
                    JinQiOverlayLayer.shieldColor(power));
        }
        if (infusion) {
            renderParts(poseStack, buffer, packedLight, arm, sleeve,
                    JinQiOverlayLayer.infusionColor(power));
        }
    }

    private static void renderParts(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    ModelPart arm, ModelPart sleeve, int color) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(JinQiOverlayLayer.TEXTURE));
        if (arm.visible) {
            arm.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, color);
        }
        if (sleeve.visible) {
            sleeve.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, color);
        }
    }

    private JinQiHandOverlay() {
    }
}
