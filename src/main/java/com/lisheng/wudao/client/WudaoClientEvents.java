package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.network.BreakthroughPayload;
import com.lisheng.wudao.network.CastMartialSkillPayload;
import com.lisheng.wudao.network.ToggleJinQiAbilityPayload;
import com.lisheng.wudao.network.ToggleMeditationPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = WudaoMod.MOD_ID, value = Dist.CLIENT)
public final class WudaoClientEvents {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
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