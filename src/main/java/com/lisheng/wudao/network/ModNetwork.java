package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class ModNetwork {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ToggleMeditationPayload.TYPE, ToggleMeditationPayload.STREAM_CODEC,
                ToggleMeditationPayload::handle);
        registrar.playToServer(ToggleJinQiAbilityPayload.TYPE, ToggleJinQiAbilityPayload.STREAM_CODEC,
                ToggleJinQiAbilityPayload::handle);
        registrar.playToServer(BreakthroughPayload.TYPE, BreakthroughPayload.STREAM_CODEC,
                BreakthroughPayload::handle);
        registrar.playToServer(GongfaEquipPayload.TYPE, GongfaEquipPayload.STREAM_CODEC,
                GongfaEquipPayload::handle);
        registrar.playToServer(CastMartialSkillPayload.TYPE, CastMartialSkillPayload.STREAM_CODEC,
                CastMartialSkillPayload::handle);
        registrar.playToServer(PlayerBlockPayload.TYPE, PlayerBlockPayload.STREAM_CODEC,
                PlayerBlockPayload::handle);
        registrar.playToServer(TrainerLearnPayload.TYPE, TrainerLearnPayload.STREAM_CODEC,
                TrainerLearnPayload::handle);
        registrar.playToServer(TrainerConsultPayload.TYPE, TrainerConsultPayload.STREAM_CODEC,
                TrainerConsultPayload::handle);
        registrar.playToClient(GongfaCatalogPayload.TYPE, GongfaCatalogPayload.STREAM_CODEC,
                GongfaCatalogPayload::handle);
        registrar.playToClient(MedicineCatalogPayload.TYPE, MedicineCatalogPayload.STREAM_CODEC,
                MedicineCatalogPayload::handle);
        registrar.playToClient(TrainerOfferPayload.TYPE, TrainerOfferPayload.STREAM_CODEC,
                TrainerOfferPayload::handle);
        registrar.playToClient(OpenGuidePayload.TYPE, OpenGuidePayload.STREAM_CODEC,
                OpenGuidePayload::handle);
    }

    private ModNetwork() {
    }
}
