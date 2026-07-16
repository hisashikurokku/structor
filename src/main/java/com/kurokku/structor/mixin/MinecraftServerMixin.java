package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorState;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onServerInit(CallbackInfo ci) {
        MinecraftServer self = (MinecraftServer)(Object) this;
        String worldId = self.getSaveProperties().getLevelName();

        System.out.println("[Structor] Server init for world: " + worldId);
        StructorState.resetForNewWorld(worldId);
    }
}