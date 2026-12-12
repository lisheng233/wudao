package com.lisheng.wudao.gongfa;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.network.GongfaCatalogPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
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
    public static void onDamagePost(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.isCreative()
                && event.getNewDamage() > 0.0F
                && event.getSource().getEntity() instanceof LivingEntity attacker
                && attacker != player) {
            GongfaService.onExternalDamage(player, event.getNewDamage());
        }
    }

    private GongfaEvents() {
    }
}