package com.thedeathlycow.novoatlas.impl.v2.gen.density;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.ImageWithMeta;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.Blending;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.densityfunction.*;

public record BlendSurfaceDensity(
        Holder<HeightMap> heightMap,
        ImageTransform transform,
        DensityFunction insideMap,
        DensityFunction outsideMap,
        float blendDistance
) implements DensityFunction {
    public static final MapCodec<BlendSurfaceDensity> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    HeightMap.CODEC
                            .fieldOf("height_map")
                            .forGetter(i -> i.heightMap),
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    DensityFunction.CODEC
                            .fieldOf("inside_map")
                            .forGetter(i -> i.insideMap),
                    DensityFunction.CODEC
                            .fieldOf("outside_map")
                            .forGetter(i -> i.outsideMap),
                    ExtraCodecs.POSITIVE_FLOAT
                            .fieldOf("blend_distance")
                            .forGetter(i -> i.blendDistance)
            ).apply(instance, BlendSurfaceDensity::new)
    );

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        return new BlendSurfaceDensity.Sampler(
                this.heightMap.value(),
                this.transform,
                this.insideMap.compileSampler(context),
                this.outsideMap.compileSampler(context),
                this.blendDistance
        );
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction insideRewrite = rule.rewrite(this.insideMap);
        DensityFunction outsideRewrite = rule.rewrite(this.outsideMap);

        return insideRewrite != this.insideMap || outsideRewrite != this.outsideMap
                ? new BlendSurfaceDensity(this.heightMap, this.transform, insideRewrite, outsideRewrite, this.blendDistance)
                : this;
    }

    @Override
    public Interval range() {
        return Interval.encapsulating(this.insideMap.range(), this.outsideMap.range());
    }

    @Override
    public @Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    @Override
    public MapCodec<BlendSurfaceDensity> codec() {
        return CODEC;
    }

    private record Sampler(
            HeightMap heightMap,
            ImageTransform transform,
            DensitySampler insideMap,
            DensitySampler outsideMap,
            float blendDistance
    ) implements BlendedSampler {
        @Override
        public void sampleBlendedVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume, ImageWithMeta.Bounds bounds) {
            this.insideMap.sampleVolume(context, outputBuffer, volume);

            try (ScopedDensityBuffer outsideBuffer = context.acquireBuffer(volume)) {
                this.outsideMap.sampleVolume(context, outsideBuffer, volume);
                int index = 0;

                for (int x = 0; x < volume.sizeX(); x++) {
                    for (int z = 0; z < volume.sizeZ(); z++) {
                        final float alpha = Blending.smoothstep(
                                0,
                                this.blendDistance,
                                (float) bounds.getDistanceToBounds(volume.blockX(x), volume.blockZ(z))
                        );

                        for (int y = 0; y < volume.sizeY(); y++) {
                            float outsideValue = outsideBuffer.get(index);
                            float insideValue = outputBuffer.get(index);
                            float blended3DValue = Mth.lerp(alpha, insideValue, outsideValue);

                            outputBuffer.set(index, blended3DValue);

                            index++;
                        }
                    }
                }
            }
        }

        @Override
        public float sampleBlendedValue(SamplerContext context, int blockX, int blockY, int blockZ, float alpha, ImageWithMeta.Bounds bounds) {
            float inside = insideMap.sampleValue(context, blockX, blockY, blockZ);
            float outside = outsideMap.sampleValue(context, blockX, blockY, blockZ);
            return Mth.lerp(alpha, inside, outside);
        }
    }
}