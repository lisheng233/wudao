package com.lisheng.wudao.mixin;

import com.lisheng.wudao.client.BlockingPose;
import com.lisheng.wudao.client.WudaoClientEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    private static final ThreadLocal<Boolean> WUDAO_PUSHED = ThreadLocal.withInitial(() -> false);

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void wudao$beforeRenderArmWithItem(AbstractClientPlayer player, float partialTicks,
                                               float pitch, InteractionHand hand, float swingProgress,
                                               ItemStack stack, float equipProgress, PoseStack poseStack,
                                               MultiBufferSource buffer, int packedLight,
                                               CallbackInfo callback) {
        if (!WudaoClientEvents.isBlocking()
                || Minecraft.getInstance().player != player
                || player.isUsingItem()) {
            return;
        }
        WUDAO_PUSHED.set(true);
        poseStack.pushPose();
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND
                ? player.getMainArm() : player.getMainArm().getOpposite();
        BlockingPose.applyFirstPerson(poseStack, arm, stack.isEmpty());
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void wudao$afterRenderArmWithItem(AbstractClientPlayer player, float partialTicks,
                                               float pitch, InteractionHand hand, float swingProgress,
                                               ItemStack stack, float equipProgress, PoseStack poseStack,
                                               MultiBufferSource buffer, int packedLight,
                                               CallbackInfo callback) {
        if (WUDAO_PUSHED.get()) {
            WUDAO_PUSHED.set(false);
            poseStack.popPose();
        }
    }
}
