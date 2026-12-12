package com.thedeathlycow.novoatlas.impl.v2.gen.chunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import org.jspecify.annotations.NonNull;

public class SimpleAtlasBasedChunkGenerator extends AtlasBasedChunkGenerator {
    public static final MapCodec<SimpleAtlasBasedChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                            BiomeSource.CODEC
                                    .fieldOf("biome_source")
                                    .forGetter(i -> i.biomeSource),
                            NoiseGeneratorSettings.CODEC
                                    .fieldOf("settings")
                                    .forGetter(AtlasBasedChunkGenerator::baseGeneratorSettings),
                            Atlas.CODEC
                                    .fieldOf("atlas")
                                    .forGetter(i -> i.atlas),
                            DensityFunction.CODEC
                                    .fieldOf("underground_density_function")
                                    .forGetter(i -> i.undergroundDensityFunction),
                            Codec.BOOL
                                    .optionalFieldOf("enable_carvers", true)
                                    .forGetter(i -> i.enableCarvers)
                    )
                    .apply(instance, SimpleAtlasBasedChunkGenerator::new)
    );

    public SimpleAtlasBasedChunkGenerator(
            final BiomeSource biomeSource,
            final Holder<NoiseGeneratorSettings> baseGeneratorSettings,
            final Holder<Atlas> atlas,
            final DensityFunction undergroundDensityFunction,
            final boolean enableCarvers
    ) {
        super(
                biomeSource,
                applyHeightMapToDensityFunctions(baseGeneratorSettings.value(), atlas, undergroundDensityFunction),
                baseGeneratorSettings,
                atlas,
                undergroundDensityFunction,
                enableCarvers
        );
    }

    private static Holder<NoiseGeneratorSettings> applyHeightMapToDensityFunctions(
            final NoiseGeneratorSettings baseSettings,
            final Holder<Atlas> atlas,
            final DensityFunction undergroundDensityFunction
    ) {
        final NoiseRouter baseNoiseRouter = baseSettings.noiseRouter();
        final NoiseSettings noiseSettings = baseSettings.noiseSettings();

        DensityFunction chunkSurfaceLevel = createPatchedPreliminaryDensity(atlas, noiseSettings);
        DensityFunction finalDensity = createPatchedFinalDensity(atlas, undergroundDensityFunction);

        return applyPatchedDensityFunctionsToNoiseSettings(baseSettings, baseNoiseRouter, chunkSurfaceLevel, finalDensity);
    }

    @Override
    @NonNull
    protected MapCodec<SimpleAtlasBasedChunkGenerator> codec() {
        return CODEC;
    }
}