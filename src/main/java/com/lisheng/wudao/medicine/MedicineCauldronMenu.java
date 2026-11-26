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
    private final MedicineCauldronBlockEntity cauldron;
    private final ContainerData data;

    public MedicineCauldronMenu(int id, Inventory playerInventory, MedicineCauldronBlockEntity cauldron) {
        super(ModMenus.MEDICINE_CAULDRON.get(), id);
        this.cauldron = cauldron;
        this.data = cauldron;

        for (int i = 0; i < MedicineCauldronBlockEntity.HERB_SLOTS; i++) {
            int slot = i;
            int x = 30 + i * 20;
            addSlot(new Slot(cauldron, i, x, 22) {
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

        addSlot(new Slot(cauldron, MedicineCauldronBlockEntity.FUEL_SLOT, 50, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return cauldron.canPlaceItem(MedicineCauldronBlockEntity.FUEL_SLOT, stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return !cauldron.isCrafting();
            }
        });

        addSlot(new Slot(cauldron, MedicineCauldronBlockEntity.OUTPUT_SLOT, 145, 58) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 19 + col * 18, 110 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 19 + col * 18, 168));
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
        return new MedicineCauldronBlockEntity(pos, ModBlocks.MEDICINE_CAULDRON.get().defaultBlockState());
    }

    @Override
    public boolean stillValid(Player player) {
        return cauldron.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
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