package com.lisheng.wudao.medicine;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.network.MedicineCatalogPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class MedicineEvents {
    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(MedicineRecipeTable.LISTENER);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        MedicineCatalogPayload payload = new MedicineCatalogPayload(MedicineRecipeTable.all());
        event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
    }

    private MedicineEvents() {
    }
}