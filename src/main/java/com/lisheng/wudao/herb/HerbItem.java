package com.lisheng.wudao.herb;

import com.lisheng.wudao.init.ModBlocks;
import com.lisheng.wudao.init.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class HerbItem extends Item {
    private final HerbSpecies species;

    public HerbItem(HerbSpecies species, Properties properties) {
        super(properties);
        this.species = species;
    }

    public HerbSpecies getSpecies() {
        return species;
    }

    public int getYears(ItemStack stack) {
        return stack.getOrDefault(ModComponents.HERB_YEARS.get(), species.baseYears());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos().above();
        int years = getYears(context.getItemInHand());
        int age = plantedAge(years);
        int plantedYears = species.yearsForAge(age);
        BlockState state = ModBlocks.WILD_HERBS.get(species).get().state(age);
        if (!level.isEmptyBlock(pos) || !state.canSurvive(level, pos)) {
            return InteractionResult.PASS;
        }
        var player = context.getPlayer();
        if (player != null && years != plantedYears && !player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable(
                        "wudao.herb.plant.confirm", plantedYears), true);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state, 3);
            if (player == null || !player.isCreative()) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private int plantedAge(int years) {
        for (int age = 4; age > 0; age--) {
            if (species.yearsForAge(age) <= years) {
                return age;
            }
        }
        return 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        int years = getYears(stack);
        HerbGrade grade = HerbGrade.fromYears(years);
        tooltip.add(Component.translatable("wudao.herb.years", years).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("wudao.herb.grade", grade.displayName())
                .withStyle(grade.formatting()));
        tooltip.add(Component.translatable("wudao.herb.grade.rule").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("wudao.herb.plant").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("wudao.herb.plant.years").withStyle(ChatFormatting.DARK_GRAY));
    }
}