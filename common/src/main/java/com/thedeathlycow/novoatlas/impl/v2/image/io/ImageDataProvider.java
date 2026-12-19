package com.thedeathlycow.novoatlas.impl.v2.image.io;

import com.mojang.serialization.MapCodec;
import com.thedeathlycow.novoatlas.impl.v2.image.data.ColorImageData;
import com.thedeathlycow.novoatlas.impl.v2.image.data.GrayscaleImageData;
import com.thedeathlycow.novoatlas.impl.v2.image.data.ImageData;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasBuiltinRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.NonNull;

import java.awt.image.BufferedImage;
import java.util.function.Function;

public sealed interface ImageDataProvider<I extends ImageData> permits ImageDataProvider.Grayscale16Bit, ImageDataProvider.Color32Bit {
    MapCodec<ImageDataProvider<?>> CODEC = NovoAtlasBuiltinRegistries.IMAGE_DATA_PROVIDER_TYPE.byNameCodec()
            .dispatchMap(ImageDataProvider::codec, Function.identity());

    default ResourceKey<Registry<I>> registryId() {
        return this.getResourceIndex().registryId();
    }

    @NonNull I fromBufferedImage(@NonNull BufferedImage image);

    @NonNull ResourceIndex<I> getResourceIndex();

    @NonNull MapCodec<? extends ImageDataProvider<I>> codec();

    static Grayscale16Bit grayScale16bit() {
        return Grayscale16Bit.INSTANCE;
    }

    static Color32Bit color32bit() {
        return Color32Bit.INSTANCE;
    }

    final class Grayscale16Bit implements ImageDataProvider<GrayscaleImageData> {
        private static final Grayscale16Bit INSTANCE = new Grayscale16Bit();
        public static final MapCodec<Grayscale16Bit> CODEC = MapCodec.unit(INSTANCE);

        private Grayscale16Bit() {
        }

        @Override
        public @NonNull GrayscaleImageData fromBufferedImage(@NonNull BufferedImage image) {
            return GrayscaleImageData.fromBufferedImage(image);
        }

        @Override
        public @NonNull ResourceIndex<GrayscaleImageData> getResourceIndex() {
            return ResourceIndex.GRAYSCALE_IMAGES;
        }

        @Override
        public @NonNull MapCodec<Grayscale16Bit> codec() {
            return CODEC;
        }
    }

    final class Color32Bit implements ImageDataProvider<ColorImageData> {
        private static final Color32Bit INSTANCE = new Color32Bit();
        public static final MapCodec<Color32Bit> CODEC = MapCodec.unit(INSTANCE);

        private Color32Bit() {
        }

        @Override
        public @NonNull ColorImageData fromBufferedImage(@NonNull BufferedImage image) {
            return ColorImageData.fromBufferedImage(image);
        }

        @Override
        public @NonNull ResourceIndex<ColorImageData> getResourceIndex() {
            return ResourceIndex.COLOR_IMAGES;
        }

        @Override
        public @NonNull MapCodec<Color32Bit> codec() {
            return CODEC;
        }
    }
}