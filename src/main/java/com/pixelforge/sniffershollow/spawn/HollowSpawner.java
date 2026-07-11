package com.pixelforge.sniffershollow.spawn;

import com.pixelforge.sniffershollow.SniffersHollow;
import com.pixelforge.sniffershollow.config.HollowConfig;
import com.pixelforge.sniffershollow.entity.HollowSnifferEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;

import java.util.List;

public class HollowSpawner {
    private static int cooldown = 0;

    public static void tick(ServerWorld world) {
        HollowConfig cfg = HollowConfig.INSTANCE;
        if (!cfg.nightCaveSpawning) return;
        if (cooldown-- > 0) return;
        cooldown = 200; // ~10s between attempts

        long t = world.getTimeOfDay() % 24000L;
        boolean night = t >= 13000L && t <= 23000L;
        Random rand = world.getRandom();

        // Hard world-wide cap: count every Hollow Sniffer currently in this world.
        int total = 0;
        for (Entity ent : world.iterateEntities()) {
            if (ent instanceof HollowSnifferEntity) total++;
        }
        if (total >= cfg.worldwideLimit) return;

        for (PlayerEntity player : world.getPlayers()) {
            Box box = player.getBoundingBox().expand(48);
            List<HollowSnifferEntity> nearby =
                    world.getEntitiesByClass(HollowSnifferEntity.class, box, e -> true);
            if (nearby.size() >= cfg.maxNearby) continue;
            if (rand.nextFloat() > cfg.spawnChance) continue;

            double ang = rand.nextDouble() * Math.PI * 2.0;
            double d = 20.0 + rand.nextDouble() * 16.0;
            int x = (int) (player.getX() + Math.cos(ang) * d);
            int z = (int) (player.getZ() + Math.sin(ang) * d);
            int topY = (int) player.getY() + 6;
            int botY = (int) player.getY() - 12;

            BlockPos spot = findSpot(world, x, z, topY, botY);
            if (spot == null) continue;

            boolean darkEnough = world.getLightLevel(spot) <= 7;
            if (!night && !darkEnough) continue; // daytime: caves only

            int room = cfg.worldwideLimit - total;
            if (room <= 0) return;
            int count = Math.min(room, 1 + rand.nextInt(Math.max(1, cfg.maxGroupSize)));
            for (int i = 0; i < count; i++) {
                HollowSnifferEntity e = new HollowSnifferEntity(SniffersHollow.HOLLOW_SNIFFER, world);
                e.refreshPositionAndAngles(
                        spot.getX() + 0.5 + (rand.nextInt(3) - 1),
                        spot.getY(),
                        spot.getZ() + 0.5 + (rand.nextInt(3) - 1),
                        rand.nextFloat() * 360.0f, 0.0f);
                world.spawnEntity(e);
                total++;
                world.spawnParticles(ParticleTypes.SMOKE,
                        e.getX(), e.getY() + 0.5, e.getZ(), 8, 0.3, 0.3, 0.3, 0.01);
            }
        }
    }

    private static BlockPos findSpot(ServerWorld world, int x, int z, int topY, int botY) {
        for (int y = topY; y >= botY; y--) {
            BlockPos p = new BlockPos(x, y, z);
            if (!world.getBlockState(p.down()).isAir()
                    && world.getBlockState(p).isAir()
                    && world.getBlockState(p.up()).isAir()) {
                return p;
            }
        }
        return null;
    }
}
