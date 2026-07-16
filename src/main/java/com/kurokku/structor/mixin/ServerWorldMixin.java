package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.feature.LakeFeature;
import net.minecraft.world.gen.feature.SingleStateFeatureConfig;
import net.minecraft.world.gen.feature.StructureFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(ServerWorld.class)
public class ServerWorldMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onWorldInit(CallbackInfo ci) {
        ServerWorld world = (ServerWorld)(Object) this;
        if (world.getRegistryKey() != World.OVERWORLD) return;
        if (!StructorState.structorWorldTypeSelected) return;

        long seed = world.getSeed();

        if (seed != StructorState.lastSeed) {
            System.out.println("[Structor] New seed, resetting state: " + seed);
            StructorState.lastSeed = seed;
            StructorState.chosenVillageChunk = null;
            StructorState.chosenShipwreckChunk = null;
            StructorState.spawnSet = false;
            StructorState.pendingSpawnSet = false;

            StructorState.rollSpawnType(seed);
        }

        if (StructorState.chosenVillageChunk != null) return;
        if (StructorState.chosenShipwreckChunk != null) return;

        BiomeSource biomeSource = world.getChunkManager()
                .getChunkGenerator()
                .getBiomeSource();

        int searchRadius = 100;
        outer:
        for (int radius = 1; radius <= searchRadius; radius++) {
            for (int chunkX = -radius; chunkX <= radius; chunkX++) {
                for (int chunkZ = -radius; chunkZ <= radius; chunkZ++) {
                    if (Math.max(Math.abs(chunkX), Math.abs(chunkZ)) != radius) continue;

                    Biome biome = biomeSource.getBiomeForNoiseGen(
                            (chunkX << 2) + 2, 0, (chunkZ << 2) + 2
                    );

                    if (biome.hasStructureFeature(StructureFeature.VILLAGE)) {
                        StructorState.chosenVillageChunk = new ChunkPos(chunkX, chunkZ);
                        StructorState.pendingSpawnSet = true;
                        System.out.println("[Structor] Pre-selected village chunk: " + chunkX + ", " + chunkZ);
                        break outer;
                    } else if (biome.hasStructureFeature(StructureFeature.SHIPWRECK)) {
                        StructorState.chosenShipwreckChunk = new ChunkPos(chunkX, chunkZ);
                        StructorState.pendingSpawnSet = true;
                        System.out.println("[Structor] Pre-selected shipwreck chunk: " + chunkX + ", " + chunkZ);
                        break outer;
                    }
                }
            }
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        ServerWorld world = (ServerWorld)(Object) this;
        if (!StructorState.structorWorldTypeSelected) return;
        if (world.getRegistryKey() != World.OVERWORLD) return;
        if (!StructorState.pendingSpawnSet) return;

        StructorState.SpawnType spawnType = StructorState.activeSpawnType;

        if (spawnType == StructorState.SpawnType.VILLAGE) {
            if (StructorState.chosenVillageChunk == null) return;

            StructorState.pendingSpawnSet = false;

            ChunkPos village = StructorState.chosenVillageChunk;
            Random random = new Random(world.getSeed());

            int offsetX, offsetZ;
            do {
                offsetX = random.nextInt(15) - 7; // -7 to +7
                offsetZ = random.nextInt(15) - 7; // -7 to +7
            } while (offsetX * offsetX + offsetZ * offsetZ > 7 * 7);

            int x = (village.x + offsetX) * 16 + 8;
            int z = (village.z + offsetZ) * 16 + 8;

            world.getChunk(x >> 4, z >> 4);

            BlockPos spawnPos = findSafeSpawn(world, x, z);
            world.setSpawnPos(spawnPos);

            System.out.println("[Structor] Village chunk = " + village);
            System.out.println("[Structor] Spawn offset = " + offsetX + ", " + offsetZ);
            System.out.println("[Structor] Spawn position = " + spawnPos);

            generateArtificialLavaPools(world);

        } else if (spawnType == StructorState.SpawnType.SHIPWRECK) {
            if (StructorState.chosenShipwreckChunk == null) return;

            StructorState.pendingSpawnSet = false;

            ChunkPos shipwreck = StructorState.chosenShipwreckChunk;
            Random random = new Random(world.getSeed());


            int offsetX, offsetZ;
            do {
                offsetX = random.nextInt(7) - 4; // -4 to +4
                offsetZ = random.nextInt(7) - 4; // -4 to +4
            } while (offsetX * offsetX + offsetZ * offsetZ > 4 * 4);

            int x = (shipwreck.x + offsetX) * 16 + 8;
            int z = (shipwreck.z + offsetZ) * 16 + 8;

            world.getChunk(x >> 4, z >> 4);

            BlockPos spawnPos = findSafeSpawn(world, x, z);
            world.setSpawnPos(spawnPos);

            System.out.println("[Structor] Shipwreck chunk = " + shipwreck);
            System.out.println("[Structor] Spawn offset = " + offsetX + ", " + offsetZ);
            System.out.println("[Structor] Spawn position = " + spawnPos);

            // Magma ravines come in a later step — placeholder call site is here
            // generateMagmaRavines(world);
        }
    }

