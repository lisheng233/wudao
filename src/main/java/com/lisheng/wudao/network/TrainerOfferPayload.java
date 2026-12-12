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

public record TrainerOfferPayload(int entityId, int favor, List<Offer> offers) implements CustomPacketPayload {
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
        buf.writeInt(payload.favor);
        buf.writeVarInt(payload.offers.size());
        for (Offer offer : payload.offers) {
            buf.writeUtf(offer.id().toString());
            buf.writeVarInt(offer.experience());
            buf.writeVarInt(offer.emeralds());
            buf.writeBoolean(offer.unlocked());
            buf.writeVarInt(offer.requiredFavor());
            buf.writeVarInt(offer.consultExperience());
            buf.writeVarInt(offer.consultEmeralds());
            buf.writeBoolean(offer.consultAvailable());
        }
    }

    private static TrainerOfferPayload decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        int favor = buf.readInt();
        int size = buf.readVarInt();
        if (size < 0 || size > 512) {
            throw new IllegalArgumentException("Invalid trainer offer count " + size);
        }
        List<Offer> offers = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ResourceLocation id = ResourceLocation.tryParse(buf.readUtf(128));
            if (id == null) {
                throw new IllegalArgumentException("Invalid trainer offer id");
            }
            int experience = buf.readVarInt();
            int emeralds = buf.readVarInt();
            boolean unlocked = buf.readBoolean();
            int requiredFavor = buf.readVarInt();
            int consultExperience = buf.readVarInt();
            int consultEmeralds = buf.readVarInt();
            boolean consultAvailable = buf.readBoolean();
            offers.add(new Offer(id, experience, emeralds, unlocked, requiredFavor,
                    consultExperience, consultEmeralds, consultAvailable));
        }
        return new TrainerOfferPayload(entityId, favor, offers);
    }

    public record Offer(ResourceLocation id, int experience, int emeralds, boolean unlocked,
                        int requiredFavor, int consultExperience, int consultEmeralds,
                        boolean consultAvailable) {
    }
}