package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.TrainingDummyEntity;
import com.lisheng.wudao.npc.AbstractMartialArtistEntity;
import com.lisheng.wudao.npc.BanditEntity;
import com.lisheng.wudao.npc.BossEntity;
import com.lisheng.wudao.npc.TrainerEntity;
import com.lisheng.wudao.npc.WandererEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, WudaoMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<WandererEntity>> WANDERER =
            REGISTRY.register("wanderer", () -> EntityType.Builder
                    .of(WandererEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("wanderer"));

    public static final DeferredHolder<EntityType<?>, EntityType<TrainerEntity>> TRAINER =
            REGISTRY.register("trainer", () -> EntityType.Builder
                    .of(TrainerEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("trainer"));

    public static final DeferredHolder<EntityType<?>, EntityType<BanditEntity>> BANDIT =
            REGISTRY.register("bandit", () -> EntityType.Builder
                    .of(BanditEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("bandit"));

    public static final DeferredHolder<EntityType<?>, EntityType<BossEntity>> BOSS =
            REGISTRY.register("boss", () -> EntityType.Builder
                    .of(BossEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.1F)
                    .clientTrackingRange(12)
                    .updateInterval(3)
                    .build("boss"));

    public static final DeferredHolder<EntityType<?>, EntityType<TrainingDummyEntity>> TRAINING_DUMMY =
            REGISTRY.register("training_dummy", () -> EntityType.Builder
                    .of(TrainingDummyEntity::new, MobCategory.MISC)
                    .sized(0.8F, 2.0F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("training_dummy"));

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(WANDERER.get(), AbstractMartialArtistEntity.createAttributes().build());
        event.put(TRAINER.get(), AbstractMartialArtistEntity.createAttributes().build());
        event.put(BANDIT.get(), AbstractMartialArtistEntity.createAttributes().build());
        event.put(BOSS.get(), AbstractMartialArtistEntity.createAttributes().build());
    }

    private ModEntities() {
    }
}
