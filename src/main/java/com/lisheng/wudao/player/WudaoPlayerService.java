package com.lisheng.wudao.player;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.ModAttributes;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.gongfa.GongfaIds;
import com.lisheng.wudao.gongfa.GongfaService;
import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.herb.HerbStacks;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.init.ModItems;
import com.lisheng.wudao.item.ManualStacks;
import com.lisheng.wudao.jinqi.JinQiAbilityService;
import com.lisheng.wudao.jinqi.JinQiAbilityTable;
import com.lisheng.wudao.realm.RealmAchievements;
import com.lisheng.wudao.realm.RealmAttributeTable;
import com.lisheng.wudao.realm.RealmDefinition;
import com.lisheng.wudao.realm.RealmTable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class WudaoPlayerService {
    private static final double EPSILON = 1.0E-6D;

    public static PlayerWudaoData data(Player player) {
        return player.getData(ModAttachments.PLAYER_DATA);
    }

    public static void initialize(ServerPlayer player) {
        PlayerWudaoData data = data(player);
        int stage = RealmTable.clamp(data.getRealmStage());
        data.setRealmStage(stage);
        data.setMeditating(false);
        data.setMeditationTicks(0);

        RealmDefinition definition = RealmTable.get(stage);
        applyRealmAttributes(player, definition);
        data.setCultivationRequired(definition.breakthroughCultivation());

        boolean firstInitialization = data.getDataVersion() == 0;
        data.setDataVersion(PlayerWudaoData.CURRENT_DATA_VERSION);
        GongfaService.reapplyModifiers(player);
        if (firstInitialization) {
            data.setNeili(neiliMax(player));
        }
        if (!data.isStarterGranted()) {
            data.setStarterGranted(true);
            grantStarterKit(player);
        }
        if (data.getCultivation() < 0.0D) {
            data.setCultivation(0.0D);
        }

        capCultivation(data);
        clampNeili(player, data);
        JinQiAbilityService.onPlayerInitialized(player);
        RealmAchievements.grantUnlocked(player, stage);
        sync(player);
    }

    private static void grantStarterKit(ServerPlayer player) {
        give(player, new ItemStack(ModItems.WUDAO_MANUAL.get()));
        give(player, ManualStacks.create(GongfaIds.TUNA_JING));
        giveHerbs(player, HerbSpecies.HUANGQI, 6);
        giveHerbs(player, HerbSpecies.DANGGUI, 6);
        giveHerbs(player, HerbSpecies.GOUQI, 6);
        player.displayClientMessage(Component.translatable("wudao.message.starter"), false);
    }

    private static void giveHerbs(ServerPlayer player, HerbSpecies species, int count) {
        ItemStack herbs = HerbStacks.create(species, species.baseYears());
        herbs.setCount(count);
        give(player, herbs);
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    public static void setRealm(ServerPlayer player, int stage) {
        PlayerWudaoData data = data(player);
        int clamped = RealmTable.clamp(stage);
        RealmDefinition definition = RealmTable.get(clamped);

        data.setRealmStage(clamped);
        data.setCultivation(0.0D);
        data.setBreakthroughCooldown(0);
        data.setMeditating(false);
        data.setMeditationTicks(0);
        data.setDataVersion(PlayerWudaoData.CURRENT_DATA_VERSION);

        applyRealmAttributes(player, definition);
        GongfaService.reapplyModifiers(player);
        data.setCultivationRequired(definition.breakthroughCultivation());
        data.setNeili(neiliMax(player));
        clampNeili(player, data);
        JinQiAbilityService.onRealmChanged(player);
        RealmAchievements.grantUnlocked(player, clamped);
        sync(player);
        debug("{} realm set to {} (stage {})", player.getName().getString(), definition.identity().displayName().getString(), clamped);
    }

    public static void reset(ServerPlayer player) {
        GongfaService.clearAll(player);
        setRealm(player, 0);
    }

    public static void resetForDeath(ServerPlayer player) {
        GongfaService.clearAll(player);
        clearWudaoItems(player);
        PlayerWudaoData data = data(player);
        data.setBreakthroughBonus(0.0D);
        data.setStarterGranted(false);
        setRealm(player, 0);
        player.displayClientMessage(Component.translatable("wudao.message.death.reset"), false);
    }

    public static boolean isWudaoItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && WudaoMod.MOD_ID.equals(id.getNamespace());
    }

    private static void clearWudaoItems(ServerPlayer player) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (isWudaoItem(inventory.getItem(slot))) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
    }

    public static void addCultivation(ServerPlayer player, double amount) {
        PlayerWudaoData data = data(player);
        data.setCultivation(Math.max(0.0D, data.getCultivation() + amount));
        capCultivation(data);
        sync(player);
    }

    public static void setCultivation(ServerPlayer player, double amount) {
        PlayerWudaoData data = data(player);
        data.setCultivation(Math.max(0.0D, amount));
        capCultivation(data);
        sync(player);
    }

    public static void setNeili(ServerPlayer player, double amount) {
        PlayerWudaoData data = data(player);
        data.setNeili(Math.max(0.0D, Math.min(neiliMax(player), amount)));
        sync(player);
    }

    public static void fillNeili(ServerPlayer player) {
        PlayerWudaoData data = data(player);
        data.setNeili(neiliMax(player));
        sync(player);
    }

    public static double neiliMax(ServerPlayer player) {
        double max = WudaoAttributes.getNeiliMax(player);
        if (max <= 0.0D) {
            max = RealmTable.get(data(player).getRealmStage()).neiliMax();
        }
        return Math.max(1.0D, max);
    }

    public static void toggleMeditation(ServerPlayer player) {
        PlayerWudaoData data = data(player);
        if (data.isMeditating()) {
            stopMeditation(player, data, false);
            return;
        }
        if (!player.isPassenger()) {
            player.displayClientMessage(Component.translatable("wudao.message.meditation.must_sit"), true);
            return;
        }
        if (!canStartMeditating(player)) {
            player.displayClientMessage(Component.translatable("wudao.message.meditation.cannot"), true);
            return;
        }
        data.setMeditating(true);
        data.setMeditationTicks(0);
        player.displayClientMessage(Component.translatable("wudao.message.meditation.start"), true);
        sync(player);
        debug("{} started meditating", player.getName().getString());
    }

    public static void tick(ServerPlayer player) {
        if (player.isSpectator()) {
            return;
        }

        PlayerWudaoData data = data(player);
        if (data.getBreakthroughCooldown() > 0) {
            data.setBreakthroughCooldown(data.getBreakthroughCooldown() - 1);
        }
        if (data.getMartialCooldown() > 0) {
            data.setMartialCooldown(data.getMartialCooldown() - 1);
        }
        if (data.getBathCooldown() > 0) {
            data.setBathCooldown(data.getBathCooldown() - 1);
        }

        RealmDefinition definition = RealmTable.get(data.getRealmStage());
        data.setCultivationRequired(definition.breakthroughCultivation());

        double max = neiliMax(player);
        double regen = WudaoAttributes.getNeiliRegen(player) / 20.0D;
        if (data.isMeditating()) {
            regen *= WudaoConfig.MEDITATION_NEILI_MULTIPLIER.get();
        }
        if (!data.isJinQiInfusionActive()) {
            if (data.getNeili() < max) {
                data.setNeili(Math.min(max, data.getNeili() + regen));
            } else if (data.getNeili() > max) {
                data.setNeili(max);
            }
        } else if (data.getNeili() > max) {
            data.setNeili(max);
        }
        JinQiAbilityService.tick(player, data);

        if (data.isMeditating()) {
            if (!canContinueMeditating(player)) {
                stopMeditation(player, data, true);
            } else {
                data.setMeditationTicks(data.getMeditationTicks() + 1);
                double required = definition.breakthroughCultivation();
                if (required > 0.0D) {
                    double gain = WudaoConfig.MEDITATION_CULTIVATION_PER_SECOND.get() / 20.0D
                            * WudaoAttributes.getComprehension(player)
                            * WudaoAttributes.getTrainingGain(player);
                    data.setCultivation(Math.min(required, data.getCultivation() + gain));
                }
                GongfaService.onMeditateTick(player);
                if (player.tickCount % 10 == 0 && player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0D, player.getZ(),
                            2, 0.35D, 0.4D, 0.35D, 0.01D);
                }
            }
        }

        if (player.tickCount % 10 == 0) {
            sync(player);
        }
    }

    public static void breakthrough(ServerPlayer player) {
        PlayerWudaoData data = data(player);
        int stage = RealmTable.clamp(data.getRealmStage());
        RealmDefinition definition = RealmTable.get(stage);

        if (stage >= RealmTable.MAX_STAGE || !definition.canBreakthrough()) {
            player.displayClientMessage(Component.translatable("wudao.message.breakthrough.max"), false);
            return;
        }
        if (data.getBreakthroughCooldown() > 0) {
            int seconds = (int) Math.ceil(data.getBreakthroughCooldown() / 20.0D);
            player.displayClientMessage(Component.translatable("wudao.message.breakthrough.cooldown", seconds), false);
            return;
        }

        RealmDefinition.Breakthrough breakthrough = definition.breakthrough();
        if (data.getCultivation() + EPSILON < breakthrough.cultivation()) {
            player.displayClientMessage(Component.translatable("wudao.message.breakthrough.not_ready"), false);
            return;
        }
        if (data.getNeili() + EPSILON < breakthrough.neiliCost()) {
            player.displayClientMessage(Component.translatable("wudao.message.breakthrough.no_neili"), false);
            return;
        }

        double chance = Math.min(0.99D, Math.max(0.01D,
                breakthrough.chance()
                        + Math.max(0.0D, WudaoAttributes.getComprehension(player) - 1.0D) * 0.02D
                        + data.getBreakthroughBonus()));
        data.setBreakthroughBonus(0.0D);

        if (player.getRandom().nextDouble() < chance) {
            data.setRealmStage(stage + 1);
            data.setCultivation(Math.max(0.0D, data.getCultivation() - breakthrough.cultivation()));
            data.setNeili(Math.max(0.0D, data.getNeili() - breakthrough.neiliCost()));
            data.setMeditating(false);
            data.setMeditationTicks(0);

            RealmDefinition next = RealmTable.get(data.getRealmStage());
            applyRealmAttributes(player, next);
            data.setCultivationRequired(next.breakthroughCultivation());
            capCultivation(data);
            clampNeili(player, data);
            JinQiAbilityService.onRealmChanged(player);
            RealmAchievements.grantUnlocked(player, data.getRealmStage());
            sync(player);

            player.displayClientMessage(Component.translatable("wudao.message.breakthrough.success",
                    next.identity().displayName()), false);
            if (data.getRealmStage() == JinQiAbilityTable.settings().flight().unlockStage()) {
                player.displayClientMessage(Component.translatable("wudao.message.jinqi.flight.unlocked"), false);
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (player.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0D,
                        player.getZ(), 20, 0.6D, 0.8D, 0.6D, 0.05D);
            }
            debug("{} breakthrough success: {} -> {}", player.getName().getString(), stage, stage + 1);
        } else {
            data.setCultivation(data.getCultivation()
                    * (1.0D - WudaoConfig.BREAKTHROUGH_FAILURE_CULTIVATION_LOSS.get()));
            data.setNeili(data.getNeili() * 0.5D);
            data.setBreakthroughCooldown(WudaoConfig.BREAKTHROUGH_FAILURE_COOLDOWN_TICKS.get());
            data.setMeditating(false);
            data.setMeditationTicks(0);
            sync(player);

            player.displayClientMessage(Component.translatable("wudao.message.breakthrough.fail"), false);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0F, 1.0F);
            debug("{} breakthrough failed at stage {}", player.getName().getString(), stage);
        }
    }

    private static void applyRealmAttributes(ServerPlayer player, RealmDefinition definition) {
        RealmAttributeTable.applyToPlayer(player, definition.stage());
    }

    public static void reapplyRealmAttributes(ServerPlayer player) {
        PlayerWudaoData data = data(player);
        applyRealmAttributes(player, RealmTable.get(data.getRealmStage()));
        clampNeili(player, data);
        JinQiAbilityService.onRealmChanged(player);
        RealmAchievements.grantUnlocked(player, data.getRealmStage());
        sync(player);
    }

    private static boolean canStartMeditating(ServerPlayer player) {
        return player.isPassenger()
                && !player.isFallFlying()
                && !player.isSleeping()
                && !player.isDeadOrDying()
                && player.hurtTime == 0;
    }

    private static boolean canContinueMeditating(ServerPlayer player) {
        if (!canStartMeditating(player)) {
            return false;
        }
        if (WudaoConfig.CANCEL_MEDITATION_ON_MOVE.get()) {
            double threshold = WudaoConfig.MEDITATION_MOVE_THRESHOLD.get();
            return player.distanceToSqr(player.xo, player.yo, player.zo) <= threshold * threshold;
        }
        return true;
    }

    private static void stopMeditation(ServerPlayer player, PlayerWudaoData data, boolean interrupted) {
        data.setMeditating(false);
        data.setMeditationTicks(0);
        player.displayClientMessage(Component.translatable(interrupted
                ? "wudao.message.meditation.interrupted"
                : "wudao.message.meditation.stop"), true);
        sync(player);
    }

    private static void capCultivation(PlayerWudaoData data) {
        RealmDefinition definition = RealmTable.get(data.getRealmStage());
        double required = definition.breakthroughCultivation();
        if (required <= 0.0D) {
            data.setCultivation(0.0D);
        } else if (data.getCultivation() > required) {
            data.setCultivation(required);
        }
    }

    private static void clampNeili(ServerPlayer player, PlayerWudaoData data) {
        double max = neiliMax(player);
        data.setNeili(Math.max(0.0D, Math.min(max, data.getNeili())));
    }

    private static void sync(ServerPlayer player) {
        player.syncData(ModAttachments.PLAYER_DATA);
    }

    private static void debug(String message, Object... args) {
        if (WudaoConfig.DEBUG_LOGGING.get()) {
            WudaoMod.LOGGER.info(message, args);
        }
    }

    private WudaoPlayerService() {
    }
}