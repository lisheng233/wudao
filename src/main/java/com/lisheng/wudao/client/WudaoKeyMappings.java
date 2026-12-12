package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = WudaoMod.MOD_ID, value = Dist.CLIENT)
public final class WudaoKeyMappings {
    public static final String CATEGORY = "key.categories.wudao";
    public static final KeyMapping MEDITATE =
            new KeyMapping("key.wudao.meditate", GLFW.GLFW_KEY_M, CATEGORY);
    public static final KeyMapping BREAKTHROUGH =
            new KeyMapping("key.wudao.breakthrough", GLFW.GLFW_KEY_B, CATEGORY);
    public static final KeyMapping CHARACTER =
            new KeyMapping("key.wudao.character", GLFW.GLFW_KEY_K, CATEGORY);
    public static final KeyMapping MARTIAL =
            new KeyMapping("key.wudao.martial", GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping JINQI_SHIELD =
            new KeyMapping("key.wudao.jinqi_shield", GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping JINQI_INFUSION =
            new KeyMapping("key.wudao.jinqi_infusion", GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping HUD =
            new KeyMapping("key.wudao.hud", GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyMapping BLOCK =
            new KeyMapping("key.wudao.block", InputConstants.Type.MOUSE,
                    GLFW.GLFW_MOUSE_BUTTON_4, CATEGORY);

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(MEDITATE);
        event.register(BREAKTHROUGH);
        event.register(CHARACTER);
        event.register(MARTIAL);
        event.register(JINQI_SHIELD);
        event.register(JINQI_INFUSION);
        event.register(HUD);
        event.register(BLOCK);
    }

    private WudaoKeyMappings() {
    }
}
