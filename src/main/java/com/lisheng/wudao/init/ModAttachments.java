package com.lisheng.wudao.init;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.player.PlayerWudaoData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> REGISTRY =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, WudaoMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerWudaoData>> PLAYER_DATA =
            REGISTRY.register("player_data", () -> AttachmentType.builder(PlayerWudaoData::new)
                    .serialize(PlayerWudaoData.CODEC)
                    .sync((holder, player) -> holder == player, PlayerWudaoData.STREAM_CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {
    }
}