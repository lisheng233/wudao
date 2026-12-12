package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class JinQiOverlayLayer
        extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(WudaoMod.MOD_ID, "textures/effect/jinqi_overlay.png");
    private static final float OVERLAY_INFLATE = 1.001F;
    private static final double MAX_RENDER_DISTANCE_SQR = 48.0D * 48.0D;

    public JinQiOverlayLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || player.isSpectator()) {
            return;
        }
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer != null && localPlayer != player
                && localPlayer.distanceToSqr(player) > MAX_RENDER_DISTANCE_SQR) {
            return;
        }
        PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.getNeili() <= 0.0D) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        if (BlockingPose.isBlocking(player)) {
            BlockingPose.apply(model);
        }
        double power = Math.max(1.0D, WudaoAttributes.getNeiliPower(player));

        if (data.isJinQiShieldActive()) {
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
            int color = shieldColor(power);
            poseStack.pushPose();
            poseStack.scale(OVERLAY_INFLATE, OVERLAY_INFLATE, OVERLAY_INFLATE);
            renderPart(model.head, poseStack, consumer, packedLight, color);
            renderPart(model.hat, poseStack, consumer, packedLight, color);
            renderPart(model.body, poseStack, consumer, packedLight, color);
            renderPart(model.jacket, poseStack, consumer, packedLight, color);
            renderPart(model.rightArm, poseStack, consumer, packedLight, color);
            renderPart(model.leftArm, poseStack, consumer, packedLight, color);
            renderPart(model.rightSleeve, poseStack, consumer, packedLight, color);
            renderPart(model.leftSleeve, poseStack, consumer, packedLight, color);
            renderPart(model.rightLeg, poseStack, consumer, packedLight, color);
            renderPart(model.leftLeg, poseStack, consumer, packedLight, color);
            renderPart(model.rightPants, poseStack, consumer, packedLight, color);
            renderPart(model.leftPants, poseStack, consumer, packedLight, color);
            poseStack.popPose();
        }

        if (data.isJinQiInfusionActive()) {
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(TEXTURE));
            int color = infusionColor(power);
            poseStack.pushPose();
            poseStack.scale(OVERLAY_INFLATE, OVERLAY_INFLATE, OVERLAY_INFLATE);
            renderPart(model.rightArm, poseStack, consumer, packedLight, color);
            renderPart(model.leftArm, poseStack, consumer, packedLight, color);
            renderPart(model.rightSleeve, poseStack, consumer, packedLight, color);
            renderPart(model.leftSleeve, poseStack, consumer, packedLight, color);
            poseStack.popPose();
        }
    }

    static int shieldColor(double power) {
        float alpha = (float) Math.min(0.30D, 0.08D + (power - 1.0D) * 0.06D);
        return ((int) (alpha * 255.0F) << 24) | 0x66E0FF;
    }

    static int infusionColor(double power) {
        float alpha = (float) Math.min(0.50D, 0.18D + (power - 1.0D) * 0.08D);
        return ((int) (alpha * 255.0F) << 24) | 0xBA68C8;
    }

    private static void renderPart(ModelPart part, PoseStack poseStack, VertexConsumer consumer,
                                   int packedLight, int color) {
        if (!part.visible) {
            return;
        }
        part.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, color);
    }
}