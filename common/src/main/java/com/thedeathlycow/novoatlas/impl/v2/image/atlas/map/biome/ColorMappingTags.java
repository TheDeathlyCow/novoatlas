package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome;

import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public final class ColorMappingTags {
    public static final TagKey<ColorMappingData> IS_OVERWORLD_SURFACE = key("is_overworld/surface");
    public static final TagKey<ColorMappingData> IS_OVERWORLD_CAVES = key("is_overworld/caves");
    public static final TagKey<ColorMappingData> IS_OVERWORLD = key("is_overworld");
    public static final TagKey<ColorMappingData> IS_NETHER = key("is_nether");
    public static final TagKey<ColorMappingData> IS_END = key("is_end");
    public static final TagKey<ColorMappingData> ALL = key("all");

    private static TagKey<ColorMappingData> key(String id) {
        return TagKey.create(NovoAtlasRegistries.COLOR_MAPPING, NovoAtlas.id(id));
    }

    private ColorMappingTags() {

    }
}