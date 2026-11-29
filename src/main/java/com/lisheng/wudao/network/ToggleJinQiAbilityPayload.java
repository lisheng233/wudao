package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.jinqi.JinQiAbilityService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleJinQiAbilityPayload(boolean shield) implements CustomPacketPayload {
    public static final Type<ToggleJinQiAbilityPayload> TYPE =
            new Type<>(WudaoMod.id("toggle_jinqi_ability"));

    public static final StreamCodec<FriendlyByteBuf, ToggleJinQiAbilityPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> buf.writeBoolean(payload.shield()),
                    buf -> new ToggleJinQiAbilityPayload(buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleJinQiAbilityPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> {
                if (!PacketGate.allow(player, "toggle_jinqi", 5)) {
                    return;
                }
                if (payload.shield()) {
                    JinQiAbilityService.toggleShield(player);
                } else {
                    JinQiAbilityService.toggleInfusion(player);
                }
            });
        }
    }
}