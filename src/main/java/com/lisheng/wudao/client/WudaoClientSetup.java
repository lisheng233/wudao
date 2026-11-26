package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.init.ModEntities;
import com.lisheng.wudao.init.ModItems;
import com.lisheng.wudao.init.ModMenus;
import com.lisheng.wudao.npc.BanditEntity;
import com.lisheng.wudao.npc.TrainerEntity;
import com.lisheng.wudao.npc.WandererEntity;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.registries.DeferredItem;

@EventBusSubscriber(modid = WudaoMod.MOD_ID, value = Dist.CLIENT)
public final class WudaoClientSetup {
    private static final ResourceLocation WANDERER =
            ResourceLocation.fromNamespaceAndPath(WudaoMod.MOD_ID, "textures/entity/npc/wanderer.png");
    private static final ResourceLocation TRAINER =
            ResourceLocation.fromNamespaceAndPath(WudaoMod.MOD_ID, "textures/entity/npc/trainer.png");
    private static final ResourceLocation BANDIT =
            ResourceLocation.fromNamespaceAndPath(WudaoMod.MOD_ID, "textures/entity/npc/bandit.png");

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        ModList.get().getModContainerById(WudaoMod.MOD_ID)
                .ifPresent(WudaoConfigScreen::register);
        event.enqueueWork(WudaoClientSetup::registerWeaponProperties);
    }

    private static void registerWeaponProperties() {
        ResourceLocation pull = ResourceLocation.withDefaultNamespace("pull");
        ResourceLocation pulling = ResourceLocation.withDefaultNamespace("pulling");
        ResourceLocation charged = ResourceLocation.withDefaultNamespace("charged");
        ResourceLocation firework = ResourceLocation.withDefaultNamespace("firework");
        for (DeferredItem<? extends Item> holder : ModItems.WEAPONS.values()) {
            Item item = holder.get();
            if (item instanceof CrossbowItem) {
                ItemProperties.register(item, pull, (stack, level, entity, seed) -> {
                    if (entity == null || !entity.isUsingItem()
                            || !ItemStack.matches(entity.getUseItem(), stack)) {
                        return 0.0F;
                    }
                    int duration = Math.max(1, CrossbowItem.getChargeDuration(stack, entity));
                    return Mth.clamp((float) (stack.getUseDuration(entity)
                            - entity.getUseItemRemainingTicks()) / duration, 0.0F, 1.0F);
                });
                ItemProperties.register(item, pulling, (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem()
                                && ItemStack.matches(entity.getUseItem(), stack) ? 1.0F : 0.0F);
                ItemProperties.register(item, charged, (stack, level, entity, seed) ->
                        CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
                ItemProperties.register(item, firework, (stack, level, entity, seed) -> {
                    ChargedProjectiles projectiles = stack.get(DataComponents.CHARGED_PROJECTILES);
                    return projectiles != null && projectiles.contains(Items.FIREWORK_ROCKET) ? 1.0F : 0.0F;
                });
            } else if (item instanceof BowItem) {
                ItemProperties.register(item, pull, (stack, level, entity, seed) -> {
                    if (entity == null || !entity.isUsingItem()
                            || !ItemStack.matches(entity.getUseItem(), stack)) {
                        return 0.0F;
                    }
                    return Mth.clamp((float) (stack.getUseDuration(entity)
                            - entity.getUseItemRemainingTicks()) / 20.0F, 0.0F, 1.0F);
                });
                ItemProperties.register(item, pulling, (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem()
                                && ItemStack.matches(entity.getUseItem(), stack) ? 1.0F : 0.0F);
            }
        }
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MEDICINE_CAULDRON.get(), MedicineCauldronScreen::new);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WANDERER.get(),
                context -> new MartialArtistRenderer<WandererEntity>(context, WANDERER));
        event.registerEntityRenderer(ModEntities.TRAINER.get(),
                context -> new MartialArtistRenderer<TrainerEntity>(context, TRAINER));
        event.registerEntityRenderer(ModEntities.BANDIT.get(),
                context -> new MartialArtistRenderer<BanditEntity>(context, BANDIT));
        event.registerEntityRenderer(ModEntities.TRAINING_DUMMY.get(), TrainingDummyRenderer::new);
    }

    private WudaoClientSetup() {
    }
}