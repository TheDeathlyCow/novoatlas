package com.thedeathlycow.novoatlas.impl.v2.image.atlas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v1.image.HeightMapImage;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.BiomeMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.BiomeMapLayer;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class Atlas {
    public static final Codec<Atlas> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    HeightMap.CODEC
                            .fieldOf("height_map")
                            .forGetter(i -> i.heightMap),
                    HeightMap.CODEC
                            .optionalFieldOf("fluid_height_map")
                            .forGetter(i -> i.fluidHeightMap),
                    BiomeMap.CODEC
                            .fieldOf("surface_biome_map")
                            .forGetter(i -> i.surfaceBiomeMap),
                    BiomeMapLayer.CODEC.listOf()
                            .fieldOf("cave_biomes")
                            .forGetter(i -> i.caveBiomes)
            ).apply(instance, Atlas::new)
    );

    public static final Codec<Holder<Atlas>> CODEC = RegistryCodecs.holder(NovoAtlasRegistries.ATLAS, DIRECT_CODEC, false);

    private final ImageTransform transform;
    private final Holder<HeightMap> heightMap;
    private final Optional<Holder<HeightMap>> fluidHeightMap;
    private final Holder<BiomeMap> surfaceBiomeMap;
    private final List<BiomeMapLayer> caveBiomes;

    public Atlas(ImageTransform transform, Holder<HeightMap> heightMap, Optional<Holder<HeightMap>> fluidHeightMap, Holder<BiomeMap> surfaceBiomeMap, List<BiomeMapLayer> caveBiomes) {
        this.transform = transform;
        this.heightMap = heightMap;
        this.fluidHeightMap = fluidHeightMap;
        this.surfaceBiomeMap = surfaceBiomeMap;
        this.caveBiomes = caveBiomes;
    }

    public int sampleFluidHeight(int x, int z, int seaLevel) {
        if (this.fluidHeightMap.isPresent()) {
            return this.fluidHeightMap.orElseThrow().value().getHeightValue(x, z, this.transform);
        } else {
            return seaLevel;
        }
    }

    public BiomeResolver createBiomeResolver(Holder<Biome> defaultBiome) {
        if (this.caveBiomes.isEmpty()) {
            return (quartX, _, quartZ) -> this.getSurfaceBiome(quartX, quartZ, defaultBiome);
        } else {
            return (quartX, quartY, quartZ) -> this.getBiomeWithCaves(quartX, quartY, quartZ, defaultBiome);
        }
    }

    public Holder<HeightMap> heightMap() {
        return heightMap;
    }

    public ImageTransform transform() {
        return transform;
    }

    public Stream<Holder<Biome>> collectPossibleBiomes() {
        Stream<Holder<Biome>> baseBiomes = this.surfaceBiomeMap.value().collectPossibleBiomes();

        if (!this.caveBiomes.isEmpty()) {
            baseBiomes = Stream.concat(
                    baseBiomes,
                    this.caveBiomes.stream().flatMap(BiomeMapLayer::collectPossibleBiomes)
            );
        }

        return baseBiomes;
    }

    @NotNull
    private Holder<Biome> getBiomeWithCaves(int quartX, int quartY, int quartZ, Holder<Biome> defaultBiome) {
        Holder<Biome> surfaceBiome = this.getSurfaceBiome(quartX, quartZ, defaultBiome);

        for (BiomeMapLayer layer : this.caveBiomes) {
            if (layer.isInLayer(quartY)) {
                return layer.getBiome(quartX, quartZ, this.transform, surfaceBiome);
            }
        }

        return surfaceBiome;
    }

    @NotNull
    private Holder<Biome> getSurfaceBiome(int quartX, int quartZ, Holder<Biome> defaultBiome) {
        return this.surfaceBiomeMap.value().getBiome(quartX, quartZ, this.transform, defaultBiome);
    }
}