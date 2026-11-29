package com.thedeathlycow.novoatlas.impl.v2.image.sampler;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.data.ImageData;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class SingleImageSampler implements ImageSampler {
    public static final MapCodec<SingleImageSampler> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ImageLoader.CODEC
                            .fieldOf("loader")
                            .forGetter(i -> i.loader),
                    Identifier.CODEC
                            .fieldOf("image_id")
                            .forGetter(i -> i.imageId)
            ).apply(instance, SingleImageSampler::new)
    );

    private final Holder<ImageLoader> loader;
    private final Identifier imageId;
    private @Nullable ImageData data;

    public SingleImageSampler(Holder<ImageLoader> loader, Identifier imageId) {
        this.loader = loader;
        this.imageId = imageId;
        this.data = null;
    }

    @Override
    public int getPixelValue(int pixelX, int pixelZ) {
        return this.getImageData().getPixelValue(pixelX, pixelZ);
    }

    @Override
    public MapCodec<SingleImageSampler> codec() {
        return CODEC;
    }

    @Override
    public int width() {
        return this.getImageData().width();
    }

    @Override
    public int height() {
        return this.getImageData().height();
    }

    private ImageData getImageData() {
        if (this.data == null) {
            this.data = this.loader.value().get(this.imageId).join();
        }

        return this.data;
    }
}