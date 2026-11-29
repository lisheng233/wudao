package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.npc.TrainerEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TrainerConsultPayload(int entityId, ResourceLocation gongfa) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TrainerConsultPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("trainer_consult"));

    public static final StreamCodec<FriendlyByteBuf, TrainerConsultPayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
                buf.writeVarInt(payload.entityId);
                buf.writeUtf(payload.gongfa.toString(), 128);
            }, buf -> {
                int entityId = buf.readVarInt();
                ResourceLocation id = ResourceLocation.tryParse(buf.readUtf(128));
                if (id == null) {
                    throw new IllegalArgumentException("Invalid trainer consult id");
                }
                return new TrainerConsultPayload(entityId, id);
            });

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TrainerConsultPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.enqueueWork(() -> {
                if (!PacketGate.allow(player, "trainer_consult", 5)) {
                    return;
                }
                if (player.level().getEntity(payload.entityId()) instanceof TrainerEntity trainer
                        && trainer.isAlive()
                        && player.distanceToSqr(trainer) <= 64.0D
                        && player.hasLineOfSight(trainer)) {
                    trainer.consult(player, payload.gongfa());
                } else {
                    player.displayClientMessage(Component.translatable("wudao.message.trainer.too_far"), true);
                }
            });
        }
    }
}