    private static BlockPos findSafeSpawn(ServerWorld world, int startX, int startZ) {
        for (int radius = 0; radius <= 16; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;

                    int x = startX + dx;
                    int z = startZ + dz;

                    world.getChunk(x >> 4, z >> 4);

                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
                    BlockPos pos = new BlockPos(x, y - 1, z);

                    net.minecraft.block.BlockState state = world.getBlockState(pos);
                    if (!state.getMaterial().isLiquid() && !state.isAir())
                        return new BlockPos(x, y, z);
                }
            }
        }

        System.out.println("[Structor] Could not find safe spawn, using original.");
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING, startX, startZ);
        return new BlockPos(startX, y, startZ);
    }

    private void generateArtificialLavaPools(ServerWorld world) {
        if (StructorState.chosenVillageChunk == null) return;

        ChunkPos village = StructorState.chosenVillageChunk;
        int villageX = village.x * 16 + 8;
        int villageZ = village.z * 16 + 8;

        LakeFeature lakeFeature = new LakeFeature(SingleStateFeatureConfig.CODEC);
        SingleStateFeatureConfig lavaConfig = new SingleStateFeatureConfig(
                Blocks.LAVA.getDefaultState()
        );

        Random random = new Random(world.getSeed() + 9999L);
        int poolsPlaced = 0;
        int attempts = 0;

        while (poolsPlaced < 3 && attempts < 100) {
            attempts++;

            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * 7 * 16;
            int x = villageX + (int)(Math.cos(angle) * dist);
            int z = villageZ + (int)(Math.sin(angle) * dist);

            world.getChunk(x >> 4, z >> 4);

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

            BlockPos surfacePos = new BlockPos(x, y - 1, z);
            if (world.getBlockState(surfacePos).getMaterial().isLiquid()) continue;

            if (!isFlatEnough(world, x, y, z, 6, 3)) continue;

            BlockPos candidate = new BlockPos(x, y, z);
            StructureAccessor structureAccessor = world.getStructureAccessor();
            if (structureAccessor.getStructuresWithChildren(
                    ChunkSectionPos.from(candidate),
                    StructureFeature.VILLAGE
            ).findAny().isPresent()) continue;

            BlockPos poolPos = new BlockPos(x, y - 1, z);
            boolean success = lakeFeature.generate(
                    world, structureAccessor,
                    world.getChunkManager().getChunkGenerator(),
                    random, poolPos, lavaConfig
            );

            if (success) {
                poolsPlaced++;
                System.out.println("[Structor] Lava pool " + poolsPlaced + " placed at " + poolPos);
            }
        }

        if (poolsPlaced < 3) {
            System.out.println("[Structor] Normal placement failed, using fallback for " + (3 - poolsPlaced) + " pools");

            int needed = 3 - poolsPlaced;
            int fallbackAttempts = 0;

            while (needed > 0 && fallbackAttempts < 200) {
                fallbackAttempts++;

                double angle = random.nextDouble() * Math.PI * 2;
                double dist = (2 + random.nextDouble() * 5) * 16;
                int x = villageX + (int)(Math.cos(angle) * dist);
                int z = villageZ + (int)(Math.sin(angle) * dist);

                world.getChunk(x >> 4, z >> 4);
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

                BlockPos surfacePos = new BlockPos(x, y - 1, z);
                if (world.getBlockState(surfacePos).getMaterial().isLiquid()) continue;

                BlockPos poolPos = new BlockPos(x, y - 1, z);
                boolean success = lakeFeature.generate(
                        world,
                        world.getStructureAccessor(),
                        world.getChunkManager().getChunkGenerator(),
                        random, poolPos, lavaConfig
                );

                if (success) {
                    needed--;
                    poolsPlaced++;
                    System.out.println("[Structor] Fallback lava pool placed at " + poolPos);
                }
            }
        }

        System.out.println("[Structor] Final: placed " + poolsPlaced + "/3 lava pools");
    }

    private boolean isFlatEnough(ServerWorld world, int centerX, int centerY, int centerZ, int radius, int maxHeightDiff) {
        int minY = centerY;
        int maxY = centerY;

        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dz = -radius; dz <= radius; dz += 2) {
                if (dx * dx + dz * dz > radius * radius) continue;

                int x = centerX + dx;
                int z = centerZ + dz;

                world.getChunk(x >> 4, z >> 4);

                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;

                if (maxY - minY > maxHeightDiff) return false;
            }
        }

        return true;
    }
}