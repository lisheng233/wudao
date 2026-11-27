package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.medicine.MedicineCauldronMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class MedicineCauldronScreen extends AbstractContainerScreen<MedicineCauldronMenu> {
    private static final ResourceLocation PANEL_TEXTURE =
            WudaoMod.id("textures/gui/alchemy_furnace_panel.png");
    private static final int INK = 0xFF33261A;
    private static final int INK_SOFT = 0xFF6B5840;
    private static final int SEAL = 0xFF8E2E24;
    private static final int GOLD = 0xFF8B5A1E;

    public MedicineCauldronScreen(MedicineCauldronMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = MedicineCauldronMenu.PANEL_WIDTH;
        this.imageHeight = MedicineCauldronMenu.PANEL_HEIGHT;
        this.inventoryLabelX = MedicineCauldronMenu.INVENTORY_X;
        this.inventoryLabelY = 99;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!menu.getCarried().isEmpty()) {
            return;
        }
        Slot hovered = slotUnderMouse(mouseX, mouseY);
        if (hovered == null || !hovered.hasItem()) {
            return;
        }
        ItemStack stack = hovered.getItem();
        graphics.renderTooltip(font, getTooltipFromContainerItem(stack), stack.getTooltipImage(),
                stack, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        // Tooltip is rendered explicitly after super.render; suppress the vanilla duplicate.
    }

    private @Nullable Slot slotUnderMouse(int mouseX, int mouseY) {
        for (Slot slot : menu.slots) {
            if (slot.isActive() && isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) {
                return slot;
            }
        }
        return null;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(PANEL_TEXTURE, leftPos, topPos, 0, 0.0F, 0.0F,
                imageWidth, imageHeight, imageWidth, imageHeight);
        int total = menu.getTotalTime();
        if (total > 0) {
            double ratio = Math.max(0.0D, Math.min(1.0D, menu.getProgress() / (double) total));
            int filled = (int) Math.round(MedicineCauldronMenu.PROGRESS_WIDTH * ratio);
            if (filled > 0) {
                int x = leftPos + MedicineCauldronMenu.PROGRESS_X;
                int y = topPos + MedicineCauldronMenu.PROGRESS_Y;
                graphics.fill(x, y, x + filled, y + MedicineCauldronMenu.PROGRESS_HEIGHT, SEAL);
                graphics.fill(x, y, x + filled, y + 1, GOLD);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 24, 9, INK, false);
        graphics.drawString(font, Component.translatable("wudao.medicine.herbs"),
                MedicineCauldronMenu.HERB_ORIGIN_X, 25, GOLD, false);
        graphics.drawString(font, Component.translatable("wudao.medicine.fuel"),
                MedicineCauldronMenu.FUEL_X, 36, INK_SOFT, false);
        graphics.drawString(font, Component.translatable("wudao.medicine.recipe"),
                MedicineCauldronMenu.RECIPE_X, 25, GOLD, false);
        graphics.drawString(font, Component.translatable("wudao.medicine.output"),
                MedicineCauldronMenu.OUTPUT_X, 55, INK_SOFT, false);
        graphics.drawString(font, Component.translatable("wudao.medicine.heat"),
                MedicineCauldronMenu.PROGRESS_X - 1, 39, INK_SOFT, false);
        graphics.drawString(font, playerInventoryTitle, MedicineCauldronMenu.INVENTORY_X, 99, INK_SOFT, false);

        int status = menu.getStatus();
        graphics.drawString(font, Component.translatable("wudao.medicine.status." + status),
                MedicineCauldronMenu.HERB_ORIGIN_X, 86, INK_SOFT, false);
        int total = menu.getTotalTime();
        if (total > 0) {
            int percent = (int) Math.min(100.0D, menu.getProgress() * 100.0D / total);
            graphics.drawString(font, percent + "%", MedicineCauldronMenu.RECIPE_X, 86, SEAL, false);
        }
    }
}