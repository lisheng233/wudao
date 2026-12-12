package com.lisheng.wudao.item;

import com.lisheng.wudao.gongfa.GongfaBonuses;
import com.lisheng.wudao.gongfa.GongfaCatalog;
import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaProficiency;
import com.lisheng.wudao.gongfa.GongfaProficiencyConfig;
import com.lisheng.wudao.gongfa.GongfaService;
import com.lisheng.wudao.init.ModComponents;
import com.lisheng.wudao.martial.MartialData;
import com.lisheng.wudao.martial.MartialSkillService;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

public class GongfaManualItem extends Item {
    public GongfaManualItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation id = stack.get(ModComponents.GONGFA_ID.get());
        if (id == null) {
            return super.getName(stack);
        }
        GongfaDefinition definition = GongfaCatalog.get(id);
        return definition != null
                ? Component.translatable(definition.nameKey())
                : Component.translatable("gongfa." + id.getNamespace() + "." + id.getPath());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }

        ResourceLocation id = stack.get(ModComponents.GONGFA_ID.get());
        if (id == null) {
            serverPlayer.displayClientMessage(Component.translatable("wudao.manual.missing"), false);
            return InteractionResultHolder.fail(stack);
        }

        GongfaService.ManualUseResult result = GongfaService.useManual(serverPlayer, id);
        if (result != GongfaService.ManualUseResult.NONE && !serverPlayer.isCreative()) {
            stack.shrink(1);
        }
        return result != GongfaService.ManualUseResult.NONE
                ? InteractionResultHolder.success(stack)
                : InteractionResultHolder.fail(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        ResourceLocation id = stack.get(ModComponents.GONGFA_ID.get());
        if (id == null) {
            tooltip.add(Component.translatable("wudao.manual.missing").withStyle(ChatFormatting.RED));
            return;
        }

        GongfaDefinition definition = GongfaCatalog.get(id);
        if (definition == null) {
            tooltip.add(Component.translatable("wudao.manual.unknown", id.toString())
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.add(Component.translatable("wudao.manual.type_grade",
                        definition.type().displayName(), definition.grade().displayName())
                .withStyle(ChatFormatting.GRAY));
        if (!definition.school().isBlank()) {
            tooltip.add(Component.translatable("wudao.manual.school",
                            Component.translatable("wudao.school." + definition.school()))
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
        tooltip.add(Component.translatable("wudao.manual.requirements",
                        RealmTable.identity(definition.requirements().realm()).displayName(),
                        WudaoNumbers.format(definition.requirements().comprehension()))
                .withStyle(ChatFormatting.GRAY));
        if (definition.prerequisite() != null) {
            tooltip.add(Component.translatable("wudao.manual.prerequisite",
                            GongfaCatalog.displayName(definition.prerequisite()))
                    .withStyle(ChatFormatting.GRAY));
        }

        MartialData martial = definition.martial();
        if (martial != null) {
            tooltip.add(Component.translatable("wudao.manual.martial",
                            martial.weapon().displayName(), martial.effect().displayName())
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("wudao.manual.martial_stats",
                            WudaoNumbers.format(martial.power()),
                            WudaoNumbers.format(martial.qiCost()),
                            WudaoNumbers.format(martial.cooldown() / 20.0D),
                            WudaoNumbers.format(martial.range()))
                    .withStyle(ChatFormatting.GRAY));
            if (MartialSkillService.isMelee(martial)) {
                tooltip.add(Component.translatable("wudao.manual.martial_range_hint")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            tooltip.add(Component.translatable("wudao.manual.martial_tuning",
                            WudaoNumbers.format(martial.knockback()),
                            WudaoNumbers.format(martial.proficiencyPower() * 100.0D),
                            WudaoNumbers.format(martial.hitExp()),
                            WudaoNumbers.format(martial.missExp()))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.translatable("wudao.manual.bonus_header",
                            GongfaProficiency.RUDIMENTARY.displayName())
                    .withStyle(ChatFormatting.GOLD));
            for (Map.Entry<String, Double> bonus : definition.bonusFor(0).entrySet()) {
                Holder<Attribute> attribute = GongfaBonuses.attribute(bonus.getKey());
                if (attribute == null) {
                    continue;
                }
                tooltip.add(Component.literal("  ")
                        .append(Component.translatable(attribute.value().getDescriptionId()))
                        .append(Component.literal(" +" + WudaoNumbers.format(bonus.getValue())))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        tooltip.add(Component.translatable("wudao.manual.use").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("wudao.manual.study",
                        WudaoNumbers.format(GongfaProficiencyConfig.manualStudyExp(definition.grade())))
                .withStyle(ChatFormatting.DARK_AQUA));
    }
}
