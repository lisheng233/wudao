package com.lisheng.wudao.client;

import com.lisheng.wudao.gongfa.GongfaCatalog;
import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.network.TrainerLearnPayload;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TrainerScreen extends Screen {
    private static final int PANEL_WIDTH = 380;
    private static final int PANEL_HEIGHT = 230;
    private static final int RIGHT_X = 14;
    private static final int ROW_HEIGHT = 34;
    private static final int LIST_TOP = 48;

    private static final int PANEL_BG = 0xE8121620;
    private static final int BORDER = 0xFFFFD700;
    private static final int GOLD = 0xFFFFD700;
    private static final int LABEL = 0xFF9E9E9E;
    private static final int GREEN = 0xFF55FF55;

    private final int entityId;
    private final List<ResourceLocation> offers;
    private int scrollOffset;

    public TrainerScreen(int entityId, List<ResourceLocation> offers) {
        super(Component.translatable("wudao.screen.trainer.title"));
        this.entityId = entityId;
        this.offers = List.copyOf(offers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        graphics.fill(0, 0, width, height, 0xA0000000);
        int panelW = Math.min(PANEL_WIDTH, width - 10);
        int panelH = Math.min(PANEL_HEIGHT, height - 10);
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;
        graphics.fill(px, py, px + panelW, py + panelH, PANEL_BG);
        drawBorder(graphics, px, py, panelW, panelH);
        graphics.drawCenteredString(font, title, px + panelW / 2, py + 8, GOLD);
        graphics.drawString(font, Component.translatable("wudao.screen.trainer.subtitle"),
                px + RIGHT_X, py + 26, LABEL, false);

        PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
        List<Offer> entries = collectOffers();
        if (entries.isEmpty()) {
            graphics.drawString(font, Component.translatable("wudao.screen.trainer.empty"),
                    px + RIGHT_X, py + LIST_TOP + 8, LABEL, false);
        } else {
            int rx = px + RIGHT_X;
            int rowStart = py + LIST_TOP;
            int rowWidth = panelW - RIGHT_X * 2;
            int visibleRows = Math.max(1, (panelH - LIST_TOP - 22) / ROW_HEIGHT);
            int maxOffset = Math.max(0, entries.size() - visibleRows);
            scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));

            for (int row = 0; row < visibleRows; row++) {
                int index = scrollOffset + row;
                if (index >= entries.size()) {
                    break;
                }
                int rowY = rowStart + row * ROW_HEIGHT;
                boolean hover = mouseX >= rx - 4 && mouseX <= px + panelW - 8
                        && mouseY >= rowY - 2 && mouseY <= rowY + ROW_HEIGHT - 4;
                if (hover) {
                    graphics.fill(rx - 4, rowY - 2, px + panelW - 8, rowY + ROW_HEIGHT - 4,
                            0x30FFFFFF);
                }
                renderOffer(graphics, entries.get(index), data, rx, rowY, rowWidth);
            }

            if (maxOffset > 0) {
                graphics.drawString(font, Component.translatable("wudao.screen.trainer.scroll"),
                        px + RIGHT_X, py + panelH - 26, 0xFF888888, false);
            }
        }

        graphics.drawCenteredString(font, Component.translatable("wudao.screen.trainer.hint"),
                px + panelW / 2, py + panelH - 14, 0xFF888888);
    }

    private void renderOffer(GuiGraphics graphics, Offer offer, PlayerWudaoData data,
                             int x, int y, int rowWidth) {
        GongfaDefinition definition = offer.definition;
        String type = definition == null ? "?" : definition.type().displayName().getString();
        String name = definition == null
                ? offer.id.toString()
                : Component.translatable(definition.nameKey()).getString();
        int typeColor = definition == null ? LABEL : definition.type().color();
        int nameColor = definition == null ? LABEL : definition.grade().color();

        String prefix = "[" + type + "] ";
        graphics.drawString(font, prefix, x, y, typeColor, false);
        graphics.drawString(font, name, x + font.width(prefix), y, nameColor, false);

        int secondY = y + 11;
        boolean learned = data.getLearned().containsKey(offer.id);
        if (definition != null) {
            String requirements = Component.translatable("wudao.screen.trainer.requirements",
                    RealmTable.identity(definition.requirements().realm()).displayName(),
                    WudaoNumbers.format(definition.requirements().comprehension())).getString();
            graphics.drawString(font, requirements, x, secondY, LABEL, false);
        }
        String action = Component.translatable(learned
                ? "wudao.screen.trainer.learned" : "wudao.screen.trainer.learn").getString();
        graphics.drawString(font, action, x + rowWidth - font.width(action), secondY,
                learned ? GREEN : 0xFFAAAAAA, false);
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
        List<Offer> entries = collectOffers();
        if (entries.isEmpty()) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int panelW = Math.min(PANEL_WIDTH, width - 10);
        int panelH = Math.min(PANEL_HEIGHT, height - 10);
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;
        int rx = px + RIGHT_X;
        int rowStart = py + LIST_TOP;
        int visibleRows = Math.max(1, (panelH - LIST_TOP - 22) / ROW_HEIGHT);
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
                PacketDistributor.sendToServer(new TrainerLearnPayload(entityId, entries.get(index).id));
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
        int panelW = Math.min(PANEL_WIDTH, width - 10);
        int panelH = Math.min(PANEL_HEIGHT, height - 10);
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;
        int rx = px + RIGHT_X;
        if (mouseX >= rx - 4 && mouseX <= px + panelW - 8
                && mouseY >= py + LIST_TOP - 2 && mouseY <= py + panelH - 18) {
            List<Offer> entries = collectOffers();
            int visibleRows = Math.max(1, (panelH - LIST_TOP - 22) / ROW_HEIGHT);
            int maxOffset = Math.max(0, entries.size() - visibleRows);
            scrollOffset = Math.max(0, Math.min(maxOffset,
                    scrollOffset - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private List<Offer> collectOffers() {
        List<Offer> entries = new ArrayList<>(offers.size());
        for (ResourceLocation id : offers) {
            entries.add(new Offer(id, GongfaCatalog.get(id)));
        }
        entries.sort(Comparator
                .comparingInt((Offer offer) -> offer.definition == null ? 99 : offer.definition.type().ordinal())
                .thenComparingInt(offer -> offer.definition == null ? 99 : offer.definition.grade().ordinal())
                .thenComparing(offer -> offer.id.toString()));
        return entries;
    }

    private void drawBorder(GuiGraphics graphics, int x, int y, int w, int h) {
        graphics.fill(x, y, x + w, y + 1, BORDER);
        graphics.fill(x, y + h - 1, x + w, y + h, BORDER);
        graphics.fill(x, y, x + 1, y + h, BORDER);
        graphics.fill(x + w - 1, y, x + w, y + h, BORDER);
    }

    private record Offer(ResourceLocation id, @Nullable GongfaDefinition definition) {
    }
}