package com.lisheng.wudao;

import com.lisheng.wudao.attribute.ModAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.config.WudaoConfigFiles;
import com.lisheng.wudao.init.ModArmorMaterials;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.init.ModBlockEntities;
import com.lisheng.wudao.init.ModBlocks;
import com.lisheng.wudao.init.ModComponents;
import com.lisheng.wudao.init.ModCreativeTabs;
import com.lisheng.wudao.init.ModEntities;
import com.lisheng.wudao.init.ModFeatures;
import com.lisheng.wudao.init.ModItems;
import com.lisheng.wudao.init.ModMenus;
import com.lisheng.wudao.init.ModMobEffects;
import com.lisheng.wudao.jinqi.JinQiAbilityTable;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(WudaoMod.MOD_ID)
public final class WudaoMod {
    public static final String MOD_ID = "wudao";
    public static final Logger LOGGER = LoggerFactory.getLogger("Wudao");

    public WudaoMod(IEventBus modBus, ModContainer container) {
        ModBlocks.REGISTRY.register(modBus);
        ModBlockEntities.REGISTRY.register(modBus);
        ModArmorMaterials.REGISTRY.register(modBus);
        ModMobEffects.REGISTRY.register(modBus);
        ModItems.REGISTRY.register(modBus);
        ModCreativeTabs.REGISTRY.register(modBus);
        ModMenus.REGISTRY.register(modBus);
        ModFeatures.REGISTRY.register(modBus);
        ModEntities.REGISTRY.register(modBus);
        ModAttributes.REGISTRY.register(modBus);
        ModAttachments.REGISTRY.register(modBus);
        ModComponents.REGISTRY.register(modBus);
        WudaoConfig.register(container);
        modBus.addListener(JinQiAbilityTable::invalidateOnConfigReload);
        WudaoConfigFiles.initialize();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}