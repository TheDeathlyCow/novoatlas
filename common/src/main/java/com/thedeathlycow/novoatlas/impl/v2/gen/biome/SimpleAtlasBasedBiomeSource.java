package com.thedeathlycow.novoatlas.impl.v2.gen.biome;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public final class SimpleAtlasBasedBiomeSource extends BiomeSource {
    public static final MapCodec<SimpleAtlasBasedBiomeSource> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Atlas.CODEC
                            .fieldOf("atlas")
                            .forGetter(i -> i.atlas),
                    Biome.CODEC
                            .fieldOf("default_biome")
                            .forGetter(i -> i.defaultBiome)
            ).apply(instance, SimpleAtlasBasedBiomeSource::new)
    );

    private final Holder<Atlas> atlas;
    private final Holder<Biome> defaultBiome;

    public SimpleAtlasBasedBiomeSource(Holder<Atlas> atlas, Holder<Biome> defaultBiome) {
        this.atlas = atlas;
        this.defaultBiome = defaultBiome;
    }

    @Override
    protected MapCodec<SimpleAtlasBasedBiomeSource> codec() {
        return CODEC;
    }

    @Override
    @NotNull
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        Stream<Holder<Biome>> atlasBiomes = this.atlas.value().collectPossibleBiomes();
        return Stream.concat(Stream.of(this.defaultBiome), atlasBiomes);
    }

    @Override
    public BiomeResolver createResolver(Climate.Sampler sampler) {
        return this.atlas.value().createBiomeResolver(this.defaultBiome);
    }
}