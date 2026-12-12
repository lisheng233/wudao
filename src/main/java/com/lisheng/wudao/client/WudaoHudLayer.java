package com.lisheng.wudao.client;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.attribute.WudaoAttributes;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.config.HudAnchor;
import com.lisheng.wudao.gongfa.GongfaCatalog;
import com.lisheng.wudao.gongfa.GongfaDefinition;
import com.lisheng.wudao.init.ModAttachments;
import com.lisheng.wudao.player.PlayerWudaoData;
import com.lisheng.wudao.realm.RealmAttributeTable;
import com.lisheng.wudao.realm.RealmIdentity;
import com.lisheng.wudao.realm.RealmTable;
import com.lisheng.wudao.util.WudaoNumbers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Objects;
import java.util.UUID;

@EventBusSubscriber(modid = WudaoMod.MOD_ID, value = Dist.CLIENT)
public final class WudaoHudLayer {
    private static final int BAR_WIDTH = 110;
    private static final int BAR_HEIGHT = 10;
    private static final int LINE_HEIGHT = 12;
    private static final int HUD_WIDTH = 150;
    private static final int HUD_HEIGHT = 46;

    private static final int NEILI_COLOR = 0xFF2E86DE;
    private static final int CULTIVATION_COLOR = 0xFFD4A017;
    private static final int MEDITATING_COLOR = 0xFF66E0FF;
    private static final int SHIELD_COLOR = 0xFF66E0FF;
    private static final int INFUSION_COLOR = 0xFFBA68C8;
    private static final int MARTIAL_COLOR = 0xFFBA68C8;

    private static HudText cachedText;
    private static UUID cachedPlayer;
    private static int cachedTick = Integer.MIN_VALUE;
    private static int cachedState;
    private static boolean hidden;

    public static void toggleHidden() {
        hidden = !hidden;
    }

