package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.data.GrayscaleImageData;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Interpolator;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.Offset;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.Scaling;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.codec.RegistryFileCodec;
import net.minecraft.server.MinecraftServer;
import org.joml.Vector2fc;

public class NoiseMap extends AtlasMap<Float> {
//    noise is signed, so automatically subtract the middle value so gray is 0, black is -, white is +
    private static final int MIDDLE_VALUE = 0b1000_0000_0000_0000;

    public static final Codec<HeightMap> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    ImageSampler.BASE_CODEC
                            .fieldOf("data")
                            .forGetter(i -> i.data)
            ).apply(instance, HeightMap::new)
    );

    public static final Codec<Holder<HeightMap>> CODEC = RegistryFileCodec.create(NovoAtlasRegistries.NOISE_MAP, DIRECT_CODEC, false);

    public NoiseMap(ImageTransform transform, ImageSampler sampler) {
        super(transform, sampler);
    }

    @Override
    public Float getValueAtCoord(MinecraftServer server, int blockX, int blockY, int blockZ) {
        ImageLoader<GrayscaleImageData> loader = server.novoatlas$grayscaleLoader();
        Scaling scaling = this.transform.scaling();
        Offset offset = this.transform.offset();

        Scaling.InterpolatedScale horizontalScale = scaling.horizontalScale();
        float horizontalScaleValue = horizontalScale.value();
        Vector2fc centerOffset = offset.centerOffset();

        double xR = CoordinateSpace.coordToIndexWithAlpha(blockX, horizontalScaleValue, centerOffset.x(), this.data.width(loader));
        double zR = CoordinateSpace.coordToIndexWithAlpha(blockZ, horizontalScaleValue, centerOffset.y(), this.data.height(loader));

        float value = (float) (horizontalScale.interpolation().sample(xR, zR, Interpolator.context(this.data, this.transform, loader)) - MIDDLE_VALUE);

        return scaling.verticalScale() * value + offset.startingY();
    }
}
