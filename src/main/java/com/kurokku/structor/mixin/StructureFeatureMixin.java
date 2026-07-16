package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorState;
import net.minecraft.structure.StructureManager;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.ChunkRandom;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.StructureConfig;
import net.minecraft.world.gen.feature.FeatureConfig;
import net.minecraft.world.gen.feature.StructureFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(StructureFeature.class)
public abstract class StructureFeatureMixin {

    @Invoker("method_28656")
    protected abstract <C extends FeatureConfig> StructureStart<C> invokeCreateStart(
            int chunkX,
            int chunkZ,
            BlockBox box,
            int references,
            long seed
    );

    @Inject(
            method = "method_28657(Lnet/minecraft/world/gen/chunk/ChunkGenerator;Lnet/minecraft/world/biome/source/BiomeSource;Lnet/minecraft/structure/StructureManager;JLnet/minecraft/util/math/ChunkPos;Lnet/minecraft/world/biome/Biome;ILnet/minecraft/world/gen/ChunkRandom;Lnet/minecraft/world/gen/chunk/StructureConfig;Lnet/minecraft/world/gen/feature/FeatureConfig;)Lnet/minecraft/structure/StructureStart;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onTryGenerateStructure(
            ChunkGenerator chunkGenerator,
            BiomeSource biomeSource,
            StructureManager structureManager,
            long seed,
            ChunkPos chunkPos,
            Biome biome,
            int references,
            ChunkRandom chunkRandom,
            StructureConfig structureConfig,
            FeatureConfig featureConfig,
            CallbackInfoReturnable<StructureStart<?>> cir
    ) {
        if (!StructorState.structorWorldTypeSelected) return;

        StructureFeature<?> self = (StructureFeature<?>) (Object) this;
        StructorState.SpawnType spawnType = StructorState.activeSpawnType;

        // VILLAGE
        if (self == StructureFeature.VILLAGE) {
            if (spawnType != StructorState.SpawnType.VILLAGE) {
                cir.setReturnValue(StructureStart.DEFAULT);
                return;
            }

            if (StructorState.chosenVillageChunk == null) {
                if (chunkPos.x > 0 && chunkPos.z > 0
                        && biome.hasStructureFeature(StructureFeature.VILLAGE)) {
                    String biomeName = biome.toString().toLowerCase();
                    boolean isTaiga = biomeName.contains("taiga");
                    boolean isSnowy = biomeName.contains("snowy") || biomeName.contains("frozen");

                    if (isTaiga || isSnowy) {
                        Random rand = new Random(chunkPos.toLong());
                        if (rand.nextInt(10) != 0) {
                            cir.setReturnValue(StructureStart.DEFAULT);
                            return;
                        }
                    }

                    StructorState.chosenVillageChunk = chunkPos;
                    System.out.println("[Structor] Chose village chunk: " + chunkPos + " biome: " + biome);
                }
            }

            if (StructorState.chosenVillageChunk == null
                || chunkPos.x != StructorState.chosenVillageChunk.x
                || chunkPos.z != StructorState.chosenVillageChunk.z) {
                cir.setReturnValue(StructureStart.DEFAULT);
                return;
            }

            System.out.println("[Structor] Forcing village at chunk " + chunkPos);

            StructureStart<FeatureConfig> start = this.invokeCreateStart(
                    chunkPos.x, chunkPos.z, BlockBox.empty(), references, seed
            );

            start.init(chunkGenerator, structureManager, chunkPos.x, chunkPos.z, biome, featureConfig);

            System.out.println("[Structor] hasChildren = " + start.hasChildren());

            if (start.hasChildren()) {
                cir.setReturnValue(start);
            } else {
                cir.setReturnValue(StructureStart.DEFAULT);
            }
        }

        // SHIPWRECK
        if (self == StructureFeature.SHIPWRECK) {
            if (spawnType != StructorState.SpawnType.SHIPWRECK) {
                return;
            }

            if (StructorState.chosenShipwreckChunk == null) {
                int distX = Math.abs(chunkPos.x);
                int distZ = Math.abs(chunkPos.z);
                if (distX <= 4 && distZ <= 4
                    && biome.hasStructureFeature(StructureFeature.SHIPWRECK)) {
                    StructorState.chosenShipwreckChunk = chunkPos;
                    System.out.println("[Structor] Chose shipwreck chunk: " + chunkPos + " biome: " + biome);
                }
            }

            if (StructorState.chosenShipwreckChunk == null
                || chunkPos.x != StructorState.chosenShipwreckChunk.x
                || chunkPos.z != StructorState.chosenShipwreckChunk.z) {
                cir.setReturnValue(StructureStart.DEFAULT);
                return;
            }

            System.out.println("[Structor] Forcing shipwreck at chunk " + chunkPos);

            StructureStart<FeatureConfig> start = this.invokeCreateStart(
                    chunkPos.x, chunkPos.z, BlockBox.empty(), references, seed
            );

            start.init(chunkGenerator, structureManager, chunkPos.x, chunkPos.z, biome, featureConfig);

            System.out.println("[Structor] hasChildren = " + start.hasChildren());

            if (start.hasChildren()) {
                cir.setReturnValue(start);
            } else {
                cir.setReturnValue(StructureStart.DEFAULT);
            }
        }
    }
}