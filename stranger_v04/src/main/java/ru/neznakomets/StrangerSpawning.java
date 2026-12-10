package ru.neznakomets;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.WeakHashMap;

/** Появление Незнакомца через одну ночь, неподалёку от игрока. */
public final class StrangerSpawning {
    private static final Map<ServerLevel, Long> LAST_HANDLED_DAY = new WeakHashMap<>();

    private StrangerSpawning() {}

    public static void initialize() {
        ServerTickEvents.END_LEVEL_TICK.register(StrangerSpawning::onWorldTick);
    }

    private static void onWorldTick(ServerLevel world) {
        long time = world.getOverworldClockTime();
        long day = Math.floorDiv(time, 24_000L);
        long timeOfDay = Math.floorMod(time, 24_000L);

        // Незнакомец приходит только ночью и через одну ночь: в ночи с чётным номером дня.
        if (timeOfDay < 13_000L || timeOfDay > 23_000L || (day & 1L) != 0L) {
            return;
        }
        if (LAST_HANDLED_DAY.getOrDefault(world, -1L) == day) {
            return;
        }
        LAST_HANDLED_DAY.put(world, day);

        if (world.players().isEmpty()) {
            return;
        }

        // Выбираем игрока, который сейчас находится в обычном мире.
        ServerPlayer player = world.players().get(world.getRandom().nextInt(world.players().size()));
        if (player.isSpectator() || player.isCreative() && player.isSleeping()) {
            return;
        }

        // Не создаём второго Незнакомца, если предыдущий ещё рядом.
        if (!world.getEntitiesOfClass(StrangerEntity.class, player.getBoundingBox().inflate(48.0)).isEmpty()) {
            return;
        }

        for (int attempt = 0; attempt < 12; attempt++) {
            int dx = world.getRandom().nextInt(17) - 8;
            int dz = world.getRandom().nextInt(17) - 8;
            if (Math.abs(dx) + Math.abs(dz) < 6) continue;

            int x = player.blockPosition().getX() + dx;
            int z = player.blockPosition().getZ() + dz;
            int y = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos spawnPos = new BlockPos(x, y, z);

            if (!world.getBlockState(spawnPos).isAir()) continue;
            if (!world.getBlockState(spawnPos.below()).isSolid()) continue;

            StrangerEntity stranger = StrangerEntities.STRANGER.create(world, EntitySpawnReason.NATURAL);
            if (stranger == null) return;
            stranger.snapTo(x + 0.5, y, z + 0.5, world.getRandom().nextFloat() * 360.0F, 0.0F);
            world.addFreshEntity(stranger);
            StrangerMod.LOGGER.info("Незнакомец появился рядом с игроком {}", player.getGameProfile().name());
            return;
        }
    }
}
