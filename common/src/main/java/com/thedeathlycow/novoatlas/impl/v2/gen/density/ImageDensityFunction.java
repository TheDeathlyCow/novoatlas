package com.thedeathlycow.novoatlas.impl.v2.gen.density;

import com.mojang.serialization.MapCodec;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.math.Blending;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.Density;
import net.minecraft.world.level.levelgen.densityfunction.*;

import java.util.Optional;

public record ImageDensityFunction(
      HeightMap map,
      Optional<DensityFunction> fallback
) implements DensityFunction {
    @Override
    public DensitySampler compileSampler(CompileContext context) {
        return null;
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return null;
    }

    @Override
    public Interval range() {
        return null;
    }

    @Override
    public @Axes int domainAxes() {
        return 0;
    }

    @Override
    public MapCodec<? extends DensityFunction> codec() {
        return null;
    }

    public record NoFallbackSampler(HeightMap map) implements DensitySampler {

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {
            if (volume.minBlockX() < map.
        }

        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            return 0;
        }
    }

    public record FallbackSampler(HeightMap map, DensitySampler fallback) implements DensitySampler {

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {

        }

        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            return 0;
        }
    }
}
