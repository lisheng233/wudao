package com.lisheng.wudao.mixin;

import com.lisheng.wudao.client.BlockingPose;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void wudao$blockingPose(LivingEntity entity, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch,
                                    CallbackInfo callback) {
        if (!(entity instanceof Player player) || player.isUsingItem()
                || player.isSwimming() || player.isFallFlying()
                || !BlockingPose.isBlocking(player)) {
            return;
        }
        BlockingPose.apply((PlayerModel<?>) (Object) this);
    }
}
