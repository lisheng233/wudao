package com.lisheng.wudao.medicine;

import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;

public final class PillEffects {
    public static void apply(ServerPlayer player, PillType type, int quality) {
        int q = Math.max(0, Math.min(3, quality));
        PlayerWudaoData data = WudaoPlayerService.data(player);

        switch (type) {
            case LIAOSHANG -> player.heal(4.0F + q * 3.0F);
            case HUICHUN -> player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
                    120 + q * 60, q >= 2 ? 1 : 0));
            case JUQI -> {
                double max = WudaoPlayerService.neiliMax(player);
                data.setNeili(Math.min(max, data.getNeili() + max * (0.15D + q * 0.1D)));
                sync(player);
            }
            case PEIYUAN -> WudaoPlayerService.addCultivation(player, 50.0D + q * 50.0D);
            case POJING -> {
                data.setBreakthroughBonus(Math.max(data.getBreakthroughBonus(), 0.03D + q * 0.04D));
                sync(player);
            }
            case CUIGU -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                        200 + q * 100, q >= 2 ? 1 : 0));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,
                        200 + q * 100, q));
            }
            case LIANTI -> {
                player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST,
                        200 + q * 100, q));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,
                        200 + q * 100, q >= 2 ? 1 : 0));
            }
            case XISUI -> {
                for (MobEffectInstance effect : new ArrayList<>(player.getActiveEffects())) {
                    if (!effect.getEffect().value().isBeneficial()) {
                        player.removeEffect(effect.getEffect());
                    }
                }
                player.heal(6.0F + q * 2.0F);
            }
        }

        player.displayClientMessage(Component.translatable("wudao.message.pill.used",
                type.displayName(), PillQuality.byIndex(q).displayName()), true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    private static void sync(ServerPlayer player) {
        player.syncData(ModAttachments.PLAYER_DATA);
    }

    private PillEffects() {
    }
}