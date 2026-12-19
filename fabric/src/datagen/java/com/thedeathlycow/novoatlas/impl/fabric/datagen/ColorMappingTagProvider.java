package com.thedeathlycow.novoatlas.impl.fabric.datagen;

import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappingData;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappingTags;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappings;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class ColorMappingTagProvider extends FabricTagsProvider<ColorMappingData> {
    public ColorMappingTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, NovoAtlasRegistries.COLOR_MAPPING, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        builder(ColorMappingTags.IS_OVERWORLD_SURFACE)
                .add(ColorMappings.OVERWORLD_SURFACE);

        builder(ColorMappingTags.IS_OVERWORLD_CAVES)
                .add(ColorMappings.OVERWORLD_CAVES);

        builder(ColorMappingTags.IS_OVERWORLD)
                .addOptionalTag(ColorMappingTags.IS_OVERWORLD_SURFACE)
                .addOptionalTag(ColorMappingTags.IS_OVERWORLD_CAVES);

        builder(ColorMappingTags.IS_NETHER)
                .add(ColorMappings.THE_NETHER);

        builder(ColorMappingTags.IS_END)
                .add(ColorMappings.THE_END);

        builder(ColorMappingTags.ALL)
                .addOptionalTag(ColorMappingTags.IS_OVERWORLD)
                .addOptionalTag(ColorMappingTags.IS_NETHER)
                .addOptionalTag(ColorMappingTags.IS_END);
    }
}