package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.config.WudaoConfigFiles;
import com.lisheng.wudao.realm.RealmAttributeTable;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class WudaoConfigScreen extends Screen {
    private static final int PANEL_MAX_WIDTH = 486;
    private static final int PANEL_MAX_HEIGHT = 326;
    private static final int ROW_HEIGHT = 23;
    private static final int ROWS_MAX = 8;
    private static final int INK = 0xFF33261A;
    private static final int INK_SOFT = 0xFF6B5840;
    private static final int INK_FAINT = 0x886B5840;
    private static final int SEAL = 0xFF8E2E24;
    private static final int GOLD = 0xFF8B5A1E;
    private static final int PAPER = 0xFFE9D8B0;
    private static final int PAPER_DARK = 0xFFD9C496;
    private static final int WOOD = 0xFF4B3320;
    private static final int CONTROL = 0xFFCDB487;

    private final Screen parent;
    private final List<Tab> tabs;

    private int tabIndex;
    private int page;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int rowsPerPage;
    private int rowsTop;
    private int tabY;
    private int tabWidth;
    private int prevX;
    private int nextX;
    private int doneX;
    private int footerY;
    private int[] tabX = new int[0];
    private List<Row> pageRows = List.of();
    private NumberRow dragging;
    private Row hovered;

    public WudaoConfigScreen(Screen parent) {
        super(Component.translatable("wudao.config.title"));
        this.parent = parent;
        this.tabs = buildTabs();
    }

    public static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (mod, parent) -> new WudaoConfigScreen(parent));
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void onClose() {
        saveConfig();
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        layout();
        graphics.fill(0, 0, width, height, 0xB0000000);

        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, PAPER);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 2, WOOD);
        graphics.fill(panelX, panelY + panelHeight - 2, panelX + panelWidth, panelY + panelHeight, WOOD);
        graphics.fill(panelX, panelY, panelX + 2, panelY + panelHeight, WOOD);
        graphics.fill(panelX + panelWidth - 2, panelY, panelX + panelWidth, panelY + panelHeight, WOOD);
        graphics.fill(panelX + 5, panelY + 5, panelX + panelWidth - 5, panelY + 6, 0x668B5A1E);
        graphics.fill(panelX + 5, panelY + panelHeight - 6, panelX + panelWidth - 5, panelY + panelHeight - 5, 0x668B5A1E);
        graphics.fill(panelX + 5, panelY + 5, panelX + 6, panelY + panelHeight - 5, 0x408B5A1E);
        graphics.fill(panelX + panelWidth - 6, panelY + 5, panelX + panelWidth - 5, panelY + panelHeight - 5, 0x408B5A1E);
        graphics.fill(panelX + 14, panelY + 34, panelX + panelWidth - 14, panelY + 35, 0x558B5A1E);

        graphics.drawCenteredString(font, title, panelX + panelWidth / 2, panelY + 8, INK);
        graphics.drawCenteredString(font, Component.translatable("wudao.config.subtitle"),
                panelX + panelWidth / 2, panelY + 20, INK_SOFT);
        drawSeal(graphics);

        drawTabs(graphics, mouseX, mouseY);

        hovered = null;
        pageRows = visibleRows();
        int rowWidth = panelWidth - 28;
        for (int i = 0; i < pageRows.size(); i++) {
            Row row = pageRows.get(i);
            int rowX = panelX + 14;
            int rowY = rowsTop + i * ROW_HEIGHT;
            row.place(rowX, rowY, rowWidth, ROW_HEIGHT);
            if (i % 2 == 1) {
                graphics.fill(rowX, rowY, rowX + rowWidth, rowY + ROW_HEIGHT, 0x10A08050);
            }
            row.render(graphics, font, mouseX, mouseY);
            if (row.hovered(mouseX, mouseY)) {
                hovered = row;
            }
        }

        drawFooter(graphics, mouseX, mouseY);

        if (hovered != null) {
            hovered.renderTooltip(graphics, font, mouseX, mouseY);
        }
    }

    private void layout() {
        panelWidth = Math.min(PANEL_MAX_WIDTH, width - 12);
        panelHeight = Math.min(PANEL_MAX_HEIGHT, height - 12);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        rowsPerPage = Math.max(3, Math.min(ROWS_MAX, (panelHeight - 95) / ROW_HEIGHT));
        rowsTop = panelY + 58;
        tabY = panelY + 38;
        tabWidth = Math.max(44, (panelWidth - 24) / tabs.size());
        footerY = panelY + panelHeight - 24;
        prevX = panelX + 12;
        nextX = prevX + 26;
        doneX = panelX + panelWidth - 62;
        tabX = new int[tabs.size()];
        for (int i = 0; i < tabs.size(); i++) {
            tabX[i] = panelX + 12 + i * tabWidth;
        }
    }

    private void drawSeal(GuiGraphics graphics) {
        int x = panelX + panelWidth - 34;
        int y = panelY + 8;
        graphics.fill(x, y, x + 18, y + 18, 0x338E2E24);
        graphics.fill(x, y, x + 18, y + 1, 0x668E2E24);
        graphics.fill(x, y + 17, x + 18, y + 18, 0x668E2E24);
        graphics.fill(x, y, x + 1, y + 18, 0x668E2E24);
        graphics.fill(x + 17, y, x + 18, y + 18, 0x668E2E24);
        graphics.drawCenteredString(font, "武", x + 9, y + 5, SEAL);
    }

    private void drawTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        for (int i = 0; i < tabs.size(); i++) {
            int x = tabX[i];
            boolean selected = i == tabIndex;
            boolean hover = mouseX >= x && mouseX < x + tabWidth - 2 && mouseY >= tabY && mouseY < tabY + 17;
            int fill = selected ? 0x338E2E24 : hover ? 0x186B5840 : 0x0C33261A;
            graphics.fill(x, tabY, x + tabWidth - 2, tabY + 17, fill);
            int border = selected ? SEAL : hover ? GOLD : INK_FAINT;
            graphics.fill(x, tabY, x + tabWidth - 2, tabY + 1, border);
            graphics.fill(x, tabY + 16, x + tabWidth - 2, tabY + 17, border);
            graphics.drawCenteredString(font, Component.translatable(tabs.get(i).titleKey()),
                    x + (tabWidth - 2) / 2, tabY + 5, selected ? SEAL : INK);
        }
    }

    private void drawFooter(GuiGraphics graphics, int mouseX, int mouseY) {
        int pages = pageCount();
        drawArrow(graphics, prevX, footerY, "<", page > 0, mouseX, mouseY);
        drawArrow(graphics, nextX, footerY, ">", page < pages - 1, mouseX, mouseY);
        graphics.drawString(font, Component.translatable("wudao.config.page", page + 1, pages),
                nextX + 23, footerY + 4, INK_SOFT, false);
        graphics.drawString(font, Component.translatable("wudao.config.hint"),
                panelX + 12, panelY + panelHeight - 37, INK_SOFT, false);

        boolean hover = mouseX >= doneX && mouseX < doneX + 50 && mouseY >= footerY && mouseY < footerY + 16;
        drawButton(graphics, doneX, footerY, 50, 16, Component.translatable("gui.done"), true, hover);
    }

    private void drawArrow(GuiGraphics graphics, int x, int y, String label, boolean enabled,
                           int mouseX, int mouseY) {
        boolean hover = enabled && mouseX >= x && mouseX < x + 20 && mouseY >= y && mouseY < y + 16;
        drawButton(graphics, x, y, 20, 16, Component.literal(label), enabled, hover);
    }

    private void drawButton(GuiGraphics graphics, int x, int y, int w, int h,
                            Component label, boolean enabled, boolean hover) {
        int fill = !enabled ? 0x0C33261A : hover ? 0x338E2E24 : 0x2033261A;
        graphics.fill(x, y, x + w, y + h, fill);
        int border = enabled ? (hover ? SEAL : INK_FAINT) : 0x406B5840;
        graphics.fill(x, y, x + w, y + 1, border);
        graphics.fill(x, y + h - 1, x + w, y + h, border);
        graphics.fill(x, y, x + 1, y + h, border);
        graphics.fill(x + w - 1, y, x + w, y + h, border);
        graphics.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2,
                enabled ? (hover ? SEAL : INK) : INK_SOFT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        for (int i = 0; i < tabs.size(); i++) {
            int x = tabX[i];
            if (mouseX >= x && mouseX < x + tabWidth - 2 && mouseY >= tabY && mouseY < tabY + 17) {
                tabIndex = i;
                page = 0;
                return true;
            }
        }
        int pages = pageCount();
        if (mouseX >= prevX && mouseX < prevX + 20 && mouseY >= footerY && mouseY < footerY + 16) {
            if (page > 0) {
                page--;
            }
            return true;
        }
        if (mouseX >= nextX && mouseX < nextX + 20 && mouseY >= footerY && mouseY < footerY + 16) {
            if (page < pages - 1) {
                page++;
            }
            return true;
        }
        if (mouseX >= doneX && mouseX < doneX + 50 && mouseY >= footerY && mouseY < footerY + 16) {
            onClose();
            return true;
        }
        for (Row row : pageRows) {
            if (row.click(mouseX, mouseY, button)) {
                if (row instanceof NumberRow numberRow && numberRow.dragging()) {
                    dragging = numberRow;
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging != null && button == 0) {
            dragging.drag(mouseX, mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null && button == 0) {
            dragging.release();
            dragging = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (Row row : pageRows) {
            if (row instanceof NumberRow numberRow && numberRow.sliderHovered(mouseX, mouseY)) {
                numberRow.nudge(scrollY);
                return true;
            }
        }
        int pages = pageCount();
        if (scrollY > 0 && page > 0) {
            page--;
            return true;
        }
        if (scrollY < 0 && page < pages - 1) {
            page++;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int pages = pageCount();
        if (keyCode == GLFW.GLFW_KEY_LEFT && page > 0) {
            page--;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT && page < pages - 1) {
            page++;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private List<Row> visibleRows() {
        List<Row> rows = tabs.get(tabIndex).rows();
        int pages = pageCount();
        if (page >= pages) {
            page = pages - 1;
        }
        int from = page * rowsPerPage;
        int to = Math.min(rows.size(), from + rowsPerPage);
        return rows.subList(from, to);
    }

    private int pageCount() {
        int size = tabs.get(tabIndex).rows().size();
        return Math.max(1, (size + rowsPerPage - 1) / rowsPerPage);
    }

    private static List<Tab> buildTabs() {
        List<Tab> tabs = new ArrayList<>();
        tabs.add(new Tab("wudao.config.tab.cultivation", rows(
                WudaoConfig.MEDITATION_CULTIVATION_PER_SECOND,
                WudaoConfig.MEDITATION_NEILI_MULTIPLIER,
                WudaoConfig.CANCEL_MEDITATION_ON_MOVE,
                WudaoConfig.MEDITATION_MOVE_THRESHOLD,
                WudaoConfig.MEDITATION_MAX_SECONDS,
                WudaoConfig.MEDITATION_SEDIMENTATION_TICKS,
                WudaoConfig.MEDITATION_INTERNAL_GRADE_MULTIPLIERS,
                WudaoConfig.MEDITATION_INTERNAL_PROFICIENCY_MULTIPLIERS,
                WudaoConfig.MEDITATION_INTERNAL_EXP_PER_SECOND,
                WudaoConfig.BREAKTHROUGH_FAILURE_CULTIVATION_LOSS,
                WudaoConfig.BREAKTHROUGH_FAILURE_COOLDOWN_TICKS,
                WudaoConfig.BREAKTHROUGH_NEILI_RATIO,
                WudaoConfig.BREAKTHROUGH_HEALTH_RATIO,
                WudaoConfig.DEATH_RESET_WUDAO,
                WudaoConfig.DEBUG_LOGGING)));
        tabs.add(new Tab("wudao.config.tab.hud", rows(
                WudaoConfig.HUD_ENABLED,
                WudaoConfig.HUD_ANCHOR,
                WudaoConfig.HUD_OFFSET_X,
                WudaoConfig.HUD_OFFSET_Y,
                WudaoConfig.HUD_SCALE,
                WudaoConfig.HUD_OPACITY)));
        tabs.add(new Tab("wudao.config.tab.pill", rows(
                WudaoConfig.PILL_EAT_TICKS,
                WudaoConfig.PILL_RESISTANCE_WINDOW_TICKS,
                WudaoConfig.PILL_RESISTANCE_FREE_USES,
                WudaoConfig.PILL_RESISTANCE_DECAY_PER_USE,
                WudaoConfig.PILL_RESISTANCE_MIN_MULTIPLIER,
                WudaoConfig.PILL_CULTIVATION_INTERNAL_RATIO)));
        tabs.add(new Tab("wudao.config.tab.combat", rows(
                WudaoConfig.BLOCK_DAMAGE_MULTIPLIER,
                WudaoConfig.BLOCK_HUNGER_COST,
                WudaoConfig.BLOCK_FRONT_DOT,
                WudaoConfig.BLOCK_DAMAGE_TYPES)));
        tabs.add(new Tab("wudao.config.tab.npc", rows(
                WudaoConfig.NPC_SPAWN_ENABLED,
                WudaoConfig.NPC_SPAWN_INTERVAL_TICKS,
                WudaoConfig.NPC_SPAWN_CHANCE,
                WudaoConfig.NPC_MAX_NEARBY,
                WudaoConfig.NPC_ATTRIBUTE_MULTIPLIER,
                WudaoConfig.BATH_COOLDOWN_TICKS,
                WudaoConfig.BATH_BASE_TOLERANCE,
                WudaoConfig.BATH_TOLERANCE_PER_STAGE,
                WudaoConfig.BATH_POWER_BASE,
                WudaoConfig.BATH_POWER_PER_HUNDRED_YEARS,
                WudaoConfig.BATH_BACKLASH_BASE_SECONDS,
                WudaoConfig.BATH_BACKLASH_MAX_SECONDS,
                WudaoConfig.BATH_BASE_SECONDS,
                WudaoConfig.BATH_MAX_BONUS_SECONDS,
                WudaoConfig.BATH_SECONDS_PER_HUNDRED_YEARS,
                WudaoConfig.BATH_EXP_BASE,
                WudaoConfig.BATH_EXP_PER_HUNDRED_YEARS,
                WudaoConfig.BATH_EXP_MAX,
                WudaoConfig.WEIGHTED_VEST_TRAINING_GAIN,
                WudaoConfig.WEIGHTED_VEST_SPEED_PENALTY,
                WudaoConfig.WEIGHTED_LEGGINGS_TRAINING_GAIN,
                WudaoConfig.WEIGHTED_LEGGINGS_SPEED_PENALTY,
                WudaoConfig.ADVANCED_DUMMY_MULTIPLIER,
                WudaoConfig.TRAINING_DURABILITY,
                WudaoConfig.TRAINING_DAILY_LIMITS,
                WudaoConfig.TRAINING_REGEN_TICKS,
                WudaoConfig.TRAINING_REPAIR_AMOUNTS,
                WudaoConfig.TRAINING_DURABILITY_LOSS)));
        tabs.add(new Tab("wudao.config.tab.jinqi", rows(
                WudaoConfig.JINQI_SHIELD_UNLOCK_STAGE,
                WudaoConfig.JINQI_SHIELD_BASE_ABSORPTION,
                WudaoConfig.JINQI_SHIELD_ABSORPTION_PER_POWER,
                WudaoConfig.JINQI_SHIELD_QI_COST_PER_DAMAGE,
                WudaoConfig.JINQI_SHIELD_FULL_EFFECT_POWER,
                WudaoConfig.JINQI_SHIELD_KNOCKBACK_RESISTANCE_AT_FULL,
                WudaoConfig.JINQI_SHIELD_EXPLOSION_KNOCKBACK_RESISTANCE_AT_FULL,
                WudaoConfig.JINQI_SHIELD_MAX_FIRE_TICKS,
                WudaoConfig.JINQI_SHIELD_FIRE_TICKS_AT_FULL,
                WudaoConfig.JINQI_SHIELD_EXCLUDED_DAMAGE_TYPES,
                WudaoConfig.JINQI_INFUSION_UNLOCK_STAGE,
                WudaoConfig.JINQI_INFUSION_DRAIN_FLAT_PER_SECOND,
                WudaoConfig.JINQI_INFUSION_DRAIN_PERCENT_PER_SECOND,
                WudaoConfig.JINQI_INFUSION_BREAK_SPEED_PER_POWER,
                WudaoConfig.JINQI_INFUSION_JUMP_STRENGTH_PER_POWER,
                WudaoConfig.JINQI_INFUSION_ATTACK_BASE_DAMAGE,
                WudaoConfig.JINQI_INFUSION_ATTACK_DAMAGE_PER_POWER,
                WudaoConfig.JINQI_INFUSION_ATTACK_QI_COST_BASE,
                WudaoConfig.JINQI_INFUSION_ATTACK_QI_COST_PER_DAMAGE,
                WudaoConfig.JINQI_INFUSION_ARMOR_PENETRATION_PER_POWER,
                WudaoConfig.JINQI_INFUSION_MAX_ARMOR_PENETRATION,
                WudaoConfig.JINQI_INFUSION_REACH_UNLOCK_STAGE,
                WudaoConfig.JINQI_INFUSION_BLOCK_REACH_BASE,
                WudaoConfig.JINQI_INFUSION_BLOCK_REACH_PER_POWER,
                WudaoConfig.JINQI_INFUSION_ENTITY_REACH_BASE,
                WudaoConfig.JINQI_INFUSION_ENTITY_REACH_PER_POWER,
                WudaoConfig.JINQI_SUSTENANCE_FOOD_UNLOCK_STAGE,
                WudaoConfig.JINQI_SUSTENANCE_SATURATION_UNLOCK_STAGE,
                WudaoConfig.JINQI_SUSTENANCE_INTERVAL_TICKS,
                WudaoConfig.JINQI_SUSTENANCE_FOOD_PER_INTERVAL,
                WudaoConfig.JINQI_SUSTENANCE_SATURATION_PER_INTERVAL,
                WudaoConfig.JINQI_SUSTENANCE_QI_COST_PER_FOOD,
                WudaoConfig.JINQI_SUSTENANCE_QI_COST_PER_SATURATION,
                WudaoConfig.JINQI_FLIGHT_UNLOCK_STAGE,
                WudaoConfig.JINQI_FLIGHT_SPEED_MULTIPLIER)));
        tabs.add(new Tab("wudao.config.tab.innate", rows(
                WudaoConfig.INNATE_BREATH_UNLOCK_STAGE,
                WudaoConfig.INNATE_BREATH_AIR_RATIO,
                WudaoConfig.INNATE_BREATH_INTERVAL_TICKS,
                WudaoConfig.INNATE_BREATH_AIR_PER_INTERVAL,
                WudaoConfig.INNATE_BREATH_QI_COST,
                WudaoConfig.INNATE_COLD_UNLOCK_STAGE,
                WudaoConfig.INNATE_LAVA_CACTUS_UNLOCK_STAGE,
                WudaoConfig.INNATE_POWDER_SNOW_UNLOCK_STAGE,
                WudaoConfig.INNATE_NIGHT_VISION_UNLOCK_STAGE)));
        tabs.add(new Tab("wudao.config.tab.attributes", attributeRows()));
        return List.copyOf(tabs);
    }

    private static List<Row> rows(ModConfigSpec.ConfigValue<?>... values) {
        List<Row> rows = new ArrayList<>(values.length);
        for (ModConfigSpec.ConfigValue<?> value : values) {
            rows.add(createRow(value));
        }
        return List.copyOf(rows);
    }

    private static Row createRow(ModConfigSpec.ConfigValue<?> value) {
        Component label = Component.translatable("wudao.config." + String.join(".", value.getPath()));
        String comment = value.getSpec().getComment();
        Component tooltip = comment == null || comment.isBlank() ? null : Component.literal(comment);
        if (value instanceof ModConfigSpec.BooleanValue booleanValue) {
            return new BoolRow(label, tooltip, booleanValue);
        }
        if (value instanceof ModConfigSpec.EnumValue<?> enumValue) {
            return new EnumRow(label, tooltip, enumValue);
        }
        Object current = value.get();
        if (current instanceof Number) {
            return new NumberRow(label, tooltip, value);
        }
        if (current instanceof List<?> list) {
            return new ListRow(label, tooltip, list.size());
        }
        return new InfoRow(label, tooltip);
    }

    private static List<Row> attributeRows() {
        List<Row> rows = new ArrayList<>();
        rows.add(new InfoRow(Component.translatable("wudao.config.attribute.path"), null));
        rows.add(new InfoRow(Component.translatable("wudao.config.attribute.hint"), null));
        rows.add(new ActionRow(Component.translatable("wudao.config.attribute.open"),
                Component.translatable("wudao.config.attribute.open"), null,
                () -> open(WudaoConfigFiles.REALM_ATTRIBUTES)));
        rows.add(new ActionRow(Component.translatable("wudao.config.attribute.folder"),
                Component.translatable("wudao.config.attribute.folder"), null,
                () -> open(WudaoConfigFiles.CONFIG_DIR)));
        rows.add(new ActionRow(Component.translatable("wudao.config.gongfa.folder"),
                Component.translatable("wudao.config.gongfa.open"), null,
                () -> open(WudaoConfigFiles.GONGFA_DIR)));
        rows.add(new ActionRow(Component.translatable("wudao.config.gongfa.thresholds"),
                Component.translatable("wudao.config.gongfa.open"), null,
                () -> open(WudaoConfigFiles.GONGFA_PROFICIENCY)));
        rows.add(new ActionRow(Component.translatable("wudao.config.trainer.open"),
                Component.translatable("wudao.config.gongfa.open"), null,
                () -> open(WudaoConfigFiles.TRAINER_CONFIG)));
        rows.add(new ActionRow(Component.translatable("wudao.config.schools.open"),
                Component.translatable("wudao.config.gongfa.open"), null,
                () -> open(WudaoConfigFiles.SCHOOLS_CONFIG)));
        rows.add(new ActionRow(Component.translatable("wudao.config.bosses.open"),
                Component.translatable("wudao.config.gongfa.open"), null,
                () -> open(WudaoConfigFiles.BOSSES_CONFIG)));
        for (String key : RealmAttributeTable.KEYS) {
            rows.add(new AttributeRow(Component.translatable("wudao.screen.attribute." + key), key));
        }
        return List.copyOf(rows);
    }

    private static void open(Path path) {
        if (Files.exists(path)) {
            Util.getPlatform().openFile(path.toFile());
        }
    }

    private static void saveConfig() {
        try {
            WudaoConfig.SPEC.save();
        } catch (RuntimeException exception) {
            WudaoMod.LOGGER.error("保存武道配置失败", exception);
        }
    }

    private static String formatNumber(double value, boolean integer) {
        if (integer) {
            return Long.toString(Math.round(value));
        }
        String text = String.format(Locale.ROOT, "%.2f", value);
        while (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
        }
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    private static String formatAttribute(double value) {
        if (Math.abs(value - Math.rint(value)) < 1.0E-4D) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private record Tab(String titleKey, List<Row> rows) {
    }

    private abstract static class Row {
        protected final Component label;
        private final Component tooltip;
        protected int x;
        protected int y;
        protected int width;
        protected int height;

        private Row(Component label, Component tooltip) {
            this.label = label;
            this.tooltip = tooltip;
        }

        protected final void place(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        protected final boolean hovered(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }

        protected final void renderLabel(GuiGraphics graphics, Font font, int maxRight) {
            String text = label.getString();
            int available = Math.max(20, maxRight - x - 6);
            String fitted = font.plainSubstrByWidth(text, available);
            if (fitted.length() < text.length()) {
                fitted += "…";
            }
            graphics.drawString(font, fitted, x + 2, y + (height - 8) / 2, INK, false);
        }

        protected void renderTooltip(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            if (tooltip == null) {
                return;
            }
            List<FormattedCharSequence> lines = new ArrayList<>();
            String text = tooltip.getString().replace("\\n", "\n");
            for (String raw : text.split("\\R", -1)) {
                if (raw.isBlank()) {
                    continue;
                }
                lines.addAll(font.split(Component.literal(raw), 250));
            }
            if (!lines.isEmpty()) {
                graphics.renderTooltip(font, lines, mouseX, mouseY);
            }
        }

        protected abstract void render(GuiGraphics graphics, Font font, int mouseX, int mouseY);

        protected boolean click(double mouseX, double mouseY, int button) {
            return false;
        }

        protected boolean drag(double mouseX, double mouseY) {
            return false;
        }

        protected void release() {
        }
    }

    private static final class BoolRow extends Row {
        private final ModConfigSpec.BooleanValue value;

        private BoolRow(Component label, Component tooltip, ModConfigSpec.BooleanValue value) {
            super(label, tooltip);
            this.value = value;
        }

        @Override
        protected void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            int bx = x + width - 58;
            int by = y + 4;
            boolean hover = mouseX >= bx && mouseX < bx + 56 && mouseY >= by && mouseY < by + 15;
            renderLabel(graphics, font, bx - 4);
            drawInlineButton(graphics, font, bx, by, 56, 15,
                    Component.translatable(value.get() ? "wudao.config.on" : "wudao.config.off"), hover);
        }

        @Override
        protected boolean click(double mouseX, double mouseY, int button) {
            int bx = x + width - 58;
            int by = y + 4;
            if (mouseX >= bx && mouseX < bx + 56 && mouseY >= by && mouseY < by + 15) {
                value.set(!value.get());
                saveConfig();
                return true;
            }
            return false;
        }
    }

    private static final class EnumRow extends Row {
        private final ModConfigSpec.EnumValue<?> value;

        private EnumRow(Component label, Component tooltip, ModConfigSpec.EnumValue<?> value) {
            super(label, tooltip);
            this.value = value;
        }

        @Override
        protected void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            int bx = x + width - 122;
            int by = y + 4;
            boolean hover = mouseX >= bx && mouseX < bx + 120 && mouseY >= by && mouseY < by + 15;
            renderLabel(graphics, font, bx - 4);
            graphics.fill(bx, by, bx + 120, by + 15, hover ? 0x338E2E24 : 0x2033261A);
            graphics.fill(bx, by, bx + 120, by + 1, hover ? SEAL : INK_FAINT);
            graphics.fill(bx, by + 14, bx + 120, by + 15, hover ? SEAL : INK_FAINT);
            graphics.drawCenteredString(font, enumLabel(value.get()), bx + 60, by + 4, INK);
        }

        @Override
        protected boolean click(double mouseX, double mouseY, int button) {
            int bx = x + width - 122;
            int by = y + 4;
            if (mouseX >= bx && mouseX < bx + 120 && mouseY >= by && mouseY < by + 15) {
                Enum<?> current = (Enum<?>) value.get();
                Enum<?>[] constants = current.getDeclaringClass().getEnumConstants();
                Enum<?> next = constants[(current.ordinal() + 1) % constants.length];
                setRaw(value, next);
                saveConfig();
                return true;
            }
            return false;
        }
    }

    private static final class NumberRow extends Row {
        private final ModConfigSpec.ConfigValue<?> value;
        private final double min;
        private final double max;
        private final double step;
        private final boolean integer;
        private boolean dragging;

        @SuppressWarnings("unchecked")
        private NumberRow(Component label, Component tooltip, ModConfigSpec.ConfigValue<?> value) {
            super(label, tooltip == null
                    ? Component.translatable("wudao.config.number_hint")
                    : Component.empty().append(tooltip).append("\n")
                    .append(Component.translatable("wudao.config.number_hint")));
            this.value = value;
            ModConfigSpec.Range<?> range = value.getSpec().getRange();
            this.min = range == null ? 0.0D : ((Number) range.getMin()).doubleValue();
            this.max = range == null ? 1.0D : ((Number) range.getMax()).doubleValue();
            Object current = value.get();
            this.integer = current instanceof Integer || current instanceof Long;
            double span = Math.max(1.0E-9D, max - min);
            this.step = integer ? 1.0D : span >= 500.0D ? 5.0D : span >= 50.0D ? 1.0D
                    : span >= 5.0D ? 0.05D : 0.01D;
        }

        private double current() {
            return ((Number) value.get()).doubleValue();
        }

        private int sliderX() {
            return x + width - 156;
        }

        private int sliderY() {
            return y + 5;
        }

        private int sliderWidth() {
            return 154;
        }

        protected boolean sliderHovered(double mouseX, double mouseY) {
            return mouseX >= sliderX() && mouseX < sliderX() + sliderWidth()
                    && mouseY >= sliderY() && mouseY < sliderY() + 13;
        }

        private double ratio() {
            return Math.max(0.0D, Math.min(1.0D, (current() - min) / Math.max(1.0E-9D, max - min)));
        }

        @Override
        protected void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            renderLabel(graphics, font, sliderX() - 4);
            int sx = sliderX();
            int sy = sliderY();
            int sw = sliderWidth();
            boolean hover = sliderHovered(mouseX, mouseY);
            graphics.fill(sx, sy, sx + sw, sy + 13, hover ? 0x40A08050 : 0x2033261A);
            graphics.fill(sx, sy, sx + sw, sy + 1, hover ? GOLD : INK_FAINT);
            graphics.fill(sx, sy + 12, sx + sw, sy + 13, hover ? GOLD : INK_FAINT);
            int filled = (int) Math.round(2 + (sw - 4) * ratio());
            graphics.fill(sx + 2, sy + 1, sx + filled, sy + 12, 0x668B5A1E);
            int knob = sx + 2 + (int) Math.round((sw - 4) * ratio());
            graphics.fill(knob - 2, sy + 1, knob + 2, sy + 12, SEAL);
            graphics.drawCenteredString(font, Component.literal(formatNumber(current(), integer)),
                    sx + sw / 2, sy + 3, INK);
        }

        @Override
        protected boolean click(double mouseX, double mouseY, int button) {
            if (!sliderHovered(mouseX, mouseY)) {
                return false;
            }
            dragging = true;
            setFromMouse(mouseX);
            return true;
        }

        @Override
        protected boolean drag(double mouseX, double mouseY) {
            if (!dragging) {
                return false;
            }
            setFromMouse(mouseX);
            return true;
        }

        protected boolean dragging() {
            return dragging;
        }

        @Override
        protected void release() {
            if (dragging) {
                dragging = false;
                saveConfig();
            }
        }

        private void nudge(double direction) {
            double delta = (direction > 0 ? 1.0D : direction < 0 ? -1.0D : 0.0D) * step;
            if (delta != 0.0D) {
                setNumber(current() + delta);
                saveConfig();
            }
        }

        private void setFromMouse(double mouseX) {
            double ratio = Math.max(0.0D, Math.min(1.0D,
                    (mouseX - sliderX() - 2.0D) / (sliderWidth() - 4.0D)));
            setNumber(min + ratio * (max - min));
        }

        private void setNumber(double raw) {
            double clamped = Math.max(min, Math.min(max, raw));
            if (integer) {
                if (value.get() instanceof Long) {
                    setRaw(value, Math.round(clamped));
                } else {
                    setRaw(value, (int) Math.round(clamped));
                }
            } else {
                double rounded = Math.round(clamped / step) * step;
                setRaw(value, rounded);
            }
        }
    }

    private static final class ListRow extends Row {
        private final int size;

        private ListRow(Component label, Component tooltip, int size) {
            super(label, tooltip);
            this.size = size;
        }

        @Override
        protected void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            int bw = 100;
            int bx = x + width - bw - 2;
            int by = y + 4;
            boolean hover = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + 15;
            renderLabel(graphics, font, bx - 4);
            drawInlineButton(graphics, font, bx, by, bw, 15,
                    Component.translatable("wudao.config.edit_count", size), hover);
        }

        @Override
        protected boolean click(double mouseX, double mouseY, int button) {
            int bw = 100;
            int bx = x + width - bw - 2;
            int by = y + 4;
            if (mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + 15) {
                open(WudaoConfigFiles.COMMON_CONFIG);
                return true;
            }
            return false;
        }
    }

    private static final class ActionRow extends Row {
        private final Component actionLabel;
        private final Runnable action;

        private ActionRow(Component label, Component actionLabel, Component tooltip, Runnable action) {
            super(label, tooltip);
            this.actionLabel = actionLabel;
            this.action = action;
        }

        @Override
        protected void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            int bx = x + width - 116;
            int by = y + 4;
            boolean hover = mouseX >= bx && mouseX < bx + 114 && mouseY >= by && mouseY < by + 15;
            renderLabel(graphics, font, bx - 4);
            drawInlineButton(graphics, font, bx, by, 114, 15, actionLabel, hover);
        }

        @Override
        protected boolean click(double mouseX, double mouseY, int button) {
            int bx = x + width - 116;
            int by = y + 4;
            if (mouseX >= bx && mouseX < bx + 114 && mouseY >= by && mouseY < by + 15) {
                action.run();
                return true;
            }
            return false;
        }
    }

    private static final class InfoRow extends Row {
        private InfoRow(Component label, Component tooltip) {
            super(label, tooltip);
        }

        @Override
        protected void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            List<net.minecraft.util.FormattedCharSequence> lines = font.split(label, width - 8);
            int lineY = y + 2;
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), x + 2, lineY, INK_SOFT, false);
                lineY += 10;
            }
        }
    }

    private static final class AttributeRow extends Row {
        private final String key;

        private AttributeRow(Component label, String key) {
            super(label, Component.translatable("wudao.config.attribute.tooltip"));
            this.key = key;
        }

        @Override
        protected void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
            renderLabel(graphics, font, x + width - 116);
            String text = formatAttribute(RealmAttributeTable.value(key, 0))
                    + " → " + formatAttribute(RealmAttributeTable.value(key, 35));
            graphics.drawString(font, text, x + width - 6 - font.width(text),
                    y + (height - 8) / 2, INK, false);
        }
    }

    private static void drawInlineButton(GuiGraphics graphics, Font font, int x, int y, int w, int h,
                                         Component label, boolean hover) {
        graphics.fill(x, y, x + w, y + h, hover ? 0x338E2E24 : 0x2033261A);
        int border = hover ? SEAL : INK_FAINT;
        graphics.fill(x, y, x + w, y + 1, border);
        graphics.fill(x, y + h - 1, x + w, y + h, border);
        graphics.fill(x, y, x + 1, y + h, border);
        graphics.fill(x + w - 1, y, x + w, y + h, border);
        graphics.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, hover ? SEAL : INK);
    }

    private static Component enumLabel(Object value) {
        if (value instanceof Enum<?> enumValue) {
            return Component.translatable("wudao.config.enum."
                    + enumValue.name().toLowerCase(Locale.ROOT));
        }
        return Component.literal(String.valueOf(value));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void setRaw(ModConfigSpec.ConfigValue<?> value, Object raw) {
        ((ModConfigSpec.ConfigValue) value).set(raw);
    }
}
