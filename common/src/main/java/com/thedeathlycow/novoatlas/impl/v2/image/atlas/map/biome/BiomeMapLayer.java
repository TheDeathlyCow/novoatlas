package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.BiomeMap;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import org.jspecify.annotations.NonNull;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.IntPredicate;
import java.util.stream.Stream;

public record BiomeMapLayer(
        Range yRange,
        Holder<BiomeMap> biomes
) {
    public static final Codec<BiomeMapLayer> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Range.CODEC
                            .fieldOf("y_range")
                            .forGetter(BiomeMapLayer::yRange),
                    BiomeMap.CODEC
                            .fieldOf("biomes")
                            .forGetter(BiomeMapLayer::biomes)
            ).apply(instance, BiomeMapLayer::new)
    );

    public boolean isBlockInLayer(int blockY) {
        return this.yRange.test(blockY);
    }

    public boolean isInLayer(int quartY) {
        return this.isBlockInLayer(QuartPos.toBlock(quartY));
    }

    public Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.biomes().value().collectPossibleBiomes();
    }

    @NonNull
    public Holder<Biome> getBiome(
            int quartX,
            int quartZ,
            ImageTransform baseTransform,
            Holder<Biome> defaultBiome
    ) {
        return this.biomes.value().getBiome(quartX, quartZ, baseTransform, defaultBiome);
    }

    private record Range(OptionalInt min, OptionalInt max) implements IntPredicate {
        public static final Codec<Range> CODEC = RecordCodecBuilder.<Range>create(
                instance -> instance.group(
                        Codec.INT
                                .optionalFieldOf("min")
                                .forGetter(i -> wrap(i.min)),
                        Codec.INT
                                .optionalFieldOf("max")
                                .forGetter(i -> wrap(i.max))
                ).apply(instance, (min, max) -> new Range(unwrap(min), unwrap(max)))
        ).validate(range -> {
            int minValue = range.min.orElse(Integer.MIN_VALUE);
            int maxValue = range.max.orElse(Integer.MAX_VALUE);

            if (minValue >= maxValue) {
                return DataResult.error(() -> "Min is not less than max in: " + range, range);
            } else {
                return DataResult.success(range);
            }
        });

        @Override
        public boolean test(int y) {
            int minValue = this.min.orElse(Integer.MIN_VALUE);
            int maxValue = this.max.orElse(Integer.MAX_VALUE);

            return minValue <= y && y <= maxValue;
        }

        private static Optional<Integer> wrap(OptionalInt opt) {
            return opt.isPresent() ? Optional.of(opt.getAsInt()) : Optional.empty();
        }

        private static OptionalInt unwrap(Optional<Integer> opt) {
            return opt.map(OptionalInt::of).orElseGet(OptionalInt::empty);
        }
    }
}