package com.thedeathlycow.novoatlas.impl.v2.gen.biome;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public final class SimpleAtlasBasedBiomeSource extends BiomeSource {
    public static final MapCodec<SimpleAtlasBasedBiomeSource> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Atlas.CODEC
                            .fieldOf("atlas")
                            .forGetter(i -> i.atlas)
            ).apply(instance, SimpleAtlasBasedBiomeSource::new)
    );

    private final Holder<Atlas> atlas;

    public SimpleAtlasBasedBiomeSource(Holder<Atlas> atlas) {
        this.atlas = atlas;
    }

    @Override
    protected MapCodec<SimpleAtlasBasedBiomeSource> codec() {
        return CODEC;
    }

    @Override
    @NotNull
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.atlas.value().collectPossibleBiomes();
    }

    @Override
    public NoiseBiomeResolver createResolver(Climate.Sampler sampler) {
        return this.atlas.value().createBiomeResolver();
    }
}