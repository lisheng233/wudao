package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.auxiliary.TrainingDummyEntity;
import com.lisheng.wudao.auxiliary.TrainingStructure;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class TrainingDummyRenderer extends EntityRenderer<TrainingDummyEntity> {
    private static final ResourceLocation TEXTURE =
            WudaoMod.id("textures/entity/training_dummy_wooden.png");
    private static final BlockState LOG_Y = Blocks.OAK_LOG.defaultBlockState();
    private static final BlockState LOG_X =
            LOG_Y.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
    private static final BlockState PLANKS = Blocks.OAK_PLANKS.defaultBlockState();
    private static final BlockState HAY = Blocks.HAY_BLOCK.defaultBlockState();
    private static final BlockState IRON = Blocks.IRON_BLOCK.defaultBlockState();
    private static final BlockState STONE = Blocks.STONE_BRICKS.defaultBlockState();

    public TrainingDummyRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(TrainingDummyEntity entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTick, pose, buffer, packedLight);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        BlockRenderDispatcher renderer = Minecraft.getInstance().getBlockRenderer();
        switch (entity.getVariant()) {
            case WOODEN -> renderWooden(renderer, pose, buffer, packedLight);
            case SANDBAG -> renderSandbag(renderer, pose, buffer, packedLight);
            case ADVANCED -> renderAdvanced(renderer, pose, buffer, packedLight);
        }
        pose.popPose();
    }

    private static void renderWooden(BlockRenderDispatcher renderer, PoseStack pose,
                                     MultiBufferSource buffer, int light) {
        block(renderer, LOG_Y, pose, buffer, light, 0.0F, 0.0F, 0.0F, 0.28F, 1.85F, 0.28F);
        block(renderer, LOG_X, pose, buffer, light, 0.0F, 1.30F, 0.0F, 1.35F, 0.20F, 0.20F);
        block(renderer, PLANKS, pose, buffer, light, 0.0F, 1.70F, 0.0F, 0.45F, 0.40F, 0.45F);
        block(renderer, STONE, pose, buffer, light, 0.0F, 0.0F, 0.0F, 0.55F, 0.15F, 0.55F);
    }

    private static void renderSandbag(BlockRenderDispatcher renderer, PoseStack pose,
                                      MultiBufferSource buffer, int light) {
        block(renderer, LOG_Y, pose, buffer, light, 0.0F, 0.0F, 0.0F, 0.24F, 2.20F, 0.24F);
        block(renderer, LOG_X, pose, buffer, light, 0.0F, 2.05F, 0.0F, 1.25F, 0.18F, 0.18F);
        block(renderer, HAY, pose, buffer, light, 0.0F, 0.70F, 0.0F, 0.82F, 0.95F, 0.50F);
        block(renderer, STONE, pose, buffer, light, 0.0F, 0.0F, 0.0F, 0.55F, 0.15F, 0.55F);
    }

    private static void renderAdvanced(BlockRenderDispatcher renderer, PoseStack pose,
                                       MultiBufferSource buffer, int light) {
        block(renderer, IRON, pose, buffer, light, 0.0F, 0.0F, 0.0F, 0.95F, 0.25F, 0.95F);
        block(renderer, IRON, pose, buffer, light, 0.0F, 0.25F, 0.0F, 0.34F, 1.80F, 0.34F);
        block(renderer, LOG_X, pose, buffer, light, 0.0F, 1.45F, 0.0F, 1.30F, 0.20F, 0.20F);
        block(renderer, IRON, pose, buffer, light, 0.0F, 1.85F, 0.0F, 0.55F, 0.45F, 0.55F);
    }

    private static void block(BlockRenderDispatcher renderer, BlockState state, PoseStack pose,
                              MultiBufferSource buffer, int light, float x, float y, float z,
                              float sx, float sy, float sz) {
        pose.pushPose();
        pose.translate(x - sx * 0.5F, y, z - sz * 0.5F);
        pose.scale(sx, sy, sz);
        renderer.renderSingleBlock(state, pose, buffer, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(TrainingDummyEntity entity) {
        return TEXTURE;
    }
}