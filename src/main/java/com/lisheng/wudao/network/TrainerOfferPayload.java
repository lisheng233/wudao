package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.client.TrainerClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record TrainerOfferPayload(int entityId, List<ResourceLocation> offers) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TrainerOfferPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("trainer_offer"));

    public static final StreamCodec<FriendlyByteBuf, TrainerOfferPayload> STREAM_CODEC =
            StreamCodec.of(TrainerOfferPayload::encode, TrainerOfferPayload::decode);

    public TrainerOfferPayload {
        offers = List.copyOf(offers);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TrainerOfferPayload payload, IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            context.enqueueWork(() -> TrainerClient.open(payload));
        }
    }

    private static void encode(FriendlyByteBuf buf, TrainerOfferPayload payload) {
        buf.writeVarInt(payload.entityId);
        buf.writeVarInt(payload.offers.size());
        for (ResourceLocation id : payload.offers) {
            buf.writeUtf(id.toString());
        }
    }

    private static TrainerOfferPayload decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        int size = buf.readVarInt();
        if (size < 0 || size > 512) {
            throw new IllegalArgumentException("Invalid trainer offer count " + size);
        }
        List<ResourceLocation> offers = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            offers.add(ResourceLocation.parse(buf.readUtf()));
        }
        return new TrainerOfferPayload(entityId, offers);
    }
}