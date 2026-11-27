package com.lisheng.wudao.client;

import com.lisheng.wudao.network.TrainerOfferPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class TrainerClient {
    public static void open(TrainerOfferPayload payload) {
        Minecraft.getInstance().setScreen(
                new TrainerScreen(payload.entityId(), payload.favor(), payload.offers()));
    }

    private TrainerClient() {
    }
}