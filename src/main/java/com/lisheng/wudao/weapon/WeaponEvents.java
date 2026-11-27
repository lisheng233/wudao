package com.lisheng.wudao.weapon;

import com.lisheng.wudao.WudaoMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class WeaponEvents {
    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(WeaponTable.LISTENER);
        event.addListener(ArmorTable.LISTENER);
    }

    private WeaponEvents() {
    }
}