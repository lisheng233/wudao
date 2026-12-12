package com.lisheng.wudao.command;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.combat.PlayerBlockService;
import com.lisheng.wudao.config.WudaoConfigFiles;
import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaProgress;
import com.lisheng.wudao.gongfa.GongfaProficiency;
import com.lisheng.wudao.gongfa.GongfaProficiencyConfig;
import com.lisheng.wudao.gongfa.GongfaSchoolConfig;
import com.lisheng.wudao.gongfa.GongfaService;
import com.lisheng.wudao.gongfa.GongfaTable;
import com.lisheng.wudao.item.ManualStacks;
import com.lisheng.wudao.init.ModEntities;
import com.lisheng.wudao.jinqi.JinQiAbilityService;
import com.lisheng.wudao.jinqi.JinQiAbilityTable;
import com.lisheng.wudao.martial.MartialSkillService;
import com.lisheng.wudao.medicine.MedicineRecipeTable;
import com.lisheng.wudao.npc.AbstractMartialArtistEntity;
import com.lisheng.wudao.npc.BossConfig;
import com.lisheng.wudao.npc.BossEntity;
import com.lisheng.wudao.npc.NpcType;
import com.lisheng.wudao.network.GongfaCatalogPayload;
import com.lisheng.wudao.network.OpenGuidePayload;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.player.WudaoPlayerService;
import com.lisheng.wudao.realm.RealmAttributeTable;
import com.lisheng.wudao.realm.RealmDefinition;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.util.WudaoNumbers;
import com.lisheng.wudao.weapon.ArmorTable;
import com.lisheng.wudao.weapon.WeaponTable;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class WudaoCommand {
    private static final List<String> LOOT_TABLE_IDS = List.of(
            "wudao:chests/bandit_camp",
            "wudao:chests/gongfa",
            "wudao:chests/shanzhai_large",
            "wudao:chests/shanzhai_small",
            "wudao:chests/upgrade_templates",
            "wudao:chests/wuguan_large",
            "wudao:chests/wuguan_small",
            "wudao:chests/xuanming_shrine",
            "wudao:chests/xuanming_shrine_cache",
            "wudao:blocks/cold_iron_ore",
            "wudao:blocks/meteor_iron_ore",
            "wudao:blocks/xuan_iron_ore",
            "wudao:blocks/xuanming_coffin");

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        var root = Commands.literal("wudao");

        var realm = Commands.literal("realm");
        realm.then(Commands.literal("get")
                .executes(ctx -> getRealm(ctx))
                .then(Commands.argument("target", EntityArgument.player())
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> getRealm(ctx))));
        realm.then(Commands.literal("set")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("stage", IntegerArgumentType.integer(0, RealmTable.MAX_STAGE))
                        .executes(ctx -> setRealm(ctx))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> setRealm(ctx)))));
        root.then(realm);

        var neili = Commands.literal("neili");
        neili.then(Commands.literal("get")
                .executes(ctx -> getNeili(ctx))
                .then(Commands.argument("target", EntityArgument.player())
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> getNeili(ctx))));
        neili.then(Commands.literal("set")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D))
                        .executes(ctx -> setNeili(ctx))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> setNeili(ctx)))));
        neili.then(Commands.literal("fill")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> fillNeili(ctx))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> fillNeili(ctx))));
        root.then(neili);

        var cultivation = Commands.literal("cultivation");
        cultivation.then(Commands.literal("get")
                .executes(ctx -> getCultivation(ctx))
                .then(Commands.argument("target", EntityArgument.player())
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> getCultivation(ctx))));
        cultivation.then(Commands.literal("add")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", DoubleArgumentType.doubleArg())
                        .executes(ctx -> addCultivation(ctx))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> addCultivation(ctx)))));
        cultivation.then(Commands.literal("set")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D))
                        .executes(ctx -> setCultivation(ctx))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> setCultivation(ctx)))));
        root.then(cultivation);

        var gongfa = Commands.literal("gongfa");
        gongfa.then(Commands.literal("list")
                .executes(WudaoCommand::listGongfa)
                .then(Commands.argument("target", EntityArgument.player())
                        .requires(source -> source.hasPermission(2))
                        .executes(WudaoCommand::listGongfa)));
        gongfa.then(Commands.literal("learn")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("id", ResourceLocationArgument.id())
                        .executes(WudaoCommand::learnGongfa)
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(WudaoCommand::learnGongfa))));
        gongfa.then(Commands.literal("forget")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("id", ResourceLocationArgument.id())
                        .executes(WudaoCommand::forgetGongfa)
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(WudaoCommand::forgetGongfa))));
        gongfa.then(Commands.literal("equip")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("id", ResourceLocationArgument.id())
                        .executes(WudaoCommand::equipGongfa)
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(WudaoCommand::equipGongfa))));
        gongfa.then(Commands.literal("exp")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("id", ResourceLocationArgument.id())
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0D))
                                .executes(WudaoCommand::addGongfaExp)
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(WudaoCommand::addGongfaExp)))));
        gongfa.then(Commands.literal("manual")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("id", ResourceLocationArgument.id())
                        .executes(ctx -> giveManual(ctx, 1))
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 64))
                                .executes(ctx -> giveManual(ctx, IntegerArgumentType.getInteger(ctx, "count"))))));
        root.then(gongfa);

        root.then(Commands.literal("meditate").executes(ctx -> {
            WudaoPlayerService.toggleMeditation(ctx.getSource().getPlayerOrException());
            return 1;
        }));

        root.then(Commands.literal("martial")
                .then(Commands.literal("cast").executes(ctx -> {
                    boolean cast = MartialSkillService.cast(ctx.getSource().getPlayerOrException());
                    return cast ? 1 : 0;
                })));

        var npc = Commands.literal("npc");
        npc.then(Commands.literal("spawn")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("type", StringArgumentType.word())
                        .executes(ctx -> spawnNpc(ctx, -1))
                        .then(Commands.argument("realm", IntegerArgumentType.integer(0, RealmTable.MAX_STAGE))
                                .executes(ctx -> spawnNpc(ctx,
                                        IntegerArgumentType.getInteger(ctx, "realm"))))));
        root.then(npc);

        var boss = Commands.literal("boss");
        boss.then(Commands.literal("spawn")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> spawnBoss(ctx, BossConfig.defaultBoss().id()))
                .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> spawnBoss(ctx,
                                StringArgumentType.getString(ctx, "id")))));
        root.then(boss);

        root.then(Commands.literal("breakthrough").executes(ctx -> {
            WudaoPlayerService.breakthrough(ctx.getSource().getPlayerOrException());
            return 1;
        }));

        root.then(Commands.literal("info").executes(ctx -> info(ctx.getSource().getPlayerOrException(), ctx)));

        var jinqi = Commands.literal("jinqi")
                .requires(source -> source.hasPermission(2));
        jinqi.then(Commands.literal("shield")
                .executes(ctx -> toggleJinQi(ctx, true))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> toggleJinQi(ctx, true))));
        jinqi.then(Commands.literal("infusion")
                .executes(ctx -> toggleJinQi(ctx, false))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> toggleJinQi(ctx, false))));
        root.then(jinqi);

        root.then(Commands.literal("guide")
                .executes(ctx -> openGuide(ctx, 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1, 11))
                        .executes(ctx -> openGuide(ctx, IntegerArgumentType.getInteger(ctx, "page")))));

        root.then(Commands.literal("reset")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> reset(ctx))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> reset(ctx))));

        root.then(Commands.literal("validate")
                .requires(source -> source.hasPermission(2))
                .executes(WudaoCommand::validate));

        root.then(Commands.literal("reload")
                .requires(source -> source.hasPermission(2))
                .executes(WudaoCommand::reloadConfig));

        root.then(Commands.literal("config")
                .then(Commands.literal("reload")
                        .requires(source -> source.hasPermission(2))
                        .executes(WudaoCommand::reloadConfig)));

        dispatcher.register(root);
    }

    private static ServerPlayer target(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        try {
            return EntityArgument.getPlayer(ctx, "target");
        } catch (IllegalArgumentException ignored) {
            return ctx.getSource().getPlayerOrException();
        }
    }

    private static int openGuide(CommandContext<CommandSourceStack> ctx, int page) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        PacketDistributor.sendToPlayer(player, new OpenGuidePayload(Math.max(0, page - 1)));
        return 1;
    }

    private static int getRealm(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        PlayerWudaoData data = WudaoPlayerService.data(target);
        RealmDefinition definition = RealmTable.get(data.getRealmStage());
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.realm.get",
                definition.identity().displayName(), data.getRealmStage()), false);
        return 1;
    }

    private static int setRealm(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        int stage = IntegerArgumentType.getInteger(ctx, "stage");
        WudaoPlayerService.setRealm(target, stage);
        RealmDefinition definition = RealmTable.get(stage);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.realm.set",
                target.getDisplayName(), definition.identity().displayName()), true);
        return 1;
    }

    private static int getNeili(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        PlayerWudaoData data = WudaoPlayerService.data(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.neili.get",
                WudaoNumbers.format(data.getNeili()), WudaoNumbers.format(WudaoPlayerService.neiliMax(target))), false);
        return 1;
    }

    private static int setNeili(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        double amount = DoubleArgumentType.getDouble(ctx, "amount");
        WudaoPlayerService.setNeili(target, amount);
        PlayerWudaoData data = WudaoPlayerService.data(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.neili.set",
                WudaoNumbers.format(data.getNeili()), WudaoNumbers.format(WudaoPlayerService.neiliMax(target))), true);
        return 1;
    }

    private static int fillNeili(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        WudaoPlayerService.fillNeili(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.neili.fill",
                WudaoNumbers.format(WudaoPlayerService.neiliMax(target))), true);
        return 1;
    }

    private static int getCultivation(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        PlayerWudaoData data = WudaoPlayerService.data(target);
        RealmDefinition definition = RealmTable.get(data.getRealmStage());
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.cultivation.get",
                WudaoNumbers.format(data.getCultivation()),
                WudaoNumbers.format(definition.breakthroughCultivation())), false);
        return 1;
    }

    private static int addCultivation(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        double amount = DoubleArgumentType.getDouble(ctx, "amount");
        WudaoPlayerService.addCultivation(target, amount);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.cultivation.add",
                WudaoNumbers.format(amount)), true);
        return 1;
    }

    private static int setCultivation(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        double amount = DoubleArgumentType.getDouble(ctx, "amount");
        WudaoPlayerService.setCultivation(target, amount);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.cultivation.set",
                WudaoNumbers.format(WudaoPlayerService.data(target).getCultivation())), true);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        WudaoPlayerService.reset(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.reset",
                target.getDisplayName()), true);
        return 1;
    }

    private static int toggleJinQi(CommandContext<CommandSourceStack> ctx, boolean shield)
            throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        if (shield) {
            JinQiAbilityService.toggleShield(target);
        } else {
            JinQiAbilityService.toggleInfusion(target);
        }
        return 1;
    }

    private static int info(ServerPlayer player, CommandContext<CommandSourceStack> ctx) {
        PlayerWudaoData data = WudaoPlayerService.data(player);
        RealmDefinition definition = RealmTable.get(data.getRealmStage());
        CommandSourceStack source = ctx.getSource();

        source.sendSuccess(() -> Component.translatable("wudao.command.info.realm",
                definition.identity().displayName()), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.cultivation",
                WudaoNumbers.format(data.getCultivation()),
                WudaoNumbers.format(definition.breakthroughCultivation())), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.neili",
                WudaoNumbers.format(data.getNeili()),
                WudaoNumbers.format(WudaoPlayerService.neiliMax(player))), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.meditation",
                Component.translatable(data.isMeditating()
                        ? "wudao.command.info.yes" : "wudao.command.info.no")), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.cooldown",
                (int) Math.ceil(data.getBreakthroughCooldown() / 20.0D)), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.meditation_cooldown",
                (int) Math.ceil(data.getMeditationCooldown() / 20.0D)), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.blocking",
                Component.translatable(PlayerBlockService.isBlocking(player)
                        ? "wudao.command.info.yes" : "wudao.command.info.no")), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.bath_cooldown",
                (int) Math.ceil(data.getBathCooldown() / 20.0D)), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.breakthrough_bonus",
                Math.round(data.getBreakthroughBonus() * 100.0D) + "%"), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.learned",
                data.getLearned().size(),
                GongfaProficiencyConfig.learningLimit(WudaoAttributes.getComprehension(player))), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.jinqi_shield",
                Component.translatable(data.isJinQiShieldActive()
                        ? "wudao.command.info.yes" : "wudao.command.info.no")), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.jinqi_infusion",
                Component.translatable(data.isJinQiInfusionActive()
                        ? "wudao.command.info.yes" : "wudao.command.info.no")), false);
        source.sendSuccess(() -> Component.translatable("wudao.command.info.flight",
                Component.translatable(JinQiAbilityService.isFlightUnlocked(player)
                        ? "wudao.command.info.yes" : "wudao.command.info.no")), false);
        return 1;
    }

    private static int listGongfa(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        PlayerWudaoData data = WudaoPlayerService.data(target);
        if (data.getLearned().isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.gongfa.empty"), false);
            return 1;
        }

        List<Map.Entry<ResourceLocation, GongfaProgress>> entries =
                new ArrayList<>(data.getLearned().entrySet());
        entries.sort(Comparator
                .comparingInt((Map.Entry<ResourceLocation, GongfaProgress> entry) -> {
                    GongfaDefinition definition = GongfaTable.get(entry.getKey());
                    return definition == null ? 99 : definition.type().ordinal();
                })
                .thenComparing(entry -> entry.getKey().toString()));

        for (Map.Entry<ResourceLocation, GongfaProgress> entry : entries) {
            ResourceLocation id = entry.getKey();
            GongfaProgress progress = entry.getValue();
            GongfaDefinition definition = GongfaTable.get(id);
            boolean equipped = id.equals(data.getEquippedInternalId())
                    || id.equals(data.getEquippedExternalId());

            MutableComponent line = Component.empty();
            if (definition == null) {
                line.append(Component.literal(id.toString()).withStyle(ChatFormatting.GRAY));
                line.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
                line.append(Component.translatable("wudao.screen.character.no_definition")
                        .withStyle(ChatFormatting.DARK_GRAY));
            } else {
                line.append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY));
                line.append(definition.type().displayName());
                line.append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));
                line.append(Component.translatable(definition.nameKey())
                        .withStyle(definition.grade().formatting()));
                line.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
                line.append(definition.grade().displayName());
                line.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
                line.append(GongfaProficiency.byIndex(progress.proficiency()).displayName());
                line.append(Component.literal(" ("
                                + WudaoNumbers.format(progress.exp()) + "/"
                                + WudaoNumbers.format(definition.threshold(progress.proficiency() + 1))
                                + ")")
                        .withStyle(ChatFormatting.GRAY));
            }
            if (equipped) {
                line.append(Component.literal(" "));
                line.append(Component.translatable("wudao.command.gongfa.equipped")
                        .withStyle(ChatFormatting.GREEN));
            }
            ctx.getSource().sendSuccess(() -> line, false);
        }
        return 1;
    }

    private static int learnGongfa(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "id");
        boolean learned = GongfaService.learn(target, id);
        if (learned) {
            ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.gongfa.learned",
                    id.toString(), target.getDisplayName()), true);
            return 1;
        }
        ctx.getSource().sendFailure(Component.translatable("wudao.command.gongfa.learn_failed",
                id.toString()));
        return 0;
    }

    private static int forgetGongfa(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "id");
        boolean forgotten = GongfaService.forget(target, id);
        if (forgotten) {
            ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.gongfa.forgotten",
                    target.getDisplayName(), id.toString()), true);
            return 1;
        }
        return 0;
    }

    private static int equipGongfa(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "id");
        boolean changed = GongfaService.toggleEquip(target, id);
        if (changed) {
            ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.gongfa.equip_toggled",
                    target.getDisplayName(), id.toString()), true);
            return 1;
        }
        return 0;
    }

    private static int addGongfaExp(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = target(ctx);
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "id");
        double amount = DoubleArgumentType.getDouble(ctx, "amount");
        int levels = GongfaService.addExp(target, id, amount);
        if (levels < 0) {
            ctx.getSource().sendFailure(Component.translatable("wudao.command.gongfa.exp_failed",
                    id.toString()));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.gongfa.exp",
                WudaoNumbers.format(amount), levels), true);
        return 1;
    }

    private static int giveManual(CommandContext<CommandSourceStack> ctx, int count) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "id");
        GongfaDefinition definition = GongfaTable.get(id);
        if (definition == null) {
            ctx.getSource().sendFailure(Component.translatable("wudao.message.gongfa.unknown",
                    id.toString()));
            return 0;
        }
        ItemStack stack = ManualStacks.create(definition, count);
        player.getInventory().placeItemBackInInventory(stack);
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.gongfa.manual",
                Component.translatable(definition.nameKey()), count), true);
        return 1;
    }

    private static int spawnNpc(CommandContext<CommandSourceStack> ctx, int realm) throws CommandSyntaxException {
    ServerPlayer player = ctx.getSource().getPlayerOrException();
    String typeId = StringArgumentType.getString(ctx, "type");
    NpcType npcType = NpcType.byId(typeId);
    if (npcType == null) {
        ctx.getSource().sendFailure(Component.translatable("wudao.command.npc.invalid", typeId));
        return 0;
    }
    if (!(player.level() instanceof ServerLevel level)) {
        return 0;
    }

    EntityType<? extends AbstractMartialArtistEntity> entityType = switch (npcType) {
        case WANDERER -> ModEntities.WANDERER.get();
        case TRAINER -> ModEntities.TRAINER.get();
        case BANDIT -> ModEntities.BANDIT.get();
        case BOSS -> ModEntities.BOSS.get();
    };
    AbstractMartialArtistEntity npc = entityType.create(level);
    if (npc == null) {
        return 0;
    }

    npc.moveTo(player.getX() + 2.0D, player.getY(), player.getZ() + 2.0D, player.getYRot(), 0.0F);
    npc.finalizeSpawn(level, level.getCurrentDifficultyAt(npc.blockPosition()), MobSpawnType.COMMAND, null);
    int stage = realm >= 0 ? realm : RealmTable.clamp(WudaoPlayerService.data(player).getRealmStage()
            + player.getRandom().nextInt(5) - 2);
    npc.setRealm(stage);
    level.addFreshEntity(npc);

    ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.npc.spawned",
            npcType.displayName(), stage), true);
    return 1;
}

