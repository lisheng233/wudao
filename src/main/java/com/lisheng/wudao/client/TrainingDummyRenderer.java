package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.TrainingDummyEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class TrainingDummyRenderer extends HumanoidMobRenderer<TrainingDummyEntity, PlayerModel<TrainingDummyEntity>> {
    private static final ResourceLocation[] TEXTURES = {
            WudaoMod.id("textures/entity/training_dummy_wooden.png"),
            WudaoMod.id("textures/entity/training_dummy_sandbag.png"),
            WudaoMod.id("textures/entity/training_dummy_advanced.png")
    };

    public TrainingDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(TrainingDummyEntity entity) {
        return TEXTURES[Math.max(0, Math.min(TEXTURES.length - 1, entity.getVariant().ordinal()))];
    }
}