package com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome;

import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.resources.ResourceKey;

public final class ColorMappings {
    public static final ResourceKey<ColorMappingData> OVERWORLD_SURFACE = key("overworld_surface");
    public static final ResourceKey<ColorMappingData> OVERWORLD_CAVES = key("overworld_caves");
    public static final ResourceKey<ColorMappingData> THE_NETHER = key("the_nether");
    public static final ResourceKey<ColorMappingData> THE_END = key("the_end");

    private static ResourceKey<ColorMappingData> key(String id) {
        return ResourceKey.create(NovoAtlasRegistries.COLOR_MAPPING, NovoAtlas.id(id));
    }

    private ColorMappings() {

    }
}