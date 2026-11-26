package com.lisheng.wudao.client;

import com.lisheng.wudao.medicine.MedicineCauldronMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class MedicineCauldronScreen extends AbstractContainerScreen<MedicineCauldronMenu> {
    private static final int PANEL_BG = 0xF0181C24;
    private static final int BORDER = 0xFFFFD700;
    private static final int SLOT_BG = 0xFF3A3A3A;

    public MedicineCauldronScreen(MedicineCauldronMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 210;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 96;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, PANEL_BG);
        graphics.fill(x, y, x + imageWidth, y + 1, BORDER);
        graphics.fill(x, y + imageHeight - 1, x + imageWidth, y + imageHeight, BORDER);
        graphics.fill(x, y, x + 1, y + imageHeight, BORDER);
        graphics.fill(x + imageWidth - 1, y, x + imageWidth, y + imageHeight, BORDER);

        for (Slot slot : menu.slots) {
            int sx = x + slot.x;
            int sy = y + slot.y;
            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF000000);
            graphics.fill(sx, sy, sx + 16, sy + 16, SLOT_BG);
        }

        graphics.fill(x + 80, y + 70, x + 130, y + 74, 0xFF2A2A2A);
        int total = menu.getTotalTime();
        if (total > 0) {
            double ratio = Math.max(0.0D, Math.min(1.0D, menu.getProgress() / (double) total));
            graphics.fill(x + 80, y + 70, x + 80 + (int) (50 * ratio), y + 74, 0xFF5AB0FF);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 6, BORDER, false);
        graphics.drawString(font, playerInventoryTitle, 8, 96, 0xFFAAAAAA, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int status = menu.getStatus();
        graphics.drawString(font, Component.translatable("wudao.medicine.status." + status).getString(),
                leftPos + 20, topPos + 86, 0xFFAAAAAA, false);
        int total = menu.getTotalTime();
        if (total > 0) {
            int percent = (int) Math.min(100.0D, menu.getProgress() * 100.0D / total);
            graphics.drawString(font, percent + "%", leftPos + 150, topPos + 86, 0xFF66B8FF, false);
        }
    }
}