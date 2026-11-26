package com.lisheng.wudao.gongfa;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.network.GongfaCatalogPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class GongfaEvents {
    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(GongfaTable.LISTENER);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        GongfaCatalogPayload payload = new GongfaCatalogPayload(GongfaTable.all());
        event.getRelevantPlayers().forEach(player -> {
            GongfaService.reapplyModifiers(player);
            PacketDistributor.sendToPlayer(player, payload);
        });
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.isCreative()
                && event.getAmount() > 0.0F) {
            GongfaService.onExternalDamage(player, event.getAmount());
        }
    }

    private GongfaEvents() {
    }
}