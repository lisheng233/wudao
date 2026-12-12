package com.lisheng.wudao.gongfa;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class GongfaService {
    private static final double EPSILON = 1.0E-6D;
    private static final Set<String> APPLIED_SCHOOLS = ConcurrentHashMap.newKeySet();

    public enum ManualUseResult {
        NONE,
        LEARNED,
        STUDIED
    }

    public record InternalArt(GongfaDefinition definition, GongfaProgress progress) {
    }

    public static ManualUseResult useManual(ServerPlayer player, ResourceLocation id) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (data.getLearned().containsKey(id)) {
            return studyManual(player, id) ? ManualUseResult.STUDIED : ManualUseResult.NONE;
        }
        return learn(player, id) ? ManualUseResult.LEARNED : ManualUseResult.NONE;
    }

    public static boolean studyManual(ServerPlayer player, ResourceLocation id) {
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null) {
            message(player, "wudao.message.gongfa.unknown", id.toString());
            return false;
        }
        PlayerWudaoData data = WudaoPlayerService.data(player);
        GongfaProgress progress = data.getLearned().get(id);
        if (progress == null) {
            return false;
        }

        double amount = GongfaProficiencyConfig.manualStudyExp(definition.grade());
        if (amount <= 0.0D) {
            message(player, "wudao.message.gongfa.study_disabled");
            return false;
        }
        double cap = definition.threshold(GongfaProficiency.MAX_INDEX);
        if (progress.proficiency() >= GongfaProficiency.MAX_INDEX && progress.exp() + EPSILON >= cap) {
            message(player, "wudao.message.gongfa.study_max", name(definition));
            return false;
        }

        addExp(player, id, amount);
        sync(player);
        message(player, "wudao.message.gongfa.studied", name(definition),
                WudaoNumbers.format(amount));
        sound(player, SoundEvents.BOOK_PAGE_TURN, 0.8F, 1.1F);
        debug("{} studied {} for {} exp", player.getName().getString(), id, amount);
        return true;
    }

    public static boolean learn(ServerPlayer player, ResourceLocation id) {
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null) {
            message(player, "wudao.message.gongfa.unknown", id.toString());
            return false;
        }

        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (data.getLearned().containsKey(id)) {
            message(player, "wudao.message.gongfa.already_learned", name(definition));
            return false;
        }
        if (data.getRealmStage() < definition.requirements().realm()) {
            message(player, "wudao.message.gongfa.realm_too_low",
                    RealmTable.identity(definition.requirements().realm()).displayName());
            return false;
        }
        int learnLimit = GongfaProficiencyConfig.learningLimit(
                WudaoAttributes.getComprehension(player));
        if (data.getLearned().size() >= learnLimit) {
            message(player, "wudao.message.gongfa.learn_limit", learnLimit);
            return false;
        }
        if (WudaoAttributes.getComprehension(player) + EPSILON < definition.requirements().comprehension()) {
            message(player, "wudao.message.gongfa.comprehension_too_low",
                    WudaoNumbers.format(definition.requirements().comprehension()));
            return false;
        }
        ResourceLocation prerequisite = definition.prerequisite();
        if (prerequisite != null && !data.getLearned().containsKey(prerequisite)) {
            message(player, "wudao.message.gongfa.prerequisite", gongfaName(prerequisite));
            return false;
        }

        data.getLearned().put(id, new GongfaProgress(0, 0.0D));
        reapplyModifiers(player);
        sync(player);
        message(player, "wudao.message.gongfa.learned", name(definition));
        sound(player, SoundEvents.BOOK_PAGE_TURN, 0.9F, 1.0F);
        debug("{} learned {}", player.getName().getString(), id);
        return true;
    }

    public static boolean toggleEquip(ServerPlayer player, ResourceLocation id) {
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null) {
            message(player, "wudao.message.gongfa.unknown", id.toString());
            return false;
        }

        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!data.getLearned().containsKey(id)) {
            message(player, "wudao.message.gongfa.not_learned", name(definition));
            return false;
        }
        if (definition.type() == GongfaType.MARTIAL) {
            return selectMartial(player, id);
        }

        boolean internal = definition.type() == GongfaType.INTERNAL;
        ResourceLocation current = internal ? data.getEquippedInternalId() : data.getEquippedExternalId();
        boolean equipped = !id.equals(current);

        if (internal) {
            data.setEquippedInternal(equipped ? id : null);
        } else {
            data.setEquippedExternal(equipped ? id : null);
        }

        reapplyModifiers(player);
        sync(player);
        message(player, equipped ? "wudao.message.gongfa.equipped" : "wudao.message.gongfa.unequipped",
                name(definition));
        SoundEvent equipSound = equipped ? SoundEvents.ARMOR_EQUIP_GENERIC.value()
                : SoundEvents.UI_BUTTON_CLICK.value();
        sound(player, equipSound, equipped ? 0.8F : 0.4F, 1.0F);
        debug("{} {} {}", player.getName().getString(), equipped ? "equipped" : "unequipped", id);
        return true;
    }

    public static boolean selectMartial(ServerPlayer player, ResourceLocation id) {
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null || definition.type() != GongfaType.MARTIAL || definition.martial() == null) {
            message(player, "wudao.message.martial.unknown");
            return false;
        }
        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!data.getLearned().containsKey(id)) {
            message(player, "wudao.message.gongfa.not_learned", name(definition));
            return false;
        }

        boolean selected = id.equals(data.getSelectedMartialId());
        data.setSelectedMartial(selected ? null : id);
        if (selected) {
            data.setMartialCooldown(0);
        }
        reapplyModifiers(player);
        sync(player);
        message(player, selected ? "wudao.message.martial.cleared" : "wudao.message.martial.selected",
                name(definition));
        sound(player, SoundEvents.UI_BUTTON_CLICK.value(), 0.4F, 1.0F);
        return true;
    }

    public static boolean forget(ServerPlayer player, ResourceLocation id) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        if (!data.getLearned().containsKey(id)) {
            message(player, "wudao.message.gongfa.not_learned", gongfaName(id));
            return false;
        }

        for (Map.Entry<ResourceLocation, GongfaProgress> entry : data.getLearned().entrySet()) {
            if (entry.getKey().equals(id)) {
                continue;
            }
            GongfaDefinition dependent = GongfaTable.get(entry.getKey());
            if (dependent != null && id.equals(dependent.prerequisite())) {
                message(player, "wudao.message.gongfa.prerequisite_in_use", name(dependent));
                return false;
            }
        }

        data.getLearned().remove(id);
        if (id.equals(data.getEquippedInternalId())) {
            data.setEquippedInternal(null);
        }
        if (id.equals(data.getEquippedExternalId())) {
            data.setEquippedExternal(null);
        }
        if (id.equals(data.getSelectedMartialId())) {
            data.setSelectedMartial(null);
            data.setMartialCooldown(0);
        }
        reapplyModifiers(player);
        sync(player);
        message(player, "wudao.message.gongfa.forgotten", gongfaName(id));
        sound(player, SoundEvents.UI_BUTTON_CLICK.value(), 0.4F, 0.8F);
        return true;
    }

    public static int addExp(ServerPlayer player, ResourceLocation id, double amount) {
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null) {
            return -1;
        }
        PlayerWudaoData data = WudaoPlayerService.data(player);
        GongfaProgress progress = data.getLearned().get(id);
        if (progress == null) {
            return -1;
        }

        double exp = progress.exp() + Math.max(0.0D, amount);
        int proficiency = progress.proficiency();
        int warnedLevel = progress.warnedLevel();
        int levels = 0;
        boolean warnedNow = false;
        while (proficiency < GongfaProficiency.MAX_INDEX
                && exp >= definition.threshold(proficiency + 1)) {
            int targetLevel = proficiency + 1;
            if (definition.type() != GongfaType.EXTERNAL) {
                double required = definition.comprehensionForLevel(targetLevel);
                if (WudaoAttributes.getComprehension(player) + EPSILON < required) {
                    if (warnedLevel < targetLevel) {
                        message(player, "wudao.message.gongfa.comprehension_stuck",
                                name(definition),
                                GongfaProficiency.byIndex(targetLevel).displayName(),
                                WudaoNumbers.format(required));
                        warnedLevel = targetLevel;
                        warnedNow = true;
                    }
                    break;
                }
            }
            proficiency++;
            levels++;
        }
        if (proficiency >= GongfaProficiency.MAX_INDEX) {
            exp = Math.min(exp, definition.threshold(GongfaProficiency.MAX_INDEX));
        }

        data.getLearned().put(id, new GongfaProgress(proficiency, exp, warnedLevel));
        if (levels > 0) {
            if (definition.type() != GongfaType.MARTIAL) {
                reapplyModifiers(player);
            }
            sync(player);
            message(player, "wudao.message.gongfa.proficiency_up", name(definition),
                    GongfaProficiency.byIndex(proficiency).displayName());
            sound(player, SoundEvents.PLAYER_LEVELUP, 0.7F, 1.3F);
            debug("{} {} proficiency -> {}", player.getName().getString(), id, proficiency);
        } else if (warnedNow) {
            sync(player);
        }
        return levels;
    }

    public static void onMeditateSecond(ServerPlayer player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        ResourceLocation id = data.getEquippedInternalId();
        if (id == null) {
            return;
        }
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null || definition.type() != GongfaType.INTERNAL) {
            return;
        }
        double amount = WudaoConfig.MEDITATION_INTERNAL_EXP_PER_SECOND.get() * definition.expRate()
                * WudaoAttributes.getComprehension(player)
                * WudaoAttributes.getTrainingGain(player);
        if (amount > 0.0D) {
            addExp(player, id, amount);
        }
    }

    public static boolean onBath(ServerPlayer player, double amount) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        ResourceLocation id = data.getEquippedExternalId();
        if (id == null || !data.getLearned().containsKey(id)) {
            message(player, "wudao.message.bath.no_external");
            return false;
        }
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null || definition.type() != GongfaType.EXTERNAL) {
            message(player, "wudao.message.bath.no_external");
            return false;
        }
        if (amount > 0.0D) {
            addExp(player, id, amount);
        }
        return true;
    }

    public static void onExternalDamage(ServerPlayer player, float damage) {
        if (damage <= 0.0F) {
            return;
        }
        PlayerWudaoData data = WudaoPlayerService.data(player);
        ResourceLocation id = data.getEquippedExternalId();
        if (id == null) {
            return;
        }
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null || definition.type() != GongfaType.EXTERNAL) {
            return;
        }
        double amount = damage * definition.expRate() * WudaoAttributes.getTrainingGain(player);
        if (amount > 0.0D) {
            addExp(player, id, amount);
        }
    }

    public static void reapplyModifiers(ServerPlayer player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        clearPassiveModifiers(player);
        clearSchoolModifiers(player);
        boolean changed = false;

        ResourceLocation internal = data.getEquippedInternalId();
        if (internal != null && !isEquippedValid(data, internal, GongfaType.INTERNAL)) {
            data.setEquippedInternal(null);
            changed = true;
        }
        ResourceLocation external = data.getEquippedExternalId();
        if (external != null && !isEquippedValid(data, external, GongfaType.EXTERNAL)) {
            data.setEquippedExternal(null);
            changed = true;
        }

        applyPassiveBonuses(player, data);

        ResourceLocation selected = data.getSelectedMartialId();
        if (selected != null) {
            GongfaDefinition selectedDefinition = GongfaTable.get(selected);
            if (selectedDefinition == null || selectedDefinition.type() != GongfaType.MARTIAL
                    || selectedDefinition.martial() == null
                    || !data.getLearned().containsKey(selected)) {
                data.setSelectedMartial(null);
                data.setMartialCooldown(0);
                changed = true;
            }
        }

        applySchoolBonuses(player, data);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        if (changed) {
            sync(player);
        }
    }

    public static void clearAll(ServerPlayer player) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        data.getLearned().clear();
        data.setEquippedInternal(null);
        data.setEquippedExternal(null);
        data.setSelectedMartial(null);
        data.setMartialCooldown(0);
        reapplyModifiers(player);
        sync(player);
    }

    private static boolean isEquippedValid(PlayerWudaoData data, ResourceLocation id, GongfaType expected) {
        if (!data.getLearned().containsKey(id)) {
            return false;
        }
        GongfaDefinition definition = GongfaTable.get(id);
        return definition != null && definition.type() == expected;
    }

    private static void applyPassiveBonuses(ServerPlayer player, PlayerWudaoData data) {
        Map<String, Double> totals = new HashMap<>();
        for (Map.Entry<ResourceLocation, GongfaProgress> entry : data.getLearned().entrySet()) {
            GongfaDefinition definition = GongfaTable.get(entry.getKey());
            if (definition == null || definition.type() == GongfaType.MARTIAL) {
                continue;
            }
            for (Map.Entry<String, Double> bonus : definition
                    .bonusFor(entry.getValue().proficiency()).entrySet()) {
                if (GongfaBonuses.attribute(bonus.getKey()) != null) {
                    totals.merge(bonus.getKey(), bonus.getValue(), Double::sum);
                }
            }
        }
        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            if (Math.abs(entry.getValue()) <= EPSILON) {
                continue;
            }
            Holder<Attribute> attribute = GongfaBonuses.attribute(entry.getKey());
            if (attribute == null) {
                continue;
            }
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            instance.addOrUpdateTransientModifier(new AttributeModifier(
                    GongfaBonuses.modifierId("passive", entry.getKey()), entry.getValue(),
                    AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void clearPassiveModifiers(ServerPlayer player) {
        for (String key : GongfaBonuses.keys()) {
            Holder<Attribute> attribute = GongfaBonuses.attribute(key);
            if (attribute == null) {
                continue;
            }
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(GongfaBonuses.modifierId("passive", key));
            }
        }
    }

    public static @Nullable InternalArt bestInternal(PlayerWudaoData data) {
        GongfaDefinition bestDefinition = null;
        GongfaProgress bestProgress = null;
        for (Map.Entry<ResourceLocation, GongfaProgress> entry : data.getLearned().entrySet()) {
            GongfaDefinition definition = GongfaTable.get(entry.getKey());
            if (definition == null || definition.type() != GongfaType.INTERNAL) {
                continue;
            }
            if (bestDefinition == null
                    || definition.grade().ordinal() > bestDefinition.grade().ordinal()
                    || (definition.grade() == bestDefinition.grade()
                    && entry.getValue().proficiency() > bestProgress.proficiency())) {
                bestDefinition = definition;
                bestProgress = entry.getValue();
            }
        }
        return bestDefinition == null ? null : new InternalArt(bestDefinition, bestProgress);
    }

    private static void clearSchoolModifiers(ServerPlayer player) {
        for (String school : APPLIED_SCHOOLS) {
            for (String key : GongfaBonuses.keys()) {
                Holder<Attribute> attribute = GongfaBonuses.attribute(key);
                if (attribute == null) {
                    continue;
                }
                AttributeInstance instance = player.getAttribute(attribute);
                if (instance != null) {
                    instance.removeModifier(GongfaBonuses.modifierId("school_" + school, key));
                }
            }
        }
    }

    private static void applySchoolBonuses(ServerPlayer player, PlayerWudaoData data) {
        Map<String, Integer> counts = new HashMap<>();
        for (Map.Entry<ResourceLocation, GongfaProgress> entry : data.getLearned().entrySet()) {
            GongfaDefinition definition = GongfaTable.get(entry.getKey());
            if (definition == null || definition.school().isBlank()
                    || definition.type() == GongfaType.MARTIAL) {
                continue;
            }
            int bit = definition.type() == GongfaType.INTERNAL ? 1 : 2;
            counts.merge(definition.school(), bit, (left, right) -> left | right);
        }
        countSchool(counts, data, data.getSelectedMartialId(), 4);
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            int count = Integer.bitCount(entry.getValue());
            if (count < 2) {
                continue;
            }
            String school = entry.getKey();
            if (!GongfaSchoolConfig.isValidId(school)) {
                continue;
            }
            APPLIED_SCHOOLS.add(school);
            for (Map.Entry<String, Double> bonus : GongfaSchoolConfig
                    .bonus(school, count).entrySet()) {
                Holder<Attribute> attribute = GongfaBonuses.attribute(bonus.getKey());
                if (attribute == null) {
                    continue;
                }
                AttributeInstance instance = player.getAttribute(attribute);
                if (instance == null) {
                    continue;
                }
                instance.addOrUpdateTransientModifier(new AttributeModifier(
                        GongfaBonuses.modifierId("school_" + school, bonus.getKey()),
                        bonus.getValue(), AttributeModifier.Operation.ADD_VALUE));
            }
        }
    }

    private static void countSchool(Map<String, Integer> counts, PlayerWudaoData data,
                                    @Nullable ResourceLocation id, int bit) {
        if (id == null || !data.getLearned().containsKey(id)) {
            return;
        }
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null || definition.school().isBlank()
                || definition.type() != GongfaType.MARTIAL) {
            return;
        }
        counts.merge(definition.school(), bit, (left, right) -> left | right);
    }

    private static Component name(GongfaDefinition definition) {
        return Component.translatable(definition.nameKey());
    }

    private static Component gongfaName(ResourceLocation id) {
        GongfaDefinition definition = GongfaTable.get(id);
        String key = definition != null ? definition.nameKey()
                : "gongfa." + id.getNamespace() + "." + id.getPath();
        return Component.translatable(key);
    }

    private static void message(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), false);
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void sync(ServerPlayer player) {
        WudaoPlayerService.sync(player);
    }

    private static void debug(String message, Object... args) {
        if (WudaoConfig.DEBUG_LOGGING.get()) {
            WudaoMod.LOGGER.info(message, args);
        }
    }

    private GongfaService() {
    }
}
