package com.lisheng.wudao.event;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.TrainingDummyEntity;
import com.lisheng.wudao.auxiliary.TrainingStructure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class TrainingStructureEvents {
    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)
                || !(event.getLevel() instanceof ServerLevel level)
                || !TrainingStructure.isFrameBlock(event.getPlacedBlock())) {
            return;
        }
        level.getServer().execute(() -> TrainingStructure.trySpawn(level, event.getPos()));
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