package com.lisheng.wudao.auxiliary;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.ModAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class AuxiliaryEquipmentService {
    private static final ResourceLocation WEIGHT_TRAINING = WudaoMod.id("weight_training");
    private static final ResourceLocation WEIGHT_SPEED = WudaoMod.id("weight_speed");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            apply(player);
        }
    }

    private static void apply(ServerPlayer player) {
        if (player.tickCount % 10 != 0) {
            return;
        }
        double trainingGain = 0.0D;
        double speedPenalty = 0.0D;

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof WeightGearItem gear && gear.kind() == WeightGearItem.Kind.VEST) {
            trainingGain += WudaoConfig.WEIGHTED_VEST_TRAINING_GAIN.get();
            speedPenalty += WudaoConfig.WEIGHTED_VEST_SPEED_PENALTY.get();
        }
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        if (legs.getItem() instanceof WeightGearItem gear && gear.kind() == WeightGearItem.Kind.LEGGINGS) {
            trainingGain += WudaoConfig.WEIGHTED_LEGGINGS_TRAINING_GAIN.get();
            speedPenalty += WudaoConfig.WEIGHTED_LEGGINGS_SPEED_PENALTY.get();
        }

        setModifier(player, ModAttributes.TRAINING_GAIN, WEIGHT_TRAINING,
                trainingGain, AttributeModifier.Operation.ADD_VALUE);
        setModifier(player, Attributes.MOVEMENT_SPEED, WEIGHT_SPEED,
                -Math.min(0.8D, speedPenalty), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static void setModifier(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation id,
                                    double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier current = instance.getModifier(id);
        if (Math.abs(amount) < 1.0E-6D) {
            if (current != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (current == null || current.operation() != operation
                || Math.abs(current.amount() - amount) > 1.0E-6D) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    private AuxiliaryEquipmentService() {
    }
}