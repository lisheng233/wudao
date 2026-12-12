package com.lisheng.wudao.event;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.TrainingDummyEntity;
import com.lisheng.wudao.auxiliary.TrainingStructure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class TrainingStructureEvents {
    @SubscribeEvent
    public static void onRightClickFrame(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getHand() != InteractionHand.MAIN_HAND
                || !player.isShiftKeyDown()
                || !player.getItemInHand(event.getHand()).isEmpty()
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!TrainingStructure.isFrameBlock(level.getBlockState(event.getPos()))) {
            return;
        }
        if (TrainingStructure.trySpawn(level, event.getPos())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getTarget() instanceof TrainingDummyEntity dummy) {
            event.setCanceled(true);
            dummy.onTrainingHit(player);
        }
    }

    private TrainingStructureEvents() {
    }
}