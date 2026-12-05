package com.thedeathlycow.novoatlas.impl.v2.image.atlas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.BiomeMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.BiomeMapLayer;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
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
                            .optionalFieldOf("cave_biomes", Collections.emptyList())
                            .forGetter(i -> i.caveBiomes),
                    ExtraCodecs.NON_NEGATIVE_INT
                            .optionalFieldOf("surface_range", 12)
                            .forGetter(i -> i.surfaceRange)
            ).apply(instance, Atlas::new)
    );

    public static final Codec<Holder<Atlas>> CODEC = RegistryCodecs.holder(NovoAtlasRegistries.ATLAS, DIRECT_CODEC, false);

    private final ImageTransform transform;
    private final Holder<HeightMap> heightMap;
    private final Optional<Holder<HeightMap>> fluidHeightMap;
    private final Holder<BiomeMap> surfaceBiomeMap;
    private final List<BiomeMapLayer> caveBiomes;
    private final int surfaceRange;

    public Atlas(ImageTransform transform, Holder<HeightMap> heightMap, Optional<Holder<HeightMap>> fluidHeightMap, Holder<BiomeMap> surfaceBiomeMap, List<BiomeMapLayer> caveBiomes, int surfaceRange) {
        this.transform = transform;
        this.heightMap = heightMap;
        this.fluidHeightMap = fluidHeightMap;
        this.surfaceBiomeMap = surfaceBiomeMap;
        this.caveBiomes = caveBiomes;
        this.surfaceRange = surfaceRange;
    }

    public int sampleHeight(int blockX, int blockZ) {
        return this.heightMap.value().getHeightValue(blockX, blockZ, this.transform);
    }

    public int sampleFluidHeight(int blockX, int blockZ, int seaLevel) {
        if (this.fluidHeightMap.isPresent()) {
            return this.fluidHeightMap.orElseThrow().value().getHeightValue(blockX, blockZ, this.transform);
        } else {
            return seaLevel;
        }
    }

    public boolean isBlockInsideHeightMap(int blockX, int blockZ) {
        return this.heightMap.value().isBlockInsideMap(blockX, blockZ, this.transform);
    }

    public boolean isBlockInsideFluidHeightMap(int blockX, int blockZ) {
        if (this.fluidHeightMap.isPresent()) {
            return this.fluidHeightMap.orElseThrow().value().isBlockInsideMap(blockX, blockZ, this.transform);
        } else {
            return false;
        }
    }

    public BiomeResolver createBiomeResolver() {
        if (this.caveBiomes.isEmpty()) {
            return (quartX, _, quartZ) -> this.getSurfaceBiome(quartX, quartZ);
        } else {
            return (quartX, quartY, quartZ) -> this.getBiomeWithCaves(quartX, quartY, quartZ);
        }
    }

    public Holder<HeightMap> heightMap() {
        return heightMap;
    }

    public Holder<BiomeMap> surfaceBiomeMap() {
        return surfaceBiomeMap;
    }

    public List<BiomeMapLayer> caveBiomes() {
        return caveBiomes;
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
    private Holder<Biome> getBiomeWithCaves(int quartX, int quartY, int quartZ) {
        Holder<Biome> surfaceBiome = this.getSurfaceBiome(quartX, quartZ);

        // ensures that cave biomes stay below the surface
        int blockY = QuartPos.toBlock(quartY);
        int elevation = this.sampleHeight(QuartPos.toBlock(quartX), QuartPos.toBlock(quartZ));

        if (blockY > elevation - this.surfaceRange) {
            return surfaceBiome;
        }

        for (BiomeMapLayer layer : this.caveBiomes) {
            if (layer.isBlockInLayer(blockY)) {
                return layer.getBiome(quartX, quartZ, this.transform, surfaceBiome);
            }
        }

        return surfaceBiome;
    }

    @NotNull
    private Holder<Biome> getSurfaceBiome(int quartX, int quartZ) {
        return this.surfaceBiomeMap.value().getBiome(quartX, quartZ, this.transform, null);
    }
}