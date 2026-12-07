package com.thedeathlycow.novoatlas.impl.v2.gen.biome;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.BiomeMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.math.Blending;
import com.thedeathlycow.novoatlas.mixin.accessor.BiomeSourceAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import java.util.stream.Stream;

public class BlendAtlasToRandomBiomeSource extends BiomeSource {
    public static final MapCodec<BlendAtlasToRandomBiomeSource> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Atlas.CODEC
                            .fieldOf("atlas")
                            .forGetter(i -> i.atlas),
                    BiomeSource.CODEC
                            .fieldOf("outside_map")
                            .forGetter(i -> i.outsideMap),
                    ExtraCodecs.POSITIVE_FLOAT
                            .fieldOf("blend_distance")
                            .forGetter(i -> i.blendDistance),
                    NormalNoise.CODEC
                            .optionalFieldOf("normal_noise", Holder.direct(NoiseData.DEFAULT_SHIFT))
                            .forGetter(i -> i.blendNoise)
            ).apply(instance, BlendAtlasToRandomBiomeSource::new)
    );

    private final Holder<Atlas> atlas;
    private final BiomeSource outsideMap;
    private final float blendDistance;
    private final Holder<NormalNoise> blendNoise;

    public BlendAtlasToRandomBiomeSource(
            Holder<Atlas> atlas,
            BiomeSource outsideMap,
            float blendDistance,
            Holder<NormalNoise> blendNoise
    ) {
        this.atlas = atlas;
        this.outsideMap = outsideMap;
        this.blendDistance = blendDistance;
        this.blendNoise = blendNoise;
    }

    @Override
    protected MapCodec<BlendAtlasToRandomBiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(
                this.atlas.value().collectPossibleBiomes(),
                // this is necessary because java is dumb
                ((BiomeSourceAccessor) outsideMap).invokeCollectPossibleBiomes()
        );
    }

    @Override
    public BiomeResolver createResolver(Climate.Sampler sampler) {
        BiomeResolver insideMapResolver = this.atlas.value().createBiomeResolver();
        BiomeResolver outsideMapResolver = this.outsideMap.createResolver(sampler);
        return new BlendAtlasToRandomBiomeSource.BlendedBiomeResolver(
                this.atlas.value(),
                insideMapResolver,
                outsideMapResolver,
                this.blendDistance,
                this.blendNoise.value().create(new XoroshiroRandomSource(67L))
        );
    }

    private record BlendedBiomeResolver(
            Atlas atlas,
            BiomeResolver insideMapResolver,
            BiomeResolver outsideMapResolver,
            float blendDistance,
            Noise blendNoise
    ) implements BiomeResolver {
        @Override
        public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
            // TODO: use surface map for bounds instead
            HeightMap heightMap = this.atlas.heightMap().value();
            HeightMap.Bounds bounds = heightMap.computeBounds(this.atlas.transform());
            BiomeMap surfaceBiomes = this.atlas.surfaceBiomeMap().value();

            int blockX = QuartPos.toBlock(quartX);
            int blockZ = QuartPos.toBlock(quartZ);

            if (this.atlas.isBlockInsideHeightMap(blockX, blockZ)) {
                return this.insideMapResolver.getNoiseBiome(quartX, quartY, quartZ);
            }

            float distanceToEdge = (float) bounds.getDistanceToEdge(blockX, blockZ);

            float alpha = Blending.smoothstep(0, this.blendDistance * 4f, distanceToEdge);

            if (alpha >= 1.0f) {
                return this.outsideMapResolver.getNoiseBiome(quartX, quartY, quartZ);
            }

            alpha = Blending.smoothstep(0f, 1f, alpha);

            float noise = Mth.clamp(this.generateNoise(quartX, quartZ, 0.25f, 0.15f), 0f, 1f);

            if (noise < alpha) {
                return this.outsideMapResolver.getNoiseBiome(quartX, quartY, quartZ);
            }

            return this.insideMapResolver.getNoiseBiome(
                    Mth.floor(this.generateNoise(quartX, quartZ, quartX, 4f)),
                    quartY,
                    Mth.floor(this.generateNoise(quartX, quartZ, quartZ, 4f))
            );
        }

        private float generateNoise(int x, int z, float offset, float blurriness) {
            return offset + this.blendNoise.get(x, 0, z) * blurriness;
        }
    }
}