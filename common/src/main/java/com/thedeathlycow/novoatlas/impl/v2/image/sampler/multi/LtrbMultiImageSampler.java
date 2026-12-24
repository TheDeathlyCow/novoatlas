package com.thedeathlycow.novoatlas.impl.v2.image.sampler.multi;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.data.ImageData;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

import java.util.ArrayList;

/*
This is similar to the template sampler, with the exception that it always
asserts that the image assigned to (0,0) always corresponds to the Minecraft
origin (0,0). (Assuming a (0,0) center offset.)
Contrast this from the other two multi-image samplers, where the Minecraft
origin corresponds to the image at the center of the rectangle.

Why is this useful? Because it lets us very easily expand the bounds of the
world for existing worlds with ZERO risk of terrain shifts.
This can be done by careful tweaking of center offset, but this is easier.

There is only one catch: the region boundaries must be even.
 */
public final class LtrbMultiImageSampler extends MultiImageRectangleSampler
{
    public static final MapCodec<LtrbMultiImageSampler> CODEC
        = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            ImageLoader.CODEC.fieldOf("loader").forGetter(i -> i.loader),
            Codec.STRING.fieldOf("image_path_template").forGetter(i -> i.imageTemplate),
            ExtraCodecs.POSITIVE_INT.fieldOf("size_px").forGetter(i -> i.regionWidthPx),
            Codec.INT.fieldOf("left").forGetter(i -> i.left),
            Codec.INT.fieldOf("top").forGetter(i -> i.top),
            Codec.INT.fieldOf("right").forGetter(i -> i.right),
            Codec.INT.fieldOf("bottom").forGetter(i -> i.bottom)
            // TODO: Should have a way of validating all regions actually exist
        ).apply(
            instance,
            LtrbMultiImageSampler::new
        )
    );

    private final Holder<ImageLoader> loader;
    private final String imageTemplate;

    private final int regionWidthPx;

    // These are inclusive.
    // Also they refer to region positions, not block positions
    private final int left;
    private final int top;
    private final int right;
    private final int bottom;

    public LtrbMultiImageSampler(
        Holder<ImageLoader> loader,
        String imageTemplate,
        int regionWidthPx,
        int left,
        int top,
        int right,
        int bottom
    ) {
        if (left > right) {
            throw new IllegalArgumentException("left must be <= right");
        }
        if (top > bottom) {
            throw new IllegalArgumentException("top must be <= bottom");
        }
        if ((right - left + 1) % 2 != 0) {
            throw new IllegalArgumentException("Width must be even");
        }
        if ((top - bottom + 1) % 2 != 0) {
            throw new IllegalArgumentException("Height must be even");
        }

        this.loader = loader;
        this.imageTemplate = imageTemplate;
        this.regionWidthPx = regionWidthPx;
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;

        ArrayList<ImageEntry> entries = new ArrayList<>();
        for (int z = top; z <= bottom; z++) {
            for (int x = left; x <= right; x++) {
                String path = imageTemplate.formatted(x, z);
                Identifier identifier = Identifier.parse(path);
                entries.add(new ImageEntry(x, z, identifier));
            }
        }

        super(loader, regionWidthPx, entries);
    }

    @Override
    public int getPixelValue(int pixelX, int pixelZ) {
        /*
        NovoAtlas adjusts pixelX and pixelZ to be in the range
        of [0, image_width), [0, image_height).
        For our purposes, we'll reverse this back to
        [-image_width/2, image_width / 2), [-image_height / 2, image_height / 2)
        because that's how LTRB is set up.
         */

        int rwidth = this.regionWidthPx;
        int
            readjusted_x
            = pixelX - (this.width() / 2);
        int
            readjusted_z
            = pixelZ - (this.height() / 2);

        // Fun fact, if we require that rwidth is a power of two,
        // we can optimize this to bitshifts and bitwise ANDs:
        // rx = px >> log(rwidth, 2)
        // ox = px & (rwidth - 1)
        int region_x = Math.floorDiv(readjusted_x, rwidth);
        int region_z = Math.floorDiv(readjusted_z, rwidth);
        int offset_x = Math.floorMod(readjusted_x, rwidth);
        int offset_z = Math.floorMod(readjusted_z, rwidth);

        return this.getRegionAt(region_x, region_z)
            .getPixelValue(offset_x, offset_z);
    }

    @Override
    public MapCodec<? extends ImageSampler> codec() {
        return CODEC;
    }

}