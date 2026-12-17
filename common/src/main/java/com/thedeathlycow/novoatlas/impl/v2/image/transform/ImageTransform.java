package com.thedeathlycow.novoatlas.impl.v2.image.transform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Interpolator;

import java.util.Optional;

public record ImageTransform(
        Optional<ImageWrapping> imageWrapping,
        Scaling scaling,
        CenterOffset centerOffset,
        int startingY
) {
    public static final ImageTransform DEFAULT = new ImageTransform(
            Optional.empty(),
            Scaling.DEFAULT,
            CenterOffset.DEFAULT,
            0
    );

    public static final Codec<ImageTransform> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ImageWrapping.CODEC
                            .optionalFieldOf("image_wrapping")
                            .forGetter(i -> i.imageWrapping),
                    Scaling.CODEC
                            .optionalFieldOf("scaling", DEFAULT.scaling())
                            .forGetter(i -> i.scaling),
                    CenterOffset.CODEC
                            .optionalFieldOf("center_offset", DEFAULT.centerOffset())
                            .forGetter(i -> i.centerOffset),
                    Codec.INT
                            .optionalFieldOf("starting_y", DEFAULT.startingY())
                            .forGetter(i -> i.startingY)
            ).apply(instance, ImageTransform::new)
    );

    public static final Codec<ImageTransform> HORIZONTAL_CODEC = CODEC.validate(transform -> {
        if (transform.startingY != 0) {
            return DataResult.error(() -> "Horizontal-only transform uses non-zero starting_y (biome maps cant use starting_y)");
        } else {
            return DataResult.success(transform);
        }
    });

    public boolean isUnitTransform() {
        return this == DEFAULT || (this.imageWrapping.isEmpty() && this.scaling.isUnitScaling() && this.centerOffset.isUnitOffset() && this.startingY == 0);
    }

    /// Merges another transform into this one.
    ///
    /// The scales are multiplied, and the offsets are added.
    ///
    /// Uses this transform's wrapping and/or interpolation if they are non-empty, otherwise falls back to the wrapping
    /// and/or interpolation provided by `other`.
    public ImageTransform merge(ImageTransform other) {
        if (this.isUnitTransform()) {
            return other;
        }

        if (other.isUnitTransform()) {
            return this;
        }

        return new ImageTransform(
                this.imageWrapping.or(() -> other.imageWrapping),
                this.scaling.merge(other.scaling),
                this.centerOffset.merge(other.centerOffset),
                this.startingY + other.startingY
        );
    }

    public ImageWrapping getImageWrapping() {
        return this.imageWrapping.orElse(ImageWrapping.CLAMP_TO_EDGE);
    }

    public float getVerticalScaleValue() {
        return this.scaling.verticalScale();
    }

    public float getHorizontalScaleValue() {
        return this.scaling.horizontalScale().value();
    }

    public Interpolator getHorizontalScaleInterpolation() {
        return this.scaling.horizontalScale().getInterpolation();
    }

    public double getOffsetX() {
        return this.centerOffset.x();
    }

    public double getOffsetZ() {
        return this.centerOffset.z();
    }

    public int getStartingY() {
        return startingY;
    }
}