package com.thedeathlycow.novoatlas.impl.v2.gen.density;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import net.minecraft.core.Holder;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.densityfunction.*;
import org.jspecify.annotations.NonNull;

public record GetDirectPreliminaryHeight(
        Holder<HeightMap> heightMap,
        Holder<ImageLoader> heightMapLoader,
        ImageTransform transform,
        int lowerBound,
        int upperBound
) implements DensityFunction {
    public static final MapCodec<GetDirectPreliminaryHeight> CODEC = RecordCodecBuilder.<GetDirectPreliminaryHeight>mapCodec(
            instance -> instance.group(
                    HeightMap.CODEC
                            .fieldOf("height_map")
                            .forGetter(i -> i.heightMap),
                    ImageLoader.HEIGHT_MAP_CODEC
                            .forGetter(i -> i.heightMapLoader),
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    Codec.intRange(DimensionType.MIN_Y * 2, DimensionType.MAX_Y * 2)
                            .optionalFieldOf("lower_bound", -64)
                            .forGetter(i -> i.lowerBound),
                    Codec.intRange(DimensionType.MIN_Y * 2, DimensionType.MAX_Y * 2)
                            .optionalFieldOf("upper_bound", 320)
                            .forGetter(i -> i.upperBound)
            ).apply(instance, GetDirectPreliminaryHeight::new)
    ).validate(df -> {
        if (df.upperBound < df.lowerBound) {
            return DataResult.error(() -> "Upper bound " + df.upperBound + " is less than lower bound " + df.lowerBound);
        } else {
            return DataResult.success(df);
        }
    });

    @Override
    @NonNull
    public DensitySampler compileSampler(CompileContext context) {
        return new Sampler(this.heightMap.value(), this.heightMapLoader.value(), this.transform, this.lowerBound, this.upperBound);
    }

    @Override
    @NonNull
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return this;
    }

    @Override
    @NonNull
    public Interval range() {
        return Interval.of(this.lowerBound, this.upperBound);
    }

    @Override
    public @Axes int domainAxes() {
        return DensityFunction.AXIS_X | DensityFunction.AXIS_Z;
    }

    @Override
    @NonNull
    public MapCodec<? extends GetDirectPreliminaryHeight> codec() {
        return CODEC;
    }

    private record Sampler(HeightMap heightMap, ImageLoader heightMapLoader, ImageTransform transform, int minValue,
                           int maxValue) implements DensitySampler {
        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {
            int index = 0;

            for (int z = 0; z < volume.sizeZ(); z++) {
                for (int x = 0; x < volume.sizeX(); x++) {
                    final int elevation = this.heightMap.getHeightValue(volume.blockX(x), volume.blockZ(z), this.heightMapLoader, this.transform) - 8;
                    final float density = Mth.clamp(elevation, this.minValue, this.maxValue);

                    for (int y = 0; y < volume.sizeY(); y++) {
                        outputBuffer.set(index, density);
                        index++;
                    }
                }
            }
        }

        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            final int elevation = this.heightMap.getHeightValue(blockX, blockZ, this.heightMapLoader, this.transform) - 8;
            return Mth.clamp(elevation, this.minValue, this.maxValue);
        }
    }
}