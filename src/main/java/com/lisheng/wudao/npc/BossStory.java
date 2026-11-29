package com.lisheng.wudao.npc;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;

public final class BossStory {
    public static void playIntro(ServerPlayer player, BossConfig.BossDefinition definition) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.translatable("wudao.story.xuanming.title")
                        .withStyle(ChatFormatting.DARK_AQUA)));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.translatable("wudao.story.xuanming.subtitle")
                        .withStyle(ChatFormatting.GRAY)));
        player.sendSystemMessage(Component.translatable("wudao.story.xuanming.line1")
                .withStyle(ChatFormatting.DARK_AQUA));
        player.sendSystemMessage(Component.translatable("wudao.story.xuanming.line2",
                        Component.translatable(definition.nameKey()))
                .withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(Component.translatable("wudao.story.xuanming.line3")
                .withStyle(ChatFormatting.GRAY));
        AdvancementHolder advancement = player.server.getAdvancements()
                .get(WudaoMod.id("boss/xuanming"));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "summoned");
        }
    }

    private BossStory() {
    }
}
