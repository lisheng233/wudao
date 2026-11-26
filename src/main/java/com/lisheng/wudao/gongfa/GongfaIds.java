package com.lisheng.wudao.gongfa;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class GongfaIds {
    public static final ResourceLocation TUNA_JING = WudaoMod.id("tuna_jing");
    public static final ResourceLocation DUANTI_JUE = WudaoMod.id("duanti_jue");
    public static final ResourceLocation GUIXI_GONG = WudaoMod.id("guixi_gong");
    public static final ResourceLocation JINGANG_BUSUI = WudaoMod.id("jingang_busui");
    public static final ResourceLocation CHUNYANG_GONG = WudaoMod.id("chunyang_gong");
    public static final ResourceLocation TAIXU_ZHENJING = WudaoMod.id("taixu_zhenjing");
    public static final ResourceLocation ZHOUTIAN_GONG = WudaoMod.id("zhoutian_gong");
    public static final ResourceLocation TIEBU_SHAN = WudaoMod.id("tiebu_shan");
    public static final ResourceLocation JINZHONG_ZHAO = WudaoMod.id("jinzhong_zhao");
    public static final ResourceLocation XISUI_JING = WudaoMod.id("xisui_jing");

    public static final List<ResourceLocation> BUILTIN =
            List.of(TUNA_JING, DUANTI_JUE, GUIXI_GONG, JINGANG_BUSUI, CHUNYANG_GONG,
                    TAIXU_ZHENJING, ZHOUTIAN_GONG, TIEBU_SHAN, JINZHONG_ZHAO, XISUI_JING);

    private GongfaIds() {
    }
}