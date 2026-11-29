package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.Offset;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;

public abstract class AtlasMap<T> {
    protected final ImageTransform transform;
    protected final ImageSampler data;
    protected int minBlockX, minBlockZ, maxBlockX, maxBlockZ, widthX, widthZ = -1;

    public AtlasMap(ImageTransform transform, ImageSampler sampler) {
        this.transform = transform;
        this.data = sampler;
        this.widthX = (int) (this.transform.scaling().horizontalScale().value() * this.data.width());
        this.widthZ = (int) (this.transform.scaling().horizontalScale().value() * this.data.height());
        this.minBlockX = (int) Math.round(transform.getRelativeOffsetX());
        this.minBlockZ = (int) Math.round(transform.getRelativeOffsetZ());
        this.maxBlockX = this.minBlockX + this.widthX;
        this.maxBlockZ = this.minBlockZ + this.widthZ;
    }

    public boolean isBlockInsideImage(int blockX, int blockZ) {
        double horizontalScale = this.transform.getHorizontalScaleValue();
        Offset centerOffset = this.transform.offset();
        double xR = CoordinateSpace.coordToIndexWithAlpha(blockX, horizontalScale, centerOffset.relativeX(), this.widthX);
        double zR = CoordinateSpace.coordToIndexWithAlpha(blockZ, horizontalScale, centerOffset.relativeZ(), this.widthZ);

        return xR >= 0 && xR <= this.widthX && zR >= 0 && zR <= this.widthZ;
    }

    public int getMinBlockX() { return this.minBlockX; }
    public int getMinBlockZ() { return this.minBlockZ; }
    public int getMaxBlockX() { return this.maxBlockX; }
    public int getMaxBlockZ() { return this.maxBlockZ; }

}
