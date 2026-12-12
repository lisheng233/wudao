package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.network.BreakthroughPayload;
import com.lisheng.wudao.network.CastMartialSkillPayload;
import com.lisheng.wudao.network.PlayerBlockPayload;
import com.lisheng.wudao.network.ToggleJinQiAbilityPayload;
import com.lisheng.wudao.network.ToggleMeditationPayload;
import com.lisheng.wudao.util.AttributeFixSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = WudaoMod.MOD_ID, value = Dist.CLIENT)
public final class WudaoClientEvents {
    private static boolean blocking;
    private static int blockSyncTicks;

    public static boolean isBlocking() {
        return blocking;
    }

    @SubscribeEvent
    public static void onClientLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (!AttributeFixSupport.isInstalled()) {
            event.getPlayer().displayClientMessage(
                    Component.translatable("wudao.message.attributefix.missing"), false);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            blocking = false;
            blockSyncTicks = 0;
            return;
        }
        boolean wantBlock = minecraft.screen == null
                && !minecraft.player.isSpectator()
                && WudaoKeyMappings.BLOCK.isDown();
        blockSyncTicks = wantBlock ? blockSyncTicks + 1 : 0;
        if (wantBlock != blocking || (wantBlock && blockSyncTicks % 20 == 0)) {
            blocking = wantBlock;
            PacketDistributor.sendToServer(new PlayerBlockPayload(blocking));
        }
        if (minecraft.screen != null) {
            return;
        }
        while (WudaoKeyMappings.MEDITATE.consumeClick()) {
            PacketDistributor.sendToServer(new ToggleMeditationPayload());
        }
        while (WudaoKeyMappings.JINQI_SHIELD.consumeClick()) {
            PacketDistributor.sendToServer(new ToggleJinQiAbilityPayload(true));
        }
        while (WudaoKeyMappings.JINQI_INFUSION.consumeClick()) {
            PacketDistributor.sendToServer(new ToggleJinQiAbilityPayload(false));
        }
        while (WudaoKeyMappings.HUD.consumeClick()) {
            WudaoHudLayer.toggleHidden();
            minecraft.player.displayClientMessage(Component.translatable(
                    WudaoHudLayer.isHidden() ? "wudao.hud.hidden" : "wudao.hud.shown"), true);
        }
        while (WudaoKeyMappings.BREAKTHROUGH.consumeClick()) {
            PacketDistributor.sendToServer(new BreakthroughPayload());
        }
        while (WudaoKeyMappings.MARTIAL.consumeClick()) {
            PacketDistributor.sendToServer(new CastMartialSkillPayload());
        }
        while (WudaoKeyMappings.CHARACTER.consumeClick()) {
            minecraft.setScreen(new WudaoCharacterScreen());
        }
        JinQiClientEffects.tick(minecraft.player);
    }

    private WudaoClientEvents() {
    }
}
