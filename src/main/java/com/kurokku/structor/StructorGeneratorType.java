package com.kurokku.structor;

import net.minecraft.client.world.GeneratorType;
import net.minecraft.world.biome.source.VanillaLayeredBiomeSource;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.chunk.SurfaceChunkGenerator;

public class StructorGeneratorType extends GeneratorType {

    public static final StructorGeneratorType INSTANCE = new StructorGeneratorType();

    private StructorGeneratorType() {
        super("structor");
    }

    @Override
    public net.minecraft.text.Text getTranslationKey() {
        return new net.minecraft.text.LiteralText("Structor");
    }

    @Override
    protected ChunkGenerator method_29076(long seed) {
        return new SurfaceChunkGenerator(
                new VanillaLayeredBiomeSource(seed, false, false),
                seed,
                ChunkGeneratorType.Preset.OVERWORLD.getChunkGeneratorType()
        );
    }
}
