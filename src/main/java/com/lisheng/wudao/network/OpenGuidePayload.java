package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.client.GuideClient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenGuidePayload(int page) implements CustomPacketPayload {
    public static final Type<OpenGuidePayload> TYPE = new Type<>(WudaoMod.id("open_guide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenGuidePayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> buf.writeVarInt(payload.page()),
                    buf -> new OpenGuidePayload(buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenGuidePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> GuideClient.open(payload.page()));
    }
}