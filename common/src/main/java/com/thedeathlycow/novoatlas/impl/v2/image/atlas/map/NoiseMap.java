package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Interpolator;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryFileCodec;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public final class NoiseMap implements ImageWithMeta {
    private static final int SCALING_FACTOR = 0xFFFF;

    public static final Codec<NoiseMap> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    ImageSampler.BASE_CODEC
                            .fieldOf("data")
                            .forGetter(i -> i.data)
            ).apply(instance, NoiseMap::new)
    );

    private final ImageTransform transform;
    private final ImageSampler data;
    private Supplier<Bounds> bounds = null;

    public static final Codec<Holder<NoiseMap>> CODEC = RegistryFileCodec.create(NovoAtlasRegistries.NOISE_MAP, DIRECT_CODEC, true);

    public NoiseMap(ImageTransform transform, ImageSampler data) {
        this.transform = transform; this.data = data;
        this.bounds = Suppliers.memoize(() -> this.computeBounds(ImageTransform.DEFAULT));
    }

    public float getValue(int coordX, int coordZ, ImageTransform baseTransform) {
        ImageTransform mergedTransform = this.transform.merge(baseTransform);

        double xR = CoordinateSpace.coordToIndexWithAlpha(
                coordX,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getOffsetX(),
                this.data.width()
        );
        double zR = CoordinateSpace.coordToIndexWithAlpha(
                coordZ,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getOffsetZ(),
                this.data.height()
        );
        double height = transform.getHorizontalScaleInterpolation().sample(xR, zR, Interpolator.context(this.data, mergedTransform));

        height = height / SCALING_FACTOR;
        height -= 0.5;
        return (float) (mergedTransform.getVerticalScaleValue() * height + mergedTransform.getStartingY());
    }

    @Override
    public ImageTransform transform() {
        return this.transform;
    }

    @Override
    public ImageSampler data() {
        return this.data;
    }

    public boolean isInsideMap(int blockX, int blockZ) {
        return this.bounds.get().isInsideMap(blockX, blockZ);
    }
}
