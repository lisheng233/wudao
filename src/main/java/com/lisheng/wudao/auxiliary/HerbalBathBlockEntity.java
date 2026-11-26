package com.lisheng.wudao.auxiliary;

import com.lisheng.wudao.herb.HerbSpecies;
import com.lisheng.wudao.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class HerbalBathBlockEntity extends BlockEntity {
    private static final String TAG_HERBS = "Herbs";
    private static final String TAG_SPECIES = "Species";
    private static final String TAG_YEARS = "Years";

    private final List<HerbEntry> herbs = new ArrayList<>();

    public HerbalBathBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HERBAL_BATH.get(), pos, state);
    }

    public void addHerb(HerbSpecies species, int years) {
        herbs.add(new HerbEntry(species, Math.max(1, years)));
        setChanged();
    }

    public int count() {
        return herbs.size();
    }

    public int totalYears() {
        int total = 0;
        for (HerbEntry entry : herbs) {
            total += entry.years();
        }
        return total;
    }

    public List<HerbEntry> herbs() {
        return List.copyOf(herbs);
    }

    public void clearHerbs() {
        if (!herbs.isEmpty()) {
            herbs.clear();
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        ListTag list = new ListTag();
        for (HerbEntry entry : herbs) {
            CompoundTag herb = new CompoundTag();
            herb.putString(TAG_SPECIES, entry.species().id());
            herb.putInt(TAG_YEARS, entry.years());
            list.add(herb);
        }
        tag.put(TAG_HERBS, list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        herbs.clear();
        ListTag list = tag.getList(TAG_HERBS, CompoundTag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag herb = list.getCompound(i);
            HerbSpecies species = HerbSpecies.byId(herb.getString(TAG_SPECIES));
            if (species != null) {
                herbs.add(new HerbEntry(species, Math.max(1, herb.getInt(TAG_YEARS))));
            }
        }
    }

    public record HerbEntry(HerbSpecies species, int years) {
    }
}