package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorState;
import net.minecraft.structure.pool.LegacySinglePoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(StructurePool.class)
public class StructurePoolMixin {

    @Shadow
    private List<StructurePoolElement> elements;

    @Shadow
    private Identifier id;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void boostBlacksmith(
            Identifier id,
            Identifier terminatorsId,
            List<Pair<StructurePoolElement, Integer>> elementCounts,
            StructurePool.Projection projection,
            CallbackInfo ci
    ) {
        if (!StructorState.structorWorldTypeSelected) return;
        if (StructorState.activeSpawnType != StructorState.SpawnType.VILLAGE) return;

        String poolId = id.getPath();

        String blacksmithPath = null;
        String altBlacksmithPath = null;

        if (poolId.equals("village/plains/houses")) {
            blacksmithPath = "village/plains/houses/plains_weaponsmith_1";
        } else if (poolId.equals("village/savanna/houses")) {
            blacksmithPath = "village/savanna/houses/savanna_weaponsmith_1";
        } else if (poolId.equals("village/snowy/houses")) {
            blacksmithPath = "village/snowy/houses/snowy_weaponsmith_1";
        } else if (poolId.equals("village/desert/houses")) {
            blacksmithPath = "village/desert/houses/desert_weaponsmith_1";
            altBlacksmithPath = "village/desert/houses/desert_tool_smith_1";
        } else if (poolId.equals("village/taiga/houses")) {
            blacksmithPath = "village/taiga/houses/taiga_weaponsmith_1";
            altBlacksmithPath = "village/taiga/houses/taiga_tool_smith_1";
        }

        if (blacksmithPath == null) return;

        boolean alreadyBoosted = false;
        for (StructurePoolElement el : elements) {
            if (el.toString().contains("weaponsmith") || el.toString().contains("tool_smith")) {
                alreadyBoosted = true;
                break;
            }
        }

        final String finalPath = blacksmithPath;
        final String finalAltPath = altBlacksmithPath;

        for (int i = 0; i < 45; i++) {
            String path = finalPath;
            if (finalAltPath != null && i % 2 == 0) {
                path = finalAltPath;
            }
            LegacySinglePoolElement el = new LegacySinglePoolElement(path);
            elements.add(el.setProjection(projection));
        }

        System.out.println("[Structor] Boosted blacksmith weight in pool: " + poolId);
    }
}
