package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.martial.MartialSkillService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CastMartialSkillPayload() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CastMartialSkillPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("cast_martial_skill"));

    public static final StreamCodec<FriendlyByteBuf, CastMartialSkillPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
            }, buf -> new CastMartialSkillPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CastMartialSkillPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> {
                if (PacketGate.allow(player, "cast_martial", 2)) {
                    MartialSkillService.cast(player);
                }
            });
        }
    }
}