package com.thedeathlycow.novoatlas.impl.v2.image.io;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.v2.image.data.ImageData;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.function.Supplier;

public final class ImageLoader {
    public static final Codec<ImageLoader> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ImageDataProvider.CODEC
                            .fieldOf("data_provider")
                            .forGetter(i -> i.dataProvider)
            ).apply(instance, ImageLoader::new)
    );

    public static final Codec<Holder<ImageLoader>> CODEC = RegistryCodecs.holder(NovoAtlasRegistries.IMAGE_LOADER, DIRECT_CODEC, false);
    public static final MapCodec<Holder<ImageLoader>> HEIGHT_MAP_CODEC = codecWithFallback("height_map_loader", ImageLoaders.GRAYSCALE);
    public static final MapCodec<Holder<ImageLoader>> BIOME_MAP_CODEC = codecWithFallback("biome_map_loader", ImageLoaders.COLOR);

    private final ConcurrentMap<Identifier, CompletableFuture<ImageData>> registry = new ConcurrentHashMap<>();
    private final Executor executor = Util.backgroundExecutor();
    private final ImageDataProvider<?> dataProvider;
    private final Supplier<ResourceIndex<?>> index;

    public ImageLoader(ImageDataProvider<?> dataProvider) {
        this.dataProvider = dataProvider;
        this.index = Suppliers.memoize(this.dataProvider::getResourceIndex);
    }

    public static MapCodec<Holder<ImageLoader>> codecWithFallback(String fieldName, ResourceKey<ImageLoader> fallbackKey) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                CODEC.optionalFieldOf(fieldName).forGetter(i -> i.is(fallbackKey) ? Optional.empty() : Optional.of(i)),
                RegistryOps.retrieveElement(fallbackKey)
        ).apply(instance, Optional::orElse));
    }

    public CompletableFuture<ImageData> get(Identifier id) {
        CompletableFuture<ImageData> created = new CompletableFuture<>();
        CompletableFuture<ImageData> existing = this.registry.putIfAbsent(id, created);

        if (existing != null) {
            return existing.copy();
        }

        try {
            this.executor.execute(() -> this.run(id, created));
        } catch (RejectedExecutionException e) {
            this.registry.remove(id, created);
            created.completeExceptionally(e);
        }

        return created.copy();
    }

    private void run(Identifier id, CompletableFuture<ImageData> future) {
        try {
            future.complete(this.loadImage(id));
        } catch (Throwable t) {
            NovoAtlas.LOGGER.error("Error loading image [{}]: {}", this.dataProvider.registryId(), id, t);
            future.completeExceptionally(t);
        }
    }

    private ImageData loadImage(Identifier cleanId) throws IOException {
        Resource resource = this.index.get().get(cleanId);

        if (resource == null) {
            throw new IOException("Unknown image in registry: [" + this.dataProvider.registryId() + "]: " + cleanId);
        }

        BufferedImage image;

        try (InputStream stream = resource.open()) {
            image = ImageIO.read(stream);
        }

        if (image == null) {
            throw new IOException("Unsupported image format in image registry found [" + this.dataProvider.registryId() + "]: " + cleanId);
        }

        return this.dataProvider.fromBufferedImage(image);
    }
}