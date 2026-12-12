package com.lisheng.wudao.npc;

import com.lisheng.wudao.WudaoMod;
import com.lisheng.wudao.config.WudaoConfig;
import com.lisheng.wudao.init.ModEntities;
import com.lisheng.wudao.player.WudaoPlayerService;
import com.lisheng.wudao.realm.RealmTable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

@EventBusSubscriber(modid = WudaoMod.MOD_ID)
public final class NpcSpawner {
    private static final double SCAN_RADIUS = 48.0D;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!WudaoConfig.NPC_SPAWN_ENABLED.get()) {
            return;
        }
        int interval = WudaoConfig.NPC_SPAWN_INTERVAL_TICKS.get();
        if (interval <= 0 || player.tickCount % interval != 0) {
            return;
        }
        if (player.getRandom().nextDouble() > WudaoConfig.NPC_SPAWN_CHANCE.get()) {
            return;
        }

        ServerLevel level = player.serverLevel();
        List<AbstractMartialArtistEntity> nearby = level.getEntitiesOfClass(
                AbstractMartialArtistEntity.class, player.getBoundingBox().inflate(SCAN_RADIUS),
                AbstractMartialArtistEntity::isAlive);
        if (nearby.size() >= WudaoConfig.NPC_MAX_NEARBY.get()) {
            return;
        }

        RandomSource random = player.getRandom();
        boolean village = hasNearbyVillage(level, player);
        EntityType<? extends AbstractMartialArtistEntity> type = chooseType(level, random, village);
        BlockPos pos = findSpawnPos(level, player, random);
        if (pos == null) {
            return;
        }

        AbstractMartialArtistEntity npc = type.create(level);
        if (npc == null) {
            return;
        }
        npc.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                random.nextFloat() * 360.0F, 0.0F);
        npc.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        int playerRealm = WudaoPlayerService.data(player).getRealmStage();
        npc.setRealm(RealmTable.clamp(playerRealm + random.nextInt(7) - 3));
        level.addFreshEntity(npc);
    }

    private static boolean hasNearbyVillage(ServerLevel level, ServerPlayer player) {
        return !level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(SCAN_RADIUS),
                villager -> villager.isAlive() && !villager.isBaby()).isEmpty();
    }

    private static EntityType<? extends AbstractMartialArtistEntity> chooseType(
            ServerLevel level, RandomSource random, boolean village) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return ModEntities.WANDERER.get();
        }
        double wandererChance = village
                ? WudaoConfig.NPC_WANDERER_VILLAGE_CHANCE.get()
                : WudaoConfig.NPC_WANDERER_WILD_CHANCE.get();
        if (random.nextDouble() < wandererChance) {
            return ModEntities.WANDERER.get();
        }
        return ModEntities.BANDIT.get();
    }

    private static BlockPos findSpawnPos(ServerLevel level, ServerPlayer player, RandomSource random) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 12.0D + random.nextDouble() * 12.0D;
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())
                    && level.getBlockState(pos.below()).isSolid()) {
                return pos;
            }
        }
        return null;
    }

    private NpcSpawner() {
    }
}