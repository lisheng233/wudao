package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.gongfa.GongfaService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record GongfaEquipPayload(ResourceLocation id) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<GongfaEquipPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("gongfa_equip"));

    public static final StreamCodec<FriendlyByteBuf, GongfaEquipPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> buf.writeUtf(payload.id.toString()),
                    buf -> new GongfaEquipPayload(ResourceLocation.parse(buf.readUtf())));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(GongfaEquipPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> GongfaService.toggleEquip(player, payload.id()));
        }
    }
}