package com.thedeathlycow.novoatlas.impl.v2.gen.density;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.densityfunction.*;
import org.jspecify.annotations.NonNull;

public record LerpHeightMap(
        Holder<HeightMap> heightMap,
        Holder<ImageLoader> heightMapLoader,
        ImageTransform transform,
        int blockRange
) implements DensityFunction {
    public static final MapCodec<LerpHeightMap> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    HeightMap.CODEC
                            .fieldOf("height_map")
                            .forGetter(i -> i.heightMap),
                    ImageLoader.HEIGHT_MAP_CODEC
                            .forGetter(i -> i.heightMapLoader),
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    ExtraCodecs.POSITIVE_INT
                            .optionalFieldOf("range", 128)
                            .forGetter(i -> i.blockRange)
            ).apply(instance, LerpHeightMap::new)
    );

    @Override
    @NonNull
    public DensitySampler compileSampler(CompileContext context) {
        return new LerpHeightMap.Sampler(this.heightMap.value(), this.heightMapLoader.value(), this.transform, this.blockRange);
    }

    @Override
    @NonNull
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return this;
    }

    @Override
    @NonNull
    public Interval range() {
        return Interval.of(-1, 1);
    }

    @Override
    @Axes
    public int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    @Override
    @NonNull
    public MapCodec<? extends LerpHeightMap> codec() {
        return CODEC;
    }

    private record Sampler(HeightMap heightMap, ImageLoader heightMapLoader, ImageTransform transform,
                           int blockRange) implements DensitySampler {
        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {
            int index = 0;

            for (int z = 0; z < volume.sizeZ(); z++) {
                for (int x = 0; x < volume.sizeX(); x++) {
                    final int elevation = this.heightMap.getHeightValue(volume.blockX(x), volume.blockZ(z), this.heightMapLoader, this.transform);

                    for (int y = 0; y < volume.sizeY(); y++) {
                        float yOffset = Mth.clamp(elevation - volume.blockY(y), -blockRange, blockRange);
                        float density = yOffset / blockRange;
                        outputBuffer.set(index, density);

                        index++;
                    }
                }
            }
        }

        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            int elevation = this.heightMap.getHeightValue(blockX, blockZ, this.heightMapLoader, this.transform);
            float yOffset = Mth.clamp(elevation - blockY, -blockRange, blockRange);
            return yOffset / blockRange;
        }
    }
}