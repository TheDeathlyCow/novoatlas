package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import net.minecraft.server.MinecraftServer;

public abstract class AtlasMap<T> {
    protected final ImageTransform transform;
    protected final ImageSampler data;
    protected int minBlockX, minBlockZ, maxBlockX, maxBlockZ, widthX, widthZ = -1;

    public AtlasMap(ImageTransform transform, ImageSampler sampler) {
        this.transform = transform;
        this.data = sampler;
    }

    public boolean isInsideBounds(int blockX, int blockZ) {
        if (this.widthX == -1) throw new IllegalStateException("Uninitialized map!");
        return
                blockX >= this.getMinBlockX() && blockX <= this.getMaxBlockX()
                        && blockZ >= this.getMinBlockZ() && blockZ <= this.getMaxBlockZ();
    }

    public void getBounds(ImageLoader loader) {
        this.widthX = (int) (this.transform.scaling().horizontalScale().value() * this.data.width(loader));
        this.widthZ = (int) (this.transform.scaling().horizontalScale().value() * this.data.height(loader));
        this.minBlockX = (int) Math.round(transform.getRelativeOffsetX());
        this.minBlockZ = (int) Math.round(transform.getRelativeOffsetZ());
        this.maxBlockX = this.minBlockX + this.widthX;
        this.maxBlockZ = this.minBlockZ + this.widthZ;
    }

    public int getMinBlockX() { return this.minBlockX; }
    public int getMinBlockZ() { return this.minBlockZ; }
    public int getMaxBlockX() { return this.maxBlockX; }
    public int getMaxBlockZ() { return this.maxBlockZ; }

}
