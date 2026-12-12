package com.lisheng.wudao.client;

import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.gongfa.BreakthroughChance;
import com.lisheng.wudao.gongfa.GongfaBonuses;
import com.lisheng.wudao.gongfa.GongfaCatalog;
import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.gongfa.GongfaProgress;
import com.lisheng.wudao.gongfa.GongfaProficiency;
import com.lisheng.wudao.gongfa.GongfaProficiencyConfig;
import com.lisheng.wudao.gongfa.GongfaType;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.martial.MartialData;
import com.lisheng.wudao.martial.MartialSkillService;
import com.lisheng.wudao.network.BreakthroughPayload;
import com.lisheng.wudao.network.GongfaEquipPayload;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.realm.RealmAttributeTable;
import com.lisheng.wudao.realm.RealmDefinition;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class WudaoCharacterScreen extends Screen {
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 220;
    private static final int LEFT_WIDTH = 176;
    private static final int RIGHT_X = 188;
    private static final int ROW_HEIGHT = 34;
    private static final int LIST_TOP = 52;
    private static final ResourceLocation PANEL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("wudao", "textures/gui/character_panel.png");

    private static final int INK = 0xFF33261A;
    private static final int INK_SOFT = 0xFF6B5840;
    private static final int SEAL = 0xFF8E2E24;
    private static final int GOLD = 0xFF8B5A1E;
    private static final int LABEL = 0xFF6B5840;
    private static final int VALUE = 0xFF33261A;
    private static final int GREEN = 0xFF3F6B4A;
    private static final int BLUE = 0xFF2F5D73;

    private int scrollOffset;
    private List<LearnedEntry> cachedEntries;
    private int cachedEntryHash;
    private int cachedEntryTick = Integer.MIN_VALUE;

    public WudaoCharacterScreen() {
        super(Component.translatable("wudao.screen.character.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        graphics.fill(0, 0, width, height, 0xA0000000);
        int panelW = Math.min(PANEL_WIDTH, width - 10);
        int panelH = Math.min(PANEL_HEIGHT, height - 10);
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;

        graphics.blit(PANEL_TEXTURE, px, py, 0, 0.0F, 0.0F,
                panelW, panelH, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.drawCenteredString(font, title, px + panelW / 2, py + 9, INK);

        int separatorX = px + LEFT_WIDTH;
        graphics.fill(separatorX, py + 38, separatorX + 1, py + panelH - 28, 0x556B5840);
        graphics.fill(separatorX + 1, py + 38, separatorX + 2, py + panelH - 28, 0x338B5A1E);

        PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
        renderAttributes(graphics, player, data, px + 12, py + 38);
        renderBreakthroughButton(graphics, player, data, px + 12, py + panelH - 38, LEFT_WIDTH - 24);
        renderGongfaList(graphics, data, px, py, panelW, panelH, mouseX, mouseY);

        graphics.drawCenteredString(font, Component.translatable("wudao.screen.character.hint"),
                px + panelW / 2, py + panelH - 14, INK_SOFT);
    }

    private void renderAttributes(GuiGraphics graphics, Player player, PlayerWudaoData data, int x, int y) {
        RealmDefinition realm = RealmTable.get(data.getRealmStage());
        graphics.drawString(font, Component.translatable("wudao.screen.character.realm",
                realm.identity().displayName()), x, y, darken(realm.identity().tier().color()), false);
        y += 12;
        graphics.drawString(font, Component.translatable("wudao.screen.character.cultivation",
                WudaoNumbers.format(data.getCultivation()),
                WudaoNumbers.format(data.getCultivationRequired())), x, y, GOLD, false);
        y += 12;
        graphics.drawString(font, Component.translatable("wudao.screen.character.neili",
                WudaoNumbers.format(data.getNeili()),
                WudaoNumbers.format(WudaoAttributes.getNeiliMax(player))), x, y, BLUE, false);

        y += 16;
        graphics.drawString(font, Component.translatable("wudao.screen.character.attributes"), x, y, GOLD, false);
        y += 12;

        drawAttribute(graphics, x, y, "wudao.screen.attribute.neili_max",
                WudaoAttributes.getNeiliMax(player), BLUE);
        y += 10;
        drawAttribute(graphics, x, y, "wudao.screen.attribute.neili_regen",
                WudaoAttributes.getNeiliRegen(player), BLUE);
        y += 10;
        drawAttribute(graphics, x, y, "wudao.screen.attribute.comprehension",
                WudaoAttributes.getComprehension(player), VALUE);
        y += 10;
        drawAttribute(graphics, x, y, "wudao.screen.attribute.training_gain",
                WudaoAttributes.getTrainingGain(player), VALUE);
        y += 10;
        drawAttribute(graphics, x, y, "wudao.screen.attribute.neili_power",
                WudaoAttributes.getNeiliPower(player), BLUE);
        y += 10;
        drawAttribute(graphics, x, y, "wudao.screen.attribute.max_health",
                player.getMaxHealth(), SEAL);
        y += 10;
        drawAttribute(graphics, x, y, "wudao.screen.attribute.armor",
                player.getArmorValue(), INK_SOFT);
        y += 10;
        var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        double attackValue = attack == null ? 0.0D : attack.getValue();
        drawAttribute(graphics, x, y, "wudao.screen.attribute.attack_damage",
                attackValue, GOLD);
        y += 10;
        drawAttribute(graphics, x, y, "wudao.screen.attribute.jump_strength",
                player.getAttributeValue(Attributes.JUMP_STRENGTH), GREEN);
    }

    private void drawAttribute(GuiGraphics graphics, int x, int y, String labelKey, double value, int color) {
        graphics.drawString(font, Component.translatable(labelKey), x, y, LABEL, false);
        graphics.drawString(font, String.format(Locale.ROOT, "%.3f", value), x + 100, y, color, false);
    }

    private static int darken(int color) {
        int r = (int) (((color >> 16) & 0xFF) * 0.55F);
        int g = (int) (((color >> 8) & 0xFF) * 0.55F);
        int b = (int) ((color & 0xFF) * 0.55F);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private void renderBreakthroughButton(GuiGraphics graphics, Player player, PlayerWudaoData data,
                                          int x, int y, int width) {
        RealmDefinition definition = RealmTable.get(data.getRealmStage());
        boolean max = data.getRealmStage() >= RealmTable.MAX_STAGE || !definition.canBreakthrough();
        boolean cooling = data.getBreakthroughCooldown() > 0;
        boolean enoughCultivation = definition.canBreakthrough()
                && data.getCultivation() + 1.0E-6D >= definition.breakthroughCultivation();
        boolean enoughHealth = definition.canBreakthrough()
                && player.getHealth() > player.getMaxHealth()
                * WudaoConfig.BREAKTHROUGH_HEALTH_RATIO.get();
        boolean enoughNeili = definition.canBreakthrough()
                && data.getNeili() + 1.0E-6D >= WudaoAttributes.getNeiliMax(player)
                * WudaoConfig.BREAKTHROUGH_NEILI_RATIO.get();
        boolean ready = !max && !cooling && enoughCultivation && enoughHealth && enoughNeili;

        String label;
        int color;
        if (max) {
            label = Component.translatable("wudao.screen.character.breakthrough.max").getString();
            color = INK_SOFT;
        } else if (cooling) {
            label = Component.translatable("wudao.screen.character.breakthrough.cooldown",
                    (int) Math.ceil(data.getBreakthroughCooldown() / 20.0D)).getString();
            color = SEAL;
        } else if (!enoughCultivation) {
            label = Component.translatable("wudao.screen.character.breakthrough.not_ready").getString();
            color = INK_SOFT;
        } else if (!enoughHealth) {
            label = Component.translatable("wudao.screen.character.breakthrough.no_health").getString();
            color = INK_SOFT;
        } else if (!enoughNeili) {
            label = Component.translatable("wudao.screen.character.breakthrough.no_neili").getString();
            color = INK_SOFT;
        } else {
            GongfaDefinition internal = null;
            GongfaProgress internalProgress = null;
            for (Map.Entry<ResourceLocation, GongfaProgress> entry : data.getLearned().entrySet()) {
                GongfaDefinition candidate = GongfaCatalog.get(entry.getKey());
                if (candidate == null || candidate.type() != GongfaType.INTERNAL) {
                    continue;
                }
                if (internal == null
                        || candidate.grade().ordinal() > internal.grade().ordinal()
                        || (candidate.grade() == internal.grade()
                        && entry.getValue().proficiency() > internalProgress.proficiency())) {
                    internal = candidate;
                    internalProgress = entry.getValue();
                }
            }
            double chance = BreakthroughChance.compute(definition.breakthrough().chance(),
                    WudaoAttributes.getComprehension(player), internal,
                    internalProgress == null ? 0 : internalProgress.proficiency(),
                    data.getBreakthroughBonus()
                            + data.getBreakthroughFailures()
                            * WudaoConfig.BREAKTHROUGH_FAILURE_CHANCE_BONUS.get());
            label = Component.translatable("wudao.screen.character.breakthrough.ready",
                    Math.round(chance * 100.0D)).getString();
            color = GREEN;
        }

        int fill = ready ? 0x333F6B4A : 0x2033261A;
        int border = ready ? GREEN : 0x608B5A1E;
        graphics.fill(x, y, x + width, y + 18, fill);
        graphics.fill(x, y, x + width, y + 1, border);
        graphics.fill(x, y + 17, x + width, y + 18, border);
        graphics.fill(x, y, x + 1, y + 18, border);
        graphics.fill(x + width - 1, y, x + width, y + 18, border);
        graphics.drawCenteredString(font, Component.literal(label), x + width / 2, y + 5, color);
    }

    private void renderGongfaList(GuiGraphics graphics, PlayerWudaoData data, int px, int py,
                                  int panelW, int panelH, int mouseX, int mouseY) {
        int rx = px + RIGHT_X;
        int ry = py + 38;
        graphics.drawString(font, Component.translatable("wudao.screen.character.gongfa"), rx, ry, GOLD, false);
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            String count = Component.translatable("wudao.screen.character.learned_count",
                    data.getLearned().size(), GongfaProficiencyConfig.learningLimit(
                            WudaoAttributes.getComprehension(player))).getString();
            graphics.drawString(font, count, px + panelW - 12 - font.width(count), ry,
                    INK_SOFT, false);
        }

        List<LearnedEntry> entries = entries(data);
        if (entries.isEmpty()) {
            graphics.drawString(font, Component.translatable("wudao.screen.character.empty"),
                    rx, py + LIST_TOP + 8, LABEL, false);
            return;
        }

        int rowStart = py + LIST_TOP;
        int rowWidth = panelW - RIGHT_X - 12;
        int visibleRows = Math.max(1, (panelH - LIST_TOP - 18) / ROW_HEIGHT);
        int maxOffset = Math.max(0, entries.size() - visibleRows);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));

        LearnedEntry hoveredEntry = null;
        for (int row = 0; row < visibleRows; row++) {
            int index = scrollOffset + row;
            if (index >= entries.size()) {
                break;
            }
            int rowY = rowStart + row * ROW_HEIGHT;
            boolean hover = mouseX >= rx - 4 && mouseX <= px + panelW - 8
                    && mouseY >= rowY - 2 && mouseY <= rowY + ROW_HEIGHT - 4;
            if (hover) {
                graphics.fill(rx - 4, rowY - 2, px + panelW - 8, rowY + ROW_HEIGHT - 4, 0x338B5A1E);
                hoveredEntry = entries.get(index);
            }
            renderEntry(graphics, entries.get(index), rx, rowY, rowWidth);
        }

        if (maxOffset > 0) {
            graphics.drawString(font, Component.translatable("wudao.screen.character.scroll").getString(),
                    rx, py + panelH - 26, INK_SOFT, false);
        }
        if (hoveredEntry != null) {
            renderEntryTooltip(graphics, hoveredEntry, mouseX, mouseY);
        }
    }

    private void renderEntryTooltip(GuiGraphics graphics, LearnedEntry entry, int mouseX, int mouseY) {
        GongfaDefinition definition = entry.definition;
        if (definition == null) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        GongfaProficiency proficiency = GongfaProficiency.byIndex(entry.progress.proficiency());
        lines.add(Component.translatable("wudao.tooltip.gongfa.header",
                Component.translatable(definition.nameKey()),
                definition.grade().displayName(), proficiency.displayName()));
        if (!definition.school().isBlank()) {
            lines.add(Component.translatable("wudao.tooltip.gongfa.school",
                    Component.translatable("wudao.school." + definition.school())));
        }
        if (definition.type() != GongfaType.EXTERNAL
                && entry.progress.proficiency() < GongfaProficiency.MAX_INDEX) {
            int next = entry.progress.proficiency() + 1;
            double required = definition.comprehensionForLevel(next);
            double current = WudaoAttributes.getComprehension(Minecraft.getInstance().player);
            boolean enough = current + 1.0E-6D >= required;
            lines.add(Component.translatable(enough
                            ? "wudao.tooltip.gongfa.proficiency_comprehension"
                            : "wudao.tooltip.gongfa.proficiency_comprehension_low",
                    GongfaProficiency.byIndex(next).displayName(),
                    WudaoNumbers.format(required),
                    WudaoNumbers.format(current)));
        }

        MartialData martial = definition.martial();
        if (martial != null) {
            lines.add(Component.translatable("wudao.tooltip.martial.power",
                    WudaoNumbers.format(martial.power())));
            lines.add(Component.translatable("wudao.tooltip.martial.qi_cost",
                    WudaoNumbers.format(martial.qiCost())));
            lines.add(Component.translatable("wudao.tooltip.martial.cooldown",
                    WudaoNumbers.format(martial.cooldown() / 20.0D)));
            Player localPlayer = Minecraft.getInstance().player;
            double reachBonus = localPlayer != null && MartialSkillService.isMelee(martial)
                    ? MartialSkillService.entityReachBonus(localPlayer) : 0.0D;
            if (reachBonus > 1.0E-4D) {
                lines.add(Component.translatable("wudao.tooltip.martial.range_effective",
                        WudaoNumbers.format(martial.range() + reachBonus),
                        WudaoNumbers.format(martial.range()),
                        WudaoNumbers.format(reachBonus)));
            } else {
                lines.add(Component.translatable("wudao.tooltip.martial.range",
                        WudaoNumbers.format(martial.range())));
            }
            lines.add(Component.translatable("wudao.tooltip.martial.knockback",
                    WudaoNumbers.format(martial.knockback())));
            double current = martial.power()
                    * (1.0D + entry.progress.proficiency() * martial.proficiencyPower());
            lines.add(Component.translatable("wudao.tooltip.martial.current_multiplier",
                    WudaoNumbers.format(current * 100.0D)));
        } else {
            lines.add(Component.translatable("wudao.tooltip.gongfa.current_bonus",
                    proficiency.displayName()));
            Map<String, Double> bonuses = definition.bonusFor(entry.progress.proficiency());
            if (bonuses.isEmpty()) {
                lines.add(Component.translatable("wudao.tooltip.gongfa.no_bonus"));
            } else {
                for (Map.Entry<String, Double> bonus : bonuses.entrySet()) {
                    var attribute = GongfaBonuses.attribute(bonus.getKey());
                    if (attribute == null) {
                        continue;
                    }
                    lines.add(Component.literal("  ")
                            .append(Component.translatable(attribute.value().getDescriptionId()))
                            .append(Component.literal(" +" + WudaoNumbers.format(bonus.getValue()))));
                }
            }
        }

        if (entry.equipped) {
            lines.add(Component.translatable("wudao.tooltip.gongfa.equipped"));
        }
        if (entry.selected) {
            lines.add(Component.translatable("wudao.tooltip.gongfa.selected"));
        }

        List<FormattedCharSequence> wrapped = new ArrayList<>();
        for (Component line : lines) {
            wrapped.addAll(font.split(line, 240));
        }
        graphics.renderTooltip(font, wrapped, mouseX, mouseY);
    }

    private void renderEntry(GuiGraphics graphics, LearnedEntry entry, int x, int y, int rowWidth) {
        GongfaDefinition definition = entry.definition;
        String type = definition == null ? "?" : definition.type().displayName().getString();
        int typeColor = definition == null ? LABEL : darken(definition.type().color());
        String name = definition == null
                ? entry.id.toString()
                : Component.translatable(definition.nameKey()).getString();
        int nameColor = definition == null ? LABEL : darken(definition.grade().color());

        String prefix = "[" + type + "] ";
        graphics.drawString(font, prefix, x, y, typeColor, false);
        int nameX = x + font.width(prefix);
        graphics.drawString(font, name, nameX, y, nameColor, false);
        if (definition != null && definition.martial() != null) {
            String weapon = " · " + definition.martial().weapon().displayName().getString();
            graphics.drawString(font, weapon, nameX + font.width(name), y, INK_SOFT, false);
        }

        int secondY = y + 11;
        if (definition != null) {
            GongfaProficiency proficiency = GongfaProficiency.byIndex(entry.progress.proficiency());
            double next = definition.threshold(proficiency.index() + 1);
            String line = proficiency.displayName().getString() + "  "
                    + WudaoNumbers.format(entry.progress.exp()) + "/" + WudaoNumbers.format(next);
            graphics.drawString(font, line, x, secondY, LABEL, false);
            if (entry.equipped || entry.selected) {
                String marker = Component.translatable(entry.selected
                        ? "wudao.screen.character.selected"
                        : "wudao.screen.character.equipped").getString();
                graphics.drawString(font, marker, x + rowWidth - font.width(marker), secondY, GREEN, false);
            }
            drawExpBar(graphics, definition, entry.progress, x, y + 23, rowWidth);
        } else {
            graphics.drawString(font, Component.translatable("wudao.screen.character.no_definition"),
                    x, secondY, LABEL, false);
        }
    }

    private void drawExpBar(GuiGraphics graphics, GongfaDefinition definition, GongfaProgress progress,
                            int x, int y, int width) {
        int proficiency = progress.proficiency();
        double start = definition.threshold(proficiency);
        double end = definition.threshold(proficiency + 1);
        double ratio = proficiency >= GongfaProficiency.MAX_INDEX || end <= start
                ? 1.0D
                : (progress.exp() - start) / (end - start);
        ratio = Math.max(0.0D, Math.min(1.0D, ratio));

        graphics.fill(x, y, x + width, y + 3, 0x5033261A);
        graphics.fill(x, y, x + (int) (width * ratio), y + 3, 0xFF8B5A1E);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }

        int panelW = Math.min(PANEL_WIDTH, width - 10);
        int panelH = Math.min(PANEL_HEIGHT, height - 10);
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;
        int buttonX = px + 12;
        int buttonY = py + panelH - 38;
        if (mouseX >= buttonX && mouseX <= buttonX + LEFT_WIDTH - 24
                && mouseY >= buttonY && mouseY <= buttonY + 18) {
            PacketDistributor.sendToServer(new BreakthroughPayload());
            return true;
        }

        PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
        List<LearnedEntry> entries = entries(data);
        if (entries.isEmpty()) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        int rx = px + RIGHT_X;
        int rowStart = py + LIST_TOP;
        int visibleRows = Math.max(1, (panelH - LIST_TOP - 18) / ROW_HEIGHT);
        int maxOffset = Math.max(0, entries.size() - visibleRows);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));

        for (int row = 0; row < visibleRows; row++) {
            int index = scrollOffset + row;
            if (index >= entries.size()) {
                break;
            }
            int rowY = rowStart + row * ROW_HEIGHT;
            if (mouseX >= rx - 4 && mouseX <= px + panelW - 8
                    && mouseY >= rowY - 2 && mouseY <= rowY + ROW_HEIGHT - 4) {
                LearnedEntry entry = entries.get(index);
                if (entry.definition != null) {
                    PacketDistributor.sendToServer(new GongfaEquipPayload(entry.id));
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0.0D) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int panelW = Math.min(PANEL_WIDTH, width - 10);
        int panelH = Math.min(PANEL_HEIGHT, height - 10);
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;
        int rx = px + RIGHT_X;
        if (mouseX >= rx - 4 && mouseX <= px + panelW - 8
                && mouseY >= py + LIST_TOP - 2 && mouseY <= py + panelH - 16) {
            int size = entries(player.getData(ModAttachments.PLAYER_DATA)).size();
            int visibleRows = Math.max(1, (panelH - LIST_TOP - 18) / ROW_HEIGHT);
            int maxOffset = Math.max(0, size - visibleRows);
            scrollOffset = Math.max(0, Math.min(maxOffset,
                    scrollOffset - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private List<LearnedEntry> entries(PlayerWudaoData data) {
        LocalPlayer player = Minecraft.getInstance().player;
        int tick = player == null ? 0 : player.tickCount;
        if (cachedEntries != null && tick >= cachedEntryTick
                && tick - cachedEntryTick < 5) {
            return cachedEntries;
        }
        int hash = Objects.hash(data.getLearned(), data.getEquippedInternalRaw(),
                data.getEquippedExternalRaw(), data.getSelectedMartialId());
        if (cachedEntries == null || cachedEntryHash != hash) {
            cachedEntries = collectEntries(data);
            cachedEntryHash = hash;
        }
        cachedEntryTick = tick;
        return cachedEntries;
    }

    private List<LearnedEntry> collectEntries(PlayerWudaoData data) {
        List<LearnedEntry> entries = new ArrayList<>();
        for (Map.Entry<ResourceLocation, GongfaProgress> learned : data.getLearned().entrySet()) {
            ResourceLocation id = learned.getKey();
            boolean equipped = id.equals(data.getEquippedInternalId()) || id.equals(data.getEquippedExternalId());
            boolean selected = id.equals(data.getSelectedMartialId());
            entries.add(new LearnedEntry(id, GongfaCatalog.get(id), learned.getValue(), equipped, selected));
        }
        entries.sort(Comparator
                .comparingInt((LearnedEntry entry) -> entry.definition == null ? 99 : entry.definition.type().ordinal())
                .thenComparing(entry -> entry.id.toString()));
        return entries;
    }

    private record LearnedEntry(ResourceLocation id, @Nullable GongfaDefinition definition,
                                GongfaProgress progress, boolean equipped, boolean selected) {
    }
}
