package com.lisheng.wudao.martial;

import com.lisheng.wudao.WudaoMod;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class MartialIds {
    public static final ResourceLocation BENG_QUAN = WudaoMod.id("beng_quan");
    public static final ResourceLocation SAO_TUI = WudaoMod.id("sao_tui");
    public static final ResourceLocation CUN_JIN = WudaoMod.id("cun_jin");
    public static final ResourceLocation TAIJI_TUI = WudaoMod.id("taiji_tui");
    public static final ResourceLocation KAISHAN_SHI = WudaoMod.id("kaishan_shi");
    public static final ResourceLocation HENGSAO_QIANJUN = WudaoMod.id("hengsao_qianjun");
    public static final ResourceLocation XUANFENG_ZHAN = WudaoMod.id("xuanfeng_zhan");
    public static final ResourceLocation PISHAN_FU = WudaoMod.id("pishan_fu");
    public static final ResourceLocation LIUYUN_JIAN = WudaoMod.id("liuyun_jian");
    public static final ResourceLocation XUNLEI_CI = WudaoMod.id("xunlei_ci");
    public static final ResourceLocation ZHUIFENG_JIAN = WudaoMod.id("zhuifeng_jian");
    public static final ResourceLocation WANJIAN_GUIZONG = WudaoMod.id("wanjian_guizong");
    public static final ResourceLocation CHUANYUN_JIAN = WudaoMod.id("chuanyun_jian");
    public static final ResourceLocation LIANZHU_JIAN = WudaoMod.id("lianzhu_jian");
    public static final ResourceLocation POJIA_JIAN = WudaoMod.id("pojia_jian");
    public static final ResourceLocation LIUXING_GANGYUE = WudaoMod.id("liuxing_gangyue");
    public static final ResourceLocation JIAOLONG_CHUHAI = WudaoMod.id("jiaolong_chuhai");
    public static final ResourceLocation BENGSHAN_CHUI = WudaoMod.id("bengshan_chui");

    private static final ResourceLocation FUHU_QUAN = WudaoMod.id("fuhu_quan");
    private static final ResourceLocation SUIGU_TUI = WudaoMod.id("suigu_tui");
    private static final ResourceLocation TIESHAN_KAO = WudaoMod.id("tieshan_kao");
    private static final ResourceLocation JINGANG_ZHANG = WudaoMod.id("jingang_zhang");
    private static final ResourceLocation ZHENYUE_ZHANG = WudaoMod.id("zhenyue_zhang");
    private static final ResourceLocation HUNDUN_YIJIAN = WudaoMod.id("hundun_yijian");
    private static final ResourceLocation JINTIAN_SHERI = WudaoMod.id("jintian_sheri");
    private static final ResourceLocation LONGXIANG_BANRUO_ZHANG =
            WudaoMod.id("longxiang_banruo_zhang");

    public static final List<ResourceLocation> BUILTIN = List.of(
            BENG_QUAN, SAO_TUI, CUN_JIN, TAIJI_TUI, FUHU_QUAN, SUIGU_TUI,
            TIESHAN_KAO, JINGANG_ZHANG, ZHENYUE_ZHANG,
            KAISHAN_SHI, HENGSAO_QIANJUN, XUANFENG_ZHAN, PISHAN_FU,
            LIUYUN_JIAN, XUNLEI_CI, ZHUIFENG_JIAN, WANJIAN_GUIZONG,
            CHUANYUN_JIAN, LIANZHU_JIAN, POJIA_JIAN, LIUXING_GANGYUE,
            JIAOLONG_CHUHAI, BENGSHAN_CHUI, HUNDUN_YIJIAN, JINTIAN_SHERI,
            LONGXIANG_BANRUO_ZHANG);

    private MartialIds() {
    }
}
