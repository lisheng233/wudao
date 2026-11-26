package com.lisheng.wudao.player;

import com.lisheng.wudao.gongfa.GongfaProgress;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class PlayerWudaoData {
    public static final int CURRENT_DATA_VERSION = 7;
    private static final int MAX_SYNCED_GONGFA = 4096;

    public record JinQiFlags(boolean shield, boolean infusion) {
        public static final Codec<JinQiFlags> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("shield", false).forGetter(JinQiFlags::shield),
                Codec.BOOL.optionalFieldOf("infusion", false).forGetter(JinQiFlags::infusion)
        ).apply(instance, JinQiFlags::new));
    }

    public static final Codec<PlayerWudaoData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("data_version", 0).forGetter(PlayerWudaoData::getDataVersion),
            Codec.INT.optionalFieldOf("realm_stage", 0).forGetter(PlayerWudaoData::getRealmStage),
            Codec.DOUBLE.optionalFieldOf("cultivation", 0.0D).forGetter(PlayerWudaoData::getCultivation),
            Codec.DOUBLE.optionalFieldOf("neili", 0.0D).forGetter(PlayerWudaoData::getNeili),
            Codec.INT.optionalFieldOf("breakthrough_cooldown", 0).forGetter(PlayerWudaoData::getBreakthroughCooldown),
            Codec.BOOL.optionalFieldOf("meditating", false).forGetter(PlayerWudaoData::isMeditating),
            Codec.INT.optionalFieldOf("meditation_ticks", 0).forGetter(PlayerWudaoData::getMeditationTicks),
            Codec.unboundedMap(ResourceLocation.CODEC, GongfaProgress.CODEC)
                    .optionalFieldOf("learned", Map.of()).forGetter(PlayerWudaoData::getLearned),
            Codec.STRING.optionalFieldOf("equipped_internal", "").forGetter(PlayerWudaoData::getEquippedInternalRaw),
            Codec.STRING.optionalFieldOf("equipped_external", "").forGetter(PlayerWudaoData::getEquippedExternalRaw),
            Codec.DOUBLE.optionalFieldOf("breakthrough_bonus", 0.0D).forGetter(PlayerWudaoData::getBreakthroughBonus),
            Codec.STRING.optionalFieldOf("selected_martial", "").forGetter(PlayerWudaoData::getSelectedMartialRaw),
            Codec.INT.optionalFieldOf("martial_cooldown", 0).forGetter(PlayerWudaoData::getMartialCooldown),
            Codec.BOOL.optionalFieldOf("starter_granted", false).forGetter(PlayerWudaoData::isStarterGranted),
            JinQiFlags.CODEC.optionalFieldOf("jinqi", new JinQiFlags(false, false))
                    .forGetter(data -> new JinQiFlags(data.jinqiShieldActive, data.jinqiInfusionActive)),
            Codec.INT.optionalFieldOf("bath_cooldown", 0).forGetter(PlayerWudaoData::getBathCooldown)
    ).apply(instance, PlayerWudaoData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerWudaoData> STREAM_CODEC =
            StreamCodec.of(PlayerWudaoData::encode, PlayerWudaoData::decode);

    private int dataVersion;
    private int realmStage;
    private double cultivation;
    private double neili;
    private double cultivationRequired;
    private int breakthroughCooldown;
    private boolean meditating;
    private int meditationTicks;
    private Map<ResourceLocation, GongfaProgress> learned = new HashMap<>();
    private String equippedInternal = "";
    private String equippedExternal = "";
    private double breakthroughBonus;
    private String selectedMartial = "";
    private int martialCooldown;
    private boolean starterGranted;
    private boolean jinqiShieldActive;
    private boolean jinqiInfusionActive;
    private int bathCooldown;

    public PlayerWudaoData() {
    }

    private PlayerWudaoData(int dataVersion, int realmStage, double cultivation, double neili,
                            int breakthroughCooldown, boolean meditating, int meditationTicks,
                            Map<ResourceLocation, GongfaProgress> learned, String equippedInternal, String equippedExternal,
                            double breakthroughBonus, String selectedMartial, int martialCooldown, boolean starterGranted,
                            JinQiFlags jinqiFlags, int bathCooldown) {
        this.dataVersion = dataVersion;
        this.realmStage = realmStage;
        this.cultivation = cultivation;
        this.neili = neili;
        this.cultivationRequired = 0.0D;
        this.breakthroughCooldown = breakthroughCooldown;
        this.meditating = meditating;
        this.meditationTicks = meditationTicks;
        this.learned = new HashMap<>(learned);
        this.equippedInternal = equippedInternal;
        this.equippedExternal = equippedExternal;
        this.breakthroughBonus = breakthroughBonus;
        this.selectedMartial = selectedMartial;
        this.martialCooldown = martialCooldown;
        this.starterGranted = starterGranted;
        this.jinqiShieldActive = jinqiFlags.shield();
        this.jinqiInfusionActive = jinqiFlags.infusion();
        this.bathCooldown = bathCooldown;
    }

    private static void encode(RegistryFriendlyByteBuf buf, PlayerWudaoData data) {
        buf.writeVarInt(data.dataVersion);
        buf.writeVarInt(data.realmStage);
        buf.writeDouble(data.cultivation);
        buf.writeDouble(data.neili);
        buf.writeDouble(data.cultivationRequired);
        buf.writeVarInt(data.breakthroughCooldown);
        buf.writeBoolean(data.meditating);
        buf.writeVarInt(data.meditationTicks);
        buf.writeVarInt(data.learned.size());
        for (Map.Entry<ResourceLocation, GongfaProgress> entry : data.learned.entrySet()) {
            buf.writeUtf(entry.getKey().toString());
            buf.writeVarInt(entry.getValue().proficiency());
            buf.writeDouble(entry.getValue().exp());
        }
        buf.writeUtf(data.equippedInternal);
        buf.writeUtf(data.equippedExternal);
        buf.writeDouble(data.breakthroughBonus);
        buf.writeUtf(data.selectedMartial);
        buf.writeVarInt(data.martialCooldown);
        buf.writeBoolean(data.starterGranted);
        buf.writeBoolean(data.jinqiShieldActive);
        buf.writeBoolean(data.jinqiInfusionActive);
        buf.writeVarInt(data.bathCooldown);
    }

    private static PlayerWudaoData decode(RegistryFriendlyByteBuf buf) {
        int dataVersion = buf.readVarInt();
        int realmStage = buf.readVarInt();
        double cultivation = buf.readDouble();
        double neili = buf.readDouble();
        double cultivationRequired = buf.readDouble();
        int breakthroughCooldown = buf.readVarInt();
        boolean meditating = buf.readBoolean();
        int meditationTicks = buf.readVarInt();

        int learnedSize = Math.max(0, Math.min(MAX_SYNCED_GONGFA, buf.readVarInt()));
        Map<ResourceLocation, GongfaProgress> learned = new HashMap<>();
        for (int i = 0; i < learnedSize; i++) {
            ResourceLocation id = ResourceLocation.tryParse(buf.readUtf());
            int proficiency = buf.readVarInt();
            double exp = buf.readDouble();
            if (id != null) {
                learned.put(id, new GongfaProgress(proficiency, exp));
            }
        }
        String equippedInternal = buf.readUtf();
        String equippedExternal = buf.readUtf();
        double breakthroughBonus = buf.readDouble();
        String selectedMartial = buf.readUtf();
        int martialCooldown = buf.readVarInt();
        boolean starterGranted = buf.readBoolean();
        boolean jinqiShieldActive = buf.readBoolean();
        boolean jinqiInfusionActive = buf.readBoolean();
        int bathCooldown = Math.max(0, buf.readVarInt());

        PlayerWudaoData data = new PlayerWudaoData(dataVersion, realmStage, cultivation, neili,
                breakthroughCooldown, meditating, meditationTicks, learned, equippedInternal, equippedExternal,
                breakthroughBonus, selectedMartial, martialCooldown, starterGranted,
                new JinQiFlags(jinqiShieldActive, jinqiInfusionActive), bathCooldown);
        data.setCultivationRequired(cultivationRequired);
        return data;
    }

    public int getDataVersion() {
        return dataVersion;
    }

    public void setDataVersion(int dataVersion) {
        this.dataVersion = dataVersion;
    }

    public int getRealmStage() {
        return realmStage;
    }

    public void setRealmStage(int realmStage) {
        this.realmStage = realmStage;
    }

    public double getCultivation() {
        return cultivation;
    }

    public void setCultivation(double cultivation) {
        this.cultivation = cultivation;
    }

    public double getNeili() {
        return neili;
    }

    public void setNeili(double neili) {
        this.neili = neili;
    }

    public double getCultivationRequired() {
        return cultivationRequired;
    }

    public void setCultivationRequired(double cultivationRequired) {
        this.cultivationRequired = cultivationRequired;
    }

    public int getBreakthroughCooldown() {
        return breakthroughCooldown;
    }

    public void setBreakthroughCooldown(int breakthroughCooldown) {
        this.breakthroughCooldown = breakthroughCooldown;
    }

    public boolean isMeditating() {
        return meditating;
    }

    public void setMeditating(boolean meditating) {
        this.meditating = meditating;
    }

    public int getMeditationTicks() {
        return meditationTicks;
    }

    public void setMeditationTicks(int meditationTicks) {
        this.meditationTicks = meditationTicks;
    }

    public Map<ResourceLocation, GongfaProgress> getLearned() {
        return learned;
    }

    public String getEquippedInternalRaw() {
        return equippedInternal;
    }

    public String getEquippedExternalRaw() {
        return equippedExternal;
    }

    public @Nullable ResourceLocation getEquippedInternalId() {
        return parseId(equippedInternal);
    }

    public @Nullable ResourceLocation getEquippedExternalId() {
        return parseId(equippedExternal);
    }

    public void setEquippedInternal(@Nullable ResourceLocation id) {
        this.equippedInternal = id == null ? "" : id.toString();
    }

    public void setEquippedExternal(@Nullable ResourceLocation id) {
        this.equippedExternal = id == null ? "" : id.toString();
    }

    public double getBreakthroughBonus() {
        return breakthroughBonus;
    }

    public void setBreakthroughBonus(double breakthroughBonus) {
        this.breakthroughBonus = breakthroughBonus;
    }

    public String getSelectedMartialRaw() {
        return selectedMartial;
    }

    public @Nullable ResourceLocation getSelectedMartialId() {
        return parseId(selectedMartial);
    }

    public void setSelectedMartial(@Nullable ResourceLocation id) {
        this.selectedMartial = id == null ? "" : id.toString();
    }

    public int getMartialCooldown() {
        return martialCooldown;
    }

    public void setMartialCooldown(int martialCooldown) {
        this.martialCooldown = martialCooldown;
    }

    public boolean isStarterGranted() {
        return starterGranted;
    }

    public void setStarterGranted(boolean starterGranted) {
        this.starterGranted = starterGranted;
    }

    public boolean isJinQiShieldActive() {
        return jinqiShieldActive;
    }

    public void setJinQiShieldActive(boolean jinqiShieldActive) {
        this.jinqiShieldActive = jinqiShieldActive;
    }

    public boolean isJinQiInfusionActive() {
        return jinqiInfusionActive;
    }

    public void setJinQiInfusionActive(boolean jinqiInfusionActive) {
        this.jinqiInfusionActive = jinqiInfusionActive;
    }

    public int getBathCooldown() {
        return bathCooldown;
    }

    public void setBathCooldown(int bathCooldown) {
        this.bathCooldown = Math.max(0, bathCooldown);
    }

    private static @Nullable ResourceLocation parseId(String value) {
        return value.isEmpty() ? null : ResourceLocation.tryParse(value);
    }
}