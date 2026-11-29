package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleMeditationPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ToggleMeditationPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("toggle_meditation"));

    public static final StreamCodec<FriendlyByteBuf, ToggleMeditationPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
            }, buf -> new ToggleMeditationPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleMeditationPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> {
                if (PacketGate.allow(player, "toggle_meditation", 5)) {
                    WudaoPlayerService.toggleMeditation(player);
                }
            });
        }
    }
}