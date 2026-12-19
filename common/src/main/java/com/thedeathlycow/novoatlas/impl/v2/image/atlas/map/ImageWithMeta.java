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
/// sealed and permits only [BiomeMap], [NoiseMap], and [HeightMap] to implement it.
public sealed interface ImageWithMeta permits BiomeMap, HeightMap, NoiseMap {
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
        final double offsetX = mergedTransform.getOffsetX();
        final double offsetZ = mergedTransform.getOffsetZ();

        return new Bounds(
                Mth.floor(CoordinateSpace.indexToCoord(0, horizontalScale, offsetX, width)),
                Mth.floor(CoordinateSpace.indexToCoord(0, horizontalScale, offsetZ, height)),
                Mth.floor(CoordinateSpace.indexToCoord(width, horizontalScale, offsetX, width)),
                Mth.floor(CoordinateSpace.indexToCoord(height, horizontalScale, offsetZ, height))
        );
    }

    record Bounds(int minCoordX, int minCoordZ, int maxCoordX, int maxCoordZ) {
        public Bounds {
            assert maxCoordX >= minCoordX;
            assert maxCoordZ >= minCoordZ;
        }

        /// Gets the distance from the given `(x, z)` coordinate to the nearest point in the bounds.
        ///
        /// For points inside the bounds, returns `0`. For points outside the bounds, returns the distance to the
        /// clamped edge point.
        public double getDistanceToBounds(int coordX, int coordZ) {
            Vector2i p = new Vector2i(coordX, coordZ);
            Vector2i clampedEdgePoint = new Vector2i(
                    Math.clamp(p.x(), this.minCoordX, this.maxCoordX),
                    Math.clamp(p.y(), this.minCoordZ, this.maxCoordZ)
            );

            return p.distance(clampedEdgePoint);
        }

        /// Checks if the given coordinate point is inside the bounds.
        public boolean isInsideMap(int coordX, int coordZ) {
            return coordX >= this.minCoordX && coordX <= this.maxCoordX && coordZ >= this.minCoordZ && coordZ <= this.maxCoordZ;
        }
    }
}