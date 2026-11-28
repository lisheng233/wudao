package com.lisheng.wudao.client;

import com.lisheng.wudao.npc.BossEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BossRenderer extends HumanoidMobRenderer<BossEntity, PlayerModel<BossEntity>> {
    private final ResourceLocation texture;

    public BossRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.6F);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(BossEntity entity) {
        return texture;
    }

    @Override
    protected void scale(BossEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.15F, 1.15F, 1.15F);
    }
}
