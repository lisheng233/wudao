package com.lisheng.wudao.network;

import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.server.level.ServerPlayer;

public final class PacketGate {
    public static boolean allow(ServerPlayer player, String key, int cooldownTicks) {
        return WudaoPlayerService.data(player).allowAction(key, player.tickCount, cooldownTicks);
    }

    private PacketGate() {
    }
}
