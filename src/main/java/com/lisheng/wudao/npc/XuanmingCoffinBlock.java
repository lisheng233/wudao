package com.lisheng.wudao.npc;

import com.lisheng.wudao.init.ModEntities;
import com.lisheng.wudao.init.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class XuanmingCoffinBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<XuanmingCoffinBlock> CODEC =
            simpleCodec(XuanmingCoffinBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape SHAPE_SOUTH =
            Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 2.0D);
    private static final VoxelShape SHAPE_NORTH =
            Shapes.box(0.0D, 0.0D, -1.0D, 1.0D, 1.0D, 1.0D);
    private static final VoxelShape SHAPE_EAST =
            Shapes.box(0.0D, 0.0D, 0.0D, 2.0D, 1.0D, 1.0D);
    private static final VoxelShape SHAPE_WEST =
            Shapes.box(-1.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);

    public XuanmingCoffinBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return shape(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return shape(state.getValue(FACING));
    }

    private static VoxelShape shape(Direction facing) {
        return switch (facing) {
            case NORTH -> SHAPE_NORTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_SOUTH;
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
                                              BlockPos pos, Player player, InteractionHand hand,
                                              BlockHitResult hitResult) {
        if (!stack.is(ModItems.XUANMING_TOKEN.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)
                || !(level instanceof ServerLevel serverLevel)) {
            return ItemInteractionResult.FAIL;
        }
        if (!serverLevel.getEntitiesOfClass(BossEntity.class,
                player.getBoundingBox().inflate(64.0D), BossEntity::isAlive).isEmpty()) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "wudao.message.xuanming_token.boss_nearby"), false);
            return ItemInteractionResult.CONSUME;
        }

        BossConfig.BossDefinition definition = BossConfig.defaultBoss();
        BossEntity boss = ModEntities.BOSS.get().create(serverLevel);
        if (boss == null) {
            return ItemInteractionResult.FAIL;
        }
        boss.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                player.getYRot(), 0.0F);
        boss.setBossId(definition.id());
        boss.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(pos),
                MobSpawnType.EVENT, null);
        serverLevel.addFreshEntity(boss);
        BossStory.playIntro(serverPlayer, definition);
        serverLevel.removeBlock(pos, false);
        serverLevel.playSound(null, pos, SoundEvents.ENDER_DRAGON_GROWL,
                SoundSource.HOSTILE, 1.5F, 0.55F);
        if (!serverPlayer.isCreative()) {
            stack.shrink(1);
        }
        player.swing(hand, true);
        return ItemInteractionResult.CONSUME;
    }
}