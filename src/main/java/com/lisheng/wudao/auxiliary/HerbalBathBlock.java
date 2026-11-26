package com.lisheng.wudao.auxiliary;

import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.gongfa.GongfaService;
import com.lisheng.wudao.herb.HerbGrade;
import com.lisheng.wudao.herb.HerbItem;
import com.lisheng.wudao.herb.HerbStacks;
import com.lisheng.wudao.init.ModBlockEntities;
import com.lisheng.wudao.init.ModItems;
import com.lisheng.wudao.init.ModMobEffects;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HerbalBathBlock extends Block implements EntityBlock {
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D);

    public HerbalBathBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                        CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HerbalBathBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        boolean herb = stack.getItem() instanceof HerbItem;
        boolean water = stack.is(Items.WATER_BUCKET);
        if (!herb && !water && !player.isShiftKeyDown()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof HerbalBathBlockEntity bath)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (water) {
            if (state.getValue(FILLED)) {
                message(player, "wudao.message.bath.already_filled", true);
                return ItemInteractionResult.CONSUME;
            }
            level.setBlock(pos, state.setValue(FILLED, true), 3);
            bath.clearHerbs();
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.1F);
            if (!player.isCreative()) {
                player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            }
            message(player, "wudao.message.bath.filled", true);
            return ItemInteractionResult.CONSUME;
        }
        if (!state.getValue(FILLED)) {
            message(player, "wudao.message.bath.need_water", true);
            return ItemInteractionResult.CONSUME;
        }

        if (player.isShiftKeyDown()) {
            if (herb) {
                if (!addHerb(level, pos, bath, stack, player)) {
                    return ItemInteractionResult.CONSUME;
                }
            }
            settle(level, pos, state, bath, player);
            return ItemInteractionResult.CONSUME;
        }

        if (herb) {
            addHerb(level, pos, bath, stack, player);
        }
        return ItemInteractionResult.CONSUME;
    }

    private static boolean addHerb(Level level, BlockPos pos, HerbalBathBlockEntity bath, ItemStack stack,
                                   Player player) {
        if (!(stack.getItem() instanceof HerbItem herbItem)) {
            return false;
        }
        int years = Math.max(1, HerbStacks.years(stack));
        bath.addHerb(herbItem.getSpecies(), years);
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.1F);
        player.displayClientMessage(Component.translatable("wudao.message.bath.added",
                Component.translatable(herbItem.getSpecies().nameKey()), years,
                bath.count(), bath.totalYears()), true);
        return true;
    }

    private static void settle(Level level, BlockPos pos, BlockState state, HerbalBathBlockEntity bath,
                               Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (bath.count() <= 0) {
            message(player, "wudao.message.bath.need_herbs", true);
            return;
        }
        PlayerWudaoData data = WudaoPlayerService.data(serverPlayer);
        if (data.getBathCooldown() > 0) {
            int seconds = (int) Math.ceil(data.getBathCooldown() / 20.0D);
            player.displayClientMessage(Component.translatable("wudao.message.bath.cooldown", seconds), true);
            return;
        }

        int count = bath.count();
        int totalYears = bath.totalYears();
        int stage = data.getRealmStage();
        double power = count * WudaoConfig.BATH_POWER_BASE.get()
                + totalYears / 100.0D * WudaoConfig.BATH_POWER_PER_HUNDRED_YEARS.get();
        double tolerance = WudaoConfig.BATH_BASE_TOLERANCE.get()
                + stage * WudaoConfig.BATH_TOLERANCE_PER_STAGE.get();
        int seconds = WudaoConfig.BATH_BASE_SECONDS.get()
                + Math.min(WudaoConfig.BATH_MAX_BONUS_SECONDS.get(),
                (int) (totalYears / 100.0D * WudaoConfig.BATH_SECONDS_PER_HUNDRED_YEARS.get()));
        boolean overload = power > tolerance;

        if (overload) {
            double overloadPower = power - tolerance;
            int backlashSeconds = Math.min(WudaoConfig.BATH_BACKLASH_MAX_SECONDS.get(),
                    WudaoConfig.BATH_BACKLASH_BASE_SECONDS.get() + (int) (overloadPower * 6.0D));
            int amplifier = Math.min(3, (int) (overloadPower / 10.0D));
            serverPlayer.addEffect(new MobEffectInstance(ModMobEffects.HERBAL_BATH_BACKLASH,
                    backlashSeconds * 20, amplifier, false, true, true));
            player.displayClientMessage(Component.translatable("wudao.message.bath.backlash",
                    count, format(power), format(tolerance), backlashSeconds), false);
            level.playSound(null, pos, SoundEvents.GENERIC_BURN, SoundSource.BLOCKS, 1.0F, 0.7F);
        } else {
            int amplifier = totalYears >= 1500 ? 3 : totalYears >= 900 ? 2 : totalYears >= 300 ? 1 : 0;
            double exp = Math.min(WudaoConfig.BATH_EXP_MAX.get(),
                    WudaoConfig.BATH_EXP_BASE.get()
                            + totalYears / 100.0D * WudaoConfig.BATH_EXP_PER_HUNDRED_YEARS.get()
                            + count * 2.0D);
            serverPlayer.addEffect(new MobEffectInstance(ModMobEffects.HERBAL_BATH,
                    seconds * 20, amplifier, false, true, true));
            GongfaService.onBath(serverPlayer, exp);
            HerbGrade grade = HerbGrade.fromYears(totalYears / Math.max(1, count));
            player.displayClientMessage(Component.translatable("wudao.message.bath.used",
                    count, grade.displayName(), seconds, Math.round(exp), format(power)), false);
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 1.0F, 0.9F);
        }

        int cooldown = WudaoConfig.BATH_COOLDOWN_TICKS.get();
        if (cooldown > 0) {
            data.setBathCooldown(cooldown);
        }
        serverPlayer.syncData(com.lisheng.wudao.init.ModAttachments.PLAYER_DATA);
        bath.clearHerbs();
        level.setBlock(pos, state.setValue(FILLED, false), 3);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.2D,
                    pos.getZ() + 0.5D, 18, 0.5D, 0.5D, 0.5D, 0.02D);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (!level.isClientSide && state.getValue(FILLED)
                && level.getBlockEntity(pos) instanceof HerbalBathBlockEntity bath) {
            if (player.isShiftKeyDown()) {
                settle(level, pos, state, bath, player);
            } else {
                message(player, bath.count() > 0
                        ? "wudao.message.bath.hint_settle" : "wudao.message.bath.need_item", true);
            }
            return InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            message(player, "wudao.message.bath.need_water", true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState,
                            boolean movedByPiston) {
        if (!state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof HerbalBathBlockEntity bath) {
            if (!level.isClientSide) {
                for (HerbalBathBlockEntity.HerbEntry entry : bath.herbs()) {
                    Block.popResource(level, pos.above(), HerbStacks.create(entry.species(), entry.years()));
                }
            }
            bath.clearHerbs();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(ModItems.HERBAL_BATH.get()));
    }

    private static String format(double value) {
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    private static void message(Player player, String key, boolean actionBar, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), actionBar);
    }
}