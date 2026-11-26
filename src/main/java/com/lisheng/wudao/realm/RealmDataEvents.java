package com.lisheng.wudao.realm;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class RealmDataEvents {
    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(RealmTable.LISTENER);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(WudaoPlayerService::reapplyRealmAttributes);
    }

    private RealmDataEvents() {
    }
}