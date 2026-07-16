package com.kurokku.structor.mixin;

import com.kurokku.structor.StructorGeneratorType;
import net.minecraft.client.world.GeneratorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GeneratorType.class)
public class GeneratorTypeMixin {

    @Shadow
    public static List<GeneratorType> VALUES;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void addStructorType(CallbackInfo ci) {
        VALUES.add(StructorGeneratorType.INSTANCE);
        System.out.println("[Structor] Added Structor world type to GeneratorType.VALUES");
    }
}