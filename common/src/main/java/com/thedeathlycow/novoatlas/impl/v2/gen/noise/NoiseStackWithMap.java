package com.thedeathlycow.novoatlas.impl.v2.gen.noise;

import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.NoiseMap;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NoiseStack;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.level.levelgen.synth.SmearedPerlinNoise;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApiStatus.Experimental
public class NoiseStackWithMap extends NoiseStack {

    protected final NoiseMap map;
    protected final ImageTransform transform;

    public NoiseStackWithMap(NoiseStack.Layer[] layers, NoiseMap map, ImageTransform transform) {
        super(layers);
        this.map = map;
        this.transform = transform;
    }

    @Override
    public float get(final double x, final double y, final double z) {
        if (map.isInsideMap(Mth.floor(x), Mth.floor(z))) {
            return map.getValue(Mth.floor(x), Mth.floor(z), this.transform);
        }
        float value = 0.0F;

        for (NoiseStack.Layer layer : this.layers) {
            double frequency = layer.frequency();
            value += layer.amplitude() * layer.noise().get(x * frequency, y * frequency, z * frequency);
        }

        return value;
    }


    public static NoiseStack.Builder builder(Optional<Holder<NoiseMap>> map, ImageTransform transform) {
        if (map.isPresent()) {
            return new NoiseStackWithMap.Builder(map.get().value(), transform);
        } else {
            return NoiseStack.builder();
        }
    }

    public static class Builder extends NoiseStack.Builder {
        private final List<Layer> layers = new ArrayList<>();
        private final NoiseMap map;
        private final ImageTransform transform;

        private Builder(NoiseMap map, ImageTransform transform) {
            super();
            this.map = map;
            this.transform = transform;
        }


        @Override
        public NoiseStackWithMap.Builder add(final Noise noise, final double frequency, final float amplitude) {
            this.layers.add(new NoiseStack.Layer(noise, frequency, amplitude));
            return this;
        }

        @Override
        public NoiseStackWithMap.Builder addStack(final NoiseStack stack, final double frequency, final float amplitude) {
            for (NoiseStack.Layer layer : stack.layers) {
                this.layers.add(new NoiseStack.Layer(layer.noise(), layer.frequency() * frequency, layer.amplitude() * amplitude));
            }

            return this;
        }

        @Override
        public NoiseStackWithMap build() {
            NoiseStack.Layer[] layers = this.layers.toArray(NoiseStack.Layer[]::new);
            if (this.layers.stream().allMatch(layer -> layer.noise().getClass() == PerlinNoise.class)) {
                    return new NoiseStackWithMap.Perlin(layers, this.map, this.transform);
            } else {
                return this.layers.stream().allMatch(layer -> layer.noise().getClass() == SmearedPerlinNoise.class)
                        ? new NoiseStackWithMap.SmearedPerlin(layers, this.map, this.transform)
                        : new NoiseStackWithMap(layers, this.map, this.transform);
            }
        }
    }

    public static class Perlin extends NoiseStackWithMap {
        private Perlin(final NoiseStack.Layer[] layers, NoiseMap map, ImageTransform transform) {
            super(layers, map, transform);
        }

        @Override
        public float get(final double x, final double y, final double z) {
            if (map.isInsideMap(Mth.floor(x), Mth.floor(z))) {
                return map.getValue(Mth.floor(x), Mth.floor(z), this.transform);
            }

            float value = 0.0F;

            for (NoiseStack.Layer layer : this.layers) {
                double frequency = layer.frequency();
                value += layer.amplitude() * layer.noise().get(x * frequency, y * frequency, z * frequency);
            }

            return value;
        }

        @Override
        public void addToVolume(final DensityBuffer buffer, final DensityVolume volume, final double xzScale, final double yScale, final float amplitude) {
            for (NoiseStack.Layer layer : this.layers) {
                double frequency = layer.frequency();
                layer.noise().addToVolume(buffer, volume, xzScale * frequency, yScale * frequency, amplitude * layer.amplitude());
            }
        }
    }

    public static class SmearedPerlin extends NoiseStackWithMap {
        private SmearedPerlin(final NoiseStack.Layer[] layers, NoiseMap map, ImageTransform transform) {
            super(layers, map, transform);
        }

        @Override
        public float get(final double x, final double y, final double z) {
            if (map.isInsideMap(Mth.floor(x), Mth.floor(z))) {
                return map.getValue(Mth.floor(x), Mth.floor(z), this.transform);
            }

            float value = 0.0F;

            for (NoiseStack.Layer layer : this.layers) {
                double frequency = layer.frequency();
                value += layer.amplitude() * layer.noise().get(x * frequency, y * frequency, z * frequency);
            }

            return value;
        }

        @Override
        public void addToVolume(final DensityBuffer buffer, final DensityVolume volume, final double xzScale, final double yScale, final float amplitude) {
            for (NoiseStack.Layer layer : this.layers) {
                double frequency = layer.frequency();
                layer.noise().addToVolume(buffer, volume, xzScale * frequency, yScale * frequency, amplitude * layer.amplitude());
            }
        }
    }

}
