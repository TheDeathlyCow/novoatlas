package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v1.image.MapInfo;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Interpolator;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryFileCodec;
import net.minecraft.util.Mth;
import org.joml.Vector2fc;
import org.joml.Vector2i;

public final class HeightMap {
    public static final Codec<HeightMap> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    ImageSampler.BASE_CODEC
                            .fieldOf("data")
                            .forGetter(i -> i.data)
            ).apply(instance, HeightMap::new)
    );
    public static final Codec<Holder<HeightMap>> CODEC = RegistryFileCodec.create(NovoAtlasRegistries.HEIGHT_MAP, DIRECT_CODEC, false);

    private final ImageTransform transform;
    private final ImageSampler data;

    public HeightMap(ImageTransform transform, ImageSampler data) {
        this.transform = transform;
        this.data = data;
    }

    public int getHeightValue(int coordX, int coordZ, ImageTransform baseTransform) {
        ImageTransform mergedTransform = this.transform.merge(baseTransform);

        double xR = CoordinateSpace.coordToIndexWithAlpha(
                coordX,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getRelativeOffsetX(),
                this.data.width()
        );
        double zR = CoordinateSpace.coordToIndexWithAlpha(
                coordZ,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getRelativeOffsetZ(),
                this.data.height()
        );

        double height = transform.getHorizontalScaleInterpolation().sample(xR, zR, Interpolator.context(this.data, mergedTransform));

        return (int) Math.round(mergedTransform.getVerticalScaleValue() * height + mergedTransform.getStartingY());
    }

    public Bounds computeBounds(ImageTransform baseTransform) {
        final ImageTransform mergedTransform = this.transform.merge(baseTransform);
        final int width = this.data.width();
        final int height = this.data.height();
        final float horizontalScale = mergedTransform.getHorizontalScaleValue();
        final double offsetX = mergedTransform.getRelativeOffsetX();
        final double offsetZ = mergedTransform.getRelativeOffsetZ();

        return new Bounds(
                Mth.floor(CoordinateSpace.indexToCoord(0, horizontalScale, offsetX, width)),
                Mth.floor(CoordinateSpace.indexToCoord(0, horizontalScale, offsetZ, height)),
                Mth.floor(CoordinateSpace.indexToCoord(width, horizontalScale, offsetX, width)),
                Mth.floor(CoordinateSpace.indexToCoord(height, horizontalScale, offsetZ, height))
        );
    }

    public boolean isBlockInsideMap(int blockX, int blockZ, ImageTransform baseTransform) {
        final ImageTransform mergedTransform = this.transform.merge(baseTransform);
        final int width = this.data.width();
        final int height = this.data.height();
        final float horizontalScale = mergedTransform.getHorizontalScaleValue();
        final double offsetX = mergedTransform.getRelativeOffsetX();
        final double offsetZ = mergedTransform.getRelativeOffsetZ();

        double xR = CoordinateSpace.coordToIndexWithAlpha(blockX, horizontalScale, offsetX, width);
        double zR = CoordinateSpace.coordToIndexWithAlpha(blockZ, horizontalScale, offsetZ, height);

        return xR >= 0 && xR <= width && zR >= 0 && zR <= height;
    }

    public record Bounds(int minBlockX, int minBlockZ, int maxBlockX, int maxBlockZ) {
        public double getDistanceToEdge(int x, int z) {
            Vector2i p = new Vector2i(x, z);
            Vector2i clampedEdgePoint = new Vector2i(
                    Mth.clamp(p.x(), this.minBlockX, this.maxBlockX),
                    Mth.clamp(p.y(), this.minBlockZ, this.maxBlockZ)
            );

            return p.distance(clampedEdgePoint);
        }
    }
}