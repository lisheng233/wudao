package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.combat.PlayerBlockService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PlayerBlockPayload(boolean blocking) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayerBlockPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("player_block"));

    public static final StreamCodec<FriendlyByteBuf, PlayerBlockPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> buf.writeBoolean(payload.blocking()),
                    buf -> new PlayerBlockPayload(buf.readBoolean()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PlayerBlockPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> {
                if (!payload.blocking() || PacketGate.allow(player, "player_block", 2)) {
                    PlayerBlockService.setBlocking(player, payload.blocking());
                }
            });
        }
    }
}
