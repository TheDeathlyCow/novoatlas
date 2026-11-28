package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;

public abstract class AtlasMap<T> {
    protected final ImageTransform transform;
    protected final ImageSampler data;
    protected final int minBlockX, minBlockZ, maxBlockX, maxBlockZ, widthX, widthZ;

    public AtlasMap(ImageTransform transform, ImageSampler sampler, ImageLoader loader) {
        this.transform = transform;
        this.data = sampler;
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

    public abstract T getValueAtCoord(MinecraftServer server, int blockX, int blockY, int blockZ);

    public T getValueAtCoord(MinecraftServer server, double blockX, double blockY, double blockZ) {
        return this.getValueAtCoord(server, ((int) blockX), ((int) blockY), ((int) blockZ));
    }
    public T getValueAtCoord(MinecraftServer server, float blockX, float blockY, float blockZ) {
        return this.getValueAtCoord(server, ((int) blockX), ((int) blockY), ((int) blockZ));
    }

}
