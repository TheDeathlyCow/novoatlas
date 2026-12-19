package com.thedeathlycow.novoatlas.impl.v2.gen.chunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.BlendFinalDensity;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.BlendSurfaceDensity;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import org.jspecify.annotations.NonNull;

public class BlendAtlasToRandomChunkGenerator extends AtlasBasedChunkGenerator {
    public static final MapCodec<BlendAtlasToRandomChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                            BiomeSource.CODEC
                                    .fieldOf("biome_source")
                                    .forGetter(BlendAtlasToRandomChunkGenerator::getBiomeSource),
                            NoiseGeneratorSettings.CODEC
                                    .fieldOf("settings")
                                    .forGetter(BlendAtlasToRandomChunkGenerator::generatorSettings),
                            Atlas.CODEC
                                    .fieldOf("atlas")
                                    .forGetter(i -> i.atlas),
                            DensityFunction.CODEC
                                    .fieldOf("underground_density_function")
                                    .forGetter(i -> i.undergroundDensityFunction),
                            Codec.BOOL
                                    .optionalFieldOf("enable_carvers", true)
                                    .forGetter(i -> i.enableCarvers),
                            ExtraCodecs.POSITIVE_FLOAT
                                    .optionalFieldOf("blend_distance", 256f)
                                    .forGetter(BlendAtlasToRandomChunkGenerator::getBlendDistance)
                    )
                    .apply(instance, BlendAtlasToRandomChunkGenerator::new)
    );

    private final float blendDistance;

    public BlendAtlasToRandomChunkGenerator(
            final BiomeSource biomeSource,
            final Holder<NoiseGeneratorSettings> baseGeneratorSettings,
            final Holder<Atlas> atlas,
            final DensityFunction undergroundDensityFunction,
            final boolean enableCarvers,
            final float blendDistance
    ) {
        super(
                biomeSource,
                applyHeightMapToDensityFunctions(baseGeneratorSettings.value(), atlas.value(), undergroundDensityFunction, blendDistance),
                baseGeneratorSettings,
                atlas,
                undergroundDensityFunction,
                enableCarvers
        );
        this.blendDistance = blendDistance;
    }

    private static Holder<NoiseGeneratorSettings> applyHeightMapToDensityFunctions(
            final NoiseGeneratorSettings baseSettings,
            final Atlas atlas,
            final DensityFunction undergroundDensityFunction,
            final float blendDistance
    ) {
        final NoiseRouter baseNoiseRouter = baseSettings.noiseRouter();
        final NoiseSettings noiseSettings = baseSettings.noiseSettings();

        DensityFunction chunkSurfaceLevelHeightmap = createPatchedPreliminaryDensity(atlas, noiseSettings);
        chunkSurfaceLevelHeightmap = new BlendSurfaceDensity(atlas.heightMap(), atlas.transform(), chunkSurfaceLevelHeightmap, baseNoiseRouter.chunkSurfaceLevel(), blendDistance);

        DensityFunction finalDensity = createPatchedFinalDensity(atlas, undergroundDensityFunction);
        finalDensity = new BlendFinalDensity(atlas.heightMap(), atlas.transform(), chunkSurfaceLevelHeightmap, finalDensity, baseNoiseRouter.finalDensity(), blendDistance);

        return applyPatchedDensityFunctionsToNoiseSettings(baseSettings, baseNoiseRouter, chunkSurfaceLevelHeightmap, finalDensity);
    }

    @Override
    @NonNull
    protected MapCodec<BlendAtlasToRandomChunkGenerator> codec() {
        return CODEC;
    }

    public float getBlendDistance() {
        return blendDistance;
    }

    @Override
    protected int sampleFluidElevation(int x, int z) {
        if (this.atlas.value().isBlockInsideFluidHeightMap(x, z)) {
            return super.sampleFluidElevation(x, z);
        } else {
            return this.getSeaLevel();
        }
    }
}