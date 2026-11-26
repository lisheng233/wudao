package com.lisheng.wudao.realm;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class RealmAchievements {
    private record Entry(int stage, ResourceLocation id) {
    }

    private static final List<Entry> ENTRIES = List.of(
            new Entry(1, WudaoMod.id("realm/mingjin")),
            new Entry(6, WudaoMod.id("realm/anjin")),
            new Entry(11, WudaoMod.id("realm/huajin")),
            new Entry(16, WudaoMod.id("realm/baodan")),
            new Entry(21, WudaoMod.id("realm/neigang")),
            new Entry(26, WudaoMod.id("realm/waigang")),
            new Entry(31, WudaoMod.id("realm/jianshen")));

    public static void grantUnlocked(ServerPlayer player, int stage) {
        for (Entry entry : ENTRIES) {
            if (stage < entry.stage()) {
                continue;
            }
            AdvancementHolder holder = player.server.getAdvancements().get(entry.id());
            if (holder != null) {
                player.getAdvancements().award(holder, "realm");
            }
        }
    }

    private RealmAchievements() {
    }
}