package com.lisheng.wudao.mixin;

import com.lisheng.wudao.client.JinQiHandOverlay;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void wudao$jinQiHandOverlay(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                        AbstractClientPlayer player, ModelPart arm, ModelPart sleeve,
                                        CallbackInfo callback) {
        JinQiHandOverlay.render(poseStack, buffer, packedLight, player, arm, sleeve);
    }
}
