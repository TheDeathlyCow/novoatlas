package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.math.ColorHelper;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class ColorMappingData {
    private static final Codec<Map<String, Optional<Holder<Biome>>>> MAP_CODEC = Codec.unboundedMap(
            ColorHelper.STRING_CODEC,
            ExtraCodecs.optionalEmptyMap(Biome.CODEC)
    ).validate(map -> map.isEmpty()
            ? DataResult.error(() -> "biomes cannot be empty!")
            : DataResult.success(map)
    );
    public static final Codec<ColorMappingData> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    MAP_CODEC
                            .fieldOf("biomes")
                            .forGetter(i -> i.biomes)
            ).apply(instance, ColorMappingData::new)
    );
    public static final Codec<Holder<ColorMappingData>> CODEC = RegistryCodecs.holder(NovoAtlasRegistries.COLOR_MAPPING, DIRECT_CODEC, true);
    public static final Codec<HolderSet<ColorMappingData>> LIST_CODEC = RegistryCodecs.holderSet(NovoAtlasRegistries.COLOR_MAPPING, ColorMappingData.DIRECT_CODEC);

    private final Map<String, Optional<Holder<Biome>>> biomes;

    private ColorMappingData(Map<String, Optional<Holder<Biome>>> biomes) {
        this.biomes = biomes;
    }

    public static Builder builder(HolderGetter<Biome> biomes) {
        return new Builder(biomes);
    }

    public Map<String, Optional<Holder<Biome>>> biomes() {
        return biomes;
    }

    public static final class Builder {
        private final HolderGetter<Biome> biomes;
        private Map<String, Optional<Holder<Biome>>> values = new HashMap<>();

        private Builder(HolderGetter<Biome> biomes) {
            this.biomes = biomes;
        }

        public Builder add(int color, ResourceKey<Biome> biomeKey) {
            this.put(ColorHelper.fromRGB(color & 0xFFFFFF), biomeKey);
            return this;
        }

        public Builder addSurfaceBiome(int color) {
            this.putEmpty(ColorHelper.fromRGB(color & 0xFFFFFF));
            return this;
        }

        public Builder add(String color, ResourceKey<Biome> biomeKey) {
            assertValidColorString(color);
            this.put(color, biomeKey);
            return this;
        }

        public Builder addSurfaceBiome(String color) {
            assertValidColorString(color);
            this.putEmpty(color);
            return this;
        }

        private static void assertValidColorString(String color) {
            DataResult<String> isValidColor = ColorHelper.isValidColor(color);

            if (isValidColor.isError()) {
                throw new IllegalArgumentException("Not a valid color string: " + color + " -> " + isValidColor.error().orElseThrow());
            }
        }

        private void put(String color, ResourceKey<Biome> biomeKey) {
            Holder<Biome> biome = this.biomes.getOrThrow(biomeKey);
            if (this.values.put(color, Optional.of(biome)) != null) {
                throw new IllegalStateException("Duplicate color entry: " + color);
            }
        }

        private void putEmpty(String color) {
            if (this.values.put(color, Optional.empty()) != null) {
                throw new IllegalStateException("Duplicate color entry: " + color);
            }
        }

        public ColorMappingData build() {
            if (this.values.isEmpty()) {
                throw new IllegalStateException("You must define at least one biome mapping!");
            }

            return new ColorMappingData(this.values);
        }
    }
}