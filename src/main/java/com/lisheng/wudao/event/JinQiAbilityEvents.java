package com.lisheng.wudao.event;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.jinqi.JinQiAbilityService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class JinQiAbilityEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        JinQiAbilityService.cancelInnateImmuneDamage(event);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDamagePre(LivingDamageEvent.Pre event) {
        JinQiAbilityService.applyInfusionAttack(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamageAfterArmor(LivingDamageEvent.Pre event) {
        JinQiAbilityService.applyShield(event);
        JinQiAbilityService.applyNpcShield(event);
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        JinQiAbilityService.applyBreakSpeed(event);
    }

    @SubscribeEvent
    public static void onGameModeChange(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.server.execute(() -> JinQiAbilityService.applyFlight(player));
        }
    }

    private JinQiAbilityEvents() {
    }
}
