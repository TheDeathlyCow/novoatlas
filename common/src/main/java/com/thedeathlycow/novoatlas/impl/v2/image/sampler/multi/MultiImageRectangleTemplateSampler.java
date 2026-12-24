package com.thedeathlycow.novoatlas.impl.v2.image.sampler.multi;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

import java.util.ArrayList;
import java.util.List;

public final class MultiImageRectangleTemplateSampler extends MultiImageRectangleSampler
{
    public static final MapCodec<MultiImageRectangleTemplateSampler> CODEC
        = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            ImageLoader.CODEC.fieldOf("loader").forGetter(i -> i.loader),
            Codec.STRING.fieldOf("image_path_template").forGetter(i -> i.imageTemplate),
            ExtraCodecs.POSITIVE_INT.fieldOf("size_px").forGetter(i -> i.regionWidthPx),
            ExtraCodecs.POSITIVE_INT.fieldOf("width_regions").forGetter(i -> i.regionsWidth),
            ExtraCodecs.POSITIVE_INT.fieldOf("height_regions").forGetter(i -> i.regionsHeight)
            // TODO: Should have a way of validating if all regions exist
        ).apply(
            instance,
            MultiImageRectangleTemplateSampler::fromCodec
        )
    );

    private final String imageTemplate;

    public static MultiImageRectangleTemplateSampler fromCodec(
        Holder<ImageLoader> loader,
        String imageTemplate,
        int sizePx,
        int boundsWidth,
        int boundsHeight
    ) {
        ArrayList<ImageEntry> entries = new ArrayList<>();
        for (int z = 0; z < boundsHeight; z++) {
            for (int x = 0; x < boundsWidth; x++) {
                String path = imageTemplate.formatted(x, z);
                Identifier identifier = Identifier.parse(path);
                entries.add(new ImageEntry(x, z, identifier));
            }
        }

        return new MultiImageRectangleTemplateSampler(
            loader,
            sizePx,
            entries,
            imageTemplate
        );
    }

    private MultiImageRectangleTemplateSampler(
        Holder<ImageLoader> loader,
        int regionWidthPx,
        List<ImageEntry> entries,
        String imageTemplate
    ) {
        super(loader, regionWidthPx, entries);
        this.imageTemplate = imageTemplate;
    }

    @Override
    public MapCodec<? extends ImageSampler> codec() {
        return CODEC;
    }
}