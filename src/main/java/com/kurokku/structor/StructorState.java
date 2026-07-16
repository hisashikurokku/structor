package com.kurokku.structor;

import net.minecraft.util.math.ChunkPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StructorState {

    public static boolean structorWorldTypeSelected = false;

    public enum SpawnType {
        VILLAGE,
        SHIPWRECK
    }

    public static boolean spawnVillageEnabled = true;
    public static boolean spawnShipwreckEnabled = false;

    public static SpawnType activeSpawnType = SpawnType.VILLAGE;

    public static void rollSpawnType(long seed) {
        List<SpawnType> enabled = new ArrayList<>();
        if (spawnVillageEnabled) enabled.add(SpawnType.VILLAGE);
        if (spawnShipwreckEnabled) enabled.add(SpawnType.SHIPWRECK);

        if (enabled.isEmpty()) {
            activeSpawnType = SpawnType.VILLAGE;
            System.out.println("[Structor] No spawn type enabled, defaulting to VILLAGE");
            return;
        }

        Random rand = new Random(seed);
        activeSpawnType = enabled.get(rand.nextInt(enabled.size()));
        System.out.println("[Structor] Rolled spawn type: " + activeSpawnType);
    }

    // shared state
    public static String activeWorldId = null;
    public static long lastSeed = Long.MIN_VALUE;
    public static boolean spawnSet = false;
    public static boolean pendingSpawnSet = false;

    // village state
    public static ChunkPos chosenVillageChunk = null;
    public static int blacksmithCount = 0;
    public static final int MAX_BLACKSMITHS = 2;

    // shipwreck state
    public static ChunkPos chosenShipwreckChunk = null;
    public static int magmaRavinesPlaced = 0;
    public static final int MAX_MAGMA_RAVINES = 2;

    public static void resetForNewWorld(String worldId) {
        if (!worldId.equals(activeWorldId)) {
            // shared
            spawnSet = false;
            pendingSpawnSet = false;
            lastSeed = Long.MIN_VALUE;
            activeWorldId = worldId;

            // village
            chosenVillageChunk = null;
            blacksmithCount = 0;

            // shipwreck
            chosenShipwreckChunk = null;
            magmaRavinesPlaced = 0;
        }
    }
}