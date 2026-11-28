package com.lisheng.wudao.item;

import com.lisheng.wudao.npc.BossConfig;
import com.lisheng.wudao.npc.BossEntity;
import com.lisheng.wudao.npc.BossStory;
import com.lisheng.wudao.init.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class XuanmingTokenItem extends Item {
    public XuanmingTokenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)
                || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!hasAltar(serverLevel, player.blockPosition())) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "wudao.message.xuanming_token.no_altar"), false);
            return InteractionResultHolder.fail(stack);
        }
        if (!serverLevel.getEntitiesOfClass(BossEntity.class,
                player.getBoundingBox().inflate(64.0D), BossEntity::isAlive).isEmpty()) {
            serverPlayer.displayClientMessage(Component.translatable(
                    "wudao.message.xuanming_token.boss_nearby"), false);
            return InteractionResultHolder.fail(stack);
        }

        BossConfig.BossDefinition definition = BossConfig.defaultBoss();
        BossEntity boss = ModEntities.BOSS.get().create(serverLevel);
        if (boss == null) {
            return InteractionResultHolder.fail(stack);
        }
        Vec3 look = player.getLookAngle();
        boss.moveTo(player.getX() + look.x * 3.0D, player.getY(),
                player.getZ() + look.z * 3.0D, player.getYRot(), 0.0F);
        boss.setBossId(definition.id());
        boss.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(boss.blockPosition()),
                MobSpawnType.EVENT, null);
        serverLevel.addFreshEntity(boss);
        BossStory.playIntro(serverPlayer, definition);
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.5F, 0.55F);
        if (!serverPlayer.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }

    private static boolean hasAltar(ServerLevel level, BlockPos origin) {
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-6, -3, -6),
                origin.offset(6, 3, 6))) {
            if (level.getBlockState(pos).is(Blocks.LODESTONE)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("wudao.token.xuanming.desc")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("wudao.token.xuanming.story")
                .withStyle(ChatFormatting.DARK_AQUA));
    }
}
