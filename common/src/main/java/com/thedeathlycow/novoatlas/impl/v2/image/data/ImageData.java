package com.thedeathlycow.novoatlas.impl.v2.image.data;

/// Stores raw image data, does not apply any transformations.
/// Images are loaded by [com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader] and can be accessed via registries.
public interface ImageData {
    int width();

    int height();

    int getPixelValue(int x, int z);
}
