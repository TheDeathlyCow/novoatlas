package com.thedeathlycow.novoatlas.impl.v2.gen.noise;

import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.NoiseMap;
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

@ApiStatus.Experimental
public class NoiseStackWithMap extends NoiseStack {
    protected final NoiseMap map;

    public NoiseStackWithMap(NoiseStack.Layer[] layers, NoiseMap map) {
        super(layers);
        this.map = map;
    }

    @Override
    public float get(final double x, final double y, final double z) {
        if (map.isInsideMap(Mth.floor(x), Mth.floor(z))) {
            return map.getValue(Mth.floor(x), Mth.floor(z));
        }
        float value = 0.0F;

        for (NoiseStack.Layer layer : this.layers) {
            double frequency = layer.frequency();
            value += layer.amplitude() * layer.noise().get(x * frequency, y * frequency, z * frequency);
        }

        return value;
    }


    public static NoiseStack.Builder builder(Holder<NoiseMap> map) {
        return new NoiseStackWithMap.Builder(map.value());
    }

    public static class Builder extends NoiseStack.Builder {
        private final List<Layer> layers = new ArrayList<>();
        private final NoiseMap map;

        private Builder(NoiseMap map) {
            super();
            this.map = map;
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
                return new NoiseStackWithMap.Perlin(layers, this.map);
            } else {
                return this.layers.stream().allMatch(layer -> layer.noise().getClass() == SmearedPerlinNoise.class)
                        ? new NoiseStackWithMap.SmearedPerlin(layers, this.map)
                        : new NoiseStackWithMap(layers, this.map);
            }
        }
    }

    public static class Perlin extends NoiseStackWithMap {
        private Perlin(final NoiseStack.Layer[] layers, NoiseMap map) {
            super(layers, map);
        }

        @Override
        public float get(final double x, final double y, final double z) {
            int blockX = Mth.floor(x);
            int blockZ = Mth.floor(z);

            if (map.isInsideMap(blockX, blockZ)) {
                return map.getValue(blockX, blockZ);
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
        private SmearedPerlin(final NoiseStack.Layer[] layers, NoiseMap map) {
            super(layers, map);
        }

        @Override
        public float get(final double x, final double y, final double z) {
            int blockX = Mth.floor(x);
            int blockZ = Mth.floor(z);

            if (map.isInsideMap(blockX, blockZ)) {
                return map.getValue(blockX, blockZ);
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
