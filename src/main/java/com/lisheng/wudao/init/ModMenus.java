package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.medicine.MedicineCauldronMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> REGISTRY =
            DeferredRegister.create(Registries.MENU, WudaoMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<MedicineCauldronMenu>> MEDICINE_CAULDRON =
            REGISTRY.register("medicine_cauldron", () -> IMenuTypeExtension.create(
                    (id, inventory, buffer) -> new MedicineCauldronMenu(id, inventory, buffer)));

    private ModMenus() {
    }
}