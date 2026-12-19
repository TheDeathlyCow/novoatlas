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

public record BlendFinalDensity(
        Holder<HeightMap> heightMap,
        ImageTransform transform,
        DensityFunction preliminaryHeight,
        DensityFunction insideMap,
        DensityFunction outsideMap,
        float blendDistance
) implements DensityFunction {
    public static final MapCodec<BlendFinalDensity> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    HeightMap.CODEC
                            .fieldOf("height_map")
                            .forGetter(i -> i.heightMap),
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    DensityFunction.CODEC
                            .fieldOf("preliminary_height")
                            .forGetter(i -> i.preliminaryHeight),
                    DensityFunction.CODEC
                            .fieldOf("inside_map")
                            .forGetter(i -> i.insideMap),
                    DensityFunction.CODEC
                            .fieldOf("outside_map")
                            .forGetter(i -> i.outsideMap),
                    ExtraCodecs.POSITIVE_FLOAT
                            .fieldOf("blend_distance")
                            .forGetter(i -> i.blendDistance)
            ).apply(instance, BlendFinalDensity::new)
    );

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        return new BlendFinalDensity.Sampler(
                this.heightMap.value(),
                this.transform,
                this.preliminaryHeight.compileSampler(context),
                this.insideMap.compileSampler(context),
                this.outsideMap.compileSampler(context),
                this.blendDistance
        );
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction preliminaryHeight = rule.rewrite(this.preliminaryHeight);
        DensityFunction insideRewrite = rule.rewrite(this.insideMap);
        DensityFunction outsideRewrite = rule.rewrite(this.outsideMap);

        return insideRewrite != this.insideMap || outsideRewrite != this.outsideMap || preliminaryHeight != this.preliminaryHeight
                ? new BlendFinalDensity(this.heightMap, this.transform, preliminaryHeight, insideRewrite, outsideRewrite, this.blendDistance)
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
    public MapCodec<BlendFinalDensity> codec() {
        return CODEC;
    }

    private record Sampler(
            HeightMap heightMap,
            ImageTransform transform,
            DensitySampler preliminaryHeight,
            DensitySampler insideMap,
            DensitySampler outsideMap,
            float blendDistance
    ) implements BlendedSampler {
        @Override
        public void sampleBlendedVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume, ImageWithMeta.Bounds bounds) {
            this.preliminaryHeight.sampleVolume(context, outputBuffer, volume);

            try (
                    ScopedDensityBuffer insideBuffer = context.acquireBuffer(volume);
                    ScopedDensityBuffer outsideBuffer = context.acquireBuffer(volume);
            ) {
                this.insideMap.sampleVolume(context, insideBuffer, volume);
                this.outsideMap.sampleVolume(context, outsideBuffer, volume);
                int index = 0;

                for (int x = 0; x < volume.sizeX(); x++) {
                    for (int z = 0; z < volume.sizeZ(); z++) {
                        final float alpha = Blending.smoothstep(
                                0,
                                this.blendDistance,
                                (float) bounds.getDistanceToBounds(volume.blockX(x), volume.blockZ(z))
                        );
                        final float tapering = taperWeight(alpha);

                        for (int y = 0; y < volume.sizeY(); y++) {
                            float height = outputBuffer.get(index) + 8;
                            float yOffset = Math.clamp(height - volume.blockY(y), -5, 5);
                            float heightDensity = yOffset / 5;

                            float outsideValue = outsideBuffer.get(index);
                            float insideValue = insideBuffer.get(index);
                            float blended3DValue = Mth.lerp(alpha, insideValue, outsideValue);

                            outputBuffer.set(index, tapering * heightDensity + blended3DValue);

                            index++;
                        }
                    }
                }
            }
        }

        @Override
        public float sampleBlendedValue(SamplerContext context, int blockX, int blockY, int blockZ, float alpha, ImageWithMeta.Bounds bounds) {
            float elevation = this.preliminaryHeight.sampleValue(context, blockX, blockY, blockZ) + 8;
            float yOffset = Math.clamp(elevation - blockY, -5, 5);
            float heightDensity = yOffset / 5;

            float inside = insideMap.sampleValue(context, blockX, blockY, blockZ);
            float outside = outsideMap.sampleValue(context, blockX, blockY, blockZ);
            return taperWeight(alpha) * heightDensity + Mth.lerp(alpha, inside, outside);
        }

        private static float taperWeight(float alpha) {
            return 4.0f * alpha * (1.0f - alpha);
        }
    }
}