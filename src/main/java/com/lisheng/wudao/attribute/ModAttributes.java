package com.lisheng.wudao.attribute;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class ModAttributes {
    public static final DeferredRegister<Attribute> REGISTRY =
            DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, WudaoMod.MOD_ID);

    public static final DeferredHolder<Attribute, Attribute> NEILI_MAX = REGISTRY.register("neili_max",
            () -> new RangedAttribute("attribute.wudao.neili_max", 100.0D, 0.0D, 1.0E9D).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> NEILI_REGEN = REGISTRY.register("neili_regen",
            () -> new RangedAttribute("attribute.wudao.neili_regen", 1.0D, 0.0D, 1.0E6D).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> NEILI_POWER = REGISTRY.register("neili_power",
            () -> new RangedAttribute("attribute.wudao.neili_power", 1.0D, 0.0D, 100.0D).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> COMPREHENSION = REGISTRY.register("comprehension",
            () -> new RangedAttribute("attribute.wudao.comprehension", 1.0D, 0.0D, 100.0D).setSyncable(true));

    public static final DeferredHolder<Attribute, Attribute> TRAINING_GAIN = REGISTRY.register("training_gain",
            () -> new RangedAttribute("attribute.wudao.training_gain", 1.0D, 0.0D, 100.0D).setSyncable(true));

    @SubscribeEvent
    public static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, NEILI_MAX);
        event.add(EntityType.PLAYER, NEILI_REGEN);
        event.add(EntityType.PLAYER, NEILI_POWER);
        event.add(EntityType.PLAYER, COMPREHENSION);
        event.add(EntityType.PLAYER, TRAINING_GAIN);
        event.add(EntityType.PLAYER, Attributes.STEP_HEIGHT);
        event.add(EntityType.PLAYER, Attributes.WATER_MOVEMENT_EFFICIENCY);
    }

    private ModAttributes() {
    }
}