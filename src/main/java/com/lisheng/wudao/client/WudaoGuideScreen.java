package com.lisheng.wudao.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class WudaoGuideScreen extends Screen {
    private static final int PANEL_WIDTH = 400;
    private static final int PANEL_HEIGHT = 250;
    private static final ResourceLocation PANEL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("wudao", "textures/gui/guide_panel.png");
    private static final int INK = 0xFF33261A;
    private static final int INK_SOFT = 0xFF6B5840;
    private static final int SEAL = 0xFF8E2E24;
    private static final int GOLD = 0xFF8B5A1E;
    private static final int TEXT = 0xFF33261A;
    private static final int MUTED = 0xFF6B5840;
    private static final int ACCENT = 0xFF8E2E24;

    private static final List<Page> PAGES = List.of(
            new Page("wudao.guide.page.1.title", List.of(
                    "wudao.guide.page.1.body1", "wudao.guide.page.1.body2", "wudao.guide.page.1.body3")),
            new Page("wudao.guide.page.2.title", List.of(
                    "wudao.guide.page.2.body1", "wudao.guide.page.2.body2", "wudao.guide.page.2.body3")),
            new Page("wudao.guide.page.3.title", List.of(
                    "wudao.guide.page.3.body1", "wudao.guide.page.3.body2", "wudao.guide.page.3.body3")),
            new Page("wudao.guide.page.4.title", List.of(
                    "wudao.guide.page.4.body1", "wudao.guide.page.4.body2", "wudao.guide.page.4.body3")),
            new Page("wudao.guide.page.5.title", List.of(
                    "wudao.guide.page.5.body1", "wudao.guide.page.5.body2", "wudao.guide.page.5.body3")),
            new Page("wudao.guide.page.6.title", List.of(
                    "wudao.guide.page.6.body1", "wudao.guide.page.6.body2", "wudao.guide.page.6.body3")),
            new Page("wudao.guide.page.7.title", List.of(
                    "wudao.guide.page.7.body1", "wudao.guide.page.7.body2", "wudao.guide.page.7.body3")),
            new Page("wudao.guide.page.8.title", List.of(
                    "wudao.guide.page.8.body1", "wudao.guide.page.8.body2",
                    "wudao.guide.page.8.body3", "wudao.guide.page.8.body4")),
            new Page("wudao.guide.page.9.title", List.of(
                    "wudao.guide.page.9.body1", "wudao.guide.page.9.body2",
                    "wudao.guide.page.9.body3", "wudao.guide.page.9.body4")),
            new Page("wudao.guide.page.10.title", List.of(
                    "wudao.guide.page.10.body1", "wudao.guide.page.10.body2",
                    "wudao.guide.page.10.body3", "wudao.guide.page.10.body4")),
            new Page("wudao.guide.page.11.title", List.of(
                    "wudao.guide.page.11.body1", "wudao.guide.page.11.body2",
                    "wudao.guide.page.11.body3", "wudao.guide.page.11.body4"))
    );

    private int page;

    public WudaoGuideScreen(int initialPage) {
        super(Component.translatable("wudao.guide.title"));
        this.page = Math.max(0, Math.min(PAGES.size() - 1, initialPage));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x80000000);
        int panelW = Math.min(PANEL_WIDTH, width - 10);
        int panelH = Math.min(PANEL_HEIGHT, height - 10);
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;

        graphics.blit(PANEL_TEXTURE, px, py, 0, 0.0F, 0.0F,
                panelW, panelH, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.drawCenteredString(font, title, px + panelW / 2, py + 9, INK);
        graphics.drawCenteredString(font, Component.translatable("wudao.guide.subtitle"),
                px + panelW / 2, py + 21, MUTED);
        graphics.fill(px + 24, py + 34, px + panelW - 24, py + 35, 0x558B5A1E);

        Page current = PAGES.get(page);
        int x = px + 18;
        int y = py + 44;
        graphics.drawString(font, Component.translatable(current.titleKey()), x, y, ACCENT, false);
        graphics.fill(x, y + 11, x + 28, y + 12, ACCENT);
        y += 21;

        int textWidth = panelW - 52;
        for (String key : current.bodyKeys()) {
            List<FormattedCharSequence> lines = font.split(Component.translatable(key), textWidth);
            for (FormattedCharSequence line : lines) {
                if (y > py + panelH - 42) {
                    break;
                }
                graphics.drawString(font, line, x + 10, y, TEXT, false);
                y += 10;
            }
            y += 7;
            if (y > py + panelH - 42) {
                break;
            }
        }

        int buttonY = py + panelH - 26;
        drawButton(graphics, px + 12, buttonY, "<", page > 0, mouseX, mouseY);
        drawButton(graphics, px + panelW - 36, buttonY, ">", page < PAGES.size() - 1, mouseX, mouseY);
        graphics.drawCenteredString(font, Component.translatable("wudao.guide.page_indicator",
                page + 1, PAGES.size()), px + panelW / 2, buttonY + 5, MUTED);
        graphics.drawCenteredString(font, Component.translatable("wudao.guide.hint"),
                px + panelW / 2, py + panelH - 13, INK_SOFT);
    }

    private void drawButton(GuiGraphics graphics, int x, int y, String label, boolean enabled, int mouseX, int mouseY) {
        boolean hover = enabled && mouseX >= x && mouseX <= x + 24 && mouseY >= y && mouseY <= y + 16;
        int fill = hover ? 0x338E2E24 : 0x2033261A;
        graphics.fill(x, y, x + 24, y + 16, fill);
        int border = enabled ? (hover ? SEAL : GOLD) : 0x406B5840;
        graphics.fill(x, y, x + 24, y + 1, border);
        graphics.fill(x, y + 15, x + 24, y + 16, border);
        graphics.fill(x, y, x + 1, y + 16, border);
        graphics.fill(x + 23, y, x + 24, y + 16, border);
        graphics.drawCenteredString(font, Component.literal(label), x + 12, y + 4,
                enabled ? (hover ? SEAL : INK) : INK_SOFT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int panelW = Math.min(PANEL_WIDTH, width - 10);
            int panelH = Math.min(PANEL_HEIGHT, height - 10);
            int px = (width - panelW) / 2;
            int py = (height - panelH) / 2;
            int buttonY = py + panelH - 26;
            if (mouseX >= px + 12 && mouseX <= px + 36 && mouseY >= buttonY && mouseY <= buttonY + 16 && page > 0) {
                page--;
                return true;
            }
            if (mouseX >= px + panelW - 36 && mouseX <= px + panelW - 12
                    && mouseY >= buttonY && mouseY <= buttonY + 16 && page < PAGES.size() - 1) {
                page++;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT && page > 0) {
            page--;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT && page < PAGES.size() - 1) {
            page++;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private record Page(String titleKey, List<String> bodyKeys) {
    }
}
