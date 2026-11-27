package com.lisheng.wudao.medicine;

import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.gongfa.GongfaService;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.List;

public final class PillEffects {
    private static final int MAX_HISTORY_PER_PILL = 512;

    public static double apply(ServerPlayer player, PillType type, int quality) {
        int q = Math.max(0, Math.min(3, quality));
        PlayerWudaoData data = WudaoPlayerService.data(player);
        double resistance = resistanceMultiplier(player, data, type);
        double multiplier = Math.max(0.0D, resistance);

        switch (type) {
            case LIAOSHANG -> player.heal((float) ((4.0D + q * 3.0D) * multiplier));
            case HUICHUN -> player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
                    effectTicks(120 + q * 60, multiplier), q >= 2 ? 1 : 0));
            case JUQI -> {
                double max = WudaoPlayerService.neiliMax(player);
                data.setNeili(Math.min(max, data.getNeili()
                        + max * (0.15D + q * 0.1D) * multiplier));
            }
            case PEIYUAN -> {
                double cultivation = (50.0D + q * 50.0D) * multiplier;
                WudaoPlayerService.addCultivation(player, cultivation);
                ResourceLocation internal = data.getEquippedInternalId();
                if (internal != null && data.getLearned().containsKey(internal)) {
                    GongfaService.addExp(player, internal,
                            cultivation * WudaoConfig.PILL_CULTIVATION_INTERNAL_RATIO.get());
                }
            }
            case POJING -> data.setBreakthroughBonus(Math.max(data.getBreakthroughBonus(),
                    (0.03D + q * 0.04D) * multiplier));
            case CUIGU -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                        effectTicks(200 + q * 100, multiplier), q >= 2 ? 1 : 0));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,
                        effectTicks(200 + q * 100, multiplier), q));
            }
            case LIANTI -> {
                player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST,
                        effectTicks(200 + q * 100, multiplier), q));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,
                        effectTicks(200 + q * 100, multiplier), q >= 2 ? 1 : 0));
            }
            case XISUI -> {
                for (MobEffectInstance effect : new ArrayList<>(player.getActiveEffects())) {
                    if (!effect.getEffect().value().isBeneficial()) {
                        player.removeEffect(effect.getEffect());
                    }
                }
                player.heal((float) ((6.0D + q * 2.0D) * multiplier));
            }
        }

        if (multiplier < 0.999D) {
            player.displayClientMessage(Component.translatable("wudao.message.pill.weakened",
                    type.displayName(), PillQuality.byIndex(q).displayName(),
                    Math.round(multiplier * 100.0D)), true);
        } else {
            player.displayClientMessage(Component.translatable("wudao.message.pill.used",
                    type.displayName(), PillQuality.byIndex(q).displayName()), true);
        }
        sync(player);
        return multiplier;
    }

    private static double resistanceMultiplier(ServerPlayer player, PlayerWudaoData data, PillType type) {
        int now = (int) player.level().getGameTime();
        int window = WudaoConfig.PILL_RESISTANCE_WINDOW_TICKS.get();
        List<Integer> history = data.getPillHistory()
                .computeIfAbsent(type.id(), key -> new ArrayList<>());
        history.removeIf(tick -> tick > now || now - tick >= window);

        int freeUses = WudaoConfig.PILL_RESISTANCE_FREE_USES.get();
        int steps = Math.max(0, history.size() - freeUses + 1);
        double multiplier = 1.0D - steps * WudaoConfig.PILL_RESISTANCE_DECAY_PER_USE.get();
        multiplier = Math.max(WudaoConfig.PILL_RESISTANCE_MIN_MULTIPLIER.get(),
                Math.min(1.0D, multiplier));

        history.add(now);
        if (history.size() > MAX_HISTORY_PER_PILL) {
            history.subList(0, history.size() - MAX_HISTORY_PER_PILL).clear();
        }
        return multiplier;
    }

    private static int effectTicks(int base, double multiplier) {
        return Math.max(1, (int) Math.round(base * multiplier));
    }

    private static void sync(ServerPlayer player) {
        player.syncData(ModAttachments.PLAYER_DATA);
    }

    private PillEffects() {
    }
}