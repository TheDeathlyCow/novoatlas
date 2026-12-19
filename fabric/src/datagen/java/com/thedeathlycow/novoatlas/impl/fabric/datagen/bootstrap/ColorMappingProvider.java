package com.thedeathlycow.novoatlas.impl.fabric.datagen.bootstrap;

import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappingData;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappings;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.biome.Biomes;

public final class ColorMappingProvider implements SingleRegistryBootstrap<ColorMappingData> {
    @Override
    public void run(BootstrapContext<ColorMappingData> registry) {
        this.generateTheEnd(registry);
        this.generateTheNether(registry);
        this.generateOverworldCaves(registry);
        this.generateOverworldSurface(registry);
    }

    private void generateTheEnd(BootstrapContext<ColorMappingData> registry) {
        registry.register(
                ColorMappings.THE_END,
                ColorMappingData.builder(registry.lookup(Registries.BIOME))
                        .add(0x322840, Biomes.THE_END)
                        .add(0xb81ac7, Biomes.END_HIGHLANDS)
                        .add(0xfdffa3, Biomes.END_MIDLANDS)
                        .add(0x9c9e4a, Biomes.SMALL_END_ISLANDS)
                        .add(0x4f4f41, Biomes.END_BARRENS)
                        .build()
        );
    }

    private void generateTheNether(BootstrapContext<ColorMappingData> registry) {
        registry.register(
                ColorMappings.THE_NETHER,
                ColorMappingData.builder(registry.lookup(Registries.BIOME))
                        .add(0xff0000, Biomes.NETHER_WASTES)
                        .add(0x0c8a75, Biomes.WARPED_FOREST)
                        .add(0x800836, Biomes.CRIMSON_FOREST)
                        .add(0x3d2812, Biomes.SOUL_SAND_VALLEY)
                        .add(0x4a3f39, Biomes.BASALT_DELTAS)
                        .build()
        );
    }

    private void generateOverworldCaves(BootstrapContext<ColorMappingData> registry) {
        registry.register(
                ColorMappings.OVERWORLD_CAVES,
                ColorMappingData.builder(registry.lookup(Registries.BIOME))
                        .addSurfaceBiome(0xffffff)
                        .add(0x16352d, Biomes.DEEP_DARK)
                        .add(0x52bf13, Biomes.LUSH_CAVES)
                        .add(0xb7ab8d, Biomes.DRIPSTONE_CAVES)
                        .add(0xffbb00, Biomes.SULFUR_CAVES)
                        .add(0x3bc7ff, Biomes.ICE_CAVES)
                        .build()
        );
    }

    private void generateOverworldSurface(BootstrapContext<ColorMappingData> registry) {
        registry.register(
                ColorMappings.OVERWORLD_SURFACE,
                ColorMappingData.builder(registry.lookup(Registries.BIOME))
                        .add(0x2e2e2e, Biomes.THE_VOID)
                        .add(0x8bec3b, Biomes.PLAINS)
                        .add(0xb1de0d, Biomes.SUNFLOWER_PLAINS)
                        .add(0xc3e5f7, Biomes.SNOWY_PLAINS)
                        .add(0x87ecfa, Biomes.ICE_SPIKES)
                        .add(0xebc251, Biomes.DESERT)
                        .add(0x065e35, Biomes.SWAMP)
                        .add(0x3cb20d, Biomes.MANGROVE_SWAMP)
                        .add(0x28b40c, Biomes.FOREST)
                        .add(0xc8a4d5, Biomes.FLOWER_FOREST)
                        .add(0x4ce54e, Biomes.BIRCH_FOREST)
                        .add(0x145f23, Biomes.DARK_FOREST)
                        .add(0x7e7265, Biomes.PALE_GARDEN)
                        .add(0xff6b30, Biomes.DAPPLED_FOREST)
                        .add(0x40c042, Biomes.OLD_GROWTH_BIRCH_FOREST)
                        .add(0x563716, Biomes.OLD_GROWTH_PINE_TAIGA)
                        .add(0x065721, Biomes.OLD_GROWTH_SPRUCE_TAIGA)
                        .add(0x137b36, Biomes.TAIGA)
                        .add(0xd0ffe1, Biomes.SNOWY_TAIGA)
                        .add(0xa2b20d, Biomes.SAVANNA)
                        .add(0x788508, Biomes.SAVANNA_PLATEAU)
                        .add(0x2ae692, Biomes.WINDSWEPT_HILLS)
                        .add(0x83c5a7, Biomes.WINDSWEPT_GRAVELLY_HILLS)
                        .add(0x319d6c, Biomes.WINDSWEPT_FOREST)
                        .add(0xb28b0d, Biomes.WINDSWEPT_SAVANNA)
                        .add(0x23980b, Biomes.JUNGLE)
                        .add(0x47bb30, Biomes.SPARSE_JUNGLE)
                        .add(0x7abb30, Biomes.BAMBOO_JUNGLE)
                        .add(0xe33917, Biomes.BADLANDS)
                        .add(0xe35e17, Biomes.ERODED_BADLANDS)
                        .add(0x6c3913, Biomes.WOODED_BADLANDS)
                        .add(0xb3f29e, Biomes.MEADOW)
                        .add(0xf2c7e9, Biomes.CHERRY_GROVE)
                        .add(0x81c89b, Biomes.GROVE)
                        .add(0xa0c3c8, Biomes.SNOWY_SLOPES)
                        .add(0x486793, Biomes.FROZEN_PEAKS)
                        .add(0xe1e5e6, Biomes.JAGGED_PEAKS)
                        .add(0x90908c, Biomes.STONY_PEAKS)
                        .add(0x00a6ff, Biomes.RIVER)
                        .add(0x00e1ff, Biomes.FROZEN_RIVER)
                        .add(0xffefb1, Biomes.BEACH)
                        .add(0xe9fdd6, Biomes.SNOWY_BEACH)
                        .add(0x9d9d9d, Biomes.STONY_SHORE)
                        .add(0x00f7ff, Biomes.WARM_OCEAN)
                        .add(0x00c7ce, Biomes.LUKEWARM_OCEAN)
                        .add(0x00acb2, Biomes.DEEP_LUKEWARM_OCEAN)
                        .add(0x0086ce, Biomes.OCEAN)
                        .add(0x0072af, Biomes.DEEP_OCEAN)
                        .add(0x0020af, Biomes.COLD_OCEAN)
                        .add(0x02156c, Biomes.DEEP_COLD_OCEAN)
                        .add(0x92d9ff, Biomes.FROZEN_OCEAN)
                        .add(0x4dc1ff, Biomes.DEEP_FROZEN_OCEAN)
                        .add(0xda467c, Biomes.MUSHROOM_FIELDS)
                        .build()
        );
    }
}