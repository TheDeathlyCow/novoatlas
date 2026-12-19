package com.thedeathlycow.novoatlas.impl.v2.gen.chunk;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.GetDirectHeight;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.LerpHeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import com.thedeathlycow.novoatlas.mixin.accessor.NoiseBasedChunkGeneratorAccessor;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.CarvingMask;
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
    protected final Holder<NoiseGeneratorSettings> baseGeneratorSettings;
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
        super(biomeSource, patchedGeneratorSettings);
        this.baseGeneratorSettings = baseGeneratorSettings;
        this.atlas = atlas;
        this.undergroundDensityFunction = undergroundDensityFunction;
        this.enableCarvers = enableCarvers;

        ((NoiseBasedChunkGeneratorAccessor) this).novoatlas$setGlobalFluidPicker(Suppliers.memoize(() -> this.pickFluid(this.generatorSettings().value())));
    }

    @NonNull
    public final Holder<NoiseGeneratorSettings> baseGeneratorSettings() {
        return this.baseGeneratorSettings;
    }

    public final Holder<Atlas> getAtlas() {
        return this.atlas;
    }

    @Override
    @NonNull
    protected abstract MapCodec<? extends AtlasBasedChunkGenerator> codec();

    @Override
    @Nullable
    protected CarvingMask generateCarvingMask(final ChunkAccess chunk, final Blender blender, final RandomState randomState, final @Nullable WorldGenRegion carverBiomeRegion, final NoiseBiomeResolver noiseBiomeResolver, final LevelHeightAccessor heightAccessor, final VerticalAnchor.Context verticalAnchorContext) {
        if (this.enableCarvers) {
            return super.generateCarvingMask(chunk, blender, randomState, carverBiomeRegion, noiseBiomeResolver, heightAccessor, verticalAnchorContext);
        } else {
            return null;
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

    static DensityFunction createPatchedPreliminaryDensity(final Atlas atlas, final NoiseSettings noiseSettings) {
        final int minY = noiseSettings.minY();
        final int maxY = minY + noiseSettings.height();
        return new GetDirectHeight(atlas.heightMap(), atlas.transform(), -8, minY, maxY);
    }

    static DensityFunction createPatchedFinalDensity(final Atlas atlas, final DensityFunction undergroundDensityFunction) {
        return DensityFunctions.add(
                DensityFunctions.min(
                        new LerpHeightMap(atlas.heightMap(), atlas.transform(), 128),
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