package com.thedeathlycow.novoatlas.impl.v2.image.io;

import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.resources.ResourceKey;

public final class ImageLoaders {
    public static final ResourceKey<ImageLoader> GRAYSCALE = key("grayscale");
    public static final ResourceKey<ImageLoader> COLOR = key("color");

    private static ResourceKey<ImageLoader> key(String id) {
        return ResourceKey.create(NovoAtlasRegistries.IMAGE_LOADER, NovoAtlas.id(id));
    }

    private ImageLoaders() {

    }
}