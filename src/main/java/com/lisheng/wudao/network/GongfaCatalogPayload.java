package com.lisheng.wudao.network;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.gongfa.GongfaCatalog;
import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaGrade;
import com.lisheng.wudao.gongfa.GongfaType;
import com.lisheng.wudao.martial.MartialData;
import com.lisheng.wudao.martial.MartialEffect;
import com.lisheng.wudao.martial.MartialWeaponType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record GongfaCatalogPayload(List<GongfaDefinition> definitions) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<GongfaCatalogPayload> TYPE =
            new CustomPacketPayload.Type<>(WudaoMod.id("gongfa_catalog"));

    public static final StreamCodec<FriendlyByteBuf, GongfaCatalogPayload> STREAM_CODEC =
            StreamCodec.of(GongfaCatalogPayload::encode, GongfaCatalogPayload::decode);

    public GongfaCatalogPayload {
        definitions = List.copyOf(definitions);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(GongfaCatalogPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> GongfaCatalog.setAll(payload.definitions()));
    }

    private static void encode(FriendlyByteBuf buf, GongfaCatalogPayload payload) {
        buf.writeVarInt(payload.definitions.size());
        for (GongfaDefinition definition : payload.definitions) {
            buf.writeUtf(definition.id().toString());
            buf.writeUtf(definition.type().id());
            buf.writeUtf(definition.grade().id());
            buf.writeUtf(definition.nameKey());
            buf.writeUtf(definition.descriptionKey());
            buf.writeUtf(definition.school());
            buf.writeVarInt(definition.requirements().realm());
            buf.writeDouble(definition.requirements().comprehension());
            buf.writeDouble(definition.expRate());
            buf.writeVarInt(definition.teachCost().experience());
            buf.writeVarInt(definition.teachCost().emeralds());

            buf.writeVarInt(definition.thresholds().size());
            for (double threshold : definition.thresholds()) {
                buf.writeDouble(threshold);
            }

            buf.writeVarInt(definition.bonuses().size());
            for (Map<String, Double> levelBonuses : definition.bonuses()) {
                buf.writeVarInt(levelBonuses.size());
                for (Map.Entry<String, Double> bonus : levelBonuses.entrySet()) {
                    buf.writeUtf(bonus.getKey());
                    buf.writeDouble(bonus.getValue());
                }
            }

            buf.writeVarInt(definition.comprehensionRequirements().size());
            for (double requirement : definition.comprehensionRequirements()) {
                buf.writeDouble(requirement);
            }

            ResourceLocation prerequisite = definition.prerequisite();
            buf.writeBoolean(prerequisite != null);
            if (prerequisite != null) {
                buf.writeUtf(prerequisite.toString());
            }

            MartialData martial = definition.martial();
            buf.writeBoolean(martial != null);
            if (martial != null) {
                buf.writeUtf(martial.weapon().id());
                buf.writeDouble(martial.power());
                buf.writeDouble(martial.qiCost());
                buf.writeVarInt(martial.cooldown());
                buf.writeDouble(martial.range());
                buf.writeUtf(martial.effect().id());
                buf.writeDouble(martial.knockback());
                buf.writeDouble(martial.proficiencyPower());
                buf.writeDouble(martial.hitExp());
                buf.writeDouble(martial.missExp());
            }
        }
    }

    private static GongfaCatalogPayload decode(FriendlyByteBuf buf) {
        int count = readSize(buf, 4096);
        List<GongfaDefinition> definitions = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ResourceLocation id = ResourceLocation.tryParse(buf.readUtf(128));
            if (id == null) {
                throw new IllegalArgumentException("Invalid gongfa id in catalog payload");
            }
            GongfaType type = GongfaType.byId(buf.readUtf(32));
            GongfaGrade grade = GongfaGrade.byId(buf.readUtf(32));
            if (type == null || grade == null) {
                throw new IllegalArgumentException("Invalid gongfa type or grade in catalog payload");
            }
            String nameKey = buf.readUtf(256);
            String descriptionKey = buf.readUtf(256);
            String school = buf.readUtf(64);
            GongfaDefinition.GongfaRequirements requirements =
                    new GongfaDefinition.GongfaRequirements(buf.readVarInt(), buf.readDouble());
            double expRate = buf.readDouble();
            GongfaDefinition.TeachCost teachCost =
                    new GongfaDefinition.TeachCost(buf.readVarInt(), buf.readVarInt());

            int thresholdCount = readSize(buf, 16);
            List<Double> thresholds = new ArrayList<>(thresholdCount);
            for (int j = 0; j < thresholdCount; j++) {
                thresholds.add(buf.readDouble());
            }

            int levelCount = readSize(buf, 16);
            List<Map<String, Double>> bonuses = new ArrayList<>(levelCount);
            for (int j = 0; j < levelCount; j++) {
                int bonusCount = readSize(buf, 64);
                Map<String, Double> levelBonuses = new LinkedHashMap<>();
                for (int k = 0; k < bonusCount; k++) {
                    levelBonuses.put(buf.readUtf(64), buf.readDouble());
                }
                bonuses.add(Map.copyOf(levelBonuses));
            }

            int comprehensionCount = readSize(buf, 16);
            List<Double> comprehensionRequirements = new ArrayList<>(comprehensionCount);
            for (int j = 0; j < comprehensionCount; j++) {
                comprehensionRequirements.add(buf.readDouble());
            }

            ResourceLocation prerequisite = null;
            if (buf.readBoolean()) {
                prerequisite = ResourceLocation.tryParse(buf.readUtf(128));
                if (prerequisite == null) {
                    throw new IllegalArgumentException("Invalid prerequisite in catalog payload");
                }
            }

            MartialData martial = null;
            if (buf.readBoolean()) {
                MartialWeaponType weapon = MartialWeaponType.byId(buf.readUtf(32));
                double power = buf.readDouble();
                double qiCost = buf.readDouble();
                int cooldown = buf.readVarInt();
                double range = buf.readDouble();
                MartialEffect effect = MartialEffect.byId(buf.readUtf(32));
                if (weapon == null || effect == null) {
                    throw new IllegalArgumentException("Invalid martial weapon or effect in catalog payload");
                }
                double knockback = buf.readDouble();
                double proficiencyPower = buf.readDouble();
                double hitExp = buf.readDouble();
                double missExp = buf.readDouble();
                martial = new MartialData(weapon, power, qiCost, cooldown, range, effect,
                        knockback, proficiencyPower, hitExp, missExp);
            }

            definitions.add(new GongfaDefinition(id, type, grade, nameKey, descriptionKey, school,
                    requirements, expRate, teachCost, thresholds, bonuses, comprehensionRequirements,
                    prerequisite, martial));
        }
        return new GongfaCatalogPayload(definitions);
    }

    private static int readSize(FriendlyByteBuf buf, int max) {
        int size = buf.readVarInt();
        if (size < 0 || size > max) {
            throw new IllegalArgumentException("Invalid collection size " + size);
        }
        return size;
    }
}
