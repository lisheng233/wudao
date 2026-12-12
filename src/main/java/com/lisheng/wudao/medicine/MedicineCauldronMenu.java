package com.lisheng.wudao.medicine;

import com.lisheng.wudao.herb.HerbItem;
import com.lisheng.wudao.init.ModBlocks;
import com.lisheng.wudao.init.ModMenus;
import com.lisheng.wudao.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class MedicineCauldronMenu extends AbstractContainerMenu {
    public static final int PANEL_WIDTH = 208;
    public static final int PANEL_HEIGHT = 218;
    public static final int HERB_ORIGIN_X = 28;
    public static final int HERB_ORIGIN_Y = 36;
    public static final int HERB_STEP = 22;
    public static final int FUEL_X = 86;
    public static final int FUEL_Y = 47;
    public static final int RECIPE_X = 156;
    public static final int RECIPE_Y = 36;
    public static final int OUTPUT_X = 156;
    public static final int OUTPUT_Y = 66;
    public static final int INVENTORY_X = 28;
    public static final int INVENTORY_Y = 120;
    public static final int HOTBAR_Y = 178;
    public static final int PROGRESS_X = 113;
    public static final int PROGRESS_Y = 52;
    public static final int PROGRESS_WIDTH = 37;
    public static final int PROGRESS_HEIGHT = 5;

    private final MedicineCauldronBlockEntity cauldron;
    private final ContainerData data;

    public MedicineCauldronMenu(int id, Inventory playerInventory, MedicineCauldronBlockEntity cauldron) {
        super(ModMenus.ALCHEMY_FURNACE.get(), id);
        this.cauldron = cauldron;
        this.data = cauldron;

        for (int i = 0; i < MedicineCauldronBlockEntity.HERB_SLOTS; i++) {
            int slot = i;
            int x = HERB_ORIGIN_X + (i % 2) * HERB_STEP;
            int y = HERB_ORIGIN_Y + (i / 2) * HERB_STEP;
            addSlot(new Slot(cauldron, i, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return cauldron.canPlaceItem(slot, stack);
                }

                @Override
                public boolean mayPickup(Player player) {
                    return !cauldron.isCrafting();
                }
            });
        }

        addSlot(new Slot(cauldron, MedicineCauldronBlockEntity.FUEL_SLOT, FUEL_X, FUEL_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return cauldron.canPlaceItem(MedicineCauldronBlockEntity.FUEL_SLOT, stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return !cauldron.isCrafting();
            }
        });

        addSlot(new Slot(cauldron, MedicineCauldronBlockEntity.OUTPUT_SLOT, OUTPUT_X, OUTPUT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addSlot(new Slot(cauldron, MedicineCauldronBlockEntity.RECIPE_SLOT, RECIPE_X, RECIPE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return cauldron.canPlaceItem(MedicineCauldronBlockEntity.RECIPE_SLOT, stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return !cauldron.isCrafting();
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        INVENTORY_X + col * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, INVENTORY_X + col * 18, HOTBAR_Y));
        }

        addDataSlots(data);
    }

    public MedicineCauldronMenu(int id, Inventory playerInventory, FriendlyByteBuf buffer) {
        this(id, playerInventory, resolve(playerInventory, buffer.readBlockPos()));
    }

    private static MedicineCauldronBlockEntity resolve(Inventory inventory, BlockPos pos) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
        if (blockEntity instanceof MedicineCauldronBlockEntity cauldron) {
            return cauldron;
        }
        return new MedicineCauldronBlockEntity(pos, ModBlocks.ALCHEMY_FURNACE.get().defaultBlockState());
    }

    @Override
    public boolean stillValid(Player player) {
        return cauldron.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < MedicineCauldronBlockEntity.SLOT_COUNT) {
            if (!moveItemStackTo(stack, MedicineCauldronBlockEntity.SLOT_COUNT, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof HerbItem) {
            if (!moveItemStackTo(stack, 0, MedicineCauldronBlockEntity.HERB_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(ModTags.Items.MEDICINE_FUEL)) {
            if (!moveItemStackTo(stack, MedicineCauldronBlockEntity.FUEL_SLOT,
                    MedicineCauldronBlockEntity.FUEL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof DanFangItem) {
            if (!moveItemStackTo(stack, MedicineCauldronBlockEntity.RECIPE_SLOT,
                    MedicineCauldronBlockEntity.RECIPE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getTotalTime() {
        return data.get(1);
    }

    public int getStatus() {
        return data.get(2);
    }
}