package com.thedeathlycow.novoatlas.impl.v2.gen.density;

import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.ImageWithMeta;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.Blending;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public interface BlendedSampler extends DensitySampler {
    HeightMap heightMap();

    ImageTransform transform();

    DensitySampler insideMap();

    DensitySampler outsideMap();

    float blendDistance();

    @Override
    default void sampleVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume) {
        ImageWithMeta.Bounds bounds = this.heightMap().computeBounds(this.transform());

        // if the volume does not overlap the transition area then just use the outside map function
        // this includes the inside of the map!
        if (!this.volumeOverlapsHeightMap(volume, Mth.ceil(this.blendDistance()), bounds)) {
            this.outsideMap().sampleVolume(context, outputBuffer, volume);
            return;
        }
        // if the volume is entirely contained in the interior image then just use the inside map function
        if (this.volumeInsideHeightMap(volume, bounds)) {
            this.insideMap().sampleVolume(context, outputBuffer, volume);
            return;
        }

        this.sampleBlendedVolume(context, outputBuffer, volume, bounds);
    }

    @Override
    default float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
        ImageWithMeta.Bounds bounds = this.heightMap().computeBounds(this.transform());
        float alpha = Blending.smoothstep(0, this.blendDistance(), (float) bounds.getDistanceToBounds(blockX, blockZ));

        if (alpha >= 1.0) {
            return this.outsideMap().sampleValue(context, blockX, blockY, blockZ);
        }

        if (alpha <= 0) {
            return this.insideMap().sampleValue(context, blockX, blockY, blockZ);
        }

        return this.sampleBlendedValue(context, blockX, blockY, blockZ, alpha, bounds);
    }

    void sampleBlendedVolume(SamplerContext context, DensityBuffer outputBuffer, DensityVolume volume, ImageWithMeta.Bounds bounds);

    float sampleBlendedValue(SamplerContext context, int blockX, int blockY, int blockZ, float alpha, ImageWithMeta.Bounds bounds);

    private boolean volumeOverlapsHeightMap(DensityVolume volume, int buffer, ImageWithMeta.Bounds bounds) {
        return volume.minBlockX() <= bounds.maxCoordX() + buffer
                && volume.maxBlockX() >= bounds.minCoordX() - buffer
                && volume.minBlockZ() <= bounds.maxCoordZ() + buffer
                && volume.maxBlockZ() >= bounds.minCoordZ() - buffer;
    }

    private boolean volumeInsideHeightMap(DensityVolume volume, ImageWithMeta.Bounds bounds) {
        return volume.minBlockX() >= bounds.minCoordX()
                && volume.maxBlockX() <= bounds.maxCoordX()
                && volume.minBlockZ() >= bounds.minCoordZ()
                && volume.maxBlockZ() <= bounds.maxCoordZ();
    }
}