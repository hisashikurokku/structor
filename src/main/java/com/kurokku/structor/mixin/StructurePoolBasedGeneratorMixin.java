package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorState;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(StructurePoolBasedGenerator.class)
public class StructurePoolBasedGeneratorMixin {

    @Inject(method = "addPieces", at = @At("TAIL"))
    private static void onPiecesAdded(
            net.minecraft.util.Identifier startPool,
            int size,
            StructurePoolBasedGenerator.PieceFactory pieceFactory,
            net.minecraft.world.gen.chunk.ChunkGenerator chunkGenerator,
            net.minecraft.structure.StructureManager structureManager,
            net.minecraft.util.math.BlockPos pos,
            List<StructurePiece> pieces,
            java.util.Random random,
            boolean bl,
            boolean bl2,
            CallbackInfo ci
    ) {
        if (!StructorState.structorWorldTypeSelected) return;
        if (StructorState.activeSpawnType != StructorState.SpawnType.VILLAGE) return;

        int blacksmithCount = 0;
        java.util.Iterator<StructurePiece> iterator = pieces.iterator();

        while (iterator.hasNext()) {
            StructurePiece piece = iterator.next();
            if (piece instanceof PoolStructurePiece) {
                PoolStructurePiece poolPiece = (PoolStructurePiece) piece;
                String desc = poolPiece.getPoolElement().toString();

                if (desc.contains("weaponsmith") || desc.contains("tool_smith")) {
                    blacksmithCount++;
                    if (blacksmithCount > StructorState.MAX_BLACKSMITHS) {
                        iterator.remove();
                        System.out.println("[Structor] Removed excess blacksmith");
                    }
                }
            }
        }

        System.out.println("[Structor] Final blacksmith count: " + Math.min(blacksmithCount, StructorState.MAX_BLACKSMITHS));
    }
}