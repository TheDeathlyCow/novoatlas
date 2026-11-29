package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Interpolator;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryFileCodec;

public class NoiseMap extends AtlasMap<Float> {
    //    noise is signed, so automatically subtract the middle value so gray is 0, black is -, white is +
    private static final int MIDDLE_VALUE = 0b1000_0000_0000_0000;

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

    public static final Codec<Holder<NoiseMap>> CODEC = RegistryFileCodec.create(NovoAtlasRegistries.NOISE_MAP, DIRECT_CODEC, false);

    public NoiseMap(ImageTransform transform, ImageSampler sampler) {
        super(transform, sampler);
    }

    public float getValue(int coordX, int coordZ, ImageLoader loader, ImageTransform baseTransform) {
        ImageTransform mergedTransform = this.transform.merge(baseTransform);

        double xR = CoordinateSpace.coordToIndexWithAlpha(
                coordX,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getRelativeOffsetZ(),
                this.data.width(loader)
        );
        double zR = CoordinateSpace.coordToIndexWithAlpha(
                coordZ,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getRelativeOffsetZ(),
                this.data.height(loader)
        );
        double height = transform.getHorizontalScaleInterpolation().sample(xR, zR, Interpolator.context(this.data, mergedTransform, loader));

        return (float) (mergedTransform.getVerticalScaleValue() * height + mergedTransform.getStartingY());
    }
}
