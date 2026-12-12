package com.lisheng.wudao.weapon;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public final class EquipmentDataListener extends SimpleJsonResourceReloadListener {
    public EquipmentDataListener() {
        super(new Gson(), "wudao");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager,
                         ProfilerFiller profiler) {
        WeaponTable.load(object);
        ArmorTable.load(object);
    }
}
