package com.lisheng.wudao.medicine;

import com.lisheng.wudao.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DanFangItem extends Item {
    private final PillType pillType;

    public DanFangItem(PillType pillType, Properties properties) {
        super(properties);
        this.pillType = pillType;
    }

    public PillType getPillType() {
        return pillType;
    }

    public Component pillName() {
        return Component.translatable("item.wudao." + pillType.id());
    }

    public @Nullable MedicineRecipe recipe() {
        return MedicineRecipeTable.forOutput(ModItems.PILLS.get(pillType).get());
    }

    private @Nullable MedicineRecipe clientRecipe() {
        return MedicineRecipeClient.forOutput(ModItems.PILLS.get(pillType).get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            showRequirements(player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && !context.getLevel().isClientSide) {
            showRequirements(player);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    private void showRequirements(Player player) {
        MedicineRecipe recipe = recipe();
        if (recipe == null) {
            player.displayClientMessage(Component.translatable("wudao.danfang.missing")
                    .withStyle(ChatFormatting.RED), false);
            return;
        }
        player.displayClientMessage(Component.translatable("wudao.danfang.title", pillName())
                .withStyle(ChatFormatting.GOLD), false);
        player.displayClientMessage(Component.translatable("wudao.danfang.requirements")
                .withStyle(ChatFormatting.DARK_AQUA), false);
        for (MedicineRecipe.Ingredient ingredient : recipe.ingredients()) {
            player.displayClientMessage(Component.translatable("wudao.danfang.ingredient",
                    Component.translatable(ingredient.herb().nameKey()), ingredient.minYears())
                    .withStyle(ChatFormatting.GRAY), false);
        }
        player.displayClientMessage(Component.translatable("wudao.danfang.time", recipe.time() / 20)
                .withStyle(ChatFormatting.GRAY), false);
        player.displayClientMessage(Component.translatable("wudao.danfang.failure",
                Math.round(recipe.failureChance() * 100.0F)).withStyle(ChatFormatting.DARK_GRAY), false);
        player.displayClientMessage(Component.translatable("wudao.danfang.hint")
                .withStyle(ChatFormatting.DARK_GRAY), false);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("wudao.danfang.output", pillName())
                .withStyle(ChatFormatting.GOLD));
        MedicineRecipe recipe = clientRecipe();
        if (recipe == null) {
            recipe = recipe();
        }
        if (recipe == null) {
            tooltip.add(Component.translatable("wudao.danfang.missing").withStyle(ChatFormatting.RED));
            return;
        }
        tooltip.add(Component.translatable("wudao.danfang.requirements").withStyle(ChatFormatting.DARK_AQUA));
        for (MedicineRecipe.Ingredient ingredient : recipe.ingredients()) {
            tooltip.add(Component.translatable("wudao.danfang.ingredient",
                    Component.translatable(ingredient.herb().nameKey()), ingredient.minYears())
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("wudao.danfang.time", recipe.time() / 20)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("wudao.danfang.failure",
                Math.round(recipe.failureChance() * 100.0F)).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("wudao.danfang.hint").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("wudao.danfang.click").withStyle(ChatFormatting.AQUA));
    }
}