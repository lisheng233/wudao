package com.lisheng.wudao.client;

import net.minecraft.client.Minecraft;

public final class GuideClient {
    public static void open(int page) {
        Minecraft.getInstance().setScreen(new WudaoGuideScreen(page));
    }

    private GuideClient() {
    }
}