package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v1.image.biome.BiomeColorEntry;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.BoundColorMapping;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappingData;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.impl.v2.math.CoordinateSpace;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryFileCodec;
import net.minecraft.world.level.biome.Biome;
import org.jspecify.annotations.NonNull;

import java.util.function.Supplier;
import java.util.stream.Stream;

public final class BiomeMap {
    public static final Codec<BiomeMap> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ImageTransform.CODEC
                            .optionalFieldOf("transform", ImageTransform.DEFAULT)
                            .forGetter(i -> i.transform),
                    ImageSampler.BASE_CODEC
                            .fieldOf("data")
                            .forGetter(i -> i.data),
                    ColorMappingData.LIST_CODEC
                            .fieldOf("color_mapping")
                            .forGetter(i -> i.mappingData),
                    Codec.BOOL
                            .optionalFieldOf("strict", false)
                            .forGetter(i -> i.strict)
            ).apply(instance, BiomeMap::new)
    );
    public static final Codec<Holder<BiomeMap>> CODEC = RegistryFileCodec.create(NovoAtlasRegistries.BIOME_MAP, DIRECT_CODEC, false);

    private final ImageTransform transform;
    private final ImageSampler data;
    private final HolderSet<ColorMappingData> mappingData;
    private final Supplier<BoundColorMapping> mapping;
    private final boolean strict;

    public BiomeMap(ImageTransform transform, ImageSampler data, HolderSet<ColorMappingData> mappingData, boolean strict) {
        this.transform = transform;
        this.data = data;
        this.mappingData = mappingData;
        // this is a supplier because the reference holders are not yet bound at construction
        this.mapping = Suppliers.memoize(() -> BoundColorMapping.fromData(this.mappingData));
        this.strict = strict;
    }

    @NonNull
    public Holder<Biome> getBiome(
            int quartX,
            int quartZ,
            ImageTransform baseTransform,
            Holder<Biome> defaultBiome
    ) {
        ImageTransform mergedTransform = this.transform.merge(baseTransform);

        double xR = CoordinateSpace.coordToIndexWithAlpha(
                quartX,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getRelativeOffsetZ(),
                this.data.width()
        );
        double zR = CoordinateSpace.coordToIndexWithAlpha(
                quartZ,
                mergedTransform.getHorizontalScaleValue(),
                mergedTransform.getRelativeOffsetZ(),
                this.data.height()
        );

        int color = this.data.getTruncated(xR, zR, this.transform);

        return this.mapping.get().getBiome(color, strict, defaultBiome);
    }

    public Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.mapping.get().collectPossibleBiomes();
    }
}