private static int spawnBoss(CommandContext<CommandSourceStack> ctx, String id)
        throws CommandSyntaxException {
    BossConfig.BossDefinition definition = BossConfig.get(id);
    if (definition == null) {
        ctx.getSource().sendFailure(Component.translatable("wudao.command.boss.invalid", id));
        return 0;
    }
    ServerPlayer player = ctx.getSource().getPlayerOrException();
    if (!(player.level() instanceof ServerLevel level)) {
        return 0;
    }
    BossEntity boss = ModEntities.BOSS.get().create(level);
    if (boss == null) {
        return 0;
    }
    boss.moveTo(player.getX() + 3.0D, player.getY(), player.getZ() + 3.0D,
            player.getYRot(), 0.0F);
    boss.setBossId(definition.id());
    boss.finalizeSpawn(level, level.getCurrentDifficultyAt(boss.blockPosition()),
            MobSpawnType.COMMAND, null);
    level.addFreshEntity(boss);
    ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.boss.spawned",
            Component.translatable(definition.nameKey()), definition.realmStage()), true);
    return 1;
}

private static int reloadConfig(CommandContext<CommandSourceStack> ctx) {
        List<String> issues = new ArrayList<>();
        issues.addAll(WudaoConfigFiles.reloadRealmAttributes());
        issues.addAll(WudaoConfigFiles.reloadGongfaProficiency());
        issues.addAll(WudaoConfigFiles.reloadTrainerConfig());
        issues.addAll(WudaoConfigFiles.reloadSchoolConfig());
        issues.addAll(WudaoConfigFiles.reloadBossConfig());
        issues.addAll(GongfaTable.reloadConfig());
        JinQiAbilityTable.invalidate();

        int players = 0;
        GongfaCatalogPayload catalog = new GongfaCatalogPayload(GongfaTable.all());
        for (ServerPlayer player : ctx.getSource().getServer().getPlayerList().getPlayers()) {
            WudaoPlayerService.reapplyRealmAttributes(player);
            GongfaService.reapplyModifiers(player);
            PacketDistributor.sendToPlayer(player, catalog);
            players++;
        }
        int count = players;

        if (!issues.isEmpty()) {
            ctx.getSource().sendFailure(Component.translatable("wudao.command.reload.fail"));
            for (String issue : issues) {
                ctx.getSource().sendFailure(Component.literal(issue));
            }
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.reload.ok", count), true);
        return 1;
    }

    private static int validate(CommandContext<CommandSourceStack> ctx) {
        List<String> issues = new ArrayList<>(RealmTable.validate());
        issues.addAll(RealmAttributeTable.validate());
        issues.addAll(JinQiAbilityTable.validate());
        issues.addAll(GongfaTable.validate());
        issues.addAll(GongfaSchoolConfig.issues());
        for (GongfaDefinition definition : GongfaTable.all()) {
            if (!definition.school().isBlank() && !GongfaSchoolConfig.contains(definition.school())) {
                issues.add("功法 " + definition.id() + " 使用了未知流派：" + definition.school());
            }
            if (!definition.school().isBlank() && !GongfaSchoolConfig.isValidId(definition.school())) {
                issues.add("功法 " + definition.id() + " 使用了非法流派 ID：" + definition.school());
            }
        }
        issues.addAll(com.lisheng.wudao.npc.TrainerConfig.issues());
        issues.addAll(BossConfig.issues());
        issues.addAll(MedicineRecipeTable.validate());
        issues.addAll(WeaponTable.validate());
        issues.addAll(ArmorTable.validate());
        issues.addAll(WudaoConfigFiles.legacyConfigIssues());
        validateLootTables(ctx, issues);
        for (BossConfig.BossDefinition definition : BossConfig.all()) {
            for (BossConfig.BossSkill skill : definition.skills()) {
                GongfaDefinition gongfa = GongfaTable.get(skill.id());
                if (gongfa == null || gongfa.martial() == null) {
                    issues.add("Boss " + definition.id() + " 引用了无效武技：" + skill.id());
                }
            }
            for (ResourceLocation id : definition.lootGongfa()) {
                if (!GongfaTable.contains(id)) {
                    issues.add("Boss " + definition.id() + " 引用了无效掉落功法：" + id);
                }
            }
        }
        if (issues.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.translatable("wudao.command.validate.ok",
                    RealmTable.STAGE_COUNT, GongfaTable.size()), true);
            return 1;
        }
        ctx.getSource().sendFailure(Component.translatable("wudao.command.validate.fail", issues.size()));
        for (String issue : issues) {
            ctx.getSource().sendFailure(Component.literal(issue));
        }
        return 0;
    }

    private static void validateLootTables(CommandContext<CommandSourceStack> ctx, List<String> issues) {
        var registry = ctx.getSource().getServer().reloadableRegistries().get()
                .registryOrThrow(Registries.LOOT_TABLE);
        for (String id : LOOT_TABLE_IDS) {
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location == null || !registry.containsKey(location)) {
                issues.add("战利品表不存在：" + id);
            }
        }
    }

    private WudaoCommand() {
    }
}
