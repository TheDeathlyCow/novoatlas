package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;
import net.minecraft.util.Mth;
import org.joml.Vector2i;
import org.jspecify.annotations.NonNull;

/// Common interface for objects that provide 2D image data with a transform, as well as potentially other metadata.
///
/// Images may use arbitrary coordinate spaces for sampling (e.g., in blocks or in biome quarts), and may require
/// additional data to do their sampling. So, this interface does not provide a common sampling method. Instead, it is
/// sealed and permits only [BiomeMap] and [HeightMap] to implement it.
public sealed interface ImageWithMeta permits BiomeMap, HeightMap {
    ImageTransform transform();

    ImageSampler data();

    /// Computes the bounds of the image in the coordinate space of the image (e.g., in blocks or in biome quarts).
    ///
    /// @param baseTransform A base transform from an atlas.
    default @NonNull Bounds computeBounds(@NonNull ImageTransform baseTransform) {
        final ImageTransform mergedTransform = this.transform().merge(baseTransform);
        final int width = this.data().width();
        final int height = this.data().height();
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

    /// Checks if the given coordinate point is inside the image.
    ///
    /// @param coordX The X-point to test, in the coordinate space of the image (e.g., in blocks or in biome quarts).
    /// @param coordZ The z-point to test, in the coordinate space of the image (e.g., in blocks or in biome quarts).z
    /// @param baseTransform A base transform from an atlas.
    default boolean isCoordInsideMap(int coordX, int coordZ, ImageTransform baseTransform) {
        final ImageTransform mergedTransform = this.transform().merge(baseTransform);
        final int width = this.data().width();
        final int height = this.data().height();
        final float horizontalScale = mergedTransform.getHorizontalScaleValue();
        final double offsetX = mergedTransform.getRelativeOffsetX();
        final double offsetZ = mergedTransform.getRelativeOffsetZ();

        double xR = CoordinateSpace.coordToIndexWithAlpha(coordX, horizontalScale, offsetX, width);
        double zR = CoordinateSpace.coordToIndexWithAlpha(coordZ, horizontalScale, offsetZ, height);

        return xR >= 0 && xR <= width && zR >= 0 && zR <= height;
    }

    record Bounds(int minCoordX, int minCoordZ, int maxCoordX, int maxCoordZ) {
        public double getDistanceToEdge(int x, int z) {
            Vector2i p = new Vector2i(x, z);
            Vector2i clampedEdgePoint = new Vector2i(
                    Mth.clamp(p.x(), this.minCoordX, this.maxCoordX),
                    Mth.clamp(p.y(), this.minCoordZ, this.maxCoordZ)
            );

            return p.distance(clampedEdgePoint);
        }
    }
}