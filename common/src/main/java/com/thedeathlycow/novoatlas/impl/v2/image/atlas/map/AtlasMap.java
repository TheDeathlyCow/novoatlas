package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.Offset;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;

public abstract class AtlasMap<T> {
    protected final ImageTransform transform;
    protected final ImageSampler data;
    protected int minBlockX, minBlockZ, maxBlockX, maxBlockZ, widthZ;
    protected volatile int widthX = -1;

    public AtlasMap(ImageTransform transform, ImageSampler sampler) {
        this.transform = transform;
        this.data = sampler;
    }

    protected final void ensureBounds() {
        if (this.widthX >= 0) {
            return;
        }
        double horizontalScale = this.transform.getHorizontalScaleValue();
        int widthX = (int) (horizontalScale * this.data.width());
        this.widthZ = (int) (horizontalScale * this.data.height());
        this.minBlockX = (int) Math.round(this.transform.getRelativeOffsetX());
        this.minBlockZ = (int) Math.round(this.transform.getRelativeOffsetZ());
        this.maxBlockX = this.minBlockX + widthX;
        this.maxBlockZ = this.minBlockZ + this.widthZ;
        this.widthX = widthX; // set last: marks bounds as computed
    }

    public boolean isBlockInsideImage(int blockX, int blockZ) {
        this.ensureBounds();
        double horizontalScale = this.transform.getHorizontalScaleValue();
        Offset centerOffset = this.transform.offset();
        double xR = CoordinateSpace.coordToIndexWithAlpha(blockX, horizontalScale, centerOffset.relativeX(), this.widthX);
        double zR = CoordinateSpace.coordToIndexWithAlpha(blockZ, horizontalScale, centerOffset.relativeZ(), this.widthZ);

        return xR >= 0 && xR <= this.widthX && zR >= 0 && zR <= this.widthZ;
    }

    public int getMinBlockX() { this.ensureBounds(); return this.minBlockX; }
    public int getMinBlockZ() { this.ensureBounds(); return this.minBlockZ; }
    public int getMaxBlockX() { this.ensureBounds(); return this.maxBlockX; }
    public int getMaxBlockZ() { this.ensureBounds(); return this.maxBlockZ; }

}