    public static boolean isHidden() {
        return hidden;
    }

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, WudaoMod.id("hud"),
                (graphics, delta) -> render(graphics));
    }

    private static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || hidden
                || !WudaoConfig.HUD_ENABLED.get()) {
            return;
        }

        PlayerWudaoData data = player.getData(ModAttachments.PLAYER_DATA);
        int stage = RealmTable.clamp(data.getRealmStage());
        RealmIdentity identity = RealmTable.identity(stage);

        double scale = WudaoConfig.HUD_SCALE.get();
        double opacity = WudaoConfig.HUD_OPACITY.get();
        int offsetX = WudaoConfig.HUD_OFFSET_X.get();
        int offsetY = WudaoConfig.HUD_OFFSET_Y.get();
        int width = (int) Math.ceil(HUD_WIDTH * scale);
        int height = (int) Math.ceil(HUD_HEIGHT * scale);
        HudAnchor anchor = WudaoConfig.HUD_ANCHOR.get();
        int x = switch (anchor) {
            case TOP_LEFT, BOTTOM_LEFT -> offsetX;
            case TOP_RIGHT, BOTTOM_RIGHT -> graphics.guiWidth() - offsetX - width;
        };
        int y = switch (anchor) {
            case TOP_LEFT, TOP_RIGHT -> offsetY;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> graphics.guiHeight() - offsetY - height;
        };

        HudText text = text(player, data, identity);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0D);
        graphics.pose().scale((float) scale, (float) scale, 1.0F);
        renderContent(graphics, minecraft, text, data, opacity);
        graphics.pose().popPose();
    }

    private static HudText text(LocalPlayer player, PlayerWudaoData data, RealmIdentity identity) {
        int tick = player.tickCount;
        int state = Objects.hash(data.isMeditating(), data.isJinQiShieldActive(),
                data.isJinQiInfusionActive(), data.getSelectedMartialId(),
                data.getMartialCooldown() / 20);
        if (cachedText != null
                && player.getUUID().equals(cachedPlayer)
                && state == cachedState
                && tick >= cachedTick
                && tick - cachedTick < 5) {
            return cachedText;
        }

        double neiliMax = neiliMax(player);
        String realm = identity.displayName().getString();
        String meditating = data.isMeditating()
                ? Component.translatable("wudao.hud.meditating").getString() : null;
        String shield = data.isJinQiShieldActive()
                ? Component.translatable("wudao.hud.jinqi_shield").getString() : null;
        String infusion = data.isJinQiInfusionActive()
                ? Component.translatable("wudao.hud.jinqi_infusion").getString() : null;
        String neili = Component.translatable("wudao.hud.neili",
                WudaoNumbers.format(data.getNeili()),
                WudaoNumbers.format(neiliMax)).getString();
        String cultivation = Component.translatable("wudao.hud.cultivation",
                WudaoNumbers.format(data.getCultivation()),
                WudaoNumbers.format(data.getCultivationRequired())).getString();
        ResourceLocation selected = data.getSelectedMartialId();
        String martial;
        if (selected == null) {
            martial = Component.translatable("wudao.hud.martial.none").getString();
        } else {
            GongfaDefinition definition = GongfaCatalog.get(selected);
            String name = definition != null
                    ? Component.translatable(definition.nameKey()).getString()
                    : selected.toString();
            int cooldown = (int) Math.ceil(data.getMartialCooldown() / 20.0D);
            String cooldownText = cooldown > 0
                    ? cooldown + "s"
                    : Component.translatable("wudao.hud.ready").getString();
            martial = Component.translatable("wudao.hud.martial", name, cooldownText).getString();
        }

        cachedText = new HudText(identity, realm, meditating, shield, infusion,
                neili, cultivation, martial, neiliMax);
        cachedPlayer = player.getUUID();
        cachedTick = tick;
        cachedState = state;
        return cachedText;
    }

    private static double neiliMax(LocalPlayer player) {
        double value = WudaoAttributes.getNeiliMax(player);
        return value > 0.0D ? value
                : RealmAttributeTable.value("neili_max", player.getData(ModAttachments.PLAYER_DATA).getRealmStage());
    }

    private static void renderContent(GuiGraphics graphics, Minecraft minecraft, HudText text,
                                      PlayerWudaoData data, double opacity) {
        int x = 0;
        int y = 0;
        RealmIdentity identity = text.identity();
        graphics.drawString(minecraft.font, text.realm(), x, y,
                alpha(identity.tier().color(), opacity), true);
        int realmHintX = x + minecraft.font.width(text.realm()) + 6;
        if (text.meditating() != null) {
            graphics.drawString(minecraft.font, text.meditating(), realmHintX, y,
                    alpha(MEDITATING_COLOR, opacity), true);
            realmHintX += minecraft.font.width(text.meditating()) + 6;
        }
        if (text.shield() != null) {
            graphics.drawString(minecraft.font, text.shield(), realmHintX, y,
                    alpha(SHIELD_COLOR, opacity), true);
            realmHintX += minecraft.font.width(text.shield()) + 6;
        }
        if (text.infusion() != null) {
            graphics.drawString(minecraft.font, text.infusion(), realmHintX, y,
                    alpha(INFUSION_COLOR, opacity), true);
        }

        y += LINE_HEIGHT;
        drawBar(graphics, minecraft.font, x, y, text.neili(),
                data.getNeili(), text.neiliMax(), alpha(NEILI_COLOR, opacity), opacity);

        y += LINE_HEIGHT;
        drawBar(graphics, minecraft.font, x, y, text.cultivation(),
                data.getCultivation(), data.getCultivationRequired(),
                alpha(CULTIVATION_COLOR, opacity), opacity);

        y += LINE_HEIGHT;
        graphics.drawString(minecraft.font, text.martial(), x, y,
                alpha(MARTIAL_COLOR, opacity), true);
    }

    private record HudText(RealmIdentity identity, String realm, String meditating, String shield,
                           String infusion, String neili, String cultivation, String martial,
                           double neiliMax) {
    }

    private static void drawBar(GuiGraphics graphics, Font font, int x, int y, String text,
                                double current, double max, int color, double opacity) {
        if (max <= 0.0D) {
            max = 1.0D;
        }
        double ratio = Math.max(0.0D, Math.min(1.0D, current / max));

        graphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, alpha(0xFF000000, opacity));
        graphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, alpha(0xB0000000, opacity));

        int filled = (int) (BAR_WIDTH * ratio);
        graphics.fill(x, y, x + filled, y + BAR_HEIGHT, color);
        graphics.fill(x, y, x + filled, y + BAR_HEIGHT / 2, alpha(0x30FFFFFF, opacity));

        int textWidth = font.width(text);
        graphics.drawString(font, text, x + (BAR_WIDTH - textWidth) / 2, y + (BAR_HEIGHT - 8) / 2,
                alpha(0xFFFFFFFF, opacity), true);
    }

    private static int alpha(int color, double opacity) {
        int alpha = (int) Math.round(((color >>> 24) & 0xFF) * Math.max(0.0D, Math.min(1.0D, opacity)));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private WudaoHudLayer() {
    }
}