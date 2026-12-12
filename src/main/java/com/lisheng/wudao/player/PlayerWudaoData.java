package com.lisheng.wudao.player;

import com.lisheng.wudao.gongfa.GongfaProgress;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PlayerWudaoData {
    public static final int CURRENT_DATA_VERSION = 10;
    private static final int MAX_SYNCED_GONGFA = 4096;

    public record JinQiFlags(boolean shield, boolean infusion) {
        public static final Codec<JinQiFlags> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("shield", false).forGetter(JinQiFlags::shield),
                Codec.BOOL.optionalFieldOf("infusion", false).forGetter(JinQiFlags::infusion)
        ).apply(instance, JinQiFlags::new));
    }

    public record AuxState(int bathCooldown, int meditationCooldown, long trainingDay,
                           Map<String, Integer> trainingCounts, Map<String, List<Integer>> history,
                           boolean blocking, int breakthroughFailures) {
        public static final Codec<AuxState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.optionalFieldOf("bath_cooldown", 0).forGetter(AuxState::bathCooldown),
                Codec.INT.optionalFieldOf("meditation_cooldown", 0).forGetter(AuxState::meditationCooldown),
                Codec.LONG.optionalFieldOf("training_day", 0L).forGetter(AuxState::trainingDay),
                Codec.unboundedMap(Codec.STRING, Codec.INT)
                        .optionalFieldOf("training_counts", Map.of()).forGetter(AuxState::trainingCounts),
                Codec.unboundedMap(Codec.STRING, Codec.INT.listOf())
                        .optionalFieldOf("history", Map.of()).forGetter(AuxState::history),
                Codec.BOOL.optionalFieldOf("blocking", false).forGetter(AuxState::blocking),
                Codec.INT.optionalFieldOf("breakthrough_failures", 0)
                        .forGetter(AuxState::breakthroughFailures)
        ).apply(instance, AuxState::new));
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
            AuxState.CODEC.optionalFieldOf("pill_state",
                            new AuxState(0, 0, 0L, Map.of(), Map.of(), false, 0))
                    .forGetter(data -> new AuxState(data.bathCooldown, data.meditationCooldown,
                            data.trainingDay, data.trainingCounts, data.pillHistory,
                            data.blocking, data.breakthroughFailures))
    ).apply(instance, (dataVersion, realmStage, cultivation, neili, breakthroughCooldown,
                       meditating, meditationTicks, learned, equippedInternal,
                       equippedExternal, breakthroughBonus, selectedMartial, martialCooldown,
                       starterGranted, jinqiFlags, auxState) ->
            new PlayerWudaoData(dataVersion, realmStage, cultivation, neili, breakthroughCooldown,
                    auxState.breakthroughFailures(), meditating, meditationTicks, learned,
                    equippedInternal, equippedExternal, breakthroughBonus, selectedMartial,
                    martialCooldown, starterGranted, auxState.blocking(), jinqiFlags, auxState)));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerWudaoData> STREAM_CODEC =
            StreamCodec.of(PlayerWudaoData::encode, PlayerWudaoData::decode);

    private int dataVersion;
    private int realmStage;
    private double cultivation;
    private double neili;
    private double cultivationRequired;
    private int breakthroughCooldown;
    private int breakthroughFailures;
    private boolean meditating;
    private int meditationTicks;
    private Map<ResourceLocation, GongfaProgress> learned = new HashMap<>();
    private String equippedInternal = "";
    private String equippedExternal = "";
    private double breakthroughBonus;
    private String selectedMartial = "";
    private int martialCooldown;
    private boolean starterGranted;
    private boolean blocking;
    private boolean jinqiShieldActive;
    private boolean jinqiInfusionActive;
    private int bathCooldown;
    private int meditationCooldown;
    private long trainingDay;
    private Map<String, Integer> trainingCounts = new HashMap<>();
    private Map<String, List<Integer>> pillHistory = new HashMap<>();
    private boolean dirty = true;
    private final Map<String, Integer> actionCooldowns = new HashMap<>();

    public PlayerWudaoData() {
    }

    private PlayerWudaoData(int dataVersion, int realmStage, double cultivation, double neili,
                            int breakthroughCooldown, int breakthroughFailures, boolean meditating,
                            int meditationTicks, Map<ResourceLocation, GongfaProgress> learned,
                            String equippedInternal, String equippedExternal,
                            double breakthroughBonus, String selectedMartial, int martialCooldown,
                            boolean starterGranted, boolean blocking, JinQiFlags jinqiFlags,
                            AuxState auxState) {
        this.dataVersion = dataVersion;
        this.realmStage = realmStage;
        this.cultivation = cultivation;
        this.neili = neili;
        this.cultivationRequired = 0.0D;
        this.breakthroughCooldown = breakthroughCooldown;
        this.breakthroughFailures = Math.max(0, breakthroughFailures);
        this.meditating = meditating;
        this.meditationTicks = meditationTicks;
        this.learned = new HashMap<>(learned);
        this.equippedInternal = equippedInternal;
        this.equippedExternal = equippedExternal;
        this.breakthroughBonus = breakthroughBonus;
        this.selectedMartial = selectedMartial;
        this.martialCooldown = martialCooldown;
        this.starterGranted = starterGranted;
        this.blocking = blocking;
        this.jinqiShieldActive = jinqiFlags.shield();
        this.jinqiInfusionActive = jinqiFlags.infusion();
        this.bathCooldown = Math.max(0, auxState.bathCooldown());
        this.meditationCooldown = Math.max(0, auxState.meditationCooldown());
        this.trainingDay = auxState.trainingDay();
        this.trainingCounts = new HashMap<>(auxState.trainingCounts());
        this.pillHistory = new HashMap<>();
        auxState.history().forEach((key, value) -> this.pillHistory.put(key, new ArrayList<>(value)));
    }

    private static void encode(RegistryFriendlyByteBuf buf, PlayerWudaoData data) {
        buf.writeVarInt(data.dataVersion);
        buf.writeVarInt(data.realmStage);
        buf.writeDouble(data.cultivation);
        buf.writeDouble(data.neili);
        buf.writeDouble(data.cultivationRequired);
        buf.writeVarInt(data.breakthroughCooldown);
        buf.writeVarInt(data.breakthroughFailures);
        buf.writeBoolean(data.meditating);
        buf.writeVarInt(data.meditationTicks);
        buf.writeVarInt(data.learned.size());
        for (Map.Entry<ResourceLocation, GongfaProgress> entry : data.learned.entrySet()) {
            buf.writeUtf(entry.getKey().toString());
            buf.writeVarInt(entry.getValue().proficiency());
            buf.writeDouble(entry.getValue().exp());
            buf.writeVarInt(entry.getValue().warnedLevel());
        }
        buf.writeUtf(data.equippedInternal);
        buf.writeUtf(data.equippedExternal);
        buf.writeDouble(data.breakthroughBonus);
        buf.writeUtf(data.selectedMartial);
        buf.writeVarInt(data.martialCooldown);
        buf.writeBoolean(data.starterGranted);
        buf.writeBoolean(data.blocking);
        buf.writeBoolean(data.jinqiShieldActive);
        buf.writeBoolean(data.jinqiInfusionActive);
        buf.writeVarInt(data.bathCooldown);
        buf.writeVarInt(data.meditationCooldown);
        buf.writeLong(data.trainingDay);
        buf.writeVarInt(data.trainingCounts.size());
        for (Map.Entry<String, Integer> entry : data.trainingCounts.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeVarInt(Math.max(0, entry.getValue()));
        }
        buf.writeVarInt(data.pillHistory.size());
        for (Map.Entry<String, List<Integer>> entry : data.pillHistory.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeVarInt(entry.getValue().size());
            for (int tick : entry.getValue()) {
                buf.writeVarInt(Math.max(0, tick));
            }
        }
    }

    private static PlayerWudaoData decode(RegistryFriendlyByteBuf buf) {
        int dataVersion = buf.readVarInt();
        int realmStage = buf.readVarInt();
        double cultivation = buf.readDouble();
        double neili = buf.readDouble();
        double cultivationRequired = buf.readDouble();
        int breakthroughCooldown = buf.readVarInt();
        int breakthroughFailures = Math.max(0, buf.readVarInt());
        boolean meditating = buf.readBoolean();
        int meditationTicks = buf.readVarInt();

        int learnedSize = Math.max(0, Math.min(MAX_SYNCED_GONGFA, buf.readVarInt()));
        Map<ResourceLocation, GongfaProgress> learned = new HashMap<>();
        for (int i = 0; i < learnedSize; i++) {
            ResourceLocation id = ResourceLocation.tryParse(buf.readUtf(128));
            int proficiency = buf.readVarInt();
            double exp = buf.readDouble();
            int warnedLevel = buf.readVarInt();
            if (id != null) {
                learned.put(id, new GongfaProgress(proficiency, exp, warnedLevel));
            }
        }
        String equippedInternal = buf.readUtf(128);
        String equippedExternal = buf.readUtf(128);
        double breakthroughBonus = buf.readDouble();
        String selectedMartial = buf.readUtf(128);
        int martialCooldown = buf.readVarInt();
        boolean starterGranted = buf.readBoolean();
        boolean blocking = buf.readBoolean();
        boolean jinqiShieldActive = buf.readBoolean();
        boolean jinqiInfusionActive = buf.readBoolean();
        int bathCooldown = Math.max(0, buf.readVarInt());
        int meditationCooldown = Math.max(0, buf.readVarInt());
        long trainingDay = buf.readLong();
        int trainingCountsSize = Math.max(0, Math.min(64, buf.readVarInt()));
        Map<String, Integer> trainingCounts = new HashMap<>();
        for (int i = 0; i < trainingCountsSize; i++) {
            trainingCounts.put(buf.readUtf(128), Math.max(0, buf.readVarInt()));
        }
        int pillHistorySize = Math.max(0, Math.min(64, buf.readVarInt()));
        Map<String, List<Integer>> pillHistory = new HashMap<>();
        for (int i = 0; i < pillHistorySize; i++) {
            String key = buf.readUtf(64);
            int historySize = Math.max(0, Math.min(4096, buf.readVarInt()));
            List<Integer> ticks = new ArrayList<>(historySize);
            for (int j = 0; j < historySize; j++) {
                ticks.add(Math.max(0, buf.readVarInt()));
            }
            pillHistory.put(key, ticks);
        }

        PlayerWudaoData data = new PlayerWudaoData(dataVersion, realmStage, cultivation, neili,
                breakthroughCooldown, breakthroughFailures, meditating, meditationTicks, learned,
                equippedInternal, equippedExternal, breakthroughBonus, selectedMartial,
                martialCooldown, starterGranted, blocking,
                new JinQiFlags(jinqiShieldActive, jinqiInfusionActive),
                new AuxState(bathCooldown, meditationCooldown, trainingDay, trainingCounts,
                        pillHistory, blocking, breakthroughFailures));
        data.setCultivationRequired(cultivationRequired);
        return data;
    }

    public int getDataVersion() {
        return dataVersion;
    }

    public void setDataVersion(int dataVersion) {
        this.dataVersion = dataVersion;
        dirty = true;
    }

    public int getRealmStage() {
        return realmStage;
    }

    public void setRealmStage(int realmStage) {
        this.realmStage = realmStage;
        dirty = true;
    }

    public double getCultivation() {
        return cultivation;
    }

    public void setCultivation(double cultivation) {
        this.cultivation = cultivation;
        dirty = true;
    }

    public double getNeili() {
        return neili;
    }

    public void setNeili(double neili) {
        this.neili = neili;
        dirty = true;
    }

    public double getCultivationRequired() {
        return cultivationRequired;
    }

    public void setCultivationRequired(double cultivationRequired) {
        if (this.cultivationRequired != cultivationRequired) {
            this.cultivationRequired = cultivationRequired;
            dirty = true;
        }
    }

    public int getBreakthroughCooldown() {
        return breakthroughCooldown;
    }

    public void setBreakthroughCooldown(int breakthroughCooldown) {
        this.breakthroughCooldown = breakthroughCooldown;
        dirty = true;
    }

    public int getBreakthroughFailures() {
        return breakthroughFailures;
    }

    public void setBreakthroughFailures(int breakthroughFailures) {
        this.breakthroughFailures = Math.max(0, breakthroughFailures);
        dirty = true;
    }

    public boolean isMeditating() {
        return meditating;
    }

    public void setMeditating(boolean meditating) {
        this.meditating = meditating;
        dirty = true;
    }

    public int getMeditationTicks() {
        return meditationTicks;
    }

    public void setMeditationTicks(int meditationTicks) {
        this.meditationTicks = meditationTicks;
        dirty = true;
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
        dirty = true;
    }

    public void setEquippedExternal(@Nullable ResourceLocation id) {
        this.equippedExternal = id == null ? "" : id.toString();
        dirty = true;
    }

    public double getBreakthroughBonus() {
        return breakthroughBonus;
    }

    public void setBreakthroughBonus(double breakthroughBonus) {
        this.breakthroughBonus = breakthroughBonus;
        dirty = true;
    }

    public String getSelectedMartialRaw() {
        return selectedMartial;
    }

    public @Nullable ResourceLocation getSelectedMartialId() {
        return parseId(selectedMartial);
    }

    public void setSelectedMartial(@Nullable ResourceLocation id) {
        this.selectedMartial = id == null ? "" : id.toString();
        dirty = true;
    }

    public int getMartialCooldown() {
        return martialCooldown;
    }

    public void setMartialCooldown(int martialCooldown) {
        this.martialCooldown = martialCooldown;
        dirty = true;
    }

    public boolean isStarterGranted() {
        return starterGranted;
    }

    public void setStarterGranted(boolean starterGranted) {
        this.starterGranted = starterGranted;
        dirty = true;
    }

    public boolean isBlocking() {
        return blocking;
    }

    public void setBlocking(boolean blocking) {
        if (this.blocking != blocking) {
            this.blocking = blocking;
            dirty = true;
        }
    }

    public boolean isJinQiShieldActive() {
        return jinqiShieldActive;
    }

    public void setJinQiShieldActive(boolean jinqiShieldActive) {
        this.jinqiShieldActive = jinqiShieldActive;
        dirty = true;
    }

    public boolean isJinQiInfusionActive() {
        return jinqiInfusionActive;
    }

    public void setJinQiInfusionActive(boolean jinqiInfusionActive) {
        this.jinqiInfusionActive = jinqiInfusionActive;
        dirty = true;
    }

    public int getBathCooldown() {
        return bathCooldown;
    }

    public void setBathCooldown(int bathCooldown) {
        this.bathCooldown = Math.max(0, bathCooldown);
        dirty = true;
    }

    public Map<String, List<Integer>> getPillHistory() {
        return pillHistory;
    }

    public int getMeditationCooldown() {
        return meditationCooldown;
    }

    public void setMeditationCooldown(int meditationCooldown) {
        this.meditationCooldown = Math.max(0, meditationCooldown);
        dirty = true;
    }

    public long getTrainingDay() {
        return trainingDay;
    }

    public void setTrainingDay(long trainingDay) {
        this.trainingDay = trainingDay;
        dirty = true;
    }

    public Map<String, Integer> getTrainingCounts() {
        return trainingCounts;
    }

    public int getTrainingCount(String key) {
        return trainingCounts.getOrDefault(key, 0);
    }

    public void setTrainingCount(String key, int count) {
        trainingCounts.put(key, Math.max(0, count));
        dirty = true;
    }

    public void incrementTrainingCount(String key) {
        trainingCounts.merge(key, 1, Integer::sum);
        dirty = true;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void clearDirty() {
        dirty = false;
    }

    public boolean allowAction(String key, int tick, int cooldown) {
        Integer previous = actionCooldowns.get(key);
        if (previous != null && tick >= previous && tick - previous < cooldown) {
            return false;
        }
        actionCooldowns.put(key, tick);
        return true;
    }

    private static @Nullable ResourceLocation parseId(String value) {
        return value.isEmpty() ? null : ResourceLocation.tryParse(value);
    }
}
