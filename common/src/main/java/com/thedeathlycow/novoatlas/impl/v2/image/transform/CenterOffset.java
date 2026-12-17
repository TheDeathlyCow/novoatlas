package com.thedeathlycow.novoatlas.impl.v2.image.transform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;

import java.util.List;

/// Offsets the values of a map's center in x and z axes. Note the x and z offsets are relative to the size of the map.
///
/// @param x The x offset, in units of a map's width.
/// @param z The z offset, in units of a map's height.
public record CenterOffset(
        double x,
        double z
) {
    public static final CenterOffset DEFAULT = new CenterOffset(0.0, 0.0);

    private static final Codec<CenterOffset> LIST_CODEC = Codec.DOUBLE
            .listOf()
            .comapFlatMap(
                    input -> Util.fixedSize(input, 2).map(doubles -> new CenterOffset(doubles.get(0), doubles.get(1))),
                    offset -> List.of(offset.x(), offset.z())
            );

    private static final Codec<CenterOffset> MAP_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.DOUBLE
                            .optionalFieldOf("x", DEFAULT.x())
                            .forGetter(CenterOffset::x),
                    Codec.DOUBLE
                            .optionalFieldOf("z", DEFAULT.z())
                            .forGetter(CenterOffset::z)
            ).apply(instance, CenterOffset::new)
    );

    public static final Codec<CenterOffset> CODEC = Codec.withAlternative(MAP_CODEC, LIST_CODEC);

    public boolean isUnitOffset() {
        return this == DEFAULT || (this.x == 0.0 && this.z == 0.0);
    }

    public CenterOffset merge(CenterOffset other) {
        if (this.isUnitOffset()) {
            return other;
        }

        if (other.isUnitOffset()) {
            return this;
        }

        return new CenterOffset(
                this.x + other.x,
                this.z + other.z
        );
    }
}