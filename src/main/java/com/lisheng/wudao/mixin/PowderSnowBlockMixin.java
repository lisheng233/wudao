package com.lisheng.wudao.mixin;

import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
    @Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
    private static void wudao$walkOnPowderSnow(Entity entity,
                                               CallbackInfoReturnable<Boolean> callback) {
        if (entity instanceof Player player) {
            PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
            if (data.getRealmStage() >= WudaoConfig.INNATE_POWDER_SNOW_UNLOCK_STAGE.get()) {
                callback.setReturnValue(true);
            }
        }
    }
}
