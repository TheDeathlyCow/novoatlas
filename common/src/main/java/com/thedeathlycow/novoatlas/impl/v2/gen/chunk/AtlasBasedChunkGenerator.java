package com.thedeathlycow.novoatlas.impl.v2.gen.chunk;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.thedeathlycow.novoatlas.impl.v1.gen.density.GetPreliminaryHeightFromMapDensityFunction;
import com.thedeathlycow.novoatlas.impl.v1.gen.density.HeightmapDensityFunction;
import com.thedeathlycow.novoatlas.impl.v1.image.MapInfo;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.GetDirectPreliminaryHeight;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.LerpHeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import com.thedeathlycow.novoatlas.mixin.accessor.NoiseBasedChunkGeneratorAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public abstract class AtlasBasedChunkGenerator extends NoiseBasedChunkGenerator {
    protected final Holder<NoiseGeneratorSettings> patchedGeneratorSettings;
    protected final Holder<Atlas> atlas;
    protected final DensityFunction undergroundDensityFunction;
    protected final boolean enableCarvers;

    protected AtlasBasedChunkGenerator(
            BiomeSource biomeSource,
            Holder<NoiseGeneratorSettings> patchedGeneratorSettings,
            Holder<NoiseGeneratorSettings> baseGeneratorSettings,
            Holder<Atlas> atlas,
            DensityFunction undergroundDensityFunction,
            boolean enableCarvers
    ) {
        super(biomeSource, baseGeneratorSettings);
        this.patchedGeneratorSettings = patchedGeneratorSettings;
        this.atlas = atlas;
        this.undergroundDensityFunction = undergroundDensityFunction;
        this.enableCarvers = enableCarvers;

        ((NoiseBasedChunkGeneratorAccessor) this).novoatlas$setGlobalFluidPicker(Suppliers.memoize(() -> this.pickFluid(this.generatorSettings().value())));
    }

    @Override
    @NonNull
    public final Holder<NoiseGeneratorSettings> generatorSettings() {
        return this.patchedGeneratorSettings();
    }

    @NonNull
    public final Holder<NoiseGeneratorSettings> patchedGeneratorSettings() {
        return this.patchedGeneratorSettings;
    }

    @NonNull
    public final Holder<NoiseGeneratorSettings> baseGeneratorSettings() {
        return super.generatorSettings();
    }

    public final Holder<Atlas> getAtlas() {
        return this.atlas;
    }

    public final DensityFunction getUndergroundDensityFunction() {
        return undergroundDensityFunction;
    }

    public final boolean isEnableCarvers() {
        return enableCarvers;
    }

    @Override
    @NonNull
    protected abstract MapCodec<? extends AtlasBasedChunkGenerator> codec();

    @Override
    protected final void generateCarvers(final ChunkAccess chunk, final Blender blender, final NoiseChunk noiseChunk, final RandomState randomState, final BiomeManager biomeManager, final @Nullable WorldGenRegion carverBiomeRegion, final MaterialRule materialRule) {
        if (this.enableCarvers) {
            super.generateCarvers(chunk, blender, noiseChunk, randomState, biomeManager, carverBiomeRegion, materialRule);
        }
    }

    protected int sampleFluidElevation(int x, int z) {
        return this.atlas.value().sampleFluidHeight(x, z, this.getSeaLevel());
    }

    private Aquifer.FluidPicker pickFluid(NoiseGeneratorSettings settings) {
        Aquifer.FluidStatus lava = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        int seaLevel = settings.seaLevel();
        Aquifer.FluidStatus air = new Aquifer.FluidStatus(DimensionType.MIN_Y * 2, Blocks.AIR.defaultBlockState());

        return (x, y, z) -> {
            if (SharedConstants.DEBUG_DISABLE_FLUID_GENERATION) {
                return air;
            } else if (y < Math.min(-54, seaLevel)) {
                return lava;
            } else {
                return new Aquifer.FluidStatus(this.sampleFluidElevation(x, z), settings.defaultFluid());
            }
        };
    }

    static DensityFunction createPatchedPreliminaryDensity(final Holder<Atlas> atlas, final NoiseSettings noiseSettings) {
        final int minY = noiseSettings.minY();
        final int maxY = minY + noiseSettings.height();
        return new GetDirectPreliminaryHeight(atlas.value().heightMap(), atlas.value().transform(), minY, maxY);
    }

    static DensityFunction createPatchedFinalDensity(final Holder<Atlas> atlas, final DensityFunction undergroundDensityFunction) {
        return DensityFunctions.add(
                DensityFunctions.min(
                        new LerpHeightMap(atlas.value().heightMap(), atlas.value().transform(), 128),
                        undergroundDensityFunction
                ),
                DensityFunctions.beardifier()
        );
    }

    @NonNull
    static Holder<NoiseGeneratorSettings> applyPatchedDensityFunctionsToNoiseSettings(
            final NoiseGeneratorSettings baseSettings,
            final NoiseRouter baseNoiseRouter,
            final DensityFunction chunkSurfaceLevel,
            final DensityFunction finalDensity
    ) {
        Aquifer.Config aquifers = baseSettings.aquifers().orElse(null);
        if (aquifers != null) {
            aquifers = new Aquifer.Config(
                    aquifers.barrierNoise(),
                    aquifers.fluidLevelFloodednessNoise(),
                    aquifers.fluidLevelSpreadNoise(),
                    aquifers.lavaNoise(),
                    aquifers.exclusion(),
                    chunkSurfaceLevel
            );
        }

        NoiseRouter fixedNoiseRouter = new NoiseRouter(
                baseNoiseRouter.temperature(),
                baseNoiseRouter.vegetation(),
                baseNoiseRouter.continents(),
                baseNoiseRouter.erosion(),
                baseNoiseRouter.depth(),
                baseNoiseRouter.ridges(),
                chunkSurfaceLevel,
                finalDensity
        );

        NoiseGeneratorSettings fixedSettings = new NoiseGeneratorSettings(
                baseSettings.noiseSettings(),
                baseSettings.defaultBlock(),
                baseSettings.defaultFluid(),
                fixedNoiseRouter,
                baseSettings.materialRule(),
                baseSettings.spawnTarget(),
                baseSettings.seaLevel(),
                baseSettings.disableMobGeneration(),
                Optional.ofNullable(aquifers),
                baseSettings.useLegacyRandomSource(),
                baseSettings.debugFunctions()
        );

        return Holder.direct(fixedSettings);
    }
}