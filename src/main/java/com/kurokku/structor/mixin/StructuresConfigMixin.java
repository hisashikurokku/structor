package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorState;
import net.minecraft.world.gen.chunk.StructureConfig;
import net.minecraft.world.gen.chunk.StructuresConfig;
import net.minecraft.world.gen.feature.StructureFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Optional;

@Mixin(StructuresConfig.class)
public class StructuresConfigMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void modifyStructureConfigs(
            Optional<Boolean> bl,
            Map<StructureFeature<?>, StructureConfig> map,
            CallbackInfo ci
    ) {
        if (!StructorState.structorWorldTypeSelected) return;

        if (StructorState.activeSpawnType == StructorState.SpawnType.VILLAGE) {
            map.put(
                    StructureFeature.VILLAGE,
                    new StructureConfig(1, 0, 10387312)
            );

            System.out.println("[Structor] Village config overridden");
        } else if (StructorState.activeSpawnType == StructorState.SpawnType.SHIPWRECK) {
            map.put(
                    StructureFeature.SHIPWRECK,
                    new StructureConfig(1, 0, 165745295)
            );

            map.put(
                    StructureFeature.BURIED_TREASURE,
                    new StructureConfig(64, 56, 10387320)
            );

            System.out.println("[Structor] Shipwreck config overriden");
        }
    }
}