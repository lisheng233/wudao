package com.lisheng.wudao.event;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.jinqi.JinQiAbilityService;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class WudaoEvents {
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            WudaoPlayerService.initialize(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            WudaoPlayerService.clearQiOnDeath(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            WudaoPlayerService.onRespawn(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()
                && WudaoConfig.DEATH_RESET_WUDAO.get()
                && event.getEntity() instanceof ServerPlayer player) {
            WudaoPlayerService.resetForDeath(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerDrops(LivingDropsEvent event) {
        if (!WudaoConfig.DEATH_RESET_WUDAO.get()
                || !(event.getEntity() instanceof ServerPlayer)) {
            return;
        }
        event.getDrops().removeIf(drop -> WudaoPlayerService.isWudaoItem(drop.getItem()));
    }

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            JinQiAbilityService.tickInnatePre(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            WudaoPlayerService.tick(player);
        }
    }

    private WudaoEvents() {
    }
}
