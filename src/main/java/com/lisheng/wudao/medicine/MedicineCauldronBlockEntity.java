package com.lisheng.wudao.medicine;

import com.lisheng.wudao.herb.HerbItem;
import com.lisheng.wudao.init.ModBlockEntities;
import com.lisheng.wudao.init.ModItems;
import com.lisheng.wudao.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class MedicineCauldronBlockEntity extends BlockEntity implements Container, ContainerData {
    public static final int HERB_SLOTS = 4;
    public static final int FUEL_SLOT = 4;
    public static final int OUTPUT_SLOT = 5;
    public static final int RECIPE_SLOT = 6;
    public static final int SLOT_COUNT = 7;

    public static final int STATUS_IDLE = 0;
    public static final int STATUS_NO_RECIPE = 1;
    public static final int STATUS_YEARS_TOO_LOW = 2;
    public static final int STATUS_NEED_FUEL = 3;
    public static final int STATUS_CRAFTING = 4;
    public static final int STATUS_OUTPUT_FULL = 5;
    public static final int STATUS_NEED_RECIPE = 6;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int progress;
    private int totalTime;
    private int status = STATUS_IDLE;
    private String recipeId = "";
    private int quality;
    private int minExcess;
    private double failureChance;
    private boolean recipeDirty = true;
    private MedicineRecipeTable.Match cachedMatch;
    private int cachedRecipeVersion = -1;

    public MedicineCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALCHEMY_FURNACE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MedicineCauldronBlockEntity cauldron) {
        if (level.isClientSide) {
            return;
        }
        if (cauldron.progress > 0) {
            cauldron.tickCrafting(level);
        } else {
            cauldron.tickIdle(level);
        }
    }

    private void tickIdle(Level level) {
        int recipeVersion = MedicineRecipeTable.version();
        if (cachedRecipeVersion != recipeVersion) {
            cachedRecipeVersion = recipeVersion;
            cachedMatch = null;
            recipeDirty = true;
        }
        if (!items.get(OUTPUT_SLOT).isEmpty()) {
            setStatus(STATUS_OUTPUT_FULL);
            return;
        }

        ItemStack formula = items.get(RECIPE_SLOT);
        if (formula.isEmpty()) {
            setStatus(hasAnyHerb() ? STATUS_NEED_RECIPE : STATUS_IDLE);
            return;
        }
        if (!(formula.getItem() instanceof DanFangItem danFang)) {
            setStatus(STATUS_NO_RECIPE);
            return;
        }
        MedicineRecipe selected = danFang.recipe();
        if (selected == null) {
            setStatus(STATUS_NO_RECIPE);
            return;
        }

        if (recipeDirty) {
            cachedMatch = MedicineRecipeTable.match(herbStacks(), selected);
            recipeDirty = false;
        }
        MedicineRecipeTable.Match match = cachedMatch;
        if (match == null) {
            recipeDirty = true;
            setStatus(STATUS_NO_RECIPE);
            return;
        }
        if (match.recipe() == null) {
            boolean hasHerbs = hasAnyHerb();
            setStatus(match.yearsTooLow() ? STATUS_YEARS_TOO_LOW : hasHerbs ? STATUS_NO_RECIPE : STATUS_IDLE);
            return;
        }

        ItemStack fuel = items.get(FUEL_SLOT);
        if (fuel.isEmpty() || !fuel.is(ModTags.Items.MEDICINE_FUEL)) {
            setStatus(STATUS_NEED_FUEL);
            return;
        }

        fuel.shrink(1);
        if (fuel.isEmpty()) {
            items.set(FUEL_SLOT, ItemStack.EMPTY);
        }
        recipeDirty = true;
        recipeId = match.recipe().id().toString();
        totalTime = match.recipe().time();
        progress = 1;
        quality = match.quality();
        minExcess = match.minExcess();
        failureChance = match.recipe().failureChanceFor(match.minExcess());
        setStatus(STATUS_CRAFTING);
        setChanged();
    }

    private void tickCrafting(Level level) {
        MedicineRecipe recipe = currentRecipe();
        if (recipe == null) {
            resetCraft();
            setStatus(STATUS_NO_RECIPE);
            return;
        }
        if (progress < totalTime) {
            progress++;
            if (progress % 10 == 0) {
                setChanged();
            }
            setStatus(STATUS_CRAFTING);
            return;
        }

        MedicineRecipeTable.Match match = MedicineRecipeTable.match(herbStacks(), recipe);
        ItemStack formula = items.get(RECIPE_SLOT);
        if (formula.isEmpty()) {
            resetCraft();
            setStatus(STATUS_NEED_RECIPE);
            return;
        }
        if (!(formula.getItem() instanceof DanFangItem danFang)
                || danFang.recipe() == null
                || !danFang.recipe().id().equals(recipe.id())
                || match.recipe() == null
                || !match.recipe().id().equals(recipe.id())) {
            resetCraft();
            setStatus(STATUS_NO_RECIPE);
            return;
        }

        boolean failed = level.getRandom().nextDouble() < failureChance;
        ItemStack output = failed ? new ItemStack(ModItems.MEDICINE_SLAG.get()) : recipe.createOutput(quality);
        ItemStack existing = items.get(OUTPUT_SLOT);
        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(existing, output)
                    || existing.getCount() + output.getCount() > existing.getMaxStackSize()) {
                setStatus(STATUS_OUTPUT_FULL);
                return;
            }
            existing.grow(output.getCount());
        } else {
            items.set(OUTPUT_SLOT, output.copy());
        }

        for (int slot : match.slots()) {
            ItemStack herb = items.get(slot);
            if (!herb.isEmpty()) {
                herb.shrink(1);
                if (herb.isEmpty()) {
                    items.set(slot, ItemStack.EMPTY);
                }
            }
        }

        recipeDirty = true;
        resetCraft();
        setStatus(STATUS_IDLE);
        setChanged();
    }

    private boolean hasAnyHerb() {
        for (int i = 0; i < HERB_SLOTS; i++) {
            if (!items.get(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private ItemStack[] herbStacks() {
        return new ItemStack[]{
                items.get(0), items.get(1), items.get(2), items.get(3)
        };
    }

    private @Nullable MedicineRecipe currentRecipe() {
        ResourceLocation id = ResourceLocation.tryParse(recipeId);
        return id == null ? null : MedicineRecipeTable.get(id);
    }

    private void resetCraft() {
        progress = 0;
        totalTime = 0;
        recipeId = "";
        quality = 0;
        minExcess = 0;
        failureChance = 0.0D;
    }

    public boolean isCrafting() {
        return progress > 0;
    }

    public int getStatus() {
        return status;
    }

    private void setStatus(int status) {
        if (this.status != status) {
            this.status = status;
            setChanged();
        }
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < SLOT_COUNT ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = getItem(slot);
        if (stack.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack split = stack.split(amount);
        if (stack.isEmpty()) {
            items.set(slot, ItemStack.EMPTY);
        }
        recipeDirty = true;
        setChanged();
        return split;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = items.get(slot);
        items.set(slot, ItemStack.EMPTY);
        recipeDirty = true;
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        recipeDirty = true;
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return level != null
                && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D,
                worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void clearContent() {
        items.clear();
        recipeDirty = true;
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (isCrafting()) {
            return false;
        }
        if (slot >= 0 && slot < HERB_SLOTS) {
            return stack.getItem() instanceof HerbItem;
        }
        if (slot == FUEL_SLOT) {
            return stack.is(ModTags.Items.MEDICINE_FUEL);
        }
        if (slot == RECIPE_SLOT) {
            return stack.getItem() instanceof DanFangItem;
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        ContainerHelper.saveAllItems(tag, items, provider);
        tag.putInt("Progress", progress);
        tag.putInt("TotalTime", totalTime);
        tag.putInt("Status", status);
        tag.putString("Recipe", recipeId);
        tag.putInt("Quality", quality);
        tag.putInt("MinExcess", minExcess);
        tag.putDouble("FailureChance", failureChance);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, provider);
        recipeDirty = true;
        cachedMatch = null;
        progress = tag.getInt("Progress");
        totalTime = tag.getInt("TotalTime");
        status = tag.getInt("Status");
        recipeId = tag.getString("Recipe");
        quality = tag.getInt("Quality");
        minExcess = tag.getInt("MinExcess");
        failureChance = tag.getDouble("FailureChance");
        if (progress > 0 && currentRecipe() == null) {
            resetCraft();
            status = STATUS_IDLE;
        }
    }

    @Override
    public int get(int index) {
        return switch (index) {
            case 0 -> progress;
            case 1 -> totalTime;
            case 2 -> status;
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
        switch (index) {
            case 0 -> progress = value;
            case 1 -> totalTime = value;
            case 2 -> status = value;
            default -> {
            }
        }
    }

    @Override
    public int getCount() {
        return 3;
    }

    public Component getDisplayName() {
        return Component.translatable("container.wudao.alchemy_furnace");
    }
}