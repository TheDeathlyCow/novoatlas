package com.thedeathlycow.novoatlas.impl.v2.gen.noise;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.NoiseMap;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NoiseStack;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

public class NormalNoiseWithMap extends NormalNoise {

    public static final Codec<NormalNoiseWithMap> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                        Parameters.CODEC
                                .fieldOf("parameters")
                                .forGetter(i -> i.parameters),
                        NoiseMap.CODEC
                                .fieldOf("map")
                                .forGetter(i -> i.map),
                    ImageLoader.NOISE_MAP_CODEC
                            .forGetter(i -> i.loader),
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform)
                ).apply(instance, NormalNoiseWithMap::new));


    private final Holder<NoiseMap> map;
    private final Holder<ImageLoader> loader;
    private final ImageTransform transform;

    public NormalNoiseWithMap(final NormalNoise.Parameters parameters, Holder<NoiseMap> map, Holder<ImageLoader> loader, ImageTransform transform) {
        super(parameters);
        this.map = map;
        this.loader = loader;
        this.transform = transform;
    }



    public int getMinBlockX() {
        return this.map.value().getMinBlockX();
    }
    public int getMaxBlockX() {
        return this.map.value().getMaxBlockX();
    }
    public int getMinBlockZ() {
        return this.map.value().getMinBlockZ();
    }
    public int getMaxBlockZ() {
        return this.map.value().getMaxBlockZ();
    }

    @Override
    public String toString() {
        return "NormalNoiseWithMap[map=" + this.map.value() + ", parameters=" + this.parameters + "]";
    }

    @Override
    public Noise create(final RandomSource random) {
        PositionalRandomFactory firstRandom = random.forkPositional();
        PositionalRandomFactory secondRandom = random.forkPositional();
        NoiseStackWithMap.Builder stack = NoiseStackWithMap.builder(this.map.value(), this.loader.value(), this.transform);

        for (NormalNoise.OctaveInfo octave : this.octaves) {
            String octaveSeed = octave.seed();
            Noise firstNoise = new PerlinNoise(firstRandom.fromHashOf(octaveSeed));
            Noise secondNoise = new PerlinNoise(secondRandom.fromHashOf(octaveSeed));
            float valueFactor = (float) (this.normalizationFactor * octave.amplitude());
            stack.add(firstNoise, octave.frequency(), valueFactor);
            stack.add(secondNoise, octave.frequency() * 1.0181268882175227, valueFactor);
        }

        return stack.build();
    }
